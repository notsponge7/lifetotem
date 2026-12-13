// greetings my is sponge this is a simple mod called lifetotem that steals life from things as grass to dirt

package dev.lifetotem;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class LifeTotem implements ModInitializer {
	public static final String MOD_ID = "lifetotem";

	// da durability 50 uses 1
	public static final int TOTEM_DURABILITY = 50;

	// makin the game know of the item
	public static Item LIFE_TOTEM;

	@Override
	public void onInitialize() {
		// Register the item during initialization
		Identifier lifeTotemId = Identifier.of(MOD_ID, "life_totem");
		RegistryKey<Item> lifeTotemKey = RegistryKey.of(RegistryKeys.ITEM, lifeTotemId);
		LIFE_TOTEM = Registry.register(
				Registries.ITEM,
				lifeTotemKey,
				new LifeTotemItem(new Item.Settings()
						.registryKey(lifeTotemKey)
						.maxCount(1)
						.maxDamage(TOTEM_DURABILITY)));

		LifeTotemItem.registerProtection();

		// adding the totem into the tools tab on creative
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(content -> {
			content.add(LIFE_TOTEM);
		});

		System.out.println("Life totem loaded successfully");
	}
}
