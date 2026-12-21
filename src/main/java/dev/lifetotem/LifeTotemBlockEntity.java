package dev.lifetotem;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

// da brains of the totem - remembers how much fuel it ate
public class LifeTotemBlockEntity extends BlockEntity {
	public static final int MAX_FUEL = 16;
	// burns 1 fuel every 6000 ticks = 5 minutes. stolen food dont last forever
	public static final int BURN_TICKS = 6000;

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

	// runs every tick on the server while the totem exists
	public static void tick(World world, BlockPos pos, BlockState state, LifeTotemBlockEntity be) {
		if (world.isClient()) {
			return;
		}
		if (be.fuel <= 0) {
			be.age = 0;
			// empty tank = sleep mode, blue and cold again
			if (state.get(LifeTotemBlock.LIT)) {
				world.setBlockState(pos, state.with(LifeTotemBlock.LIT, false));
			}
			return;
		}
		be.age++;
		if (be.age >= BURN_TICKS) {
			be.age = 0;
			be.fuel--;
			be.markDirty();
			if (be.fuel <= 0) {
				world.setBlockState(pos, state.with(LifeTotemBlock.LIT, false));
			}
		}
		// every 40 ticks (2 seconds) da awake totem does its helpin stuff
		if (be.fuel > 0 && world.getTime() % 40 == 0) {
			pulseHelp(world, pos);
		}
	}

	// da hearth pulse: feed ur friends, zap da unfriendlies
	private static void pulseHelp(World world, BlockPos pos) {
		// anyone within 12 blocks gets regen + speed, refreshed every pulse so it never runs out near da totem
		Box auraBox = new Box(pos).expand(12);
		for (ServerPlayerEntity player : world.getEntitiesByClass(ServerPlayerEntity.class, auraBox, player -> true)) {
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 60, 0));
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 60, 0));
		}

		// hostiles within 5 blocks take 1 magic damage (magic goes thru armor, rude but fair)
		Box guardBox = new Box(pos).expand(5);
		for (MobEntity mob : world.getEntitiesByClass(MobEntity.class, guardBox, mob -> mob instanceof HostileEntity)) {
			mob.serverDamage(world.getDamageSources().magic(), 1.0f);
		}
	}

	// save da fuel so it survives closing the world (1.21.11 uses ReadView/WriteView instead of raw NBT)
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
