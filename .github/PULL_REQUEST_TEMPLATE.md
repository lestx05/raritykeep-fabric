## Summary

<!-- What changed, and why is this the right change? -->

## Related issue

<!-- Use "Closes #123" when applicable. -->

## Testing

<!-- List build commands and manual death/respawn scenarios used to verify the change. -->

## Compatibility and data impact

<!-- Note Minecraft/Fabric/Java, client/server, config, saved-player-data, and mod-compatibility impact. -->

## Checklist

- [ ] I kept this pull request focused on one coherent change.
- [ ] I ran `./gradlew build --warning-mode fail` successfully.
- [ ] I ran `python3 scripts/smoke_test_server.py` when startup or runtime loading
      could be affected.
- [ ] I tested relevant death, respawn, disconnect, inventory-full, dimension,
      and optional-mod cases.
- [ ] I updated documentation when installation, configuration, compatibility,
      or behavior changed.
- [ ] I added a user-visible entry under `Unreleased` in `CHANGELOG.md`.
- [ ] I did not include generated JARs, worlds, logs, credentials, private
      server data, or copied Minecraft source.
- [ ] I have the right to submit this work under the project's CC BY-NC-SA 4.0
      terms.
