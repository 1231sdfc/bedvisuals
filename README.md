<div align="center">

# BedVisuals

**100% Legit BedWars & Minigames PvP Visual Client for Minecraft 1.8.9**  
*Forked from **FrostVisuals 4.0.2** — re-engineered with GLSL 120 SDF Liquid Glass UI, 44 legit modules, and zero bloat.*

[![Minecraft](https://img.shields.io/badge/Minecraft-1.8.9-FF3B5C?style=for-the-badge&logo=minecraft&logoColor=white)](https://github.com/1231sdfc/bedvisuals/releases/latest)
[![Loader](https://img.shields.io/badge/Forge-11.15.1.2318%20%2B%20Mixin-FF8A5B?style=for-the-badge)](https://github.com/1231sdfc/bedvisuals/releases/latest)
[![Modules](https://img.shields.io/badge/Modules-44%20Legit-2EE68B?style=for-the-badge)](#module-catalog-44-legit-modules)
[![Build](https://img.shields.io/github/actions/workflow/status/1231sdfc/bedvisuals/build.yml?style=for-the-badge&label=CI%20Build)](https://github.com/1231sdfc/bedvisuals/actions)
[![Downloads](https://img.shields.io/github/downloads/1231sdfc/bedvisuals/total?style=for-the-badge&color=45D0FF)](https://github.com/1231sdfc/bedvisuals/releases)
[![License](https://img.shields.io/badge/License-GPL--3.0-A65EFF?style=for-the-badge)](LICENSE)

<h3>
  <a href="https://github.com/1231sdfc/bedvisuals/releases/latest">Download Latest Release (v1.0.0)</a>
  &nbsp;·&nbsp;
  <a href="#installation">Installation</a>
  &nbsp;·&nbsp;
  <a href="#module-catalog-44-legit-modules">All 44 Modules</a>
  &nbsp;·&nbsp;
  <a href="#-описание-на-русском">Русский</a>
</h3>

</div>

---

## Why BedVisuals?

Most 1.8.9 PvP clients force you into closed-source, heavy third-party launchers — or look stuck in 2015.  
**BedVisuals** brings a modern **Liquid Glass** aesthetic and **44 strictly legit BedWars PvP modules** into a single lightweight **Forge 1.8.9** `.jar` with **100% open source code**:

- **Zero Launcher Needed** — Drop one `.jar` into your Forge 1.8.9 `mods/` folder. Mixin is shaded inside automatically.
- **100% Legit & Server-Safe** — Designed specifically for **Hypixel**, **BlocksMC**, **PikaNetwork**, and **Jartex**. Zero cheats, zero trajectories, zero through-wall ESP, zero macros.
- **Hardware-Accelerated GLSL 120 SDF UI** — Razor-sharp anti-aliased rounded glass cards, smooth gradients, soft drop-glows, and automatic GL11 fallback for older GPUs.
- **TrueType Smooth Font Engine** — Crisp anti-aliased **Latin + Cyrillic** text across 4 live-switchable font families (`Modern`, `Geometric`, `Mono`, `Bold`) with instant **English / Русский** UI toggle.
- **2 ClickGUI Layouts + 4 HUD Themes** — Switch live between **Liquid Bed** (3-column FrostVisuals glass layout with 3D player preview) and **Sidebar Grid**, plus `Glass`, `Glossy`, `Hard`, and `Maximalism` HUD styles.
- **Built-In BedWars Tools** — Live **BedWars Resources HUD** (counts Iron, Gold, Diamonds, Emeralds, Wool, Fireballs, Pearls & Gapples in *your own* inventory with real 1.8.9 icons), **BedWars Session Tracker**, **1.7 Animations**, **Custom Main Menu** with 1-click Quick Play, and **Shareable `BV1:` Config Codes**.
- **100% Open Source & Verifiable** — Every single class is right here in this repo, and CI builds the mod transparently via GitHub Actions. You can also build it yourself locally in seconds.

---

## Quick Controls

| Key | Action |
| :--- | :--- |
| **`Right Shift`** | Open / Close ClickGUI (`Liquid Bed` or `Sidebar Grid`) |
| **`C`** *(hold)* | Smooth OptiFine-style Zoom (`Scroll Wheel` adjusts zoom level) |
| **`Right Click`** *(on module card)* | Quick toggle module on/off |
| **`Ctrl + Z`** *(in HUD Editor)* | Undo last HUD move or resize |

---

## Visual Themes & Customization

### 10 Signature Color Presets (+ Dual Custom Hue Sliders)
| Preset | Palette Vibe | Preset | Palette Vibe |
| :--- | :--- | :--- | :--- |
| **Crimson Bed** *(default)* | Ruby red → warm coral | **Obsidian Violet** | Deep neon purple → magenta |
| **Frost Legacy** | Original FrostVisuals cyan → violet | **Sakura PvP** | Soft sakura pink → blush |
| **Hypixel Gold** | BedWars prestige gold → amber | **Lunar Slate** | Clean silver-ice minimalism |
| **Emerald Forge** | Generator emerald → teal | **Inferno** | Fireball orange → flame gold |
| **Diamond Rush** | Icy sky blue → cobalt | **Aqua Mint** | Crisp mint → ocean blue |

- **4 Theme Animation Modes**: `Static`, `Wave`, `Breathing`, `Rainbow`
- **4 HUD Card Styles**: `Glass`, `Glossy`, `Hard`, `Maximalism`
- **Full HUD Editor**: Drag-and-drop every HUD element, scale smoothly via corner handle, magnetic center & element alignment guides, grid overlay, Undo stack, and per-element scale sliders.

---

## Module Catalog (44 Legit Modules)

<details open>
<summary><b>Visuals (13 Modules)</b> — Classic 1.8.9 PvP polish & clarity</summary>

| Module | Description |
| :--- | :--- |
| **Click GUI** | Smooth SDF mode, TrueType font family (`Modern`/`Geometric`/`Mono`/`Bold`), Font Size, GUI Scale, Corner Radius, Glass Opacity, 4 HUD Themes, 2 GUI Layouts, EN/RU Language, Custom Main Menu toggle |
| **1.7 Animations** | Classic 1.7 blockhitting swing, eat/drink animation, bow & rod posture, 1.7 armor hurt flash, smooth sneak |
| **Custom Hand** | First-person held item X/Y/Z offset, item scale & swing speed |
| **Hit Color** | Custom entity damage tint color, opacity & theme sync |
| **Hurt Cam** | Reduce or completely disable screen shake when taking damage (0%–100%) |
| **Block Overlay** | Customizable outline width, translucent block fill & theme sync for targeted blocks |
| **Hitbox Customizer** | Enhances vanilla `F3+B` hitboxes with custom color, line width, eye-line & look-vector toggles |
| **Full Bright** | Clean gamma boost for dark maps & caves (automatically restores original gamma on disable) |
| **Low Fire** | Lower first-person fire height & opacity so fireballs never block your screen |
| **Name Tags** | Show your own nametag in F5, clean readability & text shadow options |
| **Motion Blur** | Lightweight OpenGL accumulation motion blur with configurable strength |
| **Aspect Ratio** | Custom stretched PvP aspect ratio inside the game |
| **Kill Effects** | Client-side celebratory effects on kills, final kills & bed breaks (`Crimson Burst`, `Lightning`, `Frost Shatter`, `Confetti`, `Soul Rise`) |

</details>

<details>
<summary><b>Cosmetics (7 Modules)</b> — Pure client-side visual flair</summary>

| Module | Description |
| :--- | :--- |
| **Cape** | Procedural HD animated client cape on your player (`Crimson Bed`, `Frost Legacy`, `Hypixel Gold`, `Emerald Forge`, `Obsidian`, `Theme Sync`) |
| **Halo** | Glowing floating 3D ring above your head in 3rd-person |
| **China Hat** | Stylized translucent glowing cone hat in 3rd-person |
| **Jump Circles** | Soft glowing expanding rings beneath your feet on every jump |
| **Hit Particles** | Crisp client-side spark burst on melee hits |
| **Trails** | Smooth glowing ribbon trail behind you in 3rd-person |
| **Item Physic** | Flat realistic rotating dropped items — Iron, Gold, Diamonds & Emeralds look crisp on BedWars generators |

</details>

<details>
<summary><b>HUD (16 Modules)</b> — Draggable, scalable & theme-synced overlays</summary>

| Module | Description |
| :--- | :--- |
| **Watermark** | Signature `Dynamic Island`, `Pill`, or `Minimal` bar with `BEDVISUALS`, FPS, Ping & Server brand |
| **Keystrokes** | Animated WASD + Space + LMB/RMB tiles with real-time CPS |
| **BedWars Resources** | Live counter of Iron, Gold, Diamonds, Emeralds, Wool, Fireballs, Pearls & Gapples in *your own* inventory with real 1.8.9 item icons |
| **BedWars Session** | Tracks Kills, Final Kills, Beds Broken, Wins, Winstreak & Session Timer from public chat |
| **Target HUD** | Legit melee target card showing player face, name, smooth health bar & hurt pulse |
| **Toggle Sprint** | Legit auto-sprint toggle with customizable HUD badge |
| **Combo & Reach** | Classic legit hit combo counter & last melee hit distance in blocks |
| **Scoreboard** | Draggable glass sidebar scoreboard with **Hide Red Numbers** toggle |
| **Armor HUD** | Equipped armor icons with color-coded durability bars |
| **Potion HUD** | Active potion effects (`Speed`, `Jump Boost`, `Invisibility`, `Haste`) with duration timers |
| **Crosshair** | Custom PvP crosshair (`Cross`, `Dot`, `Circle`, `Plus`) with dynamic spread, gap, outline & color |
| **CPS Counter** | Dedicated real-time `LMB | RMB` CPS pill |
| **FPS & Ping HUD** | Compact FPS + server latency badge |
| **Coords & Direction** | Clean `X Y Z` coordinates + compass heading |
| **Notifications** | Smooth slide-in glass toasts for toggles, config actions, final kills & bed breaks |
| **Hit Sound** | Built-in pure-Java PCM sound synthesizer (`Pop`, `Click`, `Orb`, `Bell`, `Crystal` + Bed Break chime) — zero external audio files needed |

</details>

<details>
<summary><b>World & QoL (8 Modules)</b> — Camera, chat, atmosphere & FPS</summary>

| Module | Description |
| :--- | :--- |
| **Zoom** | Smooth hold-to-zoom camera (`C` key) with scroll-wheel zoom adjustment & smooth mouse |
| **Camera Tweaks** | **Static FOV** (disables speed/sprint FOV distortion) & customizable F5 camera distance |
| **Chat Tweaks** | Transparent chat background, `[HH:mm]` timestamps & legit **AutoGG** for Hypixel/BlocksMC/PikaNetwork/Jartex |
| **Custom Time** | Client-side time lock (`Sunrise`, `Day`, `Sunset`, `Midnight`, `Custom`) + clear weather |
| **Custom Sky** | Tint the sky horizon to match your active theme |
| **Custom Fog** | Disable distance fog for crystal-clear BedWars island visibility, or apply custom fog tint |
| **No Render** | Hide distracting overlays (pumpkin blur, vignette, portal wobble) |
| **Optimizer** | Unfocused window FPS limiter + one-click JVM Memory GC cleanup |

</details>

---

## Config Profiles & Share Codes (`BV1:`)

- Profiles are saved atomically as readable JSON in `.minecraft/config/bedvisuals/`.
- Open **ClickGUI → Configs** to create, load, save, or delete profiles.
- Click **`Copy Code`** to export your entire setup (modules, settings, HUD positions, and theme) as a compact `BV1:...` string — share it with friends or in Discord, and anyone can import it in 1 click via **`Import Code`**.

---

## Installation

### Requirements
- **Minecraft 1.8.9**
- **Minecraft Forge `1.8.9-11.15.1.2318`** (Java 8)

### Steps
1. Download `bedvisuals-1.8.9-1.0.0.jar` from the [Latest Release](https://github.com/1231sdfc/bedvisuals/releases/latest).
2. Place the `.jar` file into your `.minecraft/mods/` directory (works in Official Launcher, Prism Launcher, MultiMC, Legacy Launcher, TLauncher, etc.).
3. Launch Minecraft **1.8.9 Forge**.
4. Press **`Right Shift`** in-game (or click **`ClickGUI`** right on the custom BedVisuals Main Menu!).

---

## Building from Source

Anyone can inspect and compile the exact `.jar` locally:

```bash
git clone https://github.com/1231sdfc/bedvisuals.git
cd bedvisuals
# On Windows (requires JDK 17 for Gradle; JDK 8 toolchain is auto-provisioned via Foojay):
./gradlew build
```

The final remapped mod JAR (with SpongePowered Mixin shaded inside) will be generated at:
```
build/libs/bedvisuals-1.8.9-1.0.0.jar
```

---

## Server Safety & FAQ

**Is BedVisuals allowed on Hypixel / BlocksMC / PikaNetwork / Jartex?**  
BedVisuals is built as a **strictly legit visual & HUD PvP client** (Lunar / Feather / Badlion category). It does **not** include combat automation, macros, projectile trajectories, minimaps/radars, or through-wall ESP. As with any third-party Minecraft modification, use at your own discretion according to each server's rules.

**Is this safe / open source? Can I fork BedVisuals?**  
Yes! BedVisuals is licensed under the **[GNU General Public License v3.0 (GPL-3.0)](LICENSE)**. You are free to fork, modify, and redistribute it — **on the strict condition that any distributed fork or build must also remain open source under GPL-3.0** with its full corresponding source code publicly available (closed-source or obfuscated redistributions are not permitted).

---

## 🇷🇺 Описание на русском

**BedVisuals** — лёгкий **100% легитный PvP-клиент для BedWars и мини-игр** на **Minecraft 1.8.9 (Forge + Mixin)**, созданный как форк **FrostVisuals 4.0.2** и заточенный под **Hypixel, BlocksMC, PikaNetwork и Jartex**.

### Главные особенности
- **Один `.jar` без тяжёлых лаунчеров** — просто закинь `bedvisuals-1.8.9-1.0.0.jar` в папку `mods` на Forge 1.8.9 (Mixin уже встроен внутрь).
- **Современный Liquid Glass дизайн** — настоящие GLSL 120 SDF-шейдеры для плавных скруглений, градиентов и свечения, плавные TrueType-шрифты с поддержкой русского и английского, 2 стиля меню (`Liquid Bed` и `Sidebar Grid`), 4 темы HUD и 10 цветовых пресетов (`Crimson Bed`, `Frost Legacy` и др.).
- **44 строго легитных модуля** — `1.7 Animations`, `BedWars Resources` (живой счётчик твоего железа/золота/алмазов/изумрудов/шерсти/фаерболов в инвентаре), `BedWars Session`, `Keystrokes + CPS`, `Target HUD`, `Toggle Sprint`, `Combo & Reach`, стеклянный перетаскиваемый `Scoreboard`, `Hit Color`, `Hurt Cam`, `Low Fire`, `Block Overlay`, `Item Physic`, процедурные HD-плащи (`Cape`), `Kill Effects`, `Zoom` (`C`), `Static FOV`, `Chat Tweaks + AutoGG` и `Optimizer`.
- **Кастомное главное меню** с быстрым входом в 1 клик на Hypixel, BlocksMC, PikaNetwork и Jartex (отключается в модуле `Click GUI`).
- **Обмен конфигами** — копируй и делись всей настройкой одной строкой `BV1:...` во вкладке `Конфиги`.
- **Лицензия GNU GPL v3.0** — полностью открытый исходный код: любой может форкать и выкладывать свои версии клиента **только при условии открытого исходного кода** под той же лицензией GPL-3.0 (закрытые и обфусцированные сборки запрещены).

### Установка
1. Установи **Minecraft Forge 1.8.9** (`11.15.1.2318`).
2. Скачай `bedvisuals-1.8.9-1.0.0.jar` со страницы [Релизов](https://github.com/1231sdfc/bedvisuals/releases/latest) и положи в `.minecraft/mods/`.
3. Запусти игру и нажми **`Right Shift`** для открытия меню.

---

<div align="center">
  <sub>Made for the 1.8.9 BedWars community · Forked from FrostVisuals 4.0.2</sub>
</div>
