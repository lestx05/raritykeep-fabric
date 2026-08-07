# lestx's Rarity Keep

[![Build](https://github.com/lestx05/raritykeep-fabric/actions/workflows/build.yml/badge.svg)](https://github.com/lestx05/raritykeep-fabric/actions/workflows/build.yml)
[![Latest release](https://img.shields.io/github/v/release/lestx05/raritykeep-fabric?display_name=tag&sort=semver)](https://github.com/lestx05/raritykeep-fabric/releases/latest)
[![License: CC BY-NC-SA 4.0](https://img.shields.io/badge/license-CC--BY--NC--SA--4.0-blue)](LICENSE)

lestx's Rarity Keep is an open-source Fabric mod for Minecraft Java Edition
26.2. It provides a configurable, selective alternative to vanilla
`keepInventory`: matching items stay with a player after death while everything
else follows the normal death-drop flow.

## Features

- Keeps items by rarity, enchantment, customization, exact item ID, or item tag.
- Uses one set of rules for every dimension by default, including modded ones.
- Optionally switches to separate profiles for the Overworld, Nether, End, and
  named custom dimensions.
- Gives explicit `drop` entries priority over every configurable keep rule.
- Respects vanilla destroy-on-death effects such as Curse of Vanishing.
- Restores kept stacks to their original slots whenever possible.
- Persists pending stacks across a disconnect or normal server restart before
  respawn.
- Falls back safely to another main-inventory slot or a world drop when the
  original slot is occupied.
- Integrates with supported external equipment slots through Trinkets Updated.
- Provides a Cloth Config screen through Mod Menu for local and integrated
  server configuration.

## Compatibility

| Mod version | Minecraft | Java | Status |
| --- | --- | --- | --- |
| 1.2.x | 26.2 | 25 or newer | Current |

Required dependencies:

- Fabric Loader 0.19.3 or newer
- Fabric API 0.155.2+26.2 or a newer compatible 26.2 build
- Cloth Config 26.2.155 or newer

Optional integrations:

- Mod Menu 20.x for the configuration screen
- Trinkets Updated 4.1.0-beta.3+26.2 for external equipment slots

The Minecraft 26.2 build is not compatible with Minecraft 1.21.x. Do not keep
multiple Rarity Keep JARs in the same `mods` directory.

## Installation

1. Install Fabric Loader for Minecraft 26.2.
2. Install compatible Fabric API and Cloth Config builds.
3. Download the Rarity Keep runtime JAR for your Minecraft version.
4. Place the JAR and required dependencies in the instance or server `mods`
   directory.
5. Add Mod Menu or Trinkets Updated only when their integrations are wanted.

For multiplayer, install Rarity Keep on the dedicated server because the server
owns death and inventory state. A connecting client does not need the mod unless
it also uses Rarity Keep in a local or integrated-server world. The Mod Menu
screen cannot edit a remote server's configuration.

## Downloads

Maintainer-built versions are published through
[GitHub Releases](https://github.com/lestx05/raritykeep-fabric/releases).
Download `raritykeep-<version>.jar`; files containing `-sources` are development
artifacts and are not needed to play.

Every automated GitHub Release includes `SHA256SUMS.txt` so the runtime JAR can
be verified after download.

## Configuration

The configuration is created at `config/raritykeep.json`. Dedicated-server
administrators must edit the file on the server and restart the server process
for the new values to be read.

The default profile keeps:

- `RARE` items
- `EPIC` items
- enchanted items

Rule priority is:

1. vanilla destroy-on-death effects
2. explicit `drop` entries
3. explicit `keep` entries
4. configured rarity
5. enchanted items
6. customized items

If no rule matches, the item drops normally. The built-in
`#raritykeep:relics` tag can be used in a keep list for common high-value
vanilla items.

See the [configuration guide](docs/CONFIGURATION.md) for the complete schema,
dimension examples, item and tag syntax, recovery behavior, and compatibility
notes.

## Compatibility notes

Rarity Keep is built and tested with Trinkets Updated 4.1.0-beta.3+26.2.
Matching equipped items are captured before Trinkets applies its death behavior
and are restored to their original external slot when that slot becomes
available.

Mods that independently copy, retain, or restore death inventories—such as
grave, corpse, soulbound, or inventory-backup mods—can overlap with Rarity
Keep. Test the exact combination in a disposable world before enabling it on an
existing server.

Vanilla `keepInventory` takes precedence. When that gamerule is enabled, Rarity
Keep does not remove or restore any stacks.

## Reporting issues

Use the structured
[issue chooser](https://github.com/lestx05/raritykeep-fabric/issues/new/choose)
for reproducible bugs, mod-compatibility problems, feature requests, and usage
questions.

Before reporting a problem:

1. Confirm the Minecraft, Rarity Keep, Fabric Loader, Fabric API, Cloth Config,
   Java, and optional integration versions.
2. Remove duplicate or incompatible Rarity Keep JARs.
3. Reproduce with the smallest practical mod set.
4. Preserve `latest.log`, any crash report, the relevant sanitized
   `raritykeep.json`, and the exact mod list.
5. Search open and closed issues for the same behavior.

Do not disclose a vulnerability in a public issue. Follow the
[security policy](SECURITY.md) instead.

## Building from source

Development requires Java 25. Clone the repository and run:

```bash
./gradlew build
```

On Windows PowerShell or Command Prompt:

```powershell
.\gradlew.bat build
```

The runtime and sources JARs are generated in `build/libs/`. The dedicated
server bootstrap check can be run separately:

```bash
python3 scripts/smoke_test_server.py
```

## Project policies

- [Contributing guide](CONTRIBUTING.md)
- [Support policy](SUPPORT.md)
- [Security policy](SECURITY.md)
- [Code of Conduct](CODE_OF_CONDUCT.md)
- [Changelog](CHANGELOG.md)
- [Release process](docs/RELEASING.md)

Rarity Keep code and original documentation are licensed under
[CC BY-NC-SA 4.0](LICENSE). You may share and adapt the mod with attribution,
for non-commercial purposes, and derivative works must carry the same licence.
Releases up to and including 1.1.0+26.2 were published under CC0 1.0 Universal;
that dedication is irrevocable and still applies to those versions.

The [Code of Conduct](CODE_OF_CONDUCT.md) contains adapted Contributor Covenant
text under the separate license stated in that file.

## Disclaimer

This is an unofficial Minecraft mod. It is not approved by or associated with
Mojang Studios, Microsoft, FabricMC, Shedaniel, TerraformersMC, PB4, or
Modrinth. Minecraft is a trademark of Microsoft Corporation.
