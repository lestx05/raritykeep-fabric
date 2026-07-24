# Support

Rarity Keep is maintained as a small open-source project. Community support is
provided through GitHub Issues without a guaranteed response time or
service-level agreement.

## Supported releases

| Mod line | Minecraft | Support status |
| --- | --- | --- |
| 1.1.x | 26.2 | Current |

Use an official release that matches the Minecraft version. Modified builds,
unsupported dependency combinations, and large modpacks may still be
investigated, but a minimal reproduction will usually be required.

## Where to ask

Open the
[issue chooser](https://github.com/lestx05/raritykeep-fabric/issues/new/choose)
and select:

- **Bug report** for reproducible broken behavior.
- **Mod compatibility report** for conflicts involving Trinkets, grave,
  corpse, soulbound, inventory-backup, or other mods.
- **Feature request** for a focused configuration or gameplay proposal.
- **Support question** for installation, updating, configuration, or usage.

Before opening a report, search open and closed issues and read the
[README](README.md) and [configuration guide](docs/CONFIGURATION.md). Include
exact versions for Minecraft, Rarity Keep, Fabric Loader, Fabric API, Cloth
Config, Java, and optional integrations.

Attach logs and crash reports as files rather than pasting very long output.
Remove tokens, private server addresses, player data, and other secrets. Include
only the relevant part of `raritykeep.json`.

## Common checks

- Confirm the mod is installed on the dedicated server.
- Confirm Fabric API and Cloth Config match Minecraft 26.2.
- Remove older or duplicate Rarity Keep JARs.
- Remember that a client's Mod Menu screen cannot edit a remote server.
- Check whether vanilla `keepInventory` is enabled.
- Reproduce without grave, corpse, soulbound, or inventory-backup mods.
- For Trinkets problems, compare behavior with and without Trinkets Updated.

## Security and conduct reports

Never place an undisclosed vulnerability, access token, private server address,
or other sensitive information in a public issue. Security reports belong in
the private channel described in [SECURITY.md](SECURITY.md). Conduct reports
belong in the private channel described in
[CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md).
