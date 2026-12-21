package dev.lifetotem;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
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

	// the totem remembers where ur home is, saved on ur player like a sticky note
	// dat survives relogs
	// format: "dimension|x|y|z" e.g. "minecraft:overworld|10|64|-5"
	public static final AttachmentType<String> ANCHOR = AttachmentRegistry
			.createPersistent(Identifier.of(LifeTotem.MOD_ID, "anchor"), Codec.STRING);

	private int fuel;
	// ticks since the last fuel burned
	private int age;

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

	// how bright it burns: literally 1 glow per log fed, so every nom makes da light better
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
			// sleepin totem = off badge on nearby players so u SEE dat its off
			if (world.getTime() % 40 == 0) {
				pulseOff(world, pos);
			}
			return;
		}
		// campfire trick wit soul fire: little blue flames dat dance upward so da light looks alive n movin.
		// more wood = more flames, n dey start inside da core n float up thru da top hole
		if (world.getTime() % 4 == 0) {
			((net.minecraft.server.world.ServerWorld) world).spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,
					pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5,
					1 + glow / 4, 0.18, 0.3, 0.18, 0.06);
		}
		be.age++;
		if (be.age >= BURN_TICKS) {
			be.age = 0;
			be.fuel--;
			be.markDirty();
		}
		// every 40 ticks (2 seconds) da awake totem does its helpin stuff
		if (be.fuel > 0 && world.getTime() % 40 == 0) {
			pulseHelp(world, pos);
		}
	}

	// sleepin totem pulse: nearby players get da OFF badge (asleep logo) n lose da on badge
	private static void pulseOff(World world, BlockPos pos) {
		Box auraBox = new Box(pos).expand(12);
		for (ServerPlayerEntity player : world.getEntitiesByClass(ServerPlayerEntity.class, auraBox, player -> true)) {
			player.removeStatusEffect(LifeTotem.LIFE_SOURCE);
			player.addStatusEffect(new StatusEffectInstance(LifeTotem.LIFE_SOURCE_OFF, 60, 0));
		}
	}

	// da hearth pulse: feed ur friends, zap da unfriendlies
	private static void pulseHelp(World world, BlockPos pos) {
		// anyone within 12 blocks gets regen + speed, refreshed every pulse so it never
		// runs out near the totem
		Box auraBox = new Box(pos).expand(12);
		for (ServerPlayerEntity player : world.getEntitiesByClass(ServerPlayerEntity.class, auraBox, player -> true)) {
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 60, 0));
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 60, 0));
			// + da life source badge (awake logo) so u can see da totem is workin, off badge goes away
			player.removeStatusEffect(LifeTotem.LIFE_SOURCE_OFF);
			player.addStatusEffect(new StatusEffectInstance(LifeTotem.LIFE_SOURCE, 60, 0));
		}

		// hostiles within 5 blocks catch fire (burning effects, renewed every pulse so
		// dey stay crispy)
		Box guardBox = new Box(pos).expand(5);
		for (MobEntity mob : world.getEntitiesByClass(MobEntity.class, guardBox, mob -> mob instanceof HostileEntity)) {
			mob.setOnFireFor(3.0f);
			((net.minecraft.server.world.ServerWorld) world).spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,
					mob.getX(), mob.getY() + 1.0, mob.getZ(), 4, 0.3, 0.4, 0.3, 0.05);
		}
	}

	// save the fuel so it survives closing the world (1.21.11 uses
	// ReadView/WriteView instead of raw NBT)
	@Override
	protected void writeData(WriteView view) {
		super.writeData(view);
		view.putInt("fuel", fuel);
		view.putInt("age", age);
	}

	@Override
	protected void readData(ReadView view) {
		super.readData(view);
		fuel = view.getInt("fuel", 0);
		age = view.getInt("age", 0);
	}
}
