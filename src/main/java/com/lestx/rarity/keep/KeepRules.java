package com.lestx.rarity.keep;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.gamerules.GameRules;

public final class KeepRules {
	private static final KeepResult EMPTY = new KeepResult(false, "empty");
	private static final KeepResult DESTROY_ON_DEATH = new KeepResult(false, "destroy_on_death");
	private static final KeepResult DROP_LIST = new KeepResult(false, "drop_list");
	private static final KeepResult KEEP_LIST = new KeepResult(true, "keep_list");
	private static final KeepResult ENCHANTED = new KeepResult(true, "enchanted");
	private static final KeepResult CUSTOMIZED = new KeepResult(true, "customized");
	private static final KeepResult NO_MATCH = new KeepResult(false, "no_match");
	private static final Map<Rarity, KeepResult> RARITY_RESULTS = buildRarityResults();

	/**
	 * Components that describe wear and tear rather than customization. Everything else present in a
	 * stack's component patch counts as customized, which means modded components are covered for free
	 * instead of needing to be listed one by one.
	 */
	private static final Set<DataComponentType<?>> UNCUSTOMIZED_COMPONENTS = Set.of(
		DataComponents.DAMAGE,
		DataComponents.REPAIR_COST,
		DataComponents.ENCHANTMENTS,
		DataComponents.STORED_ENCHANTMENTS
	);

	private KeepRules() {
	}

	/**
	 * The profile governing this player's death, or null when RarityKeep should let vanilla handle it.
	 * Resolve this once per death and hand it to {@link #evaluate(RarityKeepConfig.DimensionProfile, ItemStack)}
	 * rather than re-resolving it for every stack.
	 */
	public static RarityKeepConfig.DimensionProfile activeProfile(ServerPlayer player) {
		RarityKeepConfig config = RarityKeepConfigManager.getConfig();
		if (!config.enabled) {
			return null;
		}

		RarityKeepConfig.DimensionProfile profile = config.getProfile(player.level().dimension());
		if (profile == null || !profile.profileEnabled) {
			return null;
		}

		return profile;
	}

	public static KeepResult evaluate(RarityKeepConfig.DimensionProfile profile, ItemStack stack) {
		if (stack.isEmpty()) {
			return EMPTY;
		}

		if (EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
			return DESTROY_ON_DEATH;
		}

		// One registry lookup per stack, reused by both list checks.
		Identifier stackId = BuiltInRegistries.ITEM.getKey(stack.getItem());

		if (profile.matchesDropList(stack, stackId)) {
			return DROP_LIST;
		}

		if (profile.matchesKeepList(stack, stackId)) {
			return KEEP_LIST;
		}

		if (profile.keepByRarity && profile.matchesRarity(stack.getRarity())) {
			return RARITY_RESULTS.get(stack.getRarity());
		}

		if (profile.keepEnchanted && isEnchanted(stack)) {
			return ENCHANTED;
		}

		if (profile.keepCustomized && isCustomized(stack)) {
			return CUSTOMIZED;
		}

		return NO_MATCH;
	}

	public static boolean isVanillaKeepInventoryEnabled(ServerPlayer player) {
		return Boolean.TRUE.equals(player.level().getGameRules().get(GameRules.KEEP_INVENTORY));
	}

	public static String describeStack(ItemStack stack) {
		Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
		return itemId + " x" + stack.getCount();
	}

	private static boolean isEnchanted(ItemStack stack) {
		return stack.isEnchanted() || stack.hasNonDefault(DataComponents.STORED_ENCHANTMENTS);
	}

	private static boolean isCustomized(ItemStack stack) {
		for (Map.Entry<DataComponentType<?>, ?> entry : stack.getComponentsPatch().entrySet()) {
			if (!UNCUSTOMIZED_COMPONENTS.contains(entry.getKey())) {
				return true;
			}
		}

		return false;
	}

	private static Map<Rarity, KeepResult> buildRarityResults() {
		EnumMap<Rarity, KeepResult> results = new EnumMap<>(Rarity.class);
		for (Rarity rarity : Rarity.values()) {
			results.put(rarity, new KeepResult(true, "rarity_" + rarity.name().toLowerCase(Locale.ROOT)));
		}

		return results;
	}

	public record KeepResult(boolean keep, String reason) {
	}
}
