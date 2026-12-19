# Agent notes

- Verify with `./gradlew build` on Linux/macOS or `gradlew.bat build` on Windows.
- FrontCore Cosmetics compiles against a production-remapped `FrontCore-*-release.jar`, not FrontCore's raw `build/classes` output. The raw classes use FrontCore's Loom/Yarn development mappings and do not match this project's ModDev/Parchment classpath.
- Put matching `FrontCore-*-release.jar` and `BlockFront-*.jar` files in the project-local `libs/` directory. Both are needed for development runs; FrontCore alone is insufficient because it depends on BlockFront. Select the exact files with `frontcore_jar` and `blockfront_jar` in `gradle.properties`; update those properties together when moving to a new BlockFront/FrontCore pair.
