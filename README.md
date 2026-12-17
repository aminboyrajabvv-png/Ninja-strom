# Ultra Ninja Storm 3D

Native Android 3D cel-shaded anime shinobi fighting game built with Kotlin, Jetpack Compose, OpenGL ES 2.0/3.0, procedural PCM audio synthesis, and offline Wi-Fi Hotspot LAN multiplayer.

## Implemented Features
- **3D Cel-Shaded Anime Engine (`game/engine3d/`)**: Custom GLSL toon shader with 3-band lighting, rim glow, anime ink outlines, articulated 3D shinobi rigs, 8 distinct arenas, destructible pillars/crates/training posts, and ground craters.
- **24-Character Roster (`game/data/ShinobiCatalog.kt`)**: 7 apprentice starters (Naruto, Sasuke, Sakura, Hinata, Kiba, Shikamaru, Choji) + 17 unlockable legendary shinobi, each with independent Lv.1–100 XP progression, progressive Jutsu tree, Ultimate Jutsu cinematic, and 4 Skins.
- **Game Modes**: Story Intro Cinematic, Free-Roam 3D Konoha Hub, Rank Mode (15 progressive stages), Classic Mode, Training Mode (configurable dummy AI + practice checklist), and Offline Wi-Fi LAN Multiplayer (NSD + UDP discovery + TCP host-authoritative sync).
- **Shop, Missions & Save (`game/storage/`)**: 8 weapons, skins, Daily/General/Achievement missions, versioned JSON autosave + backup slot + JSON export/import, and O'zbekcha / Русский / English localization.

## Build APK Locally or via GitHub Actions
```bash
./gradlew :app:assembleDebug
```
The GitHub Actions workflow in `.github/workflows/android-build.yml` automatically builds and uploads `ultra-ninja-storm-debug-apk`.
