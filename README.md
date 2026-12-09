# BedVisuals 1.0.0 (Minecraft 1.8.9)

Forked from **FrostVisuals 4.0.2** and re-engineered from the ground up as a **100% legit BedWars & Minigames PvP client** for **Minecraft 1.8.9 (Forge + Mixin)**.

## Quick Start
- **Built mod JAR**: `build/libs/bedvisuals-1.8.9-1.0.0.jar`
- **Installation**: Drop the `.jar` into your Minecraft **1.8.9 Forge** (`11.15.1.2318`) `mods/` folder. Mixin is shaded inside — no extra library mods needed!
- **Rebuild**: Run `build_mod.bat` (or `gradlew.bat build --no-daemon` with JDK 17).
- **Default Controls**:
  - `Right Shift` — Open ClickGUI (`Liquid Bed` / `Sidebar Grid`)
  - `C` — Smooth Zoom (scroll wheel adjusts zoom level)

## Highlights
- **FrostVisuals 4.0.2 Visual DNA on 1.8.9**: Hardware-accelerated **GLSL 120 SDF rounded-rect / gradient / glow shaders** (with GL11 fallback), high-DPI **TrueType Smooth Font** (Latin + Cyrillic, 4 font families), **2 ClickGUI layouts** (`Liquid Bed` & `Sidebar Grid`), **4 HUD Themes** (`Glass`, `Glossy`, `Hard`, `Maximalism`), **10 Theme Presets** (`Crimson Bed`, `Frost Legacy`, `Hypixel Gold`, `Emerald Forge`, `Diamond Rush`, etc.), and a full drag/resize/snap-to-grid/Undo **HUD Editor**.
- **Custom Main Menu**: Animated crimson-obsidian glass title screen with 1-click Quick Play for **Hypixel**, **BlocksMC**, **PikaNetwork**, and **Jartex** (toggleable in `Click GUI`).
- **44 Strictly Legit Modules** across **Visuals (13)**, **Cosmetics (7)**, **HUD (16)**, and **World (8)** — including 1.7 Animations, BedWars Resources counter (your own inventory), BedWars Session tracker, Target HUD, Keystrokes + CPS, Toggle Sprint, Custom Scoreboard, Hit Color, Hurt Cam, Block Overlay, Low Fire, Item Physic, Cape, Halo, China Hat, Jump Circles, Kill Effects, Hit Sound, Zoom, Static FOV, Transparent Chat + AutoGG, and FPS Optimizer.
- **Configs & Share Codes**: Atomic JSON profiles in `.minecraft/config/bedvisuals/`, plus 1-click clipboard `BV1:` share-code export & import.
