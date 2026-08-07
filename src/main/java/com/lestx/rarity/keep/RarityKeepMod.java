package com.lestx.rarity.keep;

import com.lestx.rarity.keep.compat.ExternalSlotCompatManager;
import java.util.function.Supplier;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RarityKeepMod implements ModInitializer {
	public static final String MOD_ID = "raritykeep";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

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

	/**
	 * Check this before building a debug message. {@link #debug(Supplier)} allocates a capturing
	 * lambda at every call site whether or not logging is on, which is worth avoiding in loops that
	 * run once per item.
	 */
	public static boolean isDebug() {
		return RarityKeepConfigManager.getConfig().debugLogs;
	}

	public static void debug(Supplier<String> messageSupplier) {
		if (isDebug()) {
			LOGGER.info("[debug] {}", messageSupplier.get());
		}
	}
}
