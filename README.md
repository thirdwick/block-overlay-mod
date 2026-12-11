# BlockOverlay

Client-side Minecraft Forge 1.8.9 block outline mod using OneConfig for settings.

## Features

- Highlights the block currently targeted by the crosshair.
- OneConfig settings for enable/disable, preset or custom outline color, and thickness.
- Custom outline and fill colors use OneConfig's color picker, including its built-in chroma control.
- Choose the vanilla selection bounds, collision shape (including multipart stair shapes), or a full-block outline.
- Optional translucent fill with an independent color and picker-controlled alpha.
- Saves settings immediately to `config\blockoverlay-settings.json` when an option changes.

Open OneConfig with **Right Shift** to change the mod settings.

## Build

Use JDK 17 or newer to build (the mod itself targets Java 8), then run:

```bat
gradlew.bat :1.8.9-forge:build
```

The finished mod jar is produced under `versions\1.8.9-forge\build\libs`.
