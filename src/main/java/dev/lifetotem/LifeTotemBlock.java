package dev.lifetotem;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

// the placeable totem block : just a block that can be asleep or lit
public class LifeTotemBlock extends BlockWithEntity {
	// "lit" is the name the game uses it must match the JSON variants
	public static final BooleanProperty LIT = BooleanProperty.of("lit");
	// how bright da flame burns: 0 = asleep, 16 = stuffed wit wood. every log = +1 light
	public static final IntProperty GLOW = IntProperty.of("glow", 0, 16);

	public LifeTotemBlock(Settings settings) {
		super(settings);
		// every totem starts asleep when you place it
		setDefaultState(getStateManager().getDefaultState().with(LIT, false).with(GLOW, 0));
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(LIT, GLOW);
	}

	// the codec so the game can rebuild dis block from data (1.21.11 wants dis)
	@Override
	protected MapCodec<? extends BlockWithEntity> getCodec() {
		return createCodec(LifeTotemBlock::new);
	}

	// the block entity is where the fuel lives
	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new LifeTotemBlockEntity(pos, state);
	}

	// lets the block entity tick every tick so fuel can burn down
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state,
			BlockEntityType<T> type) {
		return validateTicker(type, LifeTotem.LIFE_TOTEM_BLOCK_ENTITY_TYPE, LifeTotemBlockEntity::tick);
	}

	// right click it with food/logs/flowers = it munches 1 and wakes up
	@Override
	protected ActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos,
			PlayerEntity player, Hand hand, BlockHitResult hit) {
		if (!isFood(stack)) {
			return ActionResult.PASS;
		}
		if (world.isClient()) {
			return ActionResult.SUCCESS;
		}
		if (!(world.getBlockEntity(pos) instanceof LifeTotemBlockEntity be)) {
			return ActionResult.PASS;
		}
		if (be.getFuel() >= LifeTotemBlockEntity.MAX_FUEL) {
			player.sendMessage(
					Text.literal("da totem is full.. (" + be.getFuel() + "/" + LifeTotemBlockEntity.MAX_FUEL + ")"),
					true);
			return ActionResult.CONSUME;
		}
		if (!player.isCreative()) {
			stack.decrement(1);
		}
		int oldFuel = be.getFuel();
		be.addFuel(1);
		int newFuel = be.getFuel();
		// first feeder owns da totem, n only da owner gets anchored to it
		if (be.getOwner().isEmpty()) {
			be.setOwner(player);
		}
		if (be.isOwner(player)) {
			// feeding remembers dis totem as one of ur homes (da first one is home)
			LifeTotemBlockEntity.addSoul(player,
					world.getRegistryKey().getValue() + "|" + pos.getX() + "|" + pos.getY() + "|" + pos.getZ());
		} else {
			player.sendMessage(Text.literal("this totem belongs to " + be.getOwnerName()
					+ ".. ur soul aint anchored here"), true);
		}
		world.setBlockState(pos, state.with(LIT, true).with(GLOW, LifeTotemBlockEntity.glowLevelForFuel(newFuel)));
		// om nom nom sound + happy crumbs flyin out
		world.playSound(null, pos, SoundEvents.ENTITY_GENERIC_EAT.value(), SoundCategory.BLOCKS, 0.7f,
				0.8f + newFuel * 0.015f);
		ServerWorld serverWorld = (ServerWorld) world;
		serverWorld.spawnParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.0,
				pos.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.02);
		player.sendMessage(Text.literal("nom.. fuel " + newFuel + "/" + LifeTotemBlockEntity.MAX_FUEL), true);
		// advancements: first nom, n fully stuffed at 16
		if (player instanceof ServerPlayerEntity serverPlayer) {
			LifeTotem.grantAdvancement(serverPlayer, "main/first_nom", "fed");
			if (newFuel >= LifeTotemBlockEntity.MAX_FUEL) {
				LifeTotem.grantAdvancement(serverPlayer, "main/fully_stuffed", "maxed");
			}
		}
		// hittin a new power level (8 / 12 / 16) = little burst + tell the player
		if (newFuel > oldFuel && (newFuel == 8 || newFuel == 12 || newFuel == 16)) {
			serverWorld.spawnParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.0,
					pos.getZ() + 0.5, 12, 0.4, 0.6, 0.4, 0.08);
			serverWorld.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.getX() + 0.5, pos.getY() + 1.0,
					pos.getZ() + 0.5, 8, 0.4, 0.6, 0.4, 0.05);
			world.playSound(null, pos, SoundEvents.BLOCK_RESPAWN_ANCHOR_CHARGE, SoundCategory.BLOCKS, 1.0f,
					newFuel == 16 ? 1.5f : 1.0f);
			String tierMsg = newFuel == 8 ? "da totem feels tougher.. (Resistance unlocked)"
					: newFuel == 12 ? "da totem is blazing.. (Fire Resistance + Night Vision unlocked)"
							: "da totem is fully stuffed!! (max power)";
			player.sendMessage(Text.literal(tierMsg), true);
		}
		return ActionResult.CONSUME;
	}

	// right click wit an empty hand (or anythin dat aint food) = it tells u how its
	// doin, hands back banked xp, or unbinds it if u sneak
	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if (world.isClient()) {
			return ActionResult.SUCCESS;
		}
		if (!(world.getBlockEntity(pos) instanceof LifeTotemBlockEntity be)) {
			return ActionResult.PASS;
		}
		// soul bank first: xp saved from ur last pull comes back on a click
		if (be.getSoulXp() > 0) {
			if (!be.isOwner(player)) {
				player.sendMessage(Text.literal("this totem belongs to " + be.getOwnerName()
						+ ".. its soul bank aint urs"), true);
				return ActionResult.SUCCESS;
			}
			int xp = be.takeSoulXp();
			player.addExperience(xp);
			world.playSound(null, pos, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.BLOCKS, 0.8f, 1.2f);
			((ServerWorld) world).spawnParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.0,
					pos.getZ() + 0.5, 8, 0.3, 0.3, 0.3, 0.02);
			player.sendMessage(Text.literal("soul bank: got back " + xp + " xp"), true);
			return ActionResult.SUCCESS;
		}
		// sneak + empty hand = unbind so someone else can claim it
		if (player.isSneaking()) {
			if (be.getOwner().isEmpty()) {
				player.sendMessage(Text.literal("this totem aint bound to anyone yet"), true);
			} else if (be.isOwner(player)) {
				be.clearOwner();
				LifeTotemBlockEntity.removeSoul(player,
						world.getRegistryKey().getValue() + "|" + pos.getX() + "|" + pos.getY() + "|" + pos.getZ());
				player.sendMessage(Text.literal("totem unbound.. feed it to bind it again"), true);
			} else {
				player.sendMessage(Text.literal("this totem belongs to " + be.getOwnerName()), true);
			}
			return ActionResult.SUCCESS;
		}
		int fuel = be.getFuel();
		String mood;
		if (fuel == 0) {
			mood = "snoozin.. feed me";
		} else if (fuel < 8) {
			mood = "wakin up";
		} else if (fuel < 12) {
			mood = "feelin tough";
		} else if (fuel < LifeTotemBlockEntity.MAX_FUEL) {
			mood = "blazin hot";
		} else {
			mood = "FULL POWER!!";
		}
		String anchor = world.getRegistryKey().getValue() + "|" + pos.getX() + "|" + pos.getY() + "|" + pos.getZ();
		// plain empty hand on a totem u already fed = pick it as ur home totem
		if (be.isOwner(player) && LifeTotemBlockEntity.getSouls(player).contains(anchor)) {
			LifeTotemBlockEntity.setHome(player, anchor);
			player.sendMessage(Text.literal(
					"fuel " + fuel + "/" + LifeTotemBlockEntity.MAX_FUEL + " - " + mood + " - home totem set"), true);
			return ActionResult.SUCCESS;
		}
		String bind = be.getOwner().isEmpty() ? "unbound" : "bound to " + be.getOwnerName();
		player.sendMessage(
				Text.literal("fuel " + fuel + "/" + LifeTotemBlockEntity.MAX_FUEL + " - " + mood + " - " + bind), true);
		return ActionResult.SUCCESS;
	}

	// the menu: logs, planks, flowers, wheat, carrot, potato, beetroot
	private static boolean isFood(ItemStack stack) {
		return stack.isIn(ItemTags.LOGS)
				|| stack.isIn(ItemTags.PLANKS)
				|| stack.isIn(ItemTags.FLOWERS)
				|| stack.isOf(Items.WHEAT)
				|| stack.isOf(Items.CARROT)
				|| stack.isOf(Items.POTATO)
				|| stack.isOf(Items.BEETROOT);
	}
}
