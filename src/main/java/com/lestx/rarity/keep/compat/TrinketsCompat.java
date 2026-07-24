package com.lestx.rarity.keep.compat;

import com.lestx.rarity.keep.KeepRules;
import com.lestx.rarity.keep.RarityKeepMod;
import com.lestx.rarity.keep.SavedCompatStack;
import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.TrinketInventory;
import eu.pb4.trinkets.api.TrinketsApi;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class TrinketsCompat implements ExternalSlotCompat {
	public static final String MOD_ID = "trinkets";
	private static final String COMPAT_ID = "trinkets";

	@Override
	public String id() {
		return COMPAT_ID;
	}

	@Override
	public void capture(ServerPlayer player, List<SavedCompatStack> capturedStacks) {
		TrinketAttachment attachment = TrinketsApi.getAttachment(player);

		for (Map.Entry<String, TrinketInventory> entry : attachment.getInventories().entrySet()) {
			String slotId = entry.getKey();
			TrinketInventory inventory = entry.getValue();
			boolean changed = false;

			for (int index = 0; index < inventory.getContainerSize(); index++) {
				ItemStack stack = inventory.getItem(index);
				if (stack.isEmpty()) {
					continue;
				}

				KeepRules.KeepResult result = KeepRules.evaluate(player, stack);
				String fullSlotKey = toSlotKey(slotId, index);
				RarityKeepMod.debug(() -> "trinket check " + player.getScoreboardName() + " in "
					+ player.level().dimension().identifier()
					+ " @" + fullSlotKey
					+ " -> " + KeepRules.describeStack(stack)
					+ " => " + result.reason());

				if (!result.keep()) {
					continue;
				}

				ItemStack removedStack = inventory.removeItemNoUpdate(index);
				if (!removedStack.isEmpty()) {
					capturedStacks.add(new SavedCompatStack(COMPAT_ID, fullSlotKey, removedStack));
					changed = true;
				}
			}

			if (changed) {
				inventory.setChanged();
			}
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
