# Changelog

All notable changes to lestx's Rarity Keep are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and versions follow [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.2.0+26.2] - 2026-08-07

### Added

- Simple mode: one set of keep rules now covers every dimension by default,
  including modded ones, which previously kept nothing unless an exact
  dimension ID was hand-written into the config file.
- A `keepTrinkets` switch that turns external-slot capture on or off, shown in
  the settings screen only when Trinkets is actually installed.
- A `configVersion` field with automatic migration of older config files.

### Changed

- Reworked the settings screen: rarities are now individual toggles instead of
  a typed list of enum names, per-dimension categories only appear when
  per-dimension rules are enabled, Trinkets detection status is stated
  explicitly, and configured custom dimensions are listed in-game.
- Keep and drop lists are parsed once when the config is loaded or saved
  instead of once per item per death.
- Customized-item detection now scans the stack's component patch, so modded
  and newly added data components are recognised without being listed.
- Inventory and Trinkets capture share a single implementation.
- Relicensed from CC0 1.0 Universal to CC BY-NC-SA 4.0, matching the licence
  already declared on the Modrinth project page. Releases up to and including
  1.1.0+26.2 remain under CC0; that dedication cannot be revoked.

### Fixed

- Deaths in modded dimensions no longer keep nothing by default.
- Removed redundant `ItemStack` copies on the save and restore paths.

### Compatibility

- Config files written by 1.1.0 and earlier are migrated on first load and keep
  their existing per-dimension behaviour exactly; the migrated file is rewritten
  once with the new fields.

## [1.1.0+26.2] - 2026-07-23

### Added

- Official support for Minecraft Java Edition 26.2 on Fabric.
- Persistent kept-item queues that survive disconnects and normal server
  restarts before respawn.
- Typed compatibility with Trinkets Updated 4.1.0-beta.3+26.2, including
  delayed retries for dynamically created slots.
- English, Spanish, and Mexican Spanish translations for the configuration
  interface and built-in relics tag.
- Public contribution, support, security, Code of Conduct, configuration, and
  release documentation.
- Structured issue forms, a pull request template, ownership rules, and weekly
  Dependabot checks.
- Automated dedicated-server smoke testing and version-tagged GitHub Releases
  with SHA-256 checksums.

### Changed

- Migrated to Java 25, Fabric Loader 0.19.3, Fabric API 0.155.2+26.2, Fabric
  Loom 1.17.17, and Gradle 9.5.1.
- Captures matching stacks immediately before vanilla death loot is dropped and
  restores them through the post-respawn event.
- Restores occupied-slot items through explicit stack merging, empty-slot
  placement, or a safe world-drop fallback.
- Expanded customized-item detection for names, lore, attributes, potions,
  maps, fireworks, bundles, projectiles, books, containers, and other data
  components.
- Writes configuration atomically in UTF-8 and preserves invalid files under a
  timestamped quarantine name.
- All generated JARs now contain the CC0 dedication.

### Fixed

- Prevented permanent item loss when a player disconnects or the server stops
  while the death screen is open.
- Prevented partial inventory insertion from discarding a remaining stack.
- Prevented cancelled deaths from mutating the player's inventory.
- Respected vanilla destroy-on-death effects such as Curse of Vanishing.
- Prevented custom-dimension entries from overriding the three vanilla
  dimension profiles.
- Isolated failing external-slot handlers so their errors fall back safely.

### Compatibility

- Requires Minecraft 26.2, Java 25, Fabric Loader 0.19.3, Fabric API
  0.155.2+26.2, and Cloth Config 26.2.155.
- Supports optional Mod Menu 20.x and Trinkets Updated 4.1.0-beta.3+26.2
  integrations.
- Mods that also retain or restore death inventories require combination
  testing before use on an existing world.

[Unreleased]: https://github.com/lestx05/raritykeep-fabric/compare/v1.2.0%2B26.2...HEAD
[1.2.0+26.2]: https://github.com/lestx05/raritykeep-fabric/compare/v1.1.0%2B26.2...v1.2.0%2B26.2
[1.1.0+26.2]: https://github.com/lestx05/raritykeep-fabric/releases/tag/v1.1.0%2B26.2
