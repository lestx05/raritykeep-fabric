package com.lestx.rarity.keep;

import com.lestx.rarity.keep.compat.ExternalSlotCompatManager;
import java.util.function.Supplier;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RarityKeepMod implements ModInitializer {
	public static final String MOD_ID = "raritykeep";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final TagKey<Item> RELICS_TAG = TagKey.create(
		BuiltInRegistries.ITEM.key(),
		Identifier.fromNamespaceAndPath(MOD_ID, "relics")
	);

	@Override
	public void onInitialize() {
		RarityKeepConfigManager.load();
		ExternalSlotCompatManager.initialize();
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			if (alive) {
				return;
			}

			PlayerKeepData oldData = (PlayerKeepData) oldPlayer;
			PlayerKeepData newData = (PlayerKeepData) newPlayer;
			oldData.rarityKeep$moveSavedStacksTo(newData);
			newData.rarityKeep$restoreSavedStacks(newPlayer);
		});
		LOGGER.info("Initialized {}", MOD_ID);
	}

	public static void debug(Supplier<String> messageSupplier) {
		if (RarityKeepConfigManager.getConfig().debugLogs) {
			LOGGER.info("[debug] {}", messageSupplier.get());
		}
	}
}
