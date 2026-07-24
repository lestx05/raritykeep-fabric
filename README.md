# lestx's Rarity Keep

lestx's Rarity Keep is a Fabric mod for Minecraft 26.2 that applies a configurable partial keep-inventory on death.

Instead of preserving the whole inventory, it evaluates each stack and decides whether it should stay with the player based on:

- item rarity
- enchantments
- customization signals such as names, lore, trims, patterns, or extra data
- keep lists with item IDs or tags
- drop lists with item IDs or tags
- the dimension where the player died
- supported external equipment slots such as Trinkets slots

## Rule Priority

The rule order is:

1. vanilla destroy-on-death enchantments such as Curse of Vanishing
2. `drop`
3. `keep`
4. rarity
5. enchanted
6. customized

If nothing matches, the item drops normally.

## Death and Respawn Flow

When a player dies, the mod:

1. scans the full inventory
2. removes the stacks that should be kept
3. stores them in persistent player data until restoration is confirmed

When the player respawns, the mod:

1. tries to put each kept stack back in its original slot
2. falls back to merging or using an empty main-inventory slot if the original one is occupied
3. drops the item at the respawn position if there is no free space

Pending stacks survive a disconnect or normal server restart while the death screen is open and are retried after reconnecting.

This means lestx's Rarity Keep does not enable vanilla full `keepInventory`; it performs its own selective restore.

## Configuration

The config file is created at `config/raritykeep.json`.

The in-game Cloth Config screen supports:

- `minecraft:overworld`
- `minecraft:the_nether`
- `minecraft:the_end`

Custom dimensions are supported through exact IDs in JSON under `customDimensions`.

The Mod Menu screen edits the local/integrated-server config. On a dedicated multiplayer server, edit the server's `config/raritykeep.json`; client-side changes cannot alter the remote server.

### Default Behavior

Each vanilla profile defaults to:

```json
{
  "profileEnabled": true,
  "keepByRarity": true,
  "keepRarities": ["RARE", "EPIC"],
  "keepEnchanted": true,
  "keepCustomized": false,
  "keep": [],
  "drop": []
}
```

By default, the mod keeps:

- `RARE` items
- `EPIC` items
- enchanted items

## Built-In Tag

lestx's Rarity Keep ships with `#raritykeep:relics`, which contains:

- `minecraft:dragon_egg`
- `minecraft:elytra`
- `minecraft:nether_star`
- `minecraft:totem_of_undying`
- `minecraft:enchanted_golden_apple`
- `minecraft:beacon`

## Dependencies

- Java 25
- Fabric Loader 0.19.3 or newer
- Fabric API for Minecraft 26.2
- Cloth Config 26.2
- optional Mod Menu integration on the client
- optional Trinkets Updated integration

## Compatibility

lestx's Rarity Keep supports Trinkets Updated 4.1.x on Minecraft 26.2. Equipped items that match your keep rules are removed before Trinkets performs its death drops, then restored to their original Trinkets slot on respawn when possible.

Mods that independently copy or restore death inventories (for example grave or soulbound systems) can overlap with these rules. Test the exact combination before using it on an existing world.

## Building

Use JDK 25 and run:

```shell
./gradlew build
```

The distributable JAR is written to `build/libs/`.

## License

This project is available under the CC0 license.
