package dev.lifetotem;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

// the brains of the totem - remembers how much fuel it ate
public class LifeTotemBlockEntity extends BlockEntity {
	public static final int MAX_FUEL = 16;
	// burns 1 fuel every 6000 ticks = 5 minutes. stolen food dont last forever
	public static final int BURN_TICKS = 6000;
	// how far the aura + badge reach (also drawn as a ring when u hold da item)
	public static final double AURA_RADIUS = 12.0;
	// hostiles only get zapped close up
	public static final double GUARD_RADIUS = 5.0;
	// soul bank cap so a weird death cant save infinity xp
	public static final int MAX_SOUL_XP = 100000;

	// every totem u feed is saved on u like a list of homes, first entry = ur home
	// (the one u picked). copyOnDeath so the new respawned player still knows
	// where home is. format per entry: "dimension|x|y|z"
	public static final AttachmentType<List<String>> SOULS = AttachmentRegistry
			.<List<String>>builder()
			.persistent(Codec.STRING.listOf())
			.copyOnDeath()
			.buildAndRegister(Identifier.of(LifeTotem.MOD_ID, "souls"));
	// dont let da list grow forever
	public static final int MAX_SOULS = 8;

	private int fuel;
	// ticks since the last fuel burned
	private int age;
	// xp saved from a soul pull, kept safe until u take it back
	private int soulXp;
	// who this totem belongs to (bound on the first feed). empty = unbound.
	// stored as strings so old NBT stays simple
	private String owner = "";
	private String ownerName = "";

	public LifeTotemBlockEntity(BlockPos pos, BlockState state) {
		super(LifeTotem.LIFE_TOTEM_BLOCK_ENTITY_TYPE, pos, state);
	}

	public int getFuel() {
		return fuel;
	}

	// feed it 1 nom at a time, never over the max
	public void addFuel(int amount) {
		fuel = Math.min(MAX_FUEL, Math.max(0, fuel + amount));
		markDirty();
	}

	public int getSoulXp() {
		return soulXp;
	}

	// stash xp in da bank (capped so it cant overflow)
	public void addSoulXp(int amount) {
		soulXp = Math.min(MAX_SOUL_XP, Math.max(0, soulXp + amount));
		markDirty();
	}

	// hand da whole bank back n empty it
	public int takeSoulXp() {
		int xp = soulXp;
		soulXp = 0;
		markDirty();
		return xp;
	}

	public String getOwner() {
		return owner;
	}

	public String getOwnerName() {
		return ownerName;
	}

	// first feeder owns it
	public void setOwner(PlayerEntity player) {
		owner = player.getUuidAsString();
		ownerName = player.getName().getString();
		markDirty();
	}

	public void clearOwner() {
		owner = "";
		ownerName = "";
		markDirty();
	}

	// unbound totems count as yours (anyone can claim dem by feeding)
	public boolean isOwner(PlayerEntity player) {
		return owner.isEmpty() || owner.equals(player.getUuidAsString());
	}

	// ur saved totems, home first. empty list when u never fed one
	public static List<String> getSouls(PlayerEntity player) {
		List<String> souls = player.getAttached(SOULS);
		return souls == null ? List.of() : souls;
	}

	// feeding a totem remembers it (no reorder - ur home stays ur home)
	public static void addSoul(PlayerEntity player, String anchor) {
		List<String> souls = new ArrayList<>(getSouls(player));
		if (souls.contains(anchor)) {
			return;
		}
		souls.add(anchor);
		if (souls.size() > MAX_SOULS) {
			souls.remove(souls.size() - 1);
		}
		player.setAttached(SOULS, List.copyOf(souls));
	}

	// clickin a totem puts it first = dat one becomes ur home pull target
	public static void setHome(PlayerEntity player, String anchor) {
		List<String> souls = new ArrayList<>(getSouls(player));
		souls.remove(anchor);
		souls.add(0, anchor);
		player.setAttached(SOULS, List.copyOf(souls));
	}

	public static void removeSoul(PlayerEntity player, String anchor) {
		List<String> souls = new ArrayList<>(getSouls(player));
		if (souls.remove(anchor)) {
			player.setAttached(SOULS, List.copyOf(souls));
		}
	}

	// how bright it burns: literally 1 glow per log fed, so every nom makes da
	// light better
	public static int glowLevelForFuel(int fuel) {
		return Math.max(0, Math.min(MAX_FUEL, fuel));
	}

	// runs every tick on the server while the totem exists
	public static void tick(World world, BlockPos pos, BlockState state, LifeTotemBlockEntity be) {
		if (world.isClient()) {
			return;
		}
		// keep da blockstate in sync wit da belly: lit + brightness always match fuel
		int glow = glowLevelForFuel(be.fuel);
		BlockState wanted = state.with(LifeTotemBlock.LIT, be.fuel > 0).with(LifeTotemBlock.GLOW, glow);
		if (!wanted.equals(state)) {
			world.setBlockState(pos, wanted);
			state = wanted;
		}
		if (be.fuel <= 0) {
			be.age = 0;
			// sleepy totem = slow dark soul wisps driftin up
			if (world.getTime() % 60 == 0) {
				((ServerWorld) world).spawnParticles(ParticleTypes.SCULK_SOUL,
						pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 1, 0.2, 0.2, 0.2, 0.0);
			}
			// sleepin totem = off badge on nearby players so u SEE dat its off
			if (world.getTime() % 40 == 0) {
				pulseOff(world, pos);
			}
			return;
		}
		// campfire trick part 2: flickery blue flames dat wiggle, more wood = more
		// flames n sparkles (kept low so it dont spam da screen)
		if (world.getTime() % 4 == 0) {
			ServerWorld serverWorld = (ServerWorld) world;
			int flames = 1 + glow / 4;
			for (int i = 0; i < flames; i++) {
				double ox = (Math.random() - 0.5) * 0.4;
				double oz = (Math.random() - 0.5) * 0.4;
				serverWorld.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,
						pos.getX() + 0.5 + ox, pos.getY() + 0.9, pos.getZ() + 0.5 + oz,
						1, 0.05, 0.1, 0.05, 0.04 + Math.random() * 0.04);
			}
			// campfire smoke puff every 4 seconds
			if (world.getTime() % 80 == 0) {
				serverWorld.spawnParticles(ParticleTypes.SMOKE,
						pos.getX() + 0.5, pos.getY() + 1.3, pos.getZ() + 0.5,
						1, 0.1, 0.1, 0.1, 0.03);
			}
		}
		// 12+ wood: 1 lil soul ember orbits da totem
		if (glow >= 12 && world.getTime() % 6 == 0) {
			ServerWorld serverWorld = (ServerWorld) world;
			double a = world.getTime() * 0.25;
			serverWorld.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,
					pos.getX() + 0.5 + Math.cos(a) * 0.8,
					pos.getY() + 0.7 + Math.sin(world.getTime() * 0.1) * 0.25,
					pos.getZ() + 0.5 + Math.sin(a) * 0.8,
					1, 0.0, 0.01, 0.0, 0.005);
		}
		be.age++;
		if (be.age >= BURN_TICKS) {
			be.age = 0;
			be.fuel--;
			be.markDirty();
		}
		// every 5 seconds da awake totem crackles like a cozy campfire (louder when
		// stuffed)
		if (world.getTime() % 100 == 0) {
			world.playSound(null, pos, SoundEvents.BLOCK_CAMPFIRE_CRACKLE, SoundCategory.BLOCKS,
					0.3f + glow * 0.015f, 1.0f + glow * 0.01f);
		}
		// every 40 ticks (2 seconds) da awake totem does its helpin stuff
		if (be.fuel > 0 && world.getTime() % 40 == 0) {
			pulseHelp(world, pos, glow);
		}
	}

	// sleepin totem pulse: nearby players get da OFF badge (asleep logo) n lose da
	// on badge
	private static void pulseOff(World world, BlockPos pos) {
		Box auraBox = new Box(pos).expand(AURA_RADIUS);
		for (ServerPlayerEntity player : world.getEntitiesByClass(ServerPlayerEntity.class, auraBox, player -> true)) {
			player.removeStatusEffect(LifeTotem.LIFE_SOURCE);
			player.addStatusEffect(new StatusEffectInstance(LifeTotem.LIFE_SOURCE_OFF, 60, 0));
		}
	}

	// da hearth pulse: feed ur friends, zap da unfriendlies
	// da more wood in da belly (higher glow), da more effects it hands out
	private static void pulseHelp(World world, BlockPos pos, int glow) {
		ServerWorld serverWorld = (ServerWorld) world;
		// small heartbeat ring so u can feel da pulse without da screen spam
		for (int i = 0; i < 8; i++) {
			double a = i * Math.PI / 4.0;
			serverWorld.spawnParticles(ParticleTypes.SOUL,
					pos.getX() + 0.5 + Math.cos(a) * 1.2, pos.getY() + 0.3,
					pos.getZ() + 0.5 + Math.sin(a) * 1.2,
					1, 0, 0.04, 0, 0.01);
		}
		// anyone within 12 blocks gets regen + speed, refreshed every pulse so it never
		// runs out near the totem
		Box auraBox = new Box(pos).expand(AURA_RADIUS);
		for (ServerPlayerEntity player : world.getEntitiesByClass(ServerPlayerEntity.class, auraBox, player -> true)) {
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 60, 0));
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 60, 0));
			// + da life source badge (awake logo) so u can see da totem is workin, off
			// badge goes away. level on da badge = how stuffed da totem is (I / II / III)
			int tier = glow >= 12 ? 2 : glow >= 8 ? 1 : 0;
			player.removeStatusEffect(LifeTotem.LIFE_SOURCE_OFF);
			player.addStatusEffect(new StatusEffectInstance(LifeTotem.LIFE_SOURCE, 60, tier));
			// half full (8+ wood): toughness bonus
			if (glow >= 8) {
				player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 60, 0));
			}
			// near full (12+ wood): fireproof + can see in da dark
			if (glow >= 12) {
				player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 60, 0));
				player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 60, 0));
			}
			// maxed (16): extra shield + faster hands
			if (glow >= LifeTotemBlockEntity.MAX_FUEL) {
				player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 60, 0));
				player.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 60, 0));
			}
		}

		// hostiles within 5 blocks catch fire (burning effects, renewed every pulse so
		// dey stay crispy), n a stuffed totem slows dem down too
		Box guardBox = new Box(pos).expand(GUARD_RADIUS);
		for (MobEntity mob : world.getEntitiesByClass(MobEntity.class, guardBox, mob -> mob instanceof HostileEntity)) {
			mob.setOnFireFor(3.0f);
			if (glow >= 12) {
				mob.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 0));
			}
			// soul beam from da totem to da mob so u SEE it zappin (short n thin)
			double sx = pos.getX() + 0.5;
			double sy = pos.getY() + 1.2;
			double sz = pos.getZ() + 0.5;
			for (int step = 1; step <= 5; step++) {
				double t = step / 5.0;
				serverWorld.spawnParticles(ParticleTypes.SOUL,
						sx + (mob.getX() - sx) * t,
						sy + (mob.getY() + 0.8 - sy) * t,
						sz + (mob.getZ() - sz) * t,
						1, 0.02, 0.02, 0.02, 0.01);
			}
			serverWorld.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,
					mob.getX(), mob.getY() + 1.0, mob.getZ(), 3, 0.3, 0.4, 0.3, 0.05);
		}
	}

	// save the fuel so it survives closing the world (1.21.11 uses
	// ReadView/WriteView instead of raw NBT)
	@Override
	protected void writeData(WriteView view) {
		super.writeData(view);
		view.putInt("fuel", fuel);
		view.putInt("age", age);
		view.putInt("soul_xp", soulXp);
		view.putString("owner", owner);
		view.putString("owner_name", ownerName);
	}

	@Override
	protected void readData(ReadView view) {
		super.readData(view);
		fuel = view.getInt("fuel", 0);
		age = view.getInt("age", 0);
		soulXp = view.getInt("soul_xp", 0);
		owner = view.getString("owner", "");
		ownerName = view.getString("owner_name", "");
	}
}
