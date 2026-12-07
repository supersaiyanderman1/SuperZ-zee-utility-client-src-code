# Third-party notices

The main SuperZ client (`common/`, `versions/`, `gradle/`) is MIT licensed — see [LICENSE](LICENSE).

## OpenMio combat bridge

`bridge/openmio/` is a separate, reflection-only compatibility mod that drives
OpenMio 1.21.1 combat modules from SuperZ toggles. It is licensed **GPL-3.0**
because it is derived from / intended to interoperate with OpenMio (GPL-3.0),
as declared in `bridge/openmio/resources/fabric.mod.json`.

The MIT license does not apply to that subdirectory. If you redistribute the
bridge, comply with GPL-3.0 for that component.

## Meteor Client bridge

`common/src/main/java/dev/superz/bridge/` uses Meteor Client's module API at
compile time only (optional `-PmeteorJar` / `-PorbitJar` properties). No Meteor
code is vendored in this repository. Meteor Client is MIT licensed; Orbit is
MIT licensed.

## Minecraft / Fabric

SuperZ is a Fabric mod for Minecraft and is not affiliated with Mojang or
Microsoft. Minecraft is © Mojang; the Fabric toolchain and API are licensed
under Apache-2.0 / MIT by the FabricMC project.
