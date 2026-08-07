package com.lestx.rarity.keep;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;

public record SavedInventoryStack(int slot, ItemStack stack) {
	public static final Codec<SavedInventoryStack> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Codec.INT.fieldOf("slot").forGetter(SavedInventoryStack::slot),
		ItemStack.CODEC.fieldOf("stack").forGetter(SavedInventoryStack::stack)
	).apply(instance, SavedInventoryStack::new));

	public SavedInventoryStack {
		// The only mutable part of this record is defended here, so instances are safe to share and
		// callers never need a copy of their own.
		stack = stack.copy();
	}
}
