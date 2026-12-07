# SuperZ version library

`versions.json` is the manifest of supported Minecraft targets (1.21.11 → 26.3).

Each `versions/<id>/` folder is a standalone Gradle build with its own
`gradle.properties` and `gradle/libs.versions.toml` version catalog. All of them
compile the same shared Java sources from `common/src/main` through
`gradle/shared.gradle`.

Build a version:

```sh
./gradlew build                       # default: 1.21.11
./gradlew -p versions/v1_21_11 build  # same target, standalone
./gradlew -p versions/v26_3 build     # 26.3 (once deps + adapter are available)
```

## Status

- **1.21.11** — buildable here with the cached Yarn mappings / Fabric modules.
- **26.x** — build configuration is in place, but these targets use Mojang official
  mappings (Yarn is not published for them in the local reference project). The
  shared source is written against Yarn names, so a small name adapter is required
  before those builds compile. They also need JDK 25 and online dependency
  resolution, neither of which is available in this environment.

Fabric API version strings in the 26.x catalogs should be confirmed against
https://meta.fabricmc.net when you build online for the first time.
