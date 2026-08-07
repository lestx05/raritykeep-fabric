# Release Process

This checklist is for project maintainers. It keeps the source version, Git
tag, release notes, JAR, and checksum aligned.

## 1. Prepare the release

1. Choose a new version that has never been published.
2. Set `mod_version` in `gradle.properties`.
3. Move the relevant `Unreleased` entries in `CHANGELOG.md` into a dated
   version heading and update its comparison links.
4. Confirm the README compatibility table and dependency versions.
5. Review `fabric.mod.json`, including the mod ID, environment, license,
   contact links, Minecraft version, Java version, and dependencies.

Never reuse a Git tag or GitHub Release version for a different file.

## 2. Verify locally

With Java 25 active, run:

```bash
./gradlew clean build --warning-mode fail
python3 scripts/smoke_test_server.py
```

On Windows:

```powershell
.\gradlew.bat clean build --warning-mode fail
python scripts\smoke_test_server.py
```

Confirm that:

- the build and dedicated-server bootstrap test pass;
- the runtime and sources JARs contain the CC BY-NC-SA 4.0 license text;
- the runtime JAR contains the expected `fabric.mod.json`;
- the death and respawn matrix in `docs/CONFIGURATION.md` has been checked when
  gameplay behavior changed;
- no generated output or local configuration has been staged; and
- `git diff --check` reports no whitespace errors.

## 3. Publish on GitHub

1. Merge the prepared pull request into `main`.
2. Wait for the `build` workflow on `main` to pass.
3. Create and push an annotated `v<version>` tag that points to the verified
   commit. The tag without its leading `v` must exactly equal `mod_version`.
4. Wait for the `release` workflow to build and publish the GitHub Release.
5. Verify that the release contains the runtime JAR and `SHA256SUMS.txt`, that
   its notes match the changelog, and that the checksum matches a fresh
   download.

Example:

```bash
git tag -a v1.1.0+26.2 -m "Rarity Keep v1.1.0+26.2"
git push origin v1.1.0+26.2
```

The release workflow is the source of truth for release assets. Do not replace
an existing version with a locally modified JAR.

## 4. Post-release checks

- Install the downloaded runtime JAR in a clean Minecraft profile.
- Start a dedicated server with the downloaded file.
- Verify the GitHub Release, build badge, latest-release badge, checksum, and
  issue chooser.
- Confirm the repository description, homepage, topics, and supported-version
  documentation.
- Open a follow-up issue for anything deliberately deferred.
