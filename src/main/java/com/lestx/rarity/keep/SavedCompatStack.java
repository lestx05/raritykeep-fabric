package com.lestx.rarity.keep;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;

public record SavedCompatStack(String compatId, String slotKey, ItemStack stack) {
	public static final Codec<SavedCompatStack> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Codec.STRING.fieldOf("compat_id").forGetter(SavedCompatStack::compatId),
		Codec.STRING.fieldOf("slot_key").forGetter(SavedCompatStack::slotKey),
		ItemStack.CODEC.fieldOf("stack").forGetter(SavedCompatStack::stack)
	).apply(instance, SavedCompatStack::new));

	public SavedCompatStack {
		// The only mutable part of this record is defended here, so instances are safe to share and
		// callers never need a copy of their own.
		stack = stack.copy();
	}
}
