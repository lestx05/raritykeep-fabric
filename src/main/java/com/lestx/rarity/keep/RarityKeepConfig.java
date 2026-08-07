package com.lestx.rarity.keep;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

public class RarityKeepConfig {
	// Bumped whenever the on-disk shape changes. A file without the field reads back as 0,
	// which is how migrate() recognizes a config written before versioning existed.
	public static final int CURRENT_VERSION = 2;

	public int configVersion = 0;
	public boolean enabled = true;
	public boolean debugLogs = false;
	public boolean keepTrinkets = true;
	public boolean perDimensionRules = false;
	public DimensionProfile overworld = DimensionProfile.createDefault();
	public DimensionProfile nether = DimensionProfile.createDefault();
	public DimensionProfile end = DimensionProfile.createDefault();
	public LinkedHashMap<String, DimensionProfile> customDimensions = new LinkedHashMap<>();

	public static RarityKeepConfig createDefault() {
		RarityKeepConfig config = new RarityKeepConfig();
		config.configVersion = CURRENT_VERSION;
		return config.normalize();
	}

	public RarityKeepConfig copy() {
		RarityKeepConfig copy = new RarityKeepConfig();
		copy.configVersion = this.configVersion;
		copy.enabled = this.enabled;
		copy.debugLogs = this.debugLogs;
		copy.keepTrinkets = this.keepTrinkets;
		copy.perDimensionRules = this.perDimensionRules;
		copy.overworld = this.overworld.copy();
		copy.nether = this.nether.copy();
		copy.end = this.end.copy();
		copy.customDimensions = new LinkedHashMap<>();
		this.customDimensions.forEach((dimensionId, profile) -> copy.customDimensions.put(dimensionId, profile.copy()));
		return copy.normalize();
	}

	/**
	 * Brings a config written by an older version up to the current shape. Only called on load, and
	 * idempotent because it stamps the version it migrated to.
	 */
	public RarityKeepConfig migrate() {
		if (this.configVersion < 2) {
			// Before v2 every dimension always used its own profile and Trinkets capture was
			// unconditional. Preserve that exactly so an upgrade never silently changes behaviour.
			this.perDimensionRules = true;
			this.keepTrinkets = true;
		}

		this.configVersion = CURRENT_VERSION;
		return this;
	}

	public RarityKeepConfig normalize() {
		this.overworld = (this.overworld == null ? DimensionProfile.createDefault() : this.overworld).normalize();
		this.nether = (this.nether == null ? DimensionProfile.createDefault() : this.nether).normalize();
		this.end = (this.end == null ? DimensionProfile.createDefault() : this.end).normalize();

		LinkedHashMap<String, DimensionProfile> normalizedDimensions = new LinkedHashMap<>();
		if (this.customDimensions != null) {
			for (Map.Entry<String, DimensionProfile> entry : this.customDimensions.entrySet()) {
				String dimensionId = entry.getKey();
				if (dimensionId == null) {
					continue;
				}

				String trimmedId = dimensionId.trim();
				if (trimmedId.isEmpty()) {
					continue;
				}

				DimensionProfile profile = entry.getValue() == null ? DimensionProfile.createDefault() : entry.getValue();
				normalizedDimensions.put(trimmedId, profile.normalize());
			}
		}

		this.customDimensions = normalizedDimensions;

		// In simple mode the per-profile switch is not a user-facing concept and the settings screen
		// hides it, so it must never be able to sit at false and silently disable everything.
		if (!this.perDimensionRules) {
			this.overworld.profileEnabled = true;
		}

		return this;
	}

	/**
	 * The profile governing deaths in this dimension, or null when RarityKeep should stay out of the way.
	 * In simple mode one ruleset covers everything, which also means modded dimensions work without
	 * anyone having to hand-write a custom entry for them.
	 */
	public DimensionProfile getProfile(ResourceKey<Level> dimension) {
		if (!this.perDimensionRules) {
			return this.overworld;
		}

		if (Level.OVERWORLD.equals(dimension)) {
			return this.overworld;
		}

		if (Level.NETHER.equals(dimension)) {
			return this.nether;
		}

		if (Level.END.equals(dimension)) {
			return this.end;
		}

		// Only the custom-dimension path needs the string form of the identifier, so it is built here
		// rather than up front where every vanilla death would allocate and discard it.
		if (this.customDimensions.isEmpty()) {
			return null;
		}

		return this.customDimensions.get(dimension.identifier().toString());
	}

	public static class DimensionProfile {
		public boolean profileEnabled = true;
		public boolean keepByRarity = true;
		public List<String> keepRarities = new ArrayList<>(List.of("RARE", "EPIC"));
		public boolean keepEnchanted = true;
		public boolean keepCustomized = false;
		public List<String> keep = new ArrayList<>();
		public List<String> drop = new ArrayList<>();

		// Parsed once per config load/save instead of once per item per death. Transient so Gson
		// neither writes nor reads them; normalize() is the single funnel that keeps them in sync.
		private transient CompiledEntries compiledKeep = CompiledEntries.EMPTY;
		private transient CompiledEntries compiledDrop = CompiledEntries.EMPTY;
		private transient EnumSet<Rarity> compiledRarities = EnumSet.noneOf(Rarity.class);

		public static DimensionProfile createDefault() {
			return new DimensionProfile().normalize();
		}

		public DimensionProfile copy() {
			DimensionProfile copy = new DimensionProfile();
			copy.profileEnabled = this.profileEnabled;
			copy.keepByRarity = this.keepByRarity;
			copy.keepRarities = new ArrayList<>(this.keepRarities);
			copy.keepEnchanted = this.keepEnchanted;
			copy.keepCustomized = this.keepCustomized;
			copy.keep = new ArrayList<>(this.keep);
			copy.drop = new ArrayList<>(this.drop);
			return copy.normalize();
		}

		public DimensionProfile normalize() {
			this.keepRarities = sanitizeRarities(this.keepRarities);
			this.keep = sanitizeList(this.keep);
			this.drop = sanitizeList(this.drop);

			this.compiledKeep = CompiledEntries.compile(this.keep);
			this.compiledDrop = CompiledEntries.compile(this.drop);
			this.compiledRarities = compileRarities(this.keepRarities);
			return this;
		}

		public boolean matchesKeepList(ItemStack stack, Identifier stackId) {
			return this.compiledKeep.matches(stack, stackId);
		}

		public boolean matchesDropList(ItemStack stack, Identifier stackId) {
			return this.compiledDrop.matches(stack, stackId);
		}

		public boolean matchesRarity(Rarity rarity) {
			return this.compiledRarities.contains(rarity);
		}

		public boolean keepsRarity(Rarity rarity) {
			return this.keepRarities.contains(rarity.name());
		}

		public void setKeepsRarity(Rarity rarity, boolean keeps) {
			String name = rarity.name();
			this.keepRarities.remove(name);
			if (keeps) {
				this.keepRarities.add(name);
			}
		}

		private static EnumSet<Rarity> compileRarities(List<String> rarityNames) {
			EnumSet<Rarity> rarities = EnumSet.noneOf(Rarity.class);
			for (String rarityName : rarityNames) {
				Rarity rarity = parseRarity(rarityName);
				if (rarity != null) {
					rarities.add(rarity);
				}
			}

			return rarities;
		}

		private static ArrayList<String> sanitizeRarities(List<String> source) {
			return sanitizeList(source).stream()
				.map(value -> value.toUpperCase(Locale.ROOT))
				.distinct()
				.collect(Collectors.toCollection(ArrayList::new));
		}

		private static ArrayList<String> sanitizeList(List<String> source) {
			if (source == null) {
				return new ArrayList<>();
			}

			return source.stream()
				.filter(Objects::nonNull)
				.map(String::trim)
				.filter(value -> !value.isEmpty())
				.collect(Collectors.toCollection(ArrayList::new));
		}
	}

	private static Rarity parseRarity(String rarityName) {
		if (rarityName == null) {
			return null;
		}

		String normalized = rarityName.trim().toUpperCase(Locale.ROOT);
		for (Rarity rarity : Rarity.values()) {
			if (rarity.name().equals(normalized)) {
				return rarity;
			}
		}

		return null;
	}

	/**
	 * A keep/drop list resolved down to what matching actually needs: a hash set of item identifiers
	 * and a list of tag keys. Tag *membership* stays dynamic because datapack reloads can change it;
	 * only the parsing of the config strings is cached.
	 */
	private record CompiledEntries(Set<Identifier> itemIds, List<TagKey<Item>> tags) {
		private static final CompiledEntries EMPTY = new CompiledEntries(Set.of(), List.of());

		private static CompiledEntries compile(List<String> entries) {
			if (entries.isEmpty()) {
				return EMPTY;
			}

			Set<Identifier> itemIds = new HashSet<>();
			List<TagKey<Item>> tags = new ArrayList<>();

			for (String entry : entries) {
				boolean isTag = entry.startsWith("#");
				Identifier identifier = Identifier.tryParse(isTag ? entry.substring(1) : entry);
				if (identifier == null) {
					continue;
				}

				if (isTag) {
					// Resolving to a TagKey needs no registry contents, so this is safe during mod init.
					tags.add(TagKey.create(BuiltInRegistries.ITEM.key(), identifier));
				} else {
					itemIds.add(identifier);
				}
			}

			if (itemIds.isEmpty() && tags.isEmpty()) {
				return EMPTY;
			}

			return new CompiledEntries(Set.copyOf(itemIds), List.copyOf(tags));
		}

		private boolean matches(ItemStack stack, Identifier stackId) {
			if (this.itemIds.contains(stackId)) {
				return true;
			}

			for (int index = 0; index < this.tags.size(); index++) {
				if (stack.is(this.tags.get(index))) {
					return true;
				}
			}

			return false;
		}
	}
}
