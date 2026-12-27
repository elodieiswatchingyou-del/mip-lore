# MiP-Lore

Paper plugin for Minecraft 1.21.1 / Java 21. Plays in-game dialogue and archived lore documents for the MiP map.

## Commands

- `/mipplay mayor` — play the mayor / company representative conversation.
- `/mipplay paradise` — play the Project Paradise internal archive.
- `/mipplay stop` — stop the current playback.
- `/mipplay reload` — reload `config.yml` (requires `miplore.admin`, default: OP).

Playback is visible to all players in the same world within `broadcast-distance` blocks of the player who starts it (default: 100). The audience is checked for every line, so players entering or leaving the area during playback are handled automatically.

## Editing playback

All dialogue and document content is stored in `src/main/resources/config.yml`.

Each entry supports:

- `type`: `dialogue`, `title`, `meta`, `section`, `emphasis`, `body`, or `noise`.
- `speaker`: dialogue speaker name.
- `text`: content to display.
- `delay`: ticks to wait after this entry (20 ticks = 1 second).

## Build

Requires Java 21 and Gradle 8.10.2 or newer.

```bash
gradle build
```

The plugin JAR is generated in `build/libs/`. GitHub Actions also builds the JAR and uploads it as a workflow artifact.
