// lifetotem: a hearth totem that feeds on wood, guards ur base with soul fire,
// n pulls ur soul home when u die

package dev.lifetotem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.advancement.AdvancementEntry;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.rule.GameRules;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LifeTotem implements ModInitializer {
	public static final String MOD_ID = "lifetotem";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// the placeable totem block
	public static Block LIFE_TOTEM_BLOCK;

	// da type so the game knows our block entity
	public static BlockEntityType<LifeTotemBlockEntity> LIFE_TOTEM_BLOCK_ENTITY_TYPE;

	// da badge effect dat shows da totem is workin
	public static RegistryEntry<StatusEffect> LIFE_SOURCE;

	// da snoozin badge when da totem is off (asleep logo)
	public static RegistryEntry<StatusEffect> LIFE_SOURCE_OFF;

	// old cravings: a snack u find in village chests n shrines
	public static Item OLD_CRAVINGS;

	@Override
	public void onInitialize() {
		// making the game know of the block
		Identifier blockId = Identifier.of(MOD_ID, "life_totem");
		RegistryKey<Block> blockKey = RegistryKey.of(RegistryKeys.BLOCK, blockId);
		LIFE_TOTEM_BLOCK = Registry.register(
				Registries.BLOCK,
				blockKey,
				new LifeTotemBlock(Block.Settings.create()
						.registryKey(blockKey)
						.strength(1.5f)
						// totem model dont fill da whole block, so mark it non opaque
						// or da ground under it gets culled n looks broken
						.nonOpaque()
						// awake = light 15, asleep = no light. nothing turns it on yet, thats part 2
						// brighter wit every log: glow 0 = dark, den +1 light per wood till full 15
						.luminance(state -> state.get(LifeTotemBlock.GLOW) == 0 ? 0
								: Math.min(15, 4 + state.get(LifeTotemBlock.GLOW)))));

		// and the item so u can hold it and place it
		RegistryKey<Item> blockItemKey = RegistryKey.of(RegistryKeys.ITEM, blockId);
		Registry.register(
				Registries.ITEM,
				blockItemKey,
				new LifeTotemBlockItem(LIFE_TOTEM_BLOCK, new Item.Settings().registryKey(blockItemKey)));

		// making the game know how to spawn da totem brains
		LIFE_TOTEM_BLOCK_ENTITY_TYPE = Registry.register(
				Registries.BLOCK_ENTITY_TYPE,
				Identifier.of(MOD_ID, "life_totem"),
				FabricBlockEntityTypeBuilder.create(LifeTotemBlockEntity::new, LIFE_TOTEM_BLOCK).build());

		// makin the game know of da life source effect
		LIFE_SOURCE = Registry.registerReference(
				Registries.STATUS_EFFECT,
				RegistryKey.of(RegistryKeys.STATUS_EFFECT, Identifier.of(MOD_ID, "life_source")),
				new LifeSourceEffect());
		LIFE_SOURCE_OFF = Registry.registerReference(
				Registries.STATUS_EFFECT,
				RegistryKey.of(RegistryKeys.STATUS_EFFECT, Identifier.of(MOD_ID, "life_source_off")),
				new LifeSourceEffect(false));

		Identifier oldCravingsId = Identifier.of(MOD_ID, "old_cravings");
		RegistryKey<Item> oldCravingsKey = RegistryKey.of(RegistryKeys.ITEM, oldCravingsId);
		OLD_CRAVINGS = Registry.register(
				Registries.ITEM,
				oldCravingsKey,
				new Item(new Item.Settings().registryKey(oldCravingsKey)));

		registerVillageLoot();
		registerSoulPull();
		registerSoulBankSpill();

		// adding the totem into the functional tab on creative
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(content -> {
			content.add(LIFE_TOTEM_BLOCK);
		});

		// adding old cravings into ingredients tab on creative
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(content -> {
			content.add(OLD_CRAVINGS);
		});

		LOGGER.info("Life totem loaded successfully");
	}

	// hand out our own advancements from code (da ones vanilla triggers cant see)
	public static void grantAdvancement(ServerPlayerEntity player, String path, String criterion) {
		MinecraftServer server = player.getEntityWorld().getServer();
		if (server == null) {
			return;
		}
		AdvancementEntry entry = server.getAdvancementLoader().get(Identifier.of(MOD_ID, path));
		if (entry != null) {
			player.getAdvancementTracker().grantCriterion(entry, criterion);
		}
	}

	// the soul pull: die far away, wake up at ur totem (costs fuel based on how far
	// ur soul has to travel, works in every dimension unlike beds)
	public static void registerSoulPull() {
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			// alive = respawned without dyin (like comin back thru a portal), not a death
			if (alive) {
				return;
			}
			// da list might still only be on da old player (fabric copies it over on
			// respawn, n listener order aint guaranteed), so check both
			List<String> souls = oldPlayer.getAttached(LifeTotemBlockEntity.SOULS);
			if (souls == null || souls.isEmpty()) {
				souls = newPlayer.getAttached(LifeTotemBlockEntity.SOULS);
			}
			if (souls == null || souls.isEmpty()) {
				return;
			}
			MinecraftServer server = ((ServerWorld) newPlayer.getEntityWorld()).getServer();
			// where ur soul left ur body: da old player is back at spawn by now, so
			// ask da game for da last death spot (fallback = old player pos)
			ServerWorld deathWorld = (ServerWorld) oldPlayer.getEntityWorld();
			double deathX = oldPlayer.getX();
			double deathY = oldPlayer.getY();
			double deathZ = oldPlayer.getZ();
			Optional<GlobalPos> lastDeath = oldPlayer.getLastDeathPos();
			if (lastDeath.isPresent()) {
				GlobalPos gp = lastDeath.get();
				deathX = gp.pos().getX() + 0.5;
				deathY = gp.pos().getY();
				deathZ = gp.pos().getZ() + 0.5;
				ServerWorld deathDim = server.getWorld(gp.dimension());
				if (deathDim != null) {
					deathWorld = deathDim;
				}
			}
			// walk every saved totem, keep da ones dat still exist n r urs
			record Target(String anchor, LifeTotemBlockEntity be, ServerWorld world, BlockPos pos,
					double distance, int cost) {
			}
			List<Target> targets = new ArrayList<>();
			for (String saved : souls) {
				String[] parts = saved.split("\\|");
				if (parts.length != 4) {
					continue;
				}
				Identifier dimId = Identifier.tryParse(parts[0]);
				if (dimId == null) {
					continue;
				}
				ServerWorld targetWorld = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, dimId));
				if (targetWorld == null) {
					continue;
				}
				BlockPos anchorPos;
				try {
					anchorPos = new BlockPos(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]),
							Integer.parseInt(parts[3]));
				} catch (NumberFormatException e) {
					// corrupt entry (old version, hand edited, whatever) - skip it
					continue;
				}
				// load da chunk first, else getBlockEntity says null when ur far away
				targetWorld.getChunk(anchorPos.getX() >> 4, anchorPos.getZ() >> 4);
				if (!(targetWorld.getBlockEntity(anchorPos) instanceof LifeTotemBlockEntity be)) {
					continue;
				}
				// ownership: a bound totem only serves its own player
				if (!be.isOwner(oldPlayer)) {
					continue;
				}
				double dx = deathX - (anchorPos.getX() + 0.5);
				double dy = deathY - (anchorPos.getY() + 1.0);
				double dz = deathZ - (anchorPos.getZ() + 0.5);
				double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
				// da price: 3 fuel base, +2 for another dimension, +1 per 1000
				// blocks (max +3)
				boolean crossDimension = deathWorld != targetWorld;
				int cost = 3 + (crossDimension ? 2 : 0) + Math.min(3, (int) (distance / 1000.0));
				targets.add(new Target(saved, be, targetWorld, anchorPos, distance, cost));
			}
			// prune totems dat r gone or not urs anymore from da saved list
			List<String> kept = new ArrayList<>();
			for (Target t : targets) {
				kept.add(t.anchor());
			}
			// write it on both players: the copy-on-death might run after us and
			// would bring da stale list back from da old player
			oldPlayer.setAttached(LifeTotemBlockEntity.SOULS, List.copyOf(kept));
			newPlayer.setAttached(LifeTotemBlockEntity.SOULS, List.copyOf(kept));
			if (targets.isEmpty()) {
				newPlayer.sendMessage(Text.literal("ur life totems r gone.. soul anchor cleared"), false);
				return;
			}
			// nearest first, but ur chosen home totem gets first dibs if it can pay
			targets.sort(Comparator.comparingDouble(Target::distance));
			String homeAnchor = kept.get(0);
			Target home = null;
			for (Target t : targets) {
				if (t.anchor().equals(homeAnchor)) {
					home = t;
				}
			}
			Target pick = null;
			if (home != null && home.be().getFuel() >= home.cost()) {
				pick = home;
			} else {
				for (Target t : targets) {
					if (t.be().getFuel() >= t.cost()) {
						pick = t;
						break;
					}
				}
			}
			if (pick == null) {
				Target t = home != null ? home : targets.get(0);
				newPlayer.sendMessage(Text.literal(
						"da totem is too hungry to pull ur soul.. (needs " + t.cost() + " fuel)"), false);
				return;
			}
			LifeTotemBlockEntity be = pick.be();
			ServerWorld targetWorld = pick.world();
			BlockPos anchorPos = pick.pos();
			int cost = pick.cost();
			// da price: fuel gone, soul comes home
			be.addFuel(-cost);
			// soul bank: stash ur xp so dyin dont scatter it. skipped when da world
			// already keeps inventory (den u never lost it n bankin would double it)
			int bankedXp = 0;
			int spilledXp = 0;
			if (!targetWorld.getGameRules().getValue(GameRules.KEEP_INVENTORY)) {
				int xp = Math.max(0, oldPlayer.totalExperience);
				if (xp > 0) {
					// bank what fits, hand da rest right back so nothin gets eaten
					int room = LifeTotemBlockEntity.MAX_SOUL_XP - be.getSoulXp();
					bankedXp = Math.min(xp, room);
					spilledXp = xp - bankedXp;
					if (bankedXp > 0) {
						be.addSoulXp(bankedXp);
					}
					oldPlayer.totalExperience = 0;
					oldPlayer.experienceLevel = 0;
					oldPlayer.experienceProgress = 0f;
					newPlayer.totalExperience = 0;
					newPlayer.experienceLevel = 0;
					newPlayer.experienceProgress = 0f;
					if (spilledXp > 0) {
						newPlayer.addExperience(spilledXp);
					}
				}
			}
			// keep da anchor on da new player no matter which respawn listener ran first
			newPlayer.teleport(targetWorld, anchorPos.getX() + 0.5, anchorPos.getY() + 1.0, anchorPos.getZ() + 0.5,
					Set.of(), newPlayer.getYaw(), newPlayer.getPitch(), true);
			newPlayer.fallDistance = 0;
			// ur soul just got yanked across da world, so ur a lil shielded after
			newPlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 200, 1));
			newPlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 1));
			// big green totem swirl + blue flames + classic totem pop sound so da pull feels epic
			targetWorld.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, newPlayer.getX(), newPlayer.getY() + 1.0,
					newPlayer.getZ(), 50, 0.4, 0.8, 0.4, 0.35);
			targetWorld.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, newPlayer.getX(), newPlayer.getY() + 1.0,
					newPlayer.getZ(), 16, 0.35, 0.5, 0.35, 0.05);
			targetWorld.playSound(null, anchorPos, SoundEvents.ITEM_TOTEM_USE, SoundCategory.PLAYERS, 1.0f, 1.0f);
			newPlayer.sendMessage(Text.literal("da totem pulled ur soul home.. (-" + cost + " fuel)"), false);
			if (bankedXp > 0) {
				newPlayer.sendMessage(Text.literal("soul bank: kept " + bankedXp
						+ " xp safe - empty hand on da totem to take it back"), false);
			}
			if (spilledXp > 0) {
				newPlayer.sendMessage(Text.literal("soul bank was full.. " + spilledXp + " xp stayed on u"), false);
			}
			grantAdvancement(newPlayer, "main/soul_retrieval", "pulled");
		});
	}

	// breakin da totem spills da soul bank back out as xp orbs instead of losin
	// it (the block entity is already gone by onStateReplaced, so use the break
	// event which still hands us the block entity)
	public static void registerSoulBankSpill() {
		PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
			if (world instanceof ServerWorld serverWorld
					&& blockEntity instanceof LifeTotemBlockEntity be && be.getSoulXp() > 0) {
				ExperienceOrbEntity.spawn(serverWorld, Vec3d.ofCenter(pos), be.getSoulXp());
			}
		});
	}

	// put old cravings in village chests randomly
	public static void registerVillageLoot() {
		LootTableEvents.MODIFY.register((key, builder, source) -> {
			if (!source.isBuiltin() || !key.getValue().getPath().startsWith("chests/village/")) {
				return;
			}
			builder.pool(LootPool.builder()
					.rolls(ConstantLootNumberProvider.create(1.0f))
					.conditionally(RandomChanceLootCondition.builder(0.25f))
					.with(ItemEntry.builder(OLD_CRAVINGS)));
		});
	}
}
