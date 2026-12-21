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
import net.minecraft.registry.tag.ItemTags;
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
		be.addFuel(1);
		// feeding also makes dis totem ur home anchor for the soul pull
		player.setAttached(LifeTotemBlockEntity.ANCHOR,
				world.getRegistryKey().getValue() + "|" + pos.getX() + "|" + pos.getY() + "|" + pos.getZ());
		world.setBlockState(pos, state.with(LIT, true).with(GLOW, LifeTotemBlockEntity.glowLevelForFuel(be.getFuel())));
		player.sendMessage(Text.literal("nom.. fuel " + be.getFuel() + "/" + LifeTotemBlockEntity.MAX_FUEL), true);
		return ActionResult.CONSUME;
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
