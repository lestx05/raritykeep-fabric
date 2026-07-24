package com.lestx.rarity.keep;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public class RarityKeepConfig {
	public boolean enabled = true;
	public boolean debugLogs = false;
	public DimensionProfile overworld = DimensionProfile.createDefault();
	public DimensionProfile nether = DimensionProfile.createDefault();
	public DimensionProfile end = DimensionProfile.createDefault();
	public LinkedHashMap<String, DimensionProfile> customDimensions = new LinkedHashMap<>();

	public static RarityKeepConfig createDefault() {
		return new RarityKeepConfig().normalize();
	}

	public RarityKeepConfig copy() {
		RarityKeepConfig copy = new RarityKeepConfig();
		copy.enabled = this.enabled;
		copy.debugLogs = this.debugLogs;
		copy.overworld = this.overworld.copy();
		copy.nether = this.nether.copy();
		copy.end = this.end.copy();
		copy.customDimensions = new LinkedHashMap<>();
		this.customDimensions.forEach((dimensionId, profile) -> copy.customDimensions.put(dimensionId, profile.copy()));
		return copy;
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
		return this;
	}

	public DimensionProfile getProfile(ResourceKey<Level> dimension) {
		String dimensionId = dimension.identifier().toString();

		if (Level.OVERWORLD.equals(dimension)) {
			return this.overworld;
		}

		if (Level.NETHER.equals(dimension)) {
			return this.nether;
		}

		if (Level.END.equals(dimension)) {
			return this.end;
		}

		return this.customDimensions.get(dimensionId);
	}

	public static class DimensionProfile {
		public boolean profileEnabled = true;
		public boolean keepByRarity = true;
		public List<String> keepRarities = new ArrayList<>(List.of("RARE", "EPIC"));
		public boolean keepEnchanted = true;
		public boolean keepCustomized = false;
		public List<String> keep = new ArrayList<>();
		public List<String> drop = new ArrayList<>();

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
			return copy;
		}

		public DimensionProfile normalize() {
			this.keepRarities = sanitizeList(this.keepRarities);
			this.keep = sanitizeList(this.keep);
			this.drop = sanitizeList(this.drop);
			return this;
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
}
