// greetings my is sponge this is a simple mod called lifetotem that steals life from things as for now (grass to dirt)

package dev.lifetotem;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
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

	// da placeable totem block (part 1 of the overhaul)
	public static Block LIFE_TOTEM_BLOCK;

	// the crafting piece you find in villages (still here till part 4 swaps the recipe)
	public static Item OLD_CRAVINGS;

	@Override
	public void onInitialize() {
		// makin the game know of the block
		Identifier blockId = Identifier.of(MOD_ID, "life_totem");
		RegistryKey<Block> blockKey = RegistryKey.of(RegistryKeys.BLOCK, blockId);
		LIFE_TOTEM_BLOCK = Registry.register(
				Registries.BLOCK,
				blockKey,
				new LifeTotemBlock(Block.Settings.create()
						.registryKey(blockKey)
						.strength(1.5f)
						// awake = light 15, asleep = no light. nothing turns it on yet, thats part 2
						.luminance(state -> state.get(LifeTotemBlock.LIT) ? 15 : 0)));

		// and the item so u can hold it and place it
		RegistryKey<Item> blockItemKey = RegistryKey.of(RegistryKeys.ITEM, blockId);
		Registry.register(
				Registries.ITEM,
				blockItemKey,
				new BlockItem(LIFE_TOTEM_BLOCK, new Item.Settings().registryKey(blockItemKey)));

		Identifier oldCravingsId = Identifier.of(MOD_ID, "old_cravings");
		RegistryKey<Item> oldCravingsKey = RegistryKey.of(RegistryKeys.ITEM, oldCravingsId);
		OLD_CRAVINGS = Registry.register(
				Registries.ITEM,
				oldCravingsKey,
				new Item(new Item.Settings().registryKey(oldCravingsKey)));

		registerVillageLoot();

		// adding the totem into the functional tab on creative
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(content -> {
			content.add(LIFE_TOTEM_BLOCK);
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
