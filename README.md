# SuperZ — Beta 0.5 build

**SZ · Dragon Ball themed anarchy client for Minecraft Fabric.**

Fresh, standalone client: no Meteor code, no copied modules. 100 registered modules,
a Dragon Ball theme system, ClickGUI, HUD/arraylist, HUD editor, notifications and
JSON config. Module behaviour is rolled out gradually; this build marks each entry
`LIVE`, `TEST` or `PLANNED` in the GUI and HUD.

## Releases

Prebuilt jars are on the [releases page](https://github.com/supersaiyanderman1/SuperZ-zee-utility-client-src-code/releases),
including `test-1.0` (the Beta 0.5 build for Minecraft 1.21.11).

## Build / install

Requires **JDK 21** (`JAVA_HOME` must point to it; no hardcoded path is committed)
and an internet connection on first build.

```sh
./gradlew clean build                 # Minecraft 1.21.11
```

Output: `build/libs/SuperZ-0.5.0+mc1.21.11.jar`
Copy it into your Fabric `mods/` folder (Fabric Loader 0.18.2+).

Other version targets are configured in `versions/` and documented in `lib/README.md`:

```sh
./gradlew -p versions/v1_21_11 build
```

## Controls

- **Right Shift** — open/close the ClickGUI
- **ClickGUI** — category tabs, live search, module toggles, first-setting ± controls,
  theme / scale / opacity / list / info / **LOW END** buttons, HUD editor and save.
  **Right-click a module** to open its full settings panel (all settings, ± / type
  cycling and a configurable bind). The **SCALE** button scales the whole GUI,
  including text and controls — not just its background panel.
- **ESC** — close GUI, settings panel or HUD editor.

Config is saved to `config/superz.json`.

## Open-source module bridge (Meteor Client)

SuperZ can also plug into an open-source client's module system instead of using
its own GUI. When Meteor Client 1.21.11 is installed, the `meteor` entrypoint in
`fabric.mod.json` loads `dev.superz.bridge.SuperZBridgeAddon`, which registers all
100 SuperZ modules as real Meteor modules (`sz_<id>` names to avoid replacing
Meteor's built-ins). Meteor's ClickGUI, HUD and settings then display/toggle them,
and toggles sync both ways with SuperZ's runtime.

The dependency is **compile-only** and optional, so SuperZ still builds and
runs standalone without Meteor. To compile the bridge, pass your own jars:

```sh
./gradlew build -PmeteorJar=/path/to/meteor-client.jar -PorbitJar=/path/to/orbit.jar
```

The bridge lives in `common/src/main/java/dev/superz/bridge/`.

## OpenMio 1.21.1 combat bridge

A second, independent bridge is in `bridge/openmio/`. It is a tiny reflection-only
Fabric mod that runs on **Minecraft 1.21.1** alongside **OpenMio** (mod id `mio`)
and exposes the 22 SuperZ combat modules through OpenMio's real combat modules:

```sh
./bridge/openmio/build.sh
# output: bridge/openmio/build/libs/SuperZ-OpenMio-Combat-0.5.0.jar
```

Install that jar together with OpenMio 1.21.1. The bridge:
- finds OpenMio's module manager and maps SuperZ combat ids to OpenMio classes
  (AutoCrystal, Aura, BedAura, AnchorAura, Criticals, FeetPlace, AutoArmor, Offhand, etc.),
- brands their ClickGUI descriptions with `SZ | ...` and adds `sz_<id>` aliases,
- polls `config/superz.json` and calls OpenMio's `enable()`/`disable()` on the
  mapped modules, so toggling a SuperZ combat module drives OpenMio's module.

It has no compile-time dependency on Minecraft or OpenMio, so it builds offline
with only Fabric Loader on the classpath. It carries GPL-3.0 attribution because
OpenMio is GPL-3.0.

## Hack GUI (Mio-style) + Themes tab

The ClickGUI now has a **Themes** tab. Choose between:
- `SUPERZ` — the original Dragon Ball panel.
- `HACK` — a dense Mio-client style GUI with a left category sidebar, compact module
  rows, status tags and a search bar.

The Hack GUI is customizable from its **Themes** category: title text, accent colour,
panel colour, opacity, row height, sidebar width, compact mode, category colours and
a reset button. Right Shift opens whichever style is selected. Settings are saved to
`config/superz.json`.

## Low-end / utility mode

Toggle **LOW END** in the ClickGUI or HUD editor. It swaps to the flat `Utility (Low End)`
palette and your previous Dragon Ball theme is restored when you switch it off.

- No decorative animation, gradient stripes, hover blends or alpha glow — flat solid panels.
- No sounds are played by the client in either mode.
- Shader-free rendering: ESP is drawn as flat one-pixel outline boxes with no fill,
  plus optional tracers and name tags (Meteor-style utility look).
- HUD becomes plain text without panels; arraylist is capped at 24 rows.
- ESP targets are snapshotted at 4 Hz and capped at 64 targets / 32 drawn.

## Performance work in this build

- ClickGUI filters its module list only when the category, search text or module
  revision changes instead of every rendered frame.
- HUD text is cached and refreshed at 4 Hz; the enabled-module list is cached and
  re-sorted only when a module toggles.
- `Runtime.tick` uses the manager's cached enabled list rather than scanning all 100 modules.

## What actually works in Beta 0.5

**89 of 100 modules are active**; 11 remain `PLANNED` because they need packet-level
mixins or external libraries (Xray, chams-style world rendering, capes, DiscordRPC,
PingSpoof, Blink, XCarry, ChatSuffix, AutoReconnect, PacketLogger, AspectRatio).

- **Combat (21/22):** aura/attack routines, crystal targeting, critical particles,
  armor/totem/offhand swapping, block placement traps, bow/EXP spam, reach, hitboxes.
- **Movement (21/21):** flight, boat fly, strafe, speed, step, reverse step, velocity,
  no-slow, sprint, Jesus, elytra, packet fly, phase/clip, scaffold, safe walk,
  long/high jump, fast fall, inventory move, anti-levitation.
- **Render (10/23):** ESP, name tags, tracers, hole ESP, search, fullbright, zoom,
  trails, particles, freecam (camera override).
- **Player (15/16):** auto-mine/fast-break/fast-place, multi-task, no-fall,
  anti-hunger, auto-eat, replenish, auto-tool, chest stealer, inventory cleaner,
  auto-respawn, auto-log, middle-click, anti-aim.
- **Misc (7/18):** ClickGUI, HUD editor, colors, notifications, anti-AFK, spammer, timer.

`TEST` modules (e.g. phase/clip, freecam, packet fly, anti-aim) are simplified
approximations: the Beta 0.5 build deliberately avoids packet-level tricks and mixins
so it stays stable and easy to audit. Server anti-cheat will not treat these as
bypass modules. The 11 `PLANNED` entries (Xray, capes, DiscordRPC, Blink,
XCarry, packet logger, etc.) remain toggleable and persisted for GUI testing.

## Module catalogue (100)

**Combat (22):** AutoCrystal, LegacyCrystal, AnchorAura, BedAura, Aura (KillAura/Mace),
Criticals, FeetPlace (Surround), AutoArmor, AutoTotem, Offhand, HoleFill, SelfTrap,
AutoTrap, AutoWeb, Burrow, PistonCrystal, BowSpam, AutoEXP, Quiver, Trigger, Reach, Hitboxes.

**Movement (21):** BoatFly, Fly, Strafe (Safe/Strict), Speed, Step, ReverseStep, Velocity,
NoSlow, Sprint, Jesus, ElytraFly, PacketFly, Phase, Clip, Scaffold, SafeWalk, LongJump,
HighJump, FastFall, InventoryMove, AntiLevitation.

**Render & Visuals (23):** ESP (players/storage/spawners), NameTags, HoleESP, Tracers,
Chams, Fullbright, NoRender, Freecam, FreeLook, ViewModel, HandAnimations, BlockHighlight,
BreakESP (CityESP), CrystalChams, PopChams, Trajectories, Search, Xray, Ambience,
AspectRatio, Zoom, Trails, Particles.

**Player & Building (16):** AutoMine (SpeedMine/PacketMine), FastPlace, FastBreak,
MultiTask, NoFall, AntiHunger, AutoEat, Replenish, AutoTool, ChestStealer,
InventoryCleaner, AutoRespawn, AutoLog, FakePlayer, MiddleClick, AntiAim.

**Misc, Exploits & Client (18):** ClickGUI, HudEditor, Colors, Notifications, Capes,
DiscordRPC, PingSpoof, Timer, Blink, XCarry, PortalGodMode, AntiAFK, Spammer,
ChatSuffix, VisualRange, SoundEffects, AutoReconnect, PacketLogger.

## Themes

Super Saiyan · Super Saiyan Blue · Ultra Instinct · Kaioken · Scouter · Destroyer.
The `SZ` sigil and Dragon Ball palettes are drawn in the GUI/HUD with no texture assets.

## Layout

```text
common/src/main/java/dev/superz   shared client source
common/src/main/resources         fabric.mod.json + lang
gradle/shared.gradle              shared build logic for all versions
versions/<id>/                    per-version build, properties, libs.versions.toml
lib/versions.json                 version manifest (1.21.11 → 26.3)
```

## License

- Main client: **MIT** — see [LICENSE](LICENSE).
- OpenMio combat bridge (`bridge/openmio/`): **GPL-3.0** — see [NOTICE.md](NOTICE.md).
- Contributions welcome — see [CONTRIBUTING.md](CONTRIBUTING.md).

> Only use this on servers that explicitly allow client modifications.
