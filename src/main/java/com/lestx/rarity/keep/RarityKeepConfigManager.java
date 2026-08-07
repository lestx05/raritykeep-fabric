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

	// Read once per item on death, so it is a plain volatile read rather than a monitor. Writers are
	// still synchronized; volatile is only here to publish a fully-normalized config to the server
	// thread when the config screen saves from the client thread in singleplayer.
	private static volatile RarityKeepConfig config = RarityKeepConfig.createDefault();

	private RarityKeepConfigManager() {
	}

	public static RarityKeepConfig getConfig() {
		return config;
	}

	public static Path getConfigPath() {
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
			if (loadedConfig == null) {
				config = RarityKeepConfig.createDefault();
				writeConfig(config);
				return;
			}

			// Only rewrite when upgrading. A config written by a newer build is left on disk as-is
			// rather than being clobbered with this build's older shape.
			boolean migrated = loadedConfig.configVersion < RarityKeepConfig.CURRENT_VERSION;
			config = loadedConfig.migrate().normalize();
			if (migrated) {
				RarityKeepMod.LOGGER.info("Migrated RarityKeep config to version {}", RarityKeepConfig.CURRENT_VERSION);
				writeConfig(config);
			}
		} catch (Exception exception) {
			RarityKeepMod.LOGGER.error("Failed to load RarityKeep config at {}", CONFIG_PATH, exception);
			config = RarityKeepConfig.createDefault();
			if (quarantineInvalidConfig()) {
				writeConfig(config);
			}
		}
	}

	public static synchronized void save(RarityKeepConfig newConfig) {
		RarityKeepConfig resolvedConfig = newConfig == null ? RarityKeepConfig.createDefault() : newConfig;
		resolvedConfig.configVersion = RarityKeepConfig.CURRENT_VERSION;
		config = resolvedConfig.normalize();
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
