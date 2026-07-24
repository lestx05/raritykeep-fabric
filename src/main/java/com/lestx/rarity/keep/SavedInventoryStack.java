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
		stack = stack.copy();
	}

	public SavedInventoryStack copy() {
		return new SavedInventoryStack(this.slot, this.stack.copy());
	}
}
