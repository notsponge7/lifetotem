package dev.lifetotem;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;

// da placeable totem block : just a block that can be asleep or lit
public class LifeTotemBlock extends Block {
	// "lit" is the name the game uses it must match the JSON variants
	public static final BooleanProperty LIT = BooleanProperty.of("lit");

	public LifeTotemBlock(Settings settings) {
		super(settings);
		// every totem starts asleep when you place it
		setDefaultState(getStateManager().getDefaultState().with(LIT, false));
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(LIT);
	}
}
