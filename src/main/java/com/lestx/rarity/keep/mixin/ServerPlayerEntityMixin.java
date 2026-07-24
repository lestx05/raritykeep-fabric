package com.lestx.rarity.keep.mixin;

import com.lestx.rarity.keep.KeepRules;
import com.lestx.rarity.keep.PlayerKeepData;
import com.lestx.rarity.keep.RarityKeepConfigManager;
import com.lestx.rarity.keep.RarityKeepMod;
import com.lestx.rarity.keep.SavedCompatStack;
import com.lestx.rarity.keep.SavedInventoryStack;
import com.lestx.rarity.keep.compat.ExternalSlotCompatManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerEntityMixin implements PlayerKeepData {
	@Unique
	private static final String rarityKeep$PERSISTED_DATA_KEY = "raritykeep";
	@Unique
	private static final String rarityKeep$INVENTORY_KEY = "saved_inventory";
	@Unique
	private static final String rarityKeep$COMPAT_KEY = "saved_compat";
	@Unique
	private static final int rarityKeep$MAX_COMPAT_RESTORE_PASSES = 2;
	@Unique
	private final List<SavedInventoryStack> rarityKeep$savedInventory = new ArrayList<>();
	@Unique
	private final List<SavedCompatStack> rarityKeep$savedCompatStacks = new ArrayList<>();
	@Unique
	private int rarityKeep$compatRestorePasses;

	@Inject(
		method = "die",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerPlayer;dropAllDeathLoot(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;)V"
		)
	)
	private void rarityKeep$captureSavedInventory(DamageSource damageSource, CallbackInfo ci) {
		ServerPlayer player = (ServerPlayer) (Object) this;

		if (!RarityKeepConfigManager.getConfig().enabled || player.isSpectator() || KeepRules.isVanillaKeepInventoryEnabled(player)) {
			return;
		}

		Inventory inventory = player.getInventory();
		int previousInventoryCount = this.rarityKeep$savedInventory.size();
		int previousCompatCount = this.rarityKeep$savedCompatStacks.size();

		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);
			if (stack.isEmpty()) {
				continue;
			}

			KeepRules.KeepResult result = KeepRules.evaluate(player, stack);
			RarityKeepMod.debug(() -> "death check " + player.getScoreboardName() + " in "
				+ player.level().dimension().identifier()
				+ " -> " + KeepRules.describeStack(stack)
				+ " => " + result.reason());

			if (!result.keep()) {
				continue;
			}

			ItemStack removedStack = inventory.removeItemNoUpdate(slot);
			if (!removedStack.isEmpty()) {
				this.rarityKeep$savedInventory.add(new SavedInventoryStack(slot, removedStack));
			}
		}

		ExternalSlotCompatManager.capture(player, this.rarityKeep$savedCompatStacks);

		int capturedInventoryCount = this.rarityKeep$savedInventory.size() - previousInventoryCount;
		int capturedCompatCount = this.rarityKeep$savedCompatStacks.size() - previousCompatCount;
		if (capturedInventoryCount > 0) {
			inventory.setChanged();
			RarityKeepMod.debug(() -> "saved " + capturedInventoryCount + " stacks for " + player.getScoreboardName());
		}

		if (capturedCompatCount > 0) {
			this.rarityKeep$compatRestorePasses = 0;
			RarityKeepMod.debug(() -> "saved " + capturedCompatCount + " external-slot stacks for " + player.getScoreboardName());
		}
	}

	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	private void rarityKeep$savePendingStacks(ValueOutput output, CallbackInfo ci) {
		if (this.rarityKeep$savedInventory.isEmpty() && this.rarityKeep$savedCompatStacks.isEmpty()) {
			output.discard(rarityKeep$PERSISTED_DATA_KEY);
			return;
		}

		ValueOutput savedData = output.child(rarityKeep$PERSISTED_DATA_KEY);
		if (this.rarityKeep$savedInventory.isEmpty()) {
			savedData.discard(rarityKeep$INVENTORY_KEY);
		} else {
			ValueOutput.TypedOutputList<SavedInventoryStack> inventoryOutput =
				savedData.list(rarityKeep$INVENTORY_KEY, SavedInventoryStack.CODEC);
			this.rarityKeep$savedInventory.forEach(inventoryOutput::add);
		}

		if (this.rarityKeep$savedCompatStacks.isEmpty()) {
			savedData.discard(rarityKeep$COMPAT_KEY);
		} else {
			ValueOutput.TypedOutputList<SavedCompatStack> compatOutput =
				savedData.list(rarityKeep$COMPAT_KEY, SavedCompatStack.CODEC);
			this.rarityKeep$savedCompatStacks.forEach(compatOutput::add);
		}
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	private void rarityKeep$loadPendingStacks(ValueInput input, CallbackInfo ci) {
		this.rarityKeep$savedInventory.clear();
		this.rarityKeep$savedCompatStacks.clear();
		this.rarityKeep$compatRestorePasses = 0;

		ValueInput savedData = input.childOrEmpty(rarityKeep$PERSISTED_DATA_KEY);
		for (SavedInventoryStack savedStack : savedData.listOrEmpty(rarityKeep$INVENTORY_KEY, SavedInventoryStack.CODEC)) {
			this.rarityKeep$savedInventory.add(savedStack.copy());
		}

		for (SavedCompatStack savedStack : savedData.listOrEmpty(rarityKeep$COMPAT_KEY, SavedCompatStack.CODEC)) {
			this.rarityKeep$savedCompatStacks.add(savedStack.copy());
		}
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void rarityKeep$restoreAfterReconnect(CallbackInfo ci) {
		ServerPlayer player = (ServerPlayer) (Object) this;
		if (player.isAlive() && (!this.rarityKeep$savedInventory.isEmpty() || !this.rarityKeep$savedCompatStacks.isEmpty())) {
			this.rarityKeep$restoreSavedStacks(player);
		}
	}

	@Override
	public void rarityKeep$appendSavedStacks(
		List<SavedInventoryStack> inventoryStacks,
		List<SavedCompatStack> compatStacks
	) {
		for (SavedInventoryStack stack : inventoryStacks) {
			this.rarityKeep$savedInventory.add(stack.copy());
		}
		for (SavedCompatStack stack : compatStacks) {
			this.rarityKeep$savedCompatStacks.add(stack.copy());
		}
		if (!compatStacks.isEmpty()) {
			this.rarityKeep$compatRestorePasses = 0;
		}
	}

	@Override
	public void rarityKeep$moveSavedStacksTo(PlayerKeepData targetData) {
		if (targetData == this) {
			return;
		}

		targetData.rarityKeep$appendSavedStacks(this.rarityKeep$savedInventory, this.rarityKeep$savedCompatStacks);
		this.rarityKeep$savedInventory.clear();
		this.rarityKeep$savedCompatStacks.clear();
		this.rarityKeep$compatRestorePasses = 0;
	}

	@Override
	public void rarityKeep$restoreSavedStacks(ServerPlayer targetPlayer) {
		Inventory inventory = targetPlayer.getInventory();
		int restoredInventoryCount = 0;
		int restoredCompatCount = 0;

		while (!this.rarityKeep$savedInventory.isEmpty()) {
			SavedInventoryStack savedStack = this.rarityKeep$savedInventory.getFirst();
			ItemStack stackToRestore = savedStack.stack().copy();
			ItemStack remaining = ItemStack.EMPTY;

			if (!stackToRestore.isEmpty()) {
				int preferredSlot = savedStack.slot();
				if (rarityKeep$isValidEmptySlot(inventory, preferredSlot)) {
					inventory.setItem(preferredSlot, stackToRestore);
				} else {
					remaining = rarityKeep$placeInMainInventoryOrDrop(targetPlayer, inventory, stackToRestore);
				}
			}

			if (!remaining.isEmpty()) {
				this.rarityKeep$savedInventory.set(0, new SavedInventoryStack(savedStack.slot(), remaining));
				break;
			}

			this.rarityKeep$savedInventory.removeFirst();
			restoredInventoryCount++;
		}

		if (!this.rarityKeep$savedCompatStacks.isEmpty()) {
			List<SavedCompatStack> retryStacks = new ArrayList<>();
			int stacksToAttempt = this.rarityKeep$savedCompatStacks.size();

			for (int index = 0; index < stacksToAttempt; index++) {
				SavedCompatStack savedStack = this.rarityKeep$savedCompatStacks.removeFirst();
				ItemStack leftover = ExternalSlotCompatManager.restore(targetPlayer, savedStack);
				if (leftover.isEmpty()) {
					restoredCompatCount++;
				} else {
					retryStacks.add(new SavedCompatStack(savedStack.compatId(), savedStack.slotKey(), leftover));
				}
			}

			if (retryStacks.isEmpty()) {
				this.rarityKeep$compatRestorePasses = 0;
			} else if (this.rarityKeep$compatRestorePasses < rarityKeep$MAX_COMPAT_RESTORE_PASSES) {
				this.rarityKeep$savedCompatStacks.addAll(retryStacks);
				this.rarityKeep$compatRestorePasses++;
			} else {
				this.rarityKeep$compatRestorePasses = 0;
				for (SavedCompatStack savedStack : retryStacks) {
					ItemStack remaining =
						rarityKeep$placeInMainInventoryOrDrop(targetPlayer, inventory, savedStack.stack());
					if (remaining.isEmpty()) {
						restoredCompatCount++;
					} else {
						this.rarityKeep$savedCompatStacks.add(
							new SavedCompatStack(savedStack.compatId(), savedStack.slotKey(), remaining)
						);
					}
				}
			}
		}

		if (restoredInventoryCount > 0 || restoredCompatCount > 0) {
			inventory.setChanged();
		}

		int inventoryLogCount = restoredInventoryCount;
		int compatLogCount = restoredCompatCount;
		if (inventoryLogCount > 0) {
			RarityKeepMod.debug(() -> "restored " + inventoryLogCount + " stacks for " + targetPlayer.getScoreboardName());
		}
		if (compatLogCount > 0) {
			RarityKeepMod.debug(() -> "restored " + compatLogCount + " external-slot stacks for " + targetPlayer.getScoreboardName());
		}
	}

	@Unique
	private static boolean rarityKeep$isValidEmptySlot(Inventory inventory, int slot) {
		return slot >= 0 && slot < inventory.getContainerSize() && inventory.getItem(slot).isEmpty();
	}

	@Unique
	private static ItemStack rarityKeep$placeInMainInventoryOrDrop(
		ServerPlayer player,
		Inventory inventory,
		ItemStack stack
	) {
		if (stack.isEmpty()) {
			return ItemStack.EMPTY;
		}

		ItemStack remaining = stack.copy();
		int mainInventorySize = inventory.getNonEquipmentItems().size();

		for (int slot = 0; slot < mainInventorySize && !remaining.isEmpty(); slot++) {
			ItemStack existingStack = inventory.getItem(slot);
			if (existingStack.isEmpty()
				|| !existingStack.isStackable()
				|| !ItemStack.isSameItemSameComponents(existingStack, remaining)
				|| !inventory.canPlaceItem(slot, remaining)) {
				continue;
			}

			int availableSpace = inventory.getMaxStackSize(existingStack) - existingStack.getCount();
			if (availableSpace <= 0) {
				continue;
			}

			int transferCount = Math.min(availableSpace, remaining.getCount());
			existingStack.grow(transferCount);
			remaining.shrink(transferCount);
		}

		for (int slot = 0; slot < mainInventorySize && !remaining.isEmpty(); slot++) {
			if (!inventory.getItem(slot).isEmpty() || !inventory.canPlaceItem(slot, remaining)) {
				continue;
			}

			int transferCount = Math.min(inventory.getMaxStackSize(remaining), remaining.getCount());
			inventory.setItem(slot, remaining.split(transferCount));
		}

		if (remaining.isEmpty()) {
			return ItemStack.EMPTY;
		}

		if (player.drop(remaining.copy(), false, false) != null) {
			return ItemStack.EMPTY;
		}

		RarityKeepMod.LOGGER.error(
			"Could not restore or drop {} for {}; keeping it queued for a later retry",
			KeepRules.describeStack(remaining),
			player.getScoreboardName()
		);
		return remaining;
	}
}
