# Contributing to BedVisuals

Contributions, ideas, new cape presets, HUD themes, translations, and bug fixes are always welcome!

## Guidelines
1. **100% Legit Policy**: BedVisuals is strictly a legit visual/HUD/QoL PvP client for Minecraft 1.8.9. Pull requests that introduce unfair gameplay advantages (trajectories, through-wall ESP, combat automation, macros, etc.) will not be accepted.
2. **Java 8 Compatibility**: Keep all source files strictly compatible with Java 8 (no `var`, no `List.of`, no Java 14+ switch expressions).
3. **Clean Mixins**: Prefer Forge events when available; keep Mixins minimal, targeted, and properly mapped for 1.8.9 MCP `stable_22`.

## Local Setup
```bash
git clone https://github.com/1231sdfc/bedvisuals.git
cd bedvisuals
./gradlew build
```

## Ideas Always Welcome
- New procedural cape designs (`CapeModule`)
- Additional BedWars / SkyWars / Duels chat format support in `ServerProfileManager`
- New Kill Effect visual animations (`KillEffectsModule`)
- Localization improvements (`Lang`)
