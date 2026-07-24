# Security Policy

## Supported versions

| Mod line | Minecraft | Security support |
| --- | --- | --- |
| 1.1.x | 26.2 | Supported |

Only official, unmodified releases are covered. Update to the latest compatible
release before reporting whenever possible.

## Reporting a vulnerability

Do not disclose a suspected vulnerability in a public issue, pull request, or
discussion. Use GitHub's
[private vulnerability reporting form](https://github.com/lestx05/raritykeep-fabric/security/advisories/new)
instead.

Please include:

- the affected Rarity Keep, Minecraft, Fabric Loader, Fabric API, Cloth Config,
  Java, and optional integration versions;
- whether the issue affects single-player, dedicated servers, clients, or saved
  player data;
- prerequisites and a minimal reproduction;
- the expected and observed security impact;
- relevant sanitized logs, configuration, or proof-of-concept material; and
- whether the report has been shared elsewhere.

Inventory loss, duplication, unauthorized configuration changes, or crafted
data that crosses a trust boundary may have security impact on a multiplayer
server. Ordinary crashes, configuration mistakes, and mod conflicts without a
security impact should use the public
[issue chooser](https://github.com/lestx05/raritykeep-fabric/issues/new/choose).

The maintainer will acknowledge reports when available, validate their impact,
and coordinate a fix and disclosure where appropriate. Allow reasonable time
for investigation before publishing details. Good-faith reports will not be
penalized.
