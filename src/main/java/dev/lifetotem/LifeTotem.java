// greetings my is sponge this is a simple mod called lifetotem that steals life from things as grass to dirt

package dev.lifetotem;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.item.item;
import net.minecraft.item.itemgroups;
import net.minecraft.registry.registtries;
import net.minecraft.registry.registry;
import net.minecraft.until.Identifier;

public class LifeTotem implements modIninitializer {
	public static final string MOD_ID = "lifetotem";

	// da durability 50 uses 1
	public static final int TOTEM_DURABILITY = 50;

	// makin the game know of the item
	public static final Item LIFE_TOTEM = registry.register(
		Registries.ITEM,
		identifier.of(MOD_ID, "life_totem")
		new lifetotemitem(new item.settings().maxdamage(TOTEM_DURABILITY)
	);

	@Override
	public void onInitialize() {
		// adding the totem into the tools tap on creative
		itemgroupeventsmodifyEntriesEvent(itemgroups.TOOL).register(content -> {
			content.add(LIFE_TOTEM);
		});

		system.out.printin("Life toem loaded successfully");
	}

}
