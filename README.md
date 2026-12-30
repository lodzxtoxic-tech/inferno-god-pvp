# INFERNO GOD PvP 0.2.1 (Stage 2) - Minecraft 26.3, Fabric

**Status: source only. NOT compiled and NOT tested in game.**

## Get the JAR (no local build needed)
1. Create a GitHub repository and upload everything in this folder, including `.github`.
2. Actions tab > build > Run workflow.
3. Download the `inferno-god-pvp` artifact. If the build fails, copy the first error.

Local build: Java 25 + Gradle 9.6.0, then `gradle build`; JAR is in `build/libs/`.

## Install
Fabric Loader 0.19.5 + Fabric API for 26.3, put the JAR in `mods/`. Right Shift opens the menu
(rebind in Controls).

## In this stage
FPS/coords/direction, CPS, attack cooldown bar, armor durability, MLG fall stats,
ON/OFF menu, saved config, per-module error isolation.

MLG stats are a heuristic: a fall over 4 blocks counts as a clutch if health did not drop.
Absorption, mid-fall damage or server lag can skew it.

## Added in stage 2
Speed/sprint, block below, Elytra pitch and vertical speed, Mace fall distance, attack
statistics (crosshair on target at click time, NOT server-confirmed hits), weapon switch drill
and centre dot (both OFF by default).

## Not built yet
Arenas, target dummy, hitbox drawing (vanilla F3+B works meanwhile), Spear drills,
inventory tools, HUD editor, search, per-module keybinds, unit tests.
