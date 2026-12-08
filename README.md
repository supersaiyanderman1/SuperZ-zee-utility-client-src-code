# SuperZ — Beta 0.7 build

**SZ · Dragon Ball themed anarchy client for Minecraft Fabric.**

Fresh, standalone client: no third-party client code, no copied modules. 103 registered modules,
a Dragon Ball theme system, ClickGUI, HUD/arraylist, HUD editor, notifications and
JSON config. Module behaviour is rolled out gradually; `LIVE`, `TEST` and
`PLANNED` statuses are tracked internally and in the catalogue.

## What's new in Beta 0.7

- **Cleaner Hack GUI:** compact 22px rows, slim header, subtle highlights and full
  module names that auto-shrink to fit (no truncation).
- **Custom text:** editable GUI header and footer lines, per-module custom names,
  three configurable HUD text lines with colour, and four font styles
  (Default / Alt / Bold / Small). All editable in the Themes tab / module settings.

## What's new in Beta 0.6

- **Hack GUI rebuilt:** a Meteor/Mio-style column layout (Combat · Player · Movement ·
  Render · World · Misc · Search) with dense module lists, hover highlights and a
  search column. Right-click a module for its full settings.
- **World category added** for world-related modules; new **StorageESP** and
  **BlockESP** (custom block name, colour and 2D/3D rendering).
- **ESP now renders entities only**; containers are handled by StorageESP.
- **Settings panel rebuilt:** grouped sliders with numeric fields, checkboxes,
  dropdowns, text fields, per-setting reset, favourites and a full Bind section with
  "toggle on bind release" and chat feedback. Status tags and inline -/+ controls
  were removed from all module lists.
- **Module bindings work** for every module.
- **ElytraFly:** the settings from the reference screenshot (Vanilla mode, Auto Take
  Off, Fall/Horizontal/Vertical speeds, Acceleration, Stop In Water, No Unloaded
  Chunks, Auto Hover, No Crash, Insta Drop, Inventory and Autopilot sections). No
  input locks you in mid-air; WASD/space/shift move you.
- **Fixes:** Freecam is now spectator-style (camera detaches, player stays put),
  AutoTotem no longer loops in creative, AutoCrystal places crystals, SelfTrap
  surrounds you with obsidian, BoatFly, Offhand, AutoTool, FastPlace (including an
  Interactive-blocks section), procedural Capes and a configurable ChatSuffix.
- Many extra **TEST OPTIONS** were added to module settings; they are placeholders
  with no behaviour until per-module settings are specified.

## Releases

Prebuilt jars are on the [releases page](https://github.com/supersaiyanderman1/SuperZ-zee-utility-client-src-code/releases),
including `test-3.0` (the Beta 0.7 build for Minecraft 1.21.11).

## Build / install

Requires **JDK 21** (`JAVA_HOME` must point to it; no hardcoded path is committed)
and an internet connection on first build.

```sh
./gradlew clean build                 # Minecraft 1.21.11
```

Output: `build/libs/SuperZ-0.7.0+mc1.21.11.jar`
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
  plus optional tracers and name tags (compact utility look).
- HUD becomes plain text without panels; arraylist is capped at 24 rows.
- ESP targets are snapshotted at 4 Hz and capped at 64 targets / 32 drawn.

## Performance work in this build

- ClickGUI filters its module list only when the category, search text or module
  revision changes instead of every rendered frame.
- HUD text is cached and refreshed at 4 Hz; the enabled-module list is cached and
  re-sorted only when a module toggles.
- `Runtime.tick` uses the manager's cached enabled list rather than scanning all 100 modules.

## What actually works in Beta 0.7

**94 of 103 modules are active**; 9 remain `PLANNED` because they need packet-level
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
approximations: the Beta 0.7 build deliberately avoids packet-level tricks and mixins
so it stays stable and easy to audit. Server anti-cheat will not treat these as
bypass modules. The 11 `PLANNED` entries (Xray, capes, DiscordRPC, Blink,
XCarry, packet logger, etc.) remain toggleable and persisted for GUI testing.

## Module catalogue (103)

**Combat (22):** AutoCrystal, LegacyCrystal, AnchorAura, BedAura, Aura (KillAura/Mace),
Criticals, FeetPlace (Surround), AutoArmor, AutoTotem, Offhand, HoleFill, SelfTrap,
AutoTrap, AutoWeb, Burrow, PistonCrystal, BowSpam, AutoEXP, Quiver, Trigger, Reach, Hitboxes.

**Movement (21):** BoatFly, Fly, Strafe (Safe/Strict), Speed, Step, ReverseStep, Velocity,
NoSlow, Sprint, Jesus, ElytraFly, PacketFly, Phase, Clip, Scaffold, SafeWalk, LongJump,
HighJump, FastFall, InventoryMove, AntiLevitation.

**World (11):** Scaffold, AutoMine, FastBreak, HoleESP, Search, Ambience, StorageESP, BlockESP, VisualRange, NoRender, Xray.

**Render & Visuals (21):** ESP (players/storage/spawners), NameTags, HoleESP, Tracers,
Chams, Fullbright, NoRender, Freecam, FreeLook, ViewModel, HandAnimations, BlockHighlight,
BreakESP (CityESP), CrystalChams, PopChams, Trajectories, Search, Xray, Ambience,
AspectRatio, Zoom, Trails, Particles.

**Player & Building (14):** AutoMine (SpeedMine/PacketMine), FastPlace, FastBreak,
MultiTask, NoFall, AntiHunger, AutoEat, Replenish, AutoTool, ChestStealer,
InventoryCleaner, AutoRespawn, AutoLog, FakePlayer, MiddleClick, AntiAim.

**Misc, Exploits & Client (19):** ClickGUI, HudEditor, Colors, Notifications, Capes,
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

## Discord release announcer

The repo includes a small GitHub Action that posts the newest GitHub release
(including the jar download link) to a Discord channel via webhook:

- **Automatic:** whenever a GitHub release is published.
- **On demand:** GitHub → **Actions** → **Discord — latest SuperZ release** → **Run workflow**.

Setup:

1. In Discord: **Server Settings → Integrations → Webhooks → New Webhook**, choose
   the channel, copy the webhook URL.
2. In GitHub: **Settings → Secrets and variables → Actions → New repository secret**
   named `DISCORD_WEBHOOK_URL`, paste the webhook URL.
3. Optional: add a `DISCORD_INVITE` secret to change the invite shown in the embed
   (defaults to https://discord.gg/PEYMHKbZVV).

No webhook URL is stored in the source. Test locally without posting:

```sh
python3 scripts/discord_release.py --dry-run
```

## License

- Main client: **MIT** — see [LICENSE](LICENSE).
- Contributions welcome — see [CONTRIBUTING.md](CONTRIBUTING.md).

> Only use this on servers that explicitly allow client modifications.
