package com.lestx.rarity.keep.compat;

import com.lestx.rarity.keep.KeepCapture;
import com.lestx.rarity.keep.RarityKeepConfig;
import com.lestx.rarity.keep.SavedCompatStack;
import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.TrinketInventory;
import eu.pb4.trinkets.api.TrinketsApi;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class TrinketsCompat implements ExternalSlotCompat {
	private static final String COMPAT_ID = ExternalSlotCompatManager.TRINKETS_ID;

	@Override
	public String id() {
		return COMPAT_ID;
	}

	@Override
	public void capture(
		ServerPlayer player,
		RarityKeepConfig.DimensionProfile profile,
		List<SavedCompatStack> capturedStacks
	) {
		TrinketAttachment attachment = TrinketsApi.getAttachment(player);

		for (Map.Entry<String, TrinketInventory> entry : attachment.getInventories().entrySet()) {
			String slotId = entry.getKey();
			KeepCapture.capture(
				player,
				profile,
				entry.getValue(),
				slotId + "@",
				(slot, stack) -> capturedStacks.add(new SavedCompatStack(COMPAT_ID, toSlotKey(slotId, slot), stack))
			);
		}
	}

	@Override
	public ItemStack restore(ServerPlayer player, SavedCompatStack savedStack) {
		SlotKey slotKey = parseSlotKey(savedStack.slotKey());
		if (slotKey == null) {
			return savedStack.stack().copy();
		}

		TrinketAttachment attachment = TrinketsApi.getAttachment(player);
		TrinketInventory inventory = attachment.getInventory(slotKey.slotId());
		if (inventory == null
			|| slotKey.index() < 0
			|| slotKey.index() >= inventory.getContainerSize()
			|| !inventory.isValidSlot(slotKey.index())
			|| !inventory.getItem(slotKey.index()).isEmpty()) {
			return savedStack.stack().copy();
		}

		inventory.setItem(slotKey.index(), savedStack.stack().copy());
		inventory.setChanged();
		return ItemStack.EMPTY;
	}

	private static String toSlotKey(String slotId, int index) {
		return slotId + "@" + index;
	}

	private static SlotKey parseSlotKey(String rawSlotKey) {
		int separator = rawSlotKey.lastIndexOf('@');
		if (separator < 1) {
			// RarityKeep 1.0.x stored legacy Trinkets keys as group/slot/index.
			separator = rawSlotKey.lastIndexOf('/');
		}

		if (separator < 1 || separator == rawSlotKey.length() - 1) {
			return null;
		}

		try {
			return new SlotKey(
				rawSlotKey.substring(0, separator),
				Integer.parseInt(rawSlotKey.substring(separator + 1))
			);
		} catch (NumberFormatException exception) {
			return null;
		}
	}

	private record SlotKey(String slotId, int index) {
	}
}
