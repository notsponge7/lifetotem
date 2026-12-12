package dev.lifetotem;

import net.minecraft.item.Item;

/**
 * The Life Totem item.
 *
 * Plain durability item for now — the "steal life" behaviour (grass -> dirt,
 * repairing itself, etc.) gets added in {@code use(...)} later.
 */
public class LifeTotemItem extends Item {
	public LifeTotemItem(Settings settings) {
		super(settings);
	}
}
