package com.lestx.rarity.keep.client;

import com.lestx.rarity.keep.RarityKeepConfig;
import com.lestx.rarity.keep.RarityKeepConfigManager;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Rarity;

public final class RarityKeepConfigScreen {
	private RarityKeepConfigScreen() {
	}

	public static Screen create(Screen parent) {
		RarityKeepConfig editingConfig = RarityKeepConfigManager.getConfig().copy();

		ConfigBuilder builder = ConfigBuilder.create()
			.setParentScreen(parent)
			.setTitle(tr("raritykeep.config.title"))
			.setDoesConfirmSave(false)
			.setSavingRunnable(() -> RarityKeepConfigManager.save(editingConfig));

		ConfigEntryBuilder entryBuilder = builder.entryBuilder();
		ConfigCategory generalCategory = builder.getOrCreateCategory(tr("raritykeep.config.category.general"));
		builder.setFallbackCategory(generalCategory);

		generalCategory.addEntry(entryBuilder.startBooleanToggle(tr("raritykeep.config.enabled"), editingConfig.enabled)
			.setDefaultValue(true)
			.setSaveConsumer(value -> editingConfig.enabled = value)
			.setTooltip(tr("raritykeep.config.enabled.tooltip"))
			.build());
		generalCategory.addEntry(entryBuilder.startBooleanToggle(tr("raritykeep.config.debug_logs"), editingConfig.debugLogs)
			.setDefaultValue(false)
			.setSaveConsumer(value -> editingConfig.debugLogs = value)
			.setTooltip(tr("raritykeep.config.debug_logs.tooltip"))
			.build());
		generalCategory.addEntry(entryBuilder.startTextDescription(tr("raritykeep.config.custom_dimensions_json_only"))
			.build());

		addDimensionCategory(builder, entryBuilder, "raritykeep.config.category.overworld", editingConfig.overworld);
		addDimensionCategory(builder, entryBuilder, "raritykeep.config.category.nether", editingConfig.nether);
		addDimensionCategory(builder, entryBuilder, "raritykeep.config.category.end", editingConfig.end);

		return builder.build();
	}

	private static void addDimensionCategory(
		ConfigBuilder builder,
		ConfigEntryBuilder entryBuilder,
		String categoryKey,
		RarityKeepConfig.DimensionProfile profile
	) {
		RarityKeepConfig.DimensionProfile defaults = RarityKeepConfig.DimensionProfile.createDefault();
		ConfigCategory category = builder.getOrCreateCategory(tr(categoryKey));

		category.addEntry(entryBuilder.startBooleanToggle(tr("raritykeep.config.profile_enabled"), profile.profileEnabled)
			.setDefaultValue(defaults.profileEnabled)
			.setSaveConsumer(value -> profile.profileEnabled = value)
			.setTooltip(tr("raritykeep.config.profile_enabled.tooltip"))
			.build());
		category.addEntry(entryBuilder.startBooleanToggle(tr("raritykeep.config.keep_by_rarity"), profile.keepByRarity)
			.setDefaultValue(defaults.keepByRarity)
			.setSaveConsumer(value -> profile.keepByRarity = value)
			.setTooltip(tr("raritykeep.config.keep_by_rarity.tooltip"))
			.build());
		category.addEntry(entryBuilder.startStrList(tr("raritykeep.config.keep_rarities"), profile.keepRarities)
			.setDefaultValue(defaults.keepRarities)
			.setSaveConsumer(value -> profile.keepRarities = value)
			.setCellErrorSupplier(RarityKeepConfigScreen::validateRarity)
			.setTooltip(tr("raritykeep.config.keep_rarities.tooltip"))
			.build());
		category.addEntry(entryBuilder.startBooleanToggle(tr("raritykeep.config.keep_enchanted"), profile.keepEnchanted)
			.setDefaultValue(defaults.keepEnchanted)
			.setSaveConsumer(value -> profile.keepEnchanted = value)
			.setTooltip(tr("raritykeep.config.keep_enchanted.tooltip"))
			.build());
		category.addEntry(entryBuilder.startBooleanToggle(tr("raritykeep.config.keep_customized"), profile.keepCustomized)
			.setDefaultValue(defaults.keepCustomized)
			.setSaveConsumer(value -> profile.keepCustomized = value)
			.setTooltip(tr("raritykeep.config.keep_customized.tooltip"))
			.build());
		category.addEntry(entryBuilder.startStrList(tr("raritykeep.config.keep_list"), profile.keep)
			.setDefaultValue(defaults.keep)
			.setSaveConsumer(value -> profile.keep = value)
			.setCellErrorSupplier(RarityKeepConfigScreen::validateKeepDropEntry)
			.setTooltip(tr("raritykeep.config.keep_list.tooltip"))
			.build());
		category.addEntry(entryBuilder.startStrList(tr("raritykeep.config.drop_list"), profile.drop)
			.setDefaultValue(defaults.drop)
			.setSaveConsumer(value -> profile.drop = value)
			.setCellErrorSupplier(RarityKeepConfigScreen::validateKeepDropEntry)
			.setTooltip(tr("raritykeep.config.drop_list.tooltip"))
			.build());
	}

	private static Optional<Component> validateRarity(String value) {
		String trimmed = value.trim();
		if (trimmed.isEmpty()) {
			return Optional.empty();
		}

		try {
			Rarity.valueOf(trimmed.toUpperCase(Locale.ROOT));
			return Optional.empty();
		} catch (IllegalArgumentException exception) {
			return Optional.of(tr("raritykeep.config.error.invalid_rarity"));
		}
	}

	private static Optional<Component> validateKeepDropEntry(String value) {
		String trimmed = value.trim();
		if (trimmed.isEmpty()) {
			return Optional.empty();
		}

		String identifierValue = trimmed.startsWith("#") ? trimmed.substring(1) : trimmed;
		if (Identifier.tryParse(identifierValue) != null) {
			return Optional.empty();
		}

		return Optional.of(tr("raritykeep.config.error.invalid_id_or_tag"));
	}

	private static Component tr(String key) {
		return Component.translatable(key);
	}
}
