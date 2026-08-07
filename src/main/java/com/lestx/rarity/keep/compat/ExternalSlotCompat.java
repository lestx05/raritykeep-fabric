package com.lestx.rarity.keep.compat;

import com.lestx.rarity.keep.RarityKeepConfig;
import com.lestx.rarity.keep.SavedCompatStack;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public interface ExternalSlotCompat {
	String id();

	void capture(
		ServerPlayer player,
		RarityKeepConfig.DimensionProfile profile,
		List<SavedCompatStack> capturedStacks
	);

	ItemStack restore(ServerPlayer player, SavedCompatStack savedStack);
}
