# Contributing to Quick Resource Pack

Developer notes: building, testing and releasing this branch.

## Development Setup (Fedora/Linux)

`main` is the 2.x line: one codebase that builds for Minecraft 26.1, 26.1.1,
26.1.2, 26.2, 26.3 and 26.4 with Java 25. The 1.x releases live on their own
branches: `mc/1.21` (maintenance for 1.21.x), `mc/26.1` and `mc/26.2`.

- Java 25 for active development on Minecraft 26.4 (`./gw25`)
- Java 21 only for the 1.21.x maintenance line (`./gw21`)

### 1) Install both JDKs

```bash
sudo dnf install java-21-openjdk-devel java-25-openjdk-devel
```

### 2) Use project wrappers

Run Gradle through the provided wrappers:

```bash
./gw25 tasks --all
./gw25 runClient
./gw25 build
./gw25 check   # unit tests + core purity
```

`gw25` forces Gradle to run on Java 25, regardless of your system default Java.

For maintenance work on the 1.21.x line:

```bash
./gw21 --version
```

### 3) Optional custom JDK paths

If your JDKs are not in standard Fedora paths, set:

- `JAVA21_HOME`
- `JAVA25_HOME`

The wrappers automatically use these variables when present.

### 3b) Tests

```bash
./gw25 check   # JUnit unit tests (src/test) + checkCorePurity
```

Game-free logic lives in `com.emqnuele.quickresourcepack.core` and must not
import `net.minecraft` / `com.mojang` — `checkCorePurity` fails the build if it
does. CI (`.github/workflows/build-26.yml`) runs `check`, builds the jars and
compiles against every 26.x target.

### 4) Verify compatibility across 1.21.x (maintenance line only)

Run the compatibility checker script:

```bash
./scripts/check-compat-1.21.sh
```

What it does for each stable `1.21.x` release:

- Resolves latest Yarn mappings for that patch
- Resolves latest Fabric API build for that patch
- Selects patch-aligned Cloth Config and Mod Menu versions (the 1.x line still uses Cloth Config)
- Runs `clean compileJava` with version overrides via `gw21`
- Writes per-version logs under `compat-logs/`

You can also run a targeted subset while developing:

```bash
./scripts/check-compat-1.21.sh 1.21.4 1.21.11
```

CI is included in `.github/workflows/compat-1-21.yml` (maintenance branches only,
never `main`):

- PR/Push: representative smoke matrix (`1.21.1`, `1.21.4`, `1.21.8`, `1.21.11`)
- Schedule/Manual: full stable `1.21.x` matrix

### 5) Build all Modrinth jars for 1.21.x

Use the release script:

```bash
./scripts/build-release-1.21.sh --base-version 1.1.0
```

This creates one jar per patch under `release/1.21.x/<mc-version>/` and a manifest file:

- `release/1.21.x/modrinth-upload.csv`

Useful options:

```bash
# build only selected targets
./scripts/build-release-1.21.sh --base-version 1.1.0 1.21.8 1.21.11

# include sources jars too
./scripts/build-release-1.21.sh --base-version 1.1.0 --include-sources

# preview commands without building
./scripts/build-release-1.21.sh --base-version 1.1.0 --dry-run
```

### 6) Publish versions to Modrinth via API

After generating jars (`release/1.21.x/...`), publish with:

```bash
export MODRINTH_TOKEN="your_modrinth_api_token"
./scripts/publish_modrinth_releases.py \
    --project quick-resource-pack \
    --manifest release/1.21.x/modrinth-upload.csv \
    --notes MODRINTH_RELEASE_1.1.0.md
```

Useful options:

```bash
# dry-run without uploading
./scripts/publish_modrinth_releases.py --project quick-resource-pack --dry-run

# upload only one patch build
./scripts/publish_modrinth_releases.py --project quick-resource-pack --only 1.21.11

# skip default dependencies if needed
./scripts/publish_modrinth_releases.py --project quick-resource-pack --no-default-deps
```

### 7) Check and build all 26.x releases

Run compatibility checks for the 26.x line:

```bash
./scripts/check-compat-26.sh
```

Build all patch-specific jars for Modrinth:

```bash
./scripts/build-release-26.sh --base-version 2.0.1 26.4
```

This writes artifacts and manifest to:

- `release/26.x/<mc-version>/...`
- `release/26.x/modrinth-upload.csv`

Publish using the wrapper script. It reads the notes from
`MODRINTH_RELEASE_2.0.1.md` (override with `NOTES=...`) and declares Fabric API
as required and Mod Menu as optional:

```bash
export MODRINTH_TOKEN="your_modrinth_api_token"
./scripts/publish-release-26.sh --dry-run
./scripts/publish-release-26.sh --only 26.4 --featured
```

Notes:

- The current stable targets are `26.1`, `26.1.1`, `26.1.2`, `26.2`, `26.3`, `26.4`.
- `26` is treated as an alias to latest known 26.x target (`26.4`) in scripts.
- `gradle.properties` defaults to `26.4`; the release scripts override versions per target.
- 26.4 dropped the mouse position and partial tick from render methods. Screens, list entries, widgets and HUD elements go through `CompatScreen`, `CompatEntry`, `CompatContainerEntry` and `DrawCompat`, so the shared code keeps one signature: override `draw` / `drawBackground` / `drawContent`, never `extractRenderState` directly.
- APIs that differ between minor lines live in `src/compat/<minor>/java` (e.g. `src/compat/26.1`, `src/compat/26.4`). `build.gradle` picks the folder matching `minecraft_version`, so supporting a new minor line means adding a folder there. Mixins that hook code which moved between versions live there too (`src/compat/<minor>/java/.../mixin`), under the same class names listed in `quickresourcepack.mixins.json`.

### 8) Update the Modrinth project page

Everything on the page comes from `docs/modrinth/`:

- `description.md`: the page body. Images point at `media/<file>`.
- `page.json`: title, summary, categories, links and the gallery list.
- `media/`: gallery images and clips (the MP4s are for social posts).

```bash
export MODRINTH_TOKEN="your_modrinth_api_token"
./scripts/publish_modrinth_page.py --dry-run
./scripts/publish_modrinth_page.py
```

The script uploads gallery items that are not on Modrinth yet (matched by
title), swaps each `media/<file>` link for that item's Modrinth image link,
then updates the listing.

