# Create: Instrumental

Playable Create-themed instruments for NeoForge 1.21.1. First instrument: the trumpet.

## Building

Needs Java 21. From this folder:

```
gradlew build        # jar ends up in build/libs/
gradlew runClient    # dev client
```

## Testing inside the modpack

1. Add this line to `%USERPROFILE%\.gradle\gradle.properties` (create the file if needed),
   pointing at the modpack instance folder that holds `mods/`, `config/` and `kubejs/`:

   ```
   pack_dir=C:/path/to/Create_ Plane and Simple
   ```

2. `gradlew runClient` now copies the pack's mods, configs and KubeJS scripts into `run/`
   and starts the dev client with the whole pack plus this mod.

## Local-only files (git-ignored)

- `libs/create-1.21.1-6.0.10.jar`: copy it from the pack's `mods/` folder, and
  `libs/ponder-neoforge-1.0.82+mc1.21.1.jar`: extract it from inside the Create jar
  (`META-INF/jarjar/`). Used to compile against Create's and Ponder's APIs.
- `src/main/resources/assets/create_instrumental/sounds/trumpet/*.ogg`: placeholder trumpet
  samples taken from a soundfont whose license is not confirmed, so they are not committed.
  The real recordings will replace them.
