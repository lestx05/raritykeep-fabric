package com.lestx.rarity.keep.compat;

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
	private static final Map<String, ExternalSlotCompat> HANDLERS = initializeHandlers();
	private static final Set<String> DISABLED_HANDLERS = new HashSet<>();

	private ExternalSlotCompatManager() {
	}

	public static void initialize() {
		// Loading this class initializes all compatible optional handlers once.
	}

	public static void capture(ServerPlayer player, List<SavedCompatStack> capturedStacks) {
		for (ExternalSlotCompat handler : HANDLERS.values()) {
			if (DISABLED_HANDLERS.contains(handler.id())) {
				continue;
			}

			try {
				handler.capture(player, capturedStacks);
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

		if (FabricLoader.getInstance().isModLoaded(TrinketsCompat.MOD_ID)) {
			try {
				ExternalSlotCompat compat = new TrinketsCompat();
				handlers.put(compat.id(), compat);
				RarityKeepMod.LOGGER.info("Enabled external slot compatibility for {}", TrinketsCompat.MOD_ID);
			} catch (RuntimeException | LinkageError exception) {
				RarityKeepMod.LOGGER.warn("Detected {} but failed to initialize compatibility", TrinketsCompat.MOD_ID, exception);
			}
		}

		return handlers;
	}
}
