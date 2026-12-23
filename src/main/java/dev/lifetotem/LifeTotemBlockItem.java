package dev.lifetotem;

import java.util.function.Consumer;

import net.minecraft.block.Block;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

// da item in ur hand: normal block item but wit a lil guide on it
public class LifeTotemBlockItem extends BlockItem {
	public LifeTotemBlockItem(Block block, Item.Settings settings) {
		super(block, settings);
	}

	@Override
	public void appendTooltip(ItemStack stack, Item.TooltipContext context, TooltipDisplayComponent displayComponent,
			Consumer<Text> textConsumer, TooltipType type) {
		super.appendTooltip(stack, context, displayComponent, textConsumer, type);
		textConsumer.accept(Text.literal("a lil hearth dat watches ur soul").formatted(Formatting.GRAY));
		textConsumer.accept(Text.literal("place it, den right click it wit logs or crops").formatted(Formatting.DARK_GRAY));
		textConsumer.accept(Text.literal("empty hand = check it, sneak + empty hand = unbind").formatted(Formatting.DARK_GRAY));
		textConsumer.accept(Text.literal("it banks ur xp on death - hold it to see the aura ring").formatted(Formatting.DARK_GRAY));
	}
}
