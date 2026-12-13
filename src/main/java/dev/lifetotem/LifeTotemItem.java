package dev.lifetotem;

import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;

/**
 * The Life Totem item.
 *
 * Right-click a grass block: the grass turns to dirt, you heal a little,
 * green sparkles fly up, and the totem loses 1 durability.
 */
public class LifeTotemItem extends Item {
	public LifeTotemItem(Settings settings) {
		super(settings);
	}

	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		PlayerEntity player = context.getPlayer();
		var world = context.getWorld();
		BlockPos pos = context.getBlockPos();

		// server side only for glitches
		if (player == null || world.isClient()) {
			return ActionResult.PASS;
		}

		// stealing life from grass
		if (world.getBlockState(pos).isOf(Blocks.GRASS_BLOCK)) {
			// using the item after the stealing becomes from grass to dirt
			world.setBlockState(pos, Blocks.DIRT.getDefaultState());

			// player gets healed on the use
			player.heal(2.0f);
			player.sendMessage(Text.literal("stealed life from the grass"), true);

			// green sparkles fly up
			ServerWorld serverWorld = (ServerWorld) world;
			serverWorld.spawnParticles(
					ParticleTypes.HAPPY_VILLAGER,
					pos.getX() + 0.5,
					pos.getY() + 1.0,
					pos.getZ() + 0.5,
					10,
					0.3, 0.3, 0.3,
					0.01);

			// totem loses 1 durability (in whichever hand it was used)
			context.getStack().damage(1, player, context.getHand().getEquipmentSlot());

			return ActionResult.SUCCESS;
		}

		return ActionResult.PASS;
	}
}
