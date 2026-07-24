package com.lestx.rarity.keep;

import java.util.List;
import java.util.Locale;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.gamerules.GameRules;

public final class KeepRules {
	private KeepRules() {
	}

	public static KeepResult evaluate(ServerPlayer player, ItemStack stack) {
		if (stack.isEmpty()) {
			return new KeepResult(false, "empty");
		}

		RarityKeepConfig config = RarityKeepConfigManager.getConfig();
		if (!config.enabled) {
			return new KeepResult(false, "mod_disabled");
		}

		RarityKeepConfig.DimensionProfile profile = config.getProfile(player.level().dimension());
		if (profile == null) {
			return new KeepResult(false, "dimension_unconfigured");
		}

		if (!profile.profileEnabled) {
			return new KeepResult(false, "profile_disabled");
		}

		if (EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
			return new KeepResult(false, "destroy_on_death");
		}

		if (matchesList(stack, profile.drop)) {
			return new KeepResult(false, "drop_list");
		}

		if (matchesList(stack, profile.keep)) {
			return new KeepResult(true, "keep_list");
		}

		if (profile.keepByRarity && matchesRarity(stack, profile.keepRarities)) {
			return new KeepResult(true, "rarity_" + stack.getRarity().name().toLowerCase(Locale.ROOT));
		}

		if (profile.keepEnchanted && isEnchanted(stack)) {
			return new KeepResult(true, "enchanted");
		}

		if (profile.keepCustomized && isCustomized(stack)) {
			return new KeepResult(true, "customized");
		}

		return new KeepResult(false, "no_match");
	}

	public static boolean shouldKeep(ServerPlayer player, ItemStack stack) {
		return evaluate(player, stack).keep();
	}

	public static boolean isVanillaKeepInventoryEnabled(ServerPlayer player) {
		return Boolean.TRUE.equals(player.level().getGameRules().get(GameRules.KEEP_INVENTORY));
	}

	public static String describeStack(ItemStack stack) {
		Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
		return itemId + " x" + stack.getCount();
	}

	private static boolean matchesRarity(ItemStack stack, List<String> rarityNames) {
		Rarity rarity = stack.getRarity();

		for (String rarityName : rarityNames) {
			try {
				if (rarity == Rarity.valueOf(rarityName.toUpperCase(Locale.ROOT))) {
					return true;
				}
			} catch (IllegalArgumentException ignored) {
				// Ignore invalid enum names in config.
			}
		}

		return false;
	}

	private static boolean matchesList(ItemStack stack, List<String> entries) {
		for (String entry : entries) {
			if (matchesEntry(stack, entry)) {
				return true;
			}
		}

		return false;
	}

	private static boolean matchesEntry(ItemStack stack, String rawEntry) {
		String entry = rawEntry.trim();
		if (entry.startsWith("#")) {
			Identifier tagId = Identifier.tryParse(entry.substring(1));
			if (tagId == null) {
				return false;
			}

			TagKey<Item> tagKey = TagKey.create(BuiltInRegistries.ITEM.key(), tagId);
			return stack.is(tagKey);
		}

		Identifier itemId = Identifier.tryParse(entry);
		if (itemId == null) {
			return false;
		}

		return BuiltInRegistries.ITEM.getOptional(itemId)
			.map(stack::is)
			.orElse(false);
	}

	private static boolean isEnchanted(ItemStack stack) {
		return stack.isEnchanted() || stack.hasNonDefault(DataComponents.STORED_ENCHANTMENTS);
	}

	private static boolean isCustomized(ItemStack stack) {
		return stack.getCustomName() != null
			|| stack.hasNonDefault(DataComponents.ITEM_NAME)
			|| stack.hasNonDefault(DataComponents.LORE)
			|| stack.hasNonDefault(DataComponents.RARITY)
			|| stack.hasNonDefault(DataComponents.ATTRIBUTE_MODIFIERS)
			|| stack.hasNonDefault(DataComponents.ENCHANTMENT_GLINT_OVERRIDE)
			|| stack.hasNonDefault(DataComponents.UNBREAKABLE)
			|| stack.hasNonDefault(DataComponents.CAN_PLACE_ON)
			|| stack.hasNonDefault(DataComponents.CAN_BREAK)
			|| stack.hasNonDefault(DataComponents.TRIM)
			|| stack.hasNonDefault(DataComponents.BANNER_PATTERNS)
			|| stack.hasNonDefault(DataComponents.POT_DECORATIONS)
			|| stack.hasNonDefault(DataComponents.DYED_COLOR)
			|| stack.hasNonDefault(DataComponents.BASE_COLOR)
			|| stack.hasNonDefault(DataComponents.MAP_COLOR)
			|| stack.hasNonDefault(DataComponents.MAP_ID)
			|| stack.hasNonDefault(DataComponents.MAP_DECORATIONS)
			|| stack.hasNonDefault(DataComponents.CUSTOM_MODEL_DATA)
			|| stack.hasNonDefault(DataComponents.ITEM_MODEL)
			|| stack.hasNonDefault(DataComponents.TOOLTIP_STYLE)
			|| stack.hasNonDefault(DataComponents.POTION_CONTENTS)
			|| stack.hasNonDefault(DataComponents.POTION_DURATION_SCALE)
			|| stack.hasNonDefault(DataComponents.SUSPICIOUS_STEW_EFFECTS)
			|| stack.hasNonDefault(DataComponents.CHARGED_PROJECTILES)
			|| stack.hasNonDefault(DataComponents.BUNDLE_CONTENTS)
			|| stack.hasNonDefault(DataComponents.FIREWORK_EXPLOSION)
			|| stack.hasNonDefault(DataComponents.FIREWORKS)
			|| stack.hasNonDefault(DataComponents.CUSTOM_DATA)
			|| stack.hasNonDefault(DataComponents.BLOCK_ENTITY_DATA)
			|| stack.hasNonDefault(DataComponents.ENTITY_DATA)
			|| stack.hasNonDefault(DataComponents.BUCKET_ENTITY_DATA)
			|| stack.hasNonDefault(DataComponents.BLOCK_STATE)
			|| stack.hasNonDefault(DataComponents.BEES)
			|| stack.hasNonDefault(DataComponents.LOCK)
			|| stack.hasNonDefault(DataComponents.CONTAINER)
			|| stack.hasNonDefault(DataComponents.CONTAINER_LOOT)
			|| stack.hasNonDefault(DataComponents.WRITTEN_BOOK_CONTENT)
			|| stack.hasNonDefault(DataComponents.WRITABLE_BOOK_CONTENT)
			|| stack.hasNonDefault(DataComponents.PROFILE)
			|| stack.hasNonDefault(DataComponents.INSTRUMENT)
			|| stack.hasNonDefault(DataComponents.JUKEBOX_PLAYABLE)
			|| stack.hasNonDefault(DataComponents.RECIPES)
			|| stack.hasNonDefault(DataComponents.LODESTONE_TRACKER)
			|| stack.hasNonDefault(DataComponents.NOTE_BLOCK_SOUND);
	}

	public record KeepResult(boolean keep, String reason) {
	}
}
