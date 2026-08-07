package com.lestx.rarity.keep.compat;

import com.lestx.rarity.keep.RarityKeepConfig;
import com.lestx.rarity.keep.RarityKeepConfigManager;
import com.lestx.rarity.keep.RarityKeepMod;
import com.lestx.rarity.keep.SavedCompatStack;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class ExternalSlotCompatManager {
	public static final String TRINKETS_ID = "trinkets";

	private static final Map<String, ExternalSlotCompat> HANDLERS = initializeHandlers();
	private static final Set<String> DISABLED_HANDLERS = new HashSet<>();

	private ExternalSlotCompatManager() {
	}

	public static void initialize() {
		// Loading this class initializes all compatible optional handlers once.
	}

	/** Whether Trinkets is installed and its handler loaded, so the settings screen can say so. */
	public static boolean isTrinketsAvailable() {
		return HANDLERS.containsKey(TRINKETS_ID);
	}

	public static void capture(
		ServerPlayer player,
		RarityKeepConfig.DimensionProfile profile,
		List<SavedCompatStack> capturedStacks
	) {
		// Nothing installed, or the player turned external slots off: do no work at all.
		if (HANDLERS.isEmpty() || !RarityKeepConfigManager.getConfig().keepTrinkets) {
			return;
		}

		for (ExternalSlotCompat handler : HANDLERS.values()) {
			if (DISABLED_HANDLERS.contains(handler.id())) {
				continue;
			}

			try {
				handler.capture(player, profile, capturedStacks);
			} catch (RuntimeException | LinkageError exception) {
				DISABLED_HANDLERS.add(handler.id());
				RarityKeepMod.LOGGER.error(
					"External-slot handler {} failed while capturing items for {}; disabling it for this session",
					handler.id(),
					player.getScoreboardName(),
					exception
				);
			}
		}
	}

	public static ItemStack restore(ServerPlayer player, SavedCompatStack savedStack) {
		ExternalSlotCompat handler = HANDLERS.get(savedStack.compatId());
		if (handler == null || DISABLED_HANDLERS.contains(handler.id())) {
			return savedStack.stack().copy();
		}

		try {
			return handler.restore(player, savedStack);
		} catch (RuntimeException | LinkageError exception) {
			DISABLED_HANDLERS.add(handler.id());
			RarityKeepMod.LOGGER.error(
				"External-slot handler {} failed while restoring {} for {}; disabling it and falling back to the main inventory",
				handler.id(),
				savedStack.slotKey(),
				player.getScoreboardName(),
				exception
			);
			return savedStack.stack().copy();
		}
	}

	private static Map<String, ExternalSlotCompat> initializeHandlers() {
		Map<String, ExternalSlotCompat> handlers = new HashMap<>();

		if (FabricLoader.getInstance().isModLoaded(TRINKETS_ID)) {
			try {
				ExternalSlotCompat compat = new TrinketsCompat();
				handlers.put(compat.id(), compat);
				RarityKeepMod.LOGGER.info("Enabled external slot compatibility for {}", TRINKETS_ID);
			} catch (RuntimeException | LinkageError exception) {
				RarityKeepMod.LOGGER.warn("Detected {} but failed to initialize compatibility", TRINKETS_ID, exception);
			}
		}

		return handlers;
	}
}
