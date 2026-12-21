package dev.lifetotem;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.math.BlockPos;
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
