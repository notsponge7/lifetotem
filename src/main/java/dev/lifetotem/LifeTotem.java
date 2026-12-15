// greetings my is sponge this is a simple mod called lifetotem that steals life from things as for now (grass to dirt)

package dev.lifetotem;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LifeTotem implements ModInitializer {
	public static final String MOD_ID = "lifetotem";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// da durability 50 uses 1
	public static final int TOTEM_DURABILITY = 50;

	// makin the game know of the item
	public static Item LIFE_TOTEM;

	// the crafting piece you find in villages
	public static Item OLD_CRAVINGS;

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

		Identifier oldCravingsId = Identifier.of(MOD_ID, "old_cravings");
		RegistryKey<Item> oldCravingsKey = RegistryKey.of(RegistryKeys.ITEM, oldCravingsId);
		OLD_CRAVINGS = Registry.register(
				Registries.ITEM,
				oldCravingsKey,
				new Item(new Item.Settings().registryKey(oldCravingsKey)));

		LifeTotemItem.registerProtection();
		registerVillageLoot();

		// adding the totem into the tools tab on creative
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(content -> {
			content.add(LIFE_TOTEM);
		});

		// adding old cravings into ingredients tab on creative
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(content -> {
			content.add(OLD_CRAVINGS);
		});

		LOGGER.info("Life totem loaded successfully");
	}

	// put old cravings in village chests randomly
	public static void registerVillageLoot() {
		LootTableEvents.MODIFY.register((key, builder, source) -> {
			if (!source.isBuiltin() || !key.getValue().getPath().startsWith("chests/village/")) {
				return;
			}
			builder.pool(LootPool.builder()
					.rolls(ConstantLootNumberProvider.create(1.0f))
					.conditionally(RandomChanceLootCondition.builder(0.25f))
					.with(ItemEntry.builder(OLD_CRAVINGS)));
		});
	}
}
