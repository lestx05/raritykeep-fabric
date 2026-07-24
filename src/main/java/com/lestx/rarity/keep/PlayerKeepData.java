package com.lestx.rarity.keep;

import java.util.List;
import net.minecraft.server.level.ServerPlayer;

public interface PlayerKeepData {
	void rarityKeep$appendSavedStacks(List<SavedInventoryStack> inventoryStacks, List<SavedCompatStack> compatStacks);

	void rarityKeep$moveSavedStacksTo(PlayerKeepData targetData);

	void rarityKeep$restoreSavedStacks(ServerPlayer targetPlayer);
}
