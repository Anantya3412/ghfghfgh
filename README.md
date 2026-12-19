# ArmourHud+

Standalone client-side Fabric mod source for Minecraft 1.21.11 / Java 21.

## Build

Run `gradle build` or push this project to GitHub. The workflow in `.github/workflows/build.yml` builds the mod and uploads the JAR as an artifact.

## Controls

- `O`: Toggle the HUD.

The project does not depend on uku's Armor HUD, ukulib, or Armor HUD Numbers. It uses Fabric API and vanilla item/slot rendering. The current implementation is a clean standalone recreation of the armor-slot HUD with numerical remaining durability; it is not a binary merge of the reference mods.
