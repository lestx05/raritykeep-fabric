package com.lestx.rarity.keep.client;

import com.lestx.rarity.keep.RarityKeepConfig;
import com.lestx.rarity.keep.RarityKeepConfigManager;
import com.lestx.rarity.keep.compat.ExternalSlotCompatManager;
import java.util.Locale;
import java.util.Optional;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Rarity;

/**
 * The settings screen, reached through Mod Menu.
 *
 * <p>The layout follows the config's own simple/advanced split: by default there is one set of rules
 * that covers every dimension, and the per-dimension categories only appear once the player asks for
 * them. Trinkets options are only rendered when Trinkets is actually installed.
 */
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
		addGeneralCategory(entryBuilder, generalCategory, editingConfig);

		boolean perDimension = editingConfig.perDimensionRules;

		// The Overworld profile doubles as the shared ruleset, so in simple mode it is presented as
		// the only ruleset there is.
		ConfigCategory rulesCategory = builder.getOrCreateCategory(
			perDimension ? tr("raritykeep.config.category.overworld") : tr("raritykeep.config.category.rules")
		);
		rulesCategory.addEntry(entryBuilder.startTextDescription(
			perDimension ? tr("raritykeep.config.scope.overworld") : tr("raritykeep.config.scope.all")
		).build());
		addProfileEntries(entryBuilder, rulesCategory, editingConfig.overworld, perDimension);

		if (perDimension) {
			addProfileEntries(
				entryBuilder,
				builder.getOrCreateCategory(tr("raritykeep.config.category.nether")),
				editingConfig.nether,
				true
			);
			addProfileEntries(
				entryBuilder,
				builder.getOrCreateCategory(tr("raritykeep.config.category.end")),
				editingConfig.end,
				true
			);
		}

		return builder.build();
	}

	private static void addGeneralCategory(
		ConfigEntryBuilder entryBuilder,
		ConfigCategory category,
		RarityKeepConfig config
	) {
		category.addEntry(entryBuilder.startBooleanToggle(tr("raritykeep.config.enabled"), config.enabled)
			.setDefaultValue(true)
			.setSaveConsumer(value -> config.enabled = value)
			.setTooltip(tr("raritykeep.config.enabled.tooltip"))
			.build());

		category.addEntry(entryBuilder.startBooleanToggle(tr("raritykeep.config.per_dimension"), config.perDimensionRules)
			.setDefaultValue(false)
			.setSaveConsumer(value -> config.perDimensionRules = value)
			.setTooltip(tr("raritykeep.config.per_dimension.tooltip"))
			.build());

		addTrinketsEntries(entryBuilder, category, config);

		category.addEntry(entryBuilder.startBooleanToggle(tr("raritykeep.config.debug_logs"), config.debugLogs)
			.setDefaultValue(false)
			.setSaveConsumer(value -> config.debugLogs = value)
			.setTooltip(tr("raritykeep.config.debug_logs.tooltip"))
			.build());

		addCustomDimensionInfo(entryBuilder, category, config);
	}

	private static void addTrinketsEntries(
		ConfigEntryBuilder entryBuilder,
		ConfigCategory category,
		RarityKeepConfig config
	) {
		if (!ExternalSlotCompatManager.isTrinketsAvailable()) {
			// Nothing to configure, but say so explicitly rather than leaving the player wondering
			// whether their trinkets are covered.
			category.addEntry(entryBuilder.startTextDescription(tr("raritykeep.config.trinkets.missing")).build());
			return;
		}

		category.addEntry(entryBuilder.startTextDescription(tr("raritykeep.config.trinkets.detected")).build());
		category.addEntry(entryBuilder.startBooleanToggle(tr("raritykeep.config.keep_trinkets"), config.keepTrinkets)
			.setDefaultValue(true)
			.setSaveConsumer(value -> config.keepTrinkets = value)
			.setTooltip(tr("raritykeep.config.keep_trinkets.tooltip"))
			.build());
	}

	private static void addCustomDimensionInfo(
		ConfigEntryBuilder entryBuilder,
		ConfigCategory category,
		RarityKeepConfig config
	) {
		if (!config.perDimensionRules) {
			return;
		}

		Component configured = config.customDimensions.isEmpty()
			? tr("raritykeep.config.custom_dimensions.none")
			: Component.literal(String.join(", ", config.customDimensions.keySet()));

		category.addEntry(entryBuilder.startTextDescription(
			Component.translatable("raritykeep.config.custom_dimensions", configured)
		).build());
		category.addEntry(entryBuilder.startTextDescription(
			Component.translatable(
				"raritykeep.config.custom_dimensions.hint",
				Component.literal(RarityKeepConfigManager.getConfigPath().getFileName().toString())
			)
		).build());
	}

	private static void addProfileEntries(
		ConfigEntryBuilder entryBuilder,
		ConfigCategory category,
		RarityKeepConfig.DimensionProfile profile,
		boolean showProfileToggle
	) {
		RarityKeepConfig.DimensionProfile defaults = RarityKeepConfig.DimensionProfile.createDefault();

		if (showProfileToggle) {
			category.addEntry(entryBuilder.startBooleanToggle(tr("raritykeep.config.profile_enabled"), profile.profileEnabled)
				.setDefaultValue(defaults.profileEnabled)
				.setSaveConsumer(value -> profile.profileEnabled = value)
				.setTooltip(tr("raritykeep.config.profile_enabled.tooltip"))
				.build());
		}

		category.addEntry(entryBuilder.startBooleanToggle(tr("raritykeep.config.keep_by_rarity"), profile.keepByRarity)
			.setDefaultValue(defaults.keepByRarity)
			.setSaveConsumer(value -> profile.keepByRarity = value)
			.setTooltip(tr("raritykeep.config.keep_by_rarity.tooltip"))
			.build());

		// One toggle per rarity instead of a free-text list of enum names nobody can be expected to
		// remember, which also makes the "invalid rarity" error state impossible to reach.
		for (Rarity rarity : Rarity.values()) {
			category.addEntry(entryBuilder.startBooleanToggle(rarityLabel(rarity), profile.keepsRarity(rarity))
				.setDefaultValue(defaults.keepsRarity(rarity))
				.setSaveConsumer(value -> profile.setKeepsRarity(rarity, value))
				.setTooltip(tr("raritykeep.config.keep_rarity.tooltip"))
				.build());
		}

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

	private static Component rarityLabel(Rarity rarity) {
		return tr("raritykeep.config.rarity." + rarity.name().toLowerCase(Locale.ROOT));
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
