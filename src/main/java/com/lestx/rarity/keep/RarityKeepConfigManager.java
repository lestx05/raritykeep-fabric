package com.lestx.rarity.keep;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import net.fabricmc.loader.api.FabricLoader;

public final class RarityKeepConfigManager {
	private static final Gson GSON = new GsonBuilder()
		.disableHtmlEscaping()
		.setPrettyPrinting()
		.create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("raritykeep.json");
	private static RarityKeepConfig config = RarityKeepConfig.createDefault();

	private RarityKeepConfigManager() {
	}

	public static synchronized RarityKeepConfig getConfig() {
		return config;
	}

	public static synchronized Path getConfigPath() {
		return CONFIG_PATH;
	}

	public static synchronized void load() {
		if (Files.notExists(CONFIG_PATH)) {
			config = RarityKeepConfig.createDefault();
			writeConfig(config);
			return;
		}

		try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
			RarityKeepConfig loadedConfig = GSON.fromJson(reader, RarityKeepConfig.class);
			config = loadedConfig == null ? RarityKeepConfig.createDefault() : loadedConfig.normalize();
		} catch (Exception exception) {
			RarityKeepMod.LOGGER.error("Failed to load RarityKeep config at {}", CONFIG_PATH, exception);
			config = RarityKeepConfig.createDefault();
			if (quarantineInvalidConfig()) {
				writeConfig(config);
			}
		}
	}

	public static synchronized void save(RarityKeepConfig newConfig) {
		config = (newConfig == null ? RarityKeepConfig.createDefault() : newConfig).normalize();
		writeConfig(config);
	}

	private static void writeConfig(RarityKeepConfig configToWrite) {
		Path temporaryConfig = null;
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			temporaryConfig = Files.createTempFile(CONFIG_PATH.getParent(), "raritykeep-", ".tmp");
			try (Writer writer = Files.newBufferedWriter(temporaryConfig, StandardCharsets.UTF_8)) {
				GSON.toJson(configToWrite, writer);
			}

			try {
				Files.move(
					temporaryConfig,
					CONFIG_PATH,
					StandardCopyOption.ATOMIC_MOVE,
					StandardCopyOption.REPLACE_EXISTING
				);
			} catch (AtomicMoveNotSupportedException exception) {
				Files.move(temporaryConfig, CONFIG_PATH, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException exception) {
			RarityKeepMod.LOGGER.error("Failed to write RarityKeep config at {}", CONFIG_PATH, exception);
		} finally {
			if (temporaryConfig != null) {
				try {
					Files.deleteIfExists(temporaryConfig);
				} catch (IOException exception) {
					RarityKeepMod.LOGGER.warn("Failed to remove temporary config file {}", temporaryConfig, exception);
				}
			}
		}
	}

	private static boolean quarantineInvalidConfig() {
		if (Files.notExists(CONFIG_PATH)) {
			return true;
		}

		Path backupPath = CONFIG_PATH.resolveSibling(
			"raritykeep.invalid-" + Instant.now().toEpochMilli() + ".json"
		);
		try {
			try {
				Files.move(CONFIG_PATH, backupPath, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException exception) {
				Files.move(CONFIG_PATH, backupPath);
			}
			RarityKeepMod.LOGGER.warn("Moved invalid RarityKeep config to {}", backupPath);
			return true;
		} catch (IOException exception) {
			RarityKeepMod.LOGGER.error(
				"Could not preserve invalid config {}; leaving it untouched and using defaults in memory",
				CONFIG_PATH,
				exception
			);
			return false;
		}
	}
}
