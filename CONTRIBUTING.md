# Contributing to XOOPS Support

Thanks for helping improve the PhpStorm plugin for XOOPS developers.

**Repository:** [https://github.com/XOOPS/phpstorm-plugin](https://github.com/XOOPS/phpstorm-plugin)

## Development setup

1. **JDK 21+** on `PATH` (or `JAVA_HOME`).
2. Clone [XOOPS/phpstorm-plugin](https://github.com/XOOPS/phpstorm-plugin) and open it as a Gradle project.
3. First build downloads the PhpStorm SDK (can take several minutes):

   ```bash
   ./gradlew buildPlugin
   ```

4. Sandbox IDE:

   ```bash
   ./gradlew runIde
   ```

## Coding notes

- Java 21, package root `org.xoops.support`.
- Keep inspections **fast and heuristic** unless a full PSI analysis is clearly worth it.
- File-level `visitFile` inspections must call `PhpTextUtil.isPrimaryPsiFile` (PHP+HTML dual PSI).
- Quick-fixes compute ranges from the PSI element at apply-time, not frozen offsets.
- Tests are **JUnit 4** (`org.junit.Test`, public classes/methods) via `testFramework(TestFrameworkType.Platform)`. Jupiter will not start the IPG executor.
- Prefer **quick fixes** that are safe and local (single file / small edit).
- Do not hard-code AI vendor names or branding in UI strings.
- Index / PSI access from background threads must use `ReadAction` (see `XoopsProjectService`).

## Before opening a PR

```bash
./gradlew check verifyPlugin buildPlugin
```

CI runs the same command set.

## Version bumps

1. Update `pluginVersion` in `gradle.properties` (this is the single source; do not add `<version>` to `plugin.xml`).
2. Update change-notes in `src/main/resources/META-INF/plugin.xml`.
3. Update `CHANGELOG.md`, the release notes in `docs/` and the ZIP examples in `README.md` and `TUTORIAL.md`.
4. Run `./gradlew check verifyPlugin buildPlugin`. To publish, push a `v` tag matching `pluginVersion`
   to the release repository. The tag triggers the release workflow.

## Reporting issues

Open an issue at [github.com/XOOPS/phpstorm-plugin/issues](https://github.com/XOOPS/phpstorm-plugin/issues).

Include PhpStorm version, plugin version, and a minimal reproduction (path under `modules/` when relevant).
