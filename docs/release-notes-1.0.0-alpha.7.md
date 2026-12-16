# XOOPS Support 1.0.0 Alpha 7

Alpha 7 adds two inspections for legacy XOOPS modules, bringing the total to 54.
Use **Inspect Code** on a module to preview changes in batches, or **Alt+Enter** to fix one finding.

## Install or upgrade

1. In PhpStorm 2024.3 or later, open **Settings → Plugins → ⚙ → Install Plugin from Disk…**.
2. Select `xoops-support-1.0.0-alpha.7.zip` without extracting it. Restart if prompted.
3. Confirm version `1.0.0-alpha.7` under **Installed**. For a standalone module, check the target
   core version under **Settings → Languages & Frameworks → XOOPS Support** before applying fixes.

## What to try

- **Rename handlers and their uses.** For variables assigned from `xoops_getHandler()`, review
  the references PhpStorm will rename. For example, renaming `$member_handler` to `$memberHandler`
  also updates `$member_handler->getGroups()` in the same scope.
- **Modernize module files.** Review relative includes, header and footer paths, database
  constructor types, template selection and the standard XOOPS copyright and GPL notice.
  The action that adds `declare(strict_types=1)` is separate.
- **Check database changes.** Preview extracted queries and result guards for nested fetches.
  The target core determines whether fixes can use `isResultSet()` and `exec()`.
  The InnoDB fix edits installer SQL and leaves existing database tables untouched.
- **Migrate core calls.** Review sanitizer replacements and module options that can use a local
  helper. The cache-time fix preserves the behavior of disabling caching for zero or negative values.
- **Clean up request and file handling.** Convert supported numeric request IDs, remove redundant
  `isset($_GET)` or `isset($_POST)` wrappers and guard standalone `unlink()` calls with `is_file()`.

## Review before applying in bulk

The **Optional HTML output and native escaping migration** inspection is off by default.
Enable it under **Settings → Editor → Inspections → XOOPS** and check rendered pages after
changing escaping or HTML void tags. Escaping uses the site character set and preserves XOOPS
entity handling. Invalid byte sequences become replacement characters.

Bare `../` paths stay relative to the working directory. The path fix simplifies parent paths
already based on `__DIR__`. Review installer tables that specify `KEY_BLOCK_SIZE` manually.

The `XoopsObjectTree` conversion covers a single ordered `makeMySelBox()` dropdown inside a function.
The installer schema must confirm integer keys. Review shared trees manually. Check the
generated markup and migrate path and child lookups manually. Review constructor callers before
accepting a database type. If `xoops_getModuleOption()` omitted the directory, use the separate
current-module action only when that module owns the setting.
