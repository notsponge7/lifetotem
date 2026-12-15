package dev.lifetotem;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.component.ComponentType;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

// life totem item, can steal life and charge up
public class LifeTotemItem extends Item {
	public LifeTotemItem(Settings settings) {
		super(settings);
	}

	// charge goes from 0 to 3, saved on the item itself
	public static final int MAX_CHARGE = 3;

	public static final ComponentType<Integer> CHARGE = Registry.register(
			Registries.DATA_COMPONENT_TYPE,
			Identifier.of(LifeTotem.MOD_ID, "charge"),
			ComponentType.<Integer>builder()
					.codec(Codec.INT)
					.packetCodec(PacketCodecs.VAR_INT)
					.build());

	public static int getCharge(ItemStack stack) {
		Integer charge = stack.get(CHARGE);
		return charge == null ? 0 : charge;
	}

	public static void setCharge(ItemStack stack, int value) {
		stack.set(CHARGE, Math.max(0, Math.min(MAX_CHARGE, value)));
	}

	// if charged, make the item shine
	@Override
	public boolean hasGlint(ItemStack stack) {
		return getCharge(stack) > 0;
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
			player.sendMessage(Text.literal("Stole life from the grass (charge "
					+ Math.min(MAX_CHARGE, getCharge(context.getStack()) + 1) + "/" + MAX_CHARGE + ")"), true);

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

			// stealing life charges the totem
			setCharge(context.getStack(), getCharge(context.getStack()) + 1);

			return ActionResult.SUCCESS;
		}

		return ActionResult.PASS;
	}

	// sneak + right click air = charge the totem
	@Override
	public ActionResult use(World world, PlayerEntity player, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);

		if (!player.isSneaking() || world.isClient()
				|| getCharge(stack) >= MAX_CHARGE
				|| player.getItemCooldownManager().isCoolingDown(stack)) {
			return ActionResult.PASS;
		}

		setCharge(stack, getCharge(stack) + 1);
		player.getItemCooldownManager().set(stack, 20);
		player.sendMessage(Text.literal("Life Totem charged! ("
				+ getCharge(stack) + "/" + MAX_CHARGE + ")"), true);
		return ActionResult.SUCCESS;
	}

	// check every tick if a player holds a charged totem
	public static void registerProtection() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
				cleanse(player, player.getMainHandStack());
				cleanse(player, player.getOffHandStack());
			}
		});
	}

	// if charged and player has a bad effect, remove the bad effects for 1 charge
	private static void cleanse(ServerPlayerEntity player, ItemStack stack) {
		if (!(stack.getItem() instanceof LifeTotemItem) || getCharge(stack) <= 0) {
			return;
		}

		boolean bad = player.hasStatusEffect(StatusEffects.POISON)
				|| player.hasStatusEffect(StatusEffects.WITHER)
				|| player.hasStatusEffect(StatusEffects.SLOWNESS)
				|| player.hasStatusEffect(StatusEffects.MINING_FATIGUE)
				|| player.hasStatusEffect(StatusEffects.WEAKNESS)
				|| player.hasStatusEffect(StatusEffects.BLINDNESS)
				|| player.hasStatusEffect(StatusEffects.NAUSEA)
				|| player.hasStatusEffect(StatusEffects.HUNGER)
				|| player.hasStatusEffect(StatusEffects.LEVITATION)
				|| player.hasStatusEffect(StatusEffects.DARKNESS);

		if (!bad) {
			return;
		}

		player.removeStatusEffect(StatusEffects.POISON);
		player.removeStatusEffect(StatusEffects.WITHER);
		player.removeStatusEffect(StatusEffects.SLOWNESS);
		player.removeStatusEffect(StatusEffects.MINING_FATIGUE);
		player.removeStatusEffect(StatusEffects.WEAKNESS);
		player.removeStatusEffect(StatusEffects.BLINDNESS);
		player.removeStatusEffect(StatusEffects.NAUSEA);
		player.removeStatusEffect(StatusEffects.HUNGER);
		player.removeStatusEffect(StatusEffects.LEVITATION);
		player.removeStatusEffect(StatusEffects.DARKNESS);

		int charge = getCharge(stack);
		setCharge(stack, charge - 1);

		// heal 1 heart (2 hp) for each charge you had
		player.heal(2.0f * charge);
		player.sendMessage(Text.literal("Life Totem used a charge to cleanse negative effects!"), true);

		ServerWorld serverWorld = player.getEntityWorld();
		serverWorld.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.ITEM_TOTEM_USE, SoundCategory.PLAYERS, 1.0f, 1.0f);
		serverWorld.spawnParticles(ParticleTypes.HAPPY_VILLAGER,
				player.getX(), player.getY() + 1.0, player.getZ(), 20, 0.3, 0.5, 0.3, 0.01);
	}
}
