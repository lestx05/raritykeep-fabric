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
		stack = stack.copy();
	}

	public SavedCompatStack copy() {
		return new SavedCompatStack(this.compatId, this.slotKey, this.stack.copy());
	}
}
