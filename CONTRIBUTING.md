# Contributing to SuperZ

Thanks for helping cook. 🍳

## Setup

- Install **JDK 21** (JDK 25 for the 26.x version targets).
- Set `JAVA_HOME` to that JDK. No machine-specific path is committed.
- Build from the repository root:

```sh
./gradlew clean build
```

Output: `build/libs/SuperZ-<version>+mc<minecraft-version>.jar`.

Optional: to compile the Meteor Client bridge, supply the jars yourself:

```sh
./gradlew build -PmeteorJar=/path/to/meteor-client.jar -PorbitJar=/path/to/orbit.jar
```

The OpenMio bridge is built separately:

```sh
./bridge/openmio/build.sh
```

## Where things live

- `common/src/main/java/dev/superz/` — shared client source
- `common/src/main/resources/` — `fabric.mod.json`, language file
- `common/src/main/java/dev/superz/core/Catalog.java` — the 100-module registry
- `common/src/main/java/dev/superz/core/FeatureRuntime.java` — module behaviour
- `gradle/shared.gradle` — shared build logic
- `versions/<id>/` — per-version build configuration
- `lib/versions.json` — version manifest

`LIVE` = finished, `TEST` = simplified working behaviour, `PLANNED` = registered
and toggleable but not yet implemented. Keep that distinction honest when adding
modules.

## Guidelines

- Keep changes focused; mention which module / GUI area they affect.
- Prefer the existing style: flat rendering via `DrawContext`, no texture assets,
  no packet-level tricks in this build, and no copied third-party source.
- Update `README.md` when behaviour or build steps change.
- Do not commit generated files: `build/`, `.gradle/`, `.localrepo/` are ignored.
- Never commit local absolute paths, tokens, or personal config.

## License

By contributing you agree that your contributions are MIT licensed, except for
changes to `bridge/openmio/`, which are GPL-3.0 (see `NOTICE.md`).
