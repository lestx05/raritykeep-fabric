package com.lestx.rarity.keep;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/**
 * The one place that walks a container on death, asks {@link KeepRules} about each stack, and pulls
 * the keepers out. Both the player's own inventory and any external-slot container (Trinkets) go
 * through here so the capture behaviour can only ever be defined once.
 */
public final class KeepCapture {
	@FunctionalInterface
	public interface CapturedStackSink {
		void accept(int slot, ItemStack stack);
	}

	private KeepCapture() {
	}

	/**
	 * Removes every stack the profile says to keep and hands it to the sink.
	 *
	 * @param slotLabel prefix used only for debug logging, e.g. {@code "slot "} or {@code "ring@"}
	 * @return how many stacks were captured
	 */
	public static int capture(
		ServerPlayer player,
		RarityKeepConfig.DimensionProfile profile,
		Container container,
		String slotLabel,
		CapturedStackSink sink
	) {
		boolean debug = RarityKeepMod.isDebug();
		int captured = 0;

		for (int slot = 0; slot < container.getContainerSize(); slot++) {
			ItemStack stack = container.getItem(slot);
			if (stack.isEmpty()) {
				continue;
			}

			KeepRules.KeepResult result = KeepRules.evaluate(profile, stack);
			if (debug) {
				RarityKeepMod.LOGGER.info(
					"[debug] death check {} in {} @{}{} -> {} => {}",
					player.getScoreboardName(),
					player.level().dimension().identifier(),
					slotLabel,
					slot,
					KeepRules.describeStack(stack),
					result.reason()
				);
			}

			if (!result.keep()) {
				continue;
			}

			ItemStack removedStack = container.removeItemNoUpdate(slot);
			if (removedStack.isEmpty()) {
				continue;
			}

			sink.accept(slot, removedStack);
			captured++;
		}

		if (captured > 0) {
			container.setChanged();
		}

		return captured;
	}
}
