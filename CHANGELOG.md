# Changelog

All notable changes to lestx's Rarity Keep are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and versions follow [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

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

[Unreleased]: https://github.com/lestx05/raritykeep-fabric/compare/v1.1.0%2B26.2...HEAD
[1.1.0+26.2]: https://github.com/lestx05/raritykeep-fabric/releases/tag/v1.1.0%2B26.2
