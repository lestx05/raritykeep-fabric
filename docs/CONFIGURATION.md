# Configuration Guide

Rarity Keep creates `config/raritykeep.json` the first time it loads. The file
is owned by the game or server instance in which the mod runs.

On a dedicated server, edit the server's copy of the file while the server is
stopped, then start it again. A Mod Menu screen opened by a connected client
only edits that client's local or integrated-server configuration.

## Default configuration

```json
{
  "enabled": true,
  "debugLogs": false,
  "overworld": {
    "profileEnabled": true,
    "keepByRarity": true,
    "keepRarities": [
      "RARE",
      "EPIC"
    ],
    "keepEnchanted": true,
    "keepCustomized": false,
    "keep": [],
    "drop": []
  },
  "nether": {
    "profileEnabled": true,
    "keepByRarity": true,
    "keepRarities": [
      "RARE",
      "EPIC"
    ],
    "keepEnchanted": true,
    "keepCustomized": false,
    "keep": [],
    "drop": []
  },
  "end": {
    "profileEnabled": true,
    "keepByRarity": true,
    "keepRarities": [
      "RARE",
      "EPIC"
    ],
    "keepEnchanted": true,
    "keepCustomized": false,
    "keep": [],
    "drop": []
  },
  "customDimensions": {}
}
```

## Top-level settings

| Setting | Meaning |
| --- | --- |
| `enabled` | Enables Rarity Keep globally. |
| `debugLogs` | Logs each evaluated stack and its matching rule. Leave disabled outside troubleshooting. |
| `overworld` | Profile for `minecraft:overworld`. |
| `nether` | Profile for `minecraft:the_nether`. |
| `end` | Profile for `minecraft:the_end`. |
| `customDimensions` | Map of exact custom dimension IDs to profiles. |

The three built-in profiles always control their vanilla dimensions. Entries
with those IDs under `customDimensions` do not override them.

## Profile settings

| Setting | Meaning |
| --- | --- |
| `profileEnabled` | Enables selective keeping in this dimension. |
| `keepByRarity` | Enables matching against `keepRarities`. |
| `keepRarities` | Case-insensitive list containing `COMMON`, `UNCOMMON`, `RARE`, or `EPIC`. |
| `keepEnchanted` | Keeps enchanted items and enchanted books. |
| `keepCustomized` | Keeps items with recognized non-default data components. |
| `keep` | Exact item IDs or item tags that should be kept. |
| `drop` | Exact item IDs or item tags that Rarity Keep must not retain. |

Invalid item IDs, tag IDs, and rarity names are ignored rather than crashing
the server.

## Item and tag entries

Use a namespaced item ID for one item:

```json
"keep": [
  "minecraft:elytra",
  "minecraft:nether_star"
]
```

Prefix a namespaced tag with `#` to match every item in the tag:

```json
"keep": [
  "#raritykeep:relics",
  "#examplemod:valuable_items"
]
```

The built-in `#raritykeep:relics` tag contains:

- `minecraft:dragon_egg`
- `minecraft:elytra`
- `minecraft:nether_star`
- `minecraft:totem_of_undying`
- `minecraft:enchanted_golden_apple`
- `minecraft:beacon`

Datapacks may replace or extend tags through Minecraft's normal data-pack
mechanism.

## Rule priority

Each stack is evaluated in this order:

1. Vanilla destroy-on-death effects, including Curse of Vanishing.
2. The profile's `drop` list.
3. The profile's `keep` list.
4. Rarity, when `keepByRarity` is enabled.
5. Enchantments, when `keepEnchanted` is enabled.
6. Recognized customization, when `keepCustomized` is enabled.

The first matching rule wins. An explicit `drop` entry therefore overrides a
keep tag, rarity, enchantment, or customization match.

The `drop` list controls only Rarity Keep. Another installed mod may still keep,
move, or restore that item according to its own death rules.

When vanilla `keepInventory` is enabled, Rarity Keep does nothing and vanilla
retains the complete inventory.

## Customized items

`keepCustomized` checks a fixed list of recognized vanilla data components,
including:

- custom names, item names, lore, rarity, attributes, glint, and unbreakable;
- armor trims, colors, banner patterns, decorated pots, maps, and models;
- potions, suspicious stew effects, charged projectiles, bundles, and
  fireworks;
- container, entity, block-entity, book, profile, instrument, jukebox,
  lodestone, and custom data.

This setting is intentionally broad, but it does not automatically recognize
every component registered exclusively by another mod. A modded item may still
match when it also changes one of the recognized components or uses vanilla
`CUSTOM_DATA`. Use explicit item or tag entries when a server needs predictable
coverage or a narrower policy.

## Custom dimensions

Add an exact dimension ID and a complete or partial profile:

```json
"customDimensions": {
  "examplemod:moon": {
    "profileEnabled": true,
    "keepByRarity": false,
    "keepRarities": [],
    "keepEnchanted": false,
    "keepCustomized": false,
    "keep": [
      "#raritykeep:relics"
    ],
    "drop": [
      "minecraft:elytra"
    ]
  }
}
```

An unlisted custom dimension has no active profile, so Rarity Keep does not
retain items there.

## Respawn and recovery behavior

Matching stacks are removed immediately before vanilla drops death loot and are
stored in persistent player data until restoration succeeds.

After respawn, Rarity Keep:

1. restores the original slot when it is still available;
2. merges into compatible stacks in the main inventory;
3. uses an empty main-inventory slot;
4. drops the remaining item at the player when no slot is available; and
5. retains the pending record for another retry if even the world drop fails.

Pending records survive a disconnect or normal server restart while the death
screen is open.

For Trinkets Updated, the mod retries unavailable dynamic slots for up to two
additional ticks before using the normal inventory fallback.

## Invalid configuration recovery

Configuration writes use a temporary file and an atomic replacement when the
platform supports it. If JSON cannot be read and the filesystem allows the file
to be moved, Rarity Keep quarantines the invalid file as:

```text
config/raritykeep.invalid-<timestamp>.json
```

It then creates a fresh default configuration. If the invalid file cannot be
moved, Rarity Keep leaves it untouched, uses defaults in memory, and records
the failure in the server log instead of overwriting the original. Keep a
quarantined file when reporting a parser problem, but remove private server
information first.

## Mod compatibility

Grave, corpse, soulbound, inventory-backup, and similar mods may also capture
or restore death inventory. Their ordering can produce duplicates or competing
restores because there is no universal cross-mod death-inventory protocol.

Test the exact server mod set in a disposable world. A useful compatibility
matrix includes:

- normal death and `/kill`;
- vanilla `keepInventory` both disabled and enabled;
- full inventory and occupied original slots;
- disconnect and server restart before respawn;
- each configured dimension;
- Trinkets slots that appear dynamically; and
- every installed grave or soulbound system.
