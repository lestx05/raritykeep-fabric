# Contributing to lestx's Rarity Keep

Bug reports, compatibility research, documentation fixes, tests, and focused
code contributions are welcome.

By participating, you agree to follow the [Code of Conduct](CODE_OF_CONDUCT.md).
For installation or configuration help, see [SUPPORT.md](SUPPORT.md). Do not
report vulnerabilities publicly; follow [SECURITY.md](SECURITY.md).

## Before opening an issue

Use the repository's
[issue chooser](https://github.com/lestx05/raritykeep-fabric/issues/new/choose)
and select the form that best matches the request.

- Search open and closed issues first.
- Confirm the affected Minecraft, Rarity Keep, Fabric Loader, Fabric API, Cloth
  Config, Java, and optional integration versions.
- Remove duplicate or incompatible Rarity Keep JARs.
- For a bug or compatibility report, reproduce with the smallest practical mod
  set.
- Preserve `latest.log`, any crash report, the exact mod list, the relevant
  dimension, and a sanitized copy of the affected configuration.

## Development setup

The current branch targets Minecraft Java Edition 26.2 and requires Java 25.
Clone your fork, create a focused branch, and let Gradle download the
development dependencies:

```bash
git clone https://github.com/<your-account>/raritykeep-fabric.git
cd raritykeep-fabric
git switch -c fix/short-description
./gradlew build --warning-mode fail
```

On Windows PowerShell or Command Prompt:

```powershell
.\gradlew.bat build --warning-mode fail
```

Run the dedicated-server bootstrap test separately:

```bash
python3 scripts/smoke_test_server.py
```

## Contribution guidelines

- Keep each pull request limited to one coherent change.
- Preserve the documented rule priority unless an issue agrees on a behavior
  change.
- Use tabs in Java and Gradle files and two spaces in JSON, Markdown, and YAML.
- Add focused automated coverage when the affected Minecraft API can be tested
  reliably.
- Manually test the relevant death and respawn cases from
  [the configuration guide](docs/CONFIGURATION.md) for gameplay changes.
- Update user documentation when installation, compatibility, configuration,
  or visible behavior changes.
- Add a concise entry under `Unreleased` in `CHANGELOG.md` for user-visible
  changes.
- Do not commit generated JARs, build directories, development worlds, IDE
  state, credentials, private server data, or copied Minecraft source.
- Prefer clear commit messages that describe the outcome.

## Pull requests

Open pull requests against `main` and complete the provided template. Link the
related issue, explain how the change was verified, and call out effects on
clients, dedicated servers, saved player data, configuration, and other mods.

Before submitting:

1. Run `./gradlew build --warning-mode fail`.
2. Run `python3 scripts/smoke_test_server.py` when startup, mixins, dependencies,
   or server behavior may be affected.
3. Exercise the relevant manual death and respawn cases.
4. Review `git diff` for unrelated changes and generated files.
5. Confirm that documentation and `CHANGELOG.md` are current.

Maintainers may request a smaller scope, additional tests, or design discussion
before merging.

## Licensing

The project code and original documentation are licensed under
[Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International](LICENSE)
(CC BY-NC-SA 4.0). Unless a file states otherwise, submitting a contribution
means you have the right to provide it and agree to offer it under those same
terms.

Releases up to and including 1.1.0+26.2 were published under CC0 1.0 Universal.
That dedication is irrevocable and continues to apply to those versions.

The [Code of Conduct](CODE_OF_CONDUCT.md) contains adapted text under the
separate license stated in that file.
