# Level-based modes Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** An optional side-panel toggle that picks each item's mode (Vault or To bank) from the player's real Farming level and follows level-ups, without touching keep amounts or the keep-amounts text.

**Architecture:** A new pure class `LevelModes` maps (item, level) to a mode and overlays those modes on the parsed settings. The plugin applies it in `recompute()` when the toggle is on, so the badges, the Below keep overlay and the panel all see the same modes. The panel gets a checkbox and greys out the mode buttons while it is on.

**Tech Stack:** Java 11, RuneLite client API, Swing, JUnit 4, Gradle.

**Spec:** `docs/superpowers/specs/2026-12-12-level-based-modes-design.md`

## Global Constraints

- Java 11 compatible; no reflection. Build with `JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew build`.
- Config group stays `seedvaultkeeper`; never rename existing keys. The new key is additive.
- The toggle never writes `keepAmounts`. Turning it off must restore exactly the text's modes.
- Toggle is off by default; flipping it shows no dialog.
- If the Farming level is unknown (`<= 0`), the text's modes are used.
- Default modes in `TrackedItem` do not change.
- Tabs for indentation, braces on their own line (match existing code). No em-dashes in comments or docs.
- Only the user can test in game. Never drive RuneScape.

## Review Focus

1. Editing a keep amount while the toggle is on must not save the auto-picked mode into the text (the panel row currently writes `shownMode` back). Expected: only the keep changes, the text's mode stays. Pinned by Task 2's `updateKeep` and Task 3's row change; checked manually in game.
2. Level unknown (fresh account, vault never seen while logged in): toggle on behaves as off. Pinned by `unknownLevelKeepsTextModes`.
3. Turning the toggle off: the input settings map must not be mutated by `apply`. Pinned by `applyDoesNotChangeInput`.
4. Exact band edges (50/51, 56/57, 67/68, 80/81, Teak 54/55). Pinned by the boundary tests in Task 1.
5. A hand-set keep of 0 or a hand-set mode in the text survives a level-up and a toggle off. Pinned by `applyKeepsKeepAmounts` plus the manual check.

---

### Task 1: `LevelModes` rule

**Files:**
- Create: `src/main/java/com/salamaki/seedvaultkeeper/LevelModes.java`
- Test: `src/test/java/com/salamaki/seedvaultkeeper/LevelModesTest.java`

**Interfaces:**
- Produces:
  - `static ItemMode LevelModes.modeFor(TrackedItem item, int farmingLevel)`: the level-picked mode; caller guarantees `farmingLevel > 0`.
  - `static Map<TrackedItem, ItemSetting> LevelModes.apply(Map<TrackedItem, ItemSetting> settings, int farmingLevel)`: a new `EnumMap` with every `TrackedItem`, keep from `settings` (or `new ItemSetting(item.getDefaultMode(), item.defaultKeep())` when absent, matching `WithdrawalCalculator`), mode from `modeFor`. When `farmingLevel <= 0` returns `settings` unchanged. Never mutates `settings`.

The rule (`WITHDRAWABLE` = To bank, `CONTRACT_ONLY` = Vault):

| Item(s) | To bank when |
|---|---|
| Apple, Banana | never |
| Orange | level <= 50 |
| Curry | level <= 67 |
| Pineapple | level >= 51 |
| Papaya | level >= 57 |
| Palm | level >= 68 |
| Dragonfruit | level >= 81 |
| Guam, Marrentill, Tarromin, Harralander | never |
| Ranarr, Toadflax, Irit, Avantoe, Kwuarm, Snapdragon, Cadantine, Lantadyme, Dwarf weed, Torstol | always |
| Teak | level <= 54 |
| Mahogany, Calquat | always |
| Snape grass, Limpwurt, Whiteberry, Potato cactus | always |
| everything else | never |

A `switch` on the item is the expected shape; the plant-level gate stays in `WithdrawalCalculator`, so "always" here does not mean offered before plantable.

- [ ] **Step 1: Write the failing tests** in `LevelModesTest` (JUnit 4, `assertEquals`):
  - `fruitAt50`: at 50, Orange and Curry are `WITHDRAWABLE`; Apple, Banana, Pineapple, Papaya, Palm, Dragonfruit are `CONTRACT_ONLY`.
  - `fruitAt51`: Curry, Pineapple bank; Orange vault.
  - `fruitAt56And57`: Papaya vault at 56, bank at 57; Curry bank at both.
  - `fruitAt67And68`: Curry bank at 67, vault at 68; Palm vault at 67, bank at 68.
  - `fruitAt80And81`: Dragonfruit vault at 80, bank at 81; at 81 Pineapple, Papaya, Palm bank; Curry, Orange, Apple vault.
  - `lowHerbsStayInVault`: Guam, Marrentill, Tarromin, Harralander vault at 1 and 99.
  - `usefulHerbsGoToBank`: all ten from Ranarr to Torstol bank at 45 and 99.
  - `teakSwitchesAt55`: Teak bank at 54, vault at 55; Mahogany and Calquat bank at 99; Celastrus and Redwood vault at 99.
  - `secondariesGoToBank`: Snape grass, Limpwurt, Whiteberry, Potato cactus bank at 99.
  - `othersStayInVault`: Jangerberry, Cactus, Magic, Watermelon, White lily vault at 99.
  - `applyKeepsKeepAmounts`: settings with Apple `WITHDRAWABLE 7` and Palm `CONTRACT_ONLY 0`; `apply(settings, 99)` gives Apple `CONTRACT_ONLY 7`, Palm `WITHDRAWABLE 0`, and has `TrackedItem.values().length` entries.
  - `applyDoesNotChangeInput`: after `apply(settings, 99)`, `settings.get(APPLE)` is still `WITHDRAWABLE 7`.
  - `unknownLevelKeepsTextModes`: `apply(settings, 0)` returns a map equal to `settings`.

- [ ] **Step 2: Run to verify they fail**

Run: `JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew test --tests '*LevelModesTest'`
Expected: compilation failure, `LevelModes` not found.

- [ ] **Step 3: Implement `LevelModes`** (final class, private constructor, the two static methods above, a class Javadoc stating it is the ironman-usefulness rule from the spec).

- [ ] **Step 4: Run to verify they pass**

Run: `JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew test --tests '*LevelModesTest'`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/salamaki/seedvaultkeeper/LevelModes.java src/test/java/com/salamaki/seedvaultkeeper/LevelModesTest.java
git commit -m "Add level-based mode rule"
```

### Task 2: Config key and plugin wiring

**Files:**
- Modify: `src/main/java/com/salamaki/seedvaultkeeper/SeedVaultKeeperConfig.java`
- Modify: `src/main/java/com/salamaki/seedvaultkeeper/SeedVaultKeeperPlugin.java`

**Interfaces:**
- Consumes: `LevelModes.apply` (Task 1).
- Produces:
  - `SeedVaultKeeperConfig.LEVEL_MODES = "levelModes"`; `@ConfigItem(position = 13, keyName = LEVEL_MODES, name = "Pick modes by level", description = "Set from the side panel: choose Vault or To bank from your Farming level", hidden = true) default boolean levelModes()` returning `false`.
  - `boolean SeedVaultKeeperPlugin.levelModes()`: returns `config.levelModes()`.
  - `void SeedVaultKeeperPlugin.setLevelModes(boolean on)`: writes the config key only.
  - `void SeedVaultKeeperPlugin.updateKeep(TrackedItem item, int keep)`: parses the text, replaces only that item's keep keeping its text mode, writes the text.
  - Panel method it calls (added in Task 3): `void SeedVaultKeeperPanel.showLevelModes(boolean on)`.

- [ ] **Step 1: Add the config item** as above.

- [ ] **Step 2: Wire the plugin**
  - In `recompute()`, pass `config.levelModes() ? LevelModes.apply(settings, farmingLevel) : settings` to `WithdrawalCalculator.calculate`.
  - In `onConfigChanged`, on `LEVEL_MODES`: `clientThread.invoke(this::recompute)` and, on the Swing thread with the same null check as the tiers branch, `panel.showLevelModes(config.levelModes())`.
  - Add `levelModes()`, `setLevelModes(boolean)` and `updateKeep(TrackedItem, int)` as above. Leave `updateSetting` for the mode button.
  - `onStatChanged` already calls `recompute()`; no change needed there.

- [ ] **Step 3: Build** (the panel call will not compile until Task 3; if executing tasks separately, add an empty `showLevelModes(boolean)` to the panel here and fill it in Task 3).

Run: `JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew build`
Expected: BUILD SUCCESSFUL, all tests pass.

- [ ] **Step 4: Commit**

```bash
git add src/main/java/com/salamaki/seedvaultkeeper/SeedVaultKeeperConfig.java src/main/java/com/salamaki/seedvaultkeeper/SeedVaultKeeperPlugin.java src/main/java/com/salamaki/seedvaultkeeper/SeedVaultKeeperPanel.java
git commit -m "Apply level-based modes when the toggle is on"
```

### Task 3: Side panel toggle

**Files:**
- Modify: `src/main/java/com/salamaki/seedvaultkeeper/SeedVaultKeeperPanel.java`

**Interfaces:**
- Consumes: `plugin.levelModes()`, `plugin.setLevelModes(boolean)`, `plugin.updateKeep(TrackedItem, int)` (Task 2).
- Produces: `void showLevelModes(boolean on)`: sets the checkbox without firing its listener and repaints every row's mode button for the state. Must be called on the Swing thread.

- [ ] **Step 1: Add the checkbox** under the "Contracts I do" row in the header: label `Pick modes by Farming level`, small font like the tier boxes, initial state `plugin.levelModes()`, tooltip `Vault or To bank is chosen from your Farming level and updates when you level up. Keep amounts stay yours.` Its action listener calls `plugin.setLevelModes(box.isSelected())` with no dialog.

- [ ] **Step 2: Lock the mode buttons while on**
  - Keep a `levelModes` field, set from `plugin.levelModes()` in the constructor and by `showLevelModes`.
  - In `Row.paintMode`, when `levelModes` is on: button disabled, foreground `MUTED`, tooltip `Picked from your Farming level. Turn off "Pick modes by Farming level" to choose it yourself.` When off: today's behaviour.
  - `toggleMode()` returns early while `levelModes` is on.
  - `commitKeep()` calls `plugin.updateKeep(item, value)` instead of `updateSetting(item, new ItemSetting(shownMode, value))`. This is Review Focus 1: `shownMode` is the auto-picked mode while the toggle is on.
  - `showLevelModes` repaints each row via `paintMode(row.shownMode)` so the look changes immediately.

- [ ] **Step 3: Build**

Run: `JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew build`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 4: Commit**

```bash
git add src/main/java/com/salamaki/seedvaultkeeper/SeedVaultKeeperPanel.java
git commit -m "Add the pick-modes-by-level toggle to the side panel"
```

### Task 4: Docs

**Files:**
- Modify: `AGENTS.md` (Design decisions; Code map gets `LevelModes`)
- Modify: `CHANGELOG.md` (Unreleased: replace "Nothing yet.")
- Modify: `README.md:26` area (one sentence on the toggle)

- [ ] **Step 1: Write the entries.** AGENTS.md: a "Level-based modes" decision bullet stating the toggle overrides modes at calculation time, never writes the text, the ironman-usefulness rule (fruit window grows with level, herbs from Ranarr up, Teak until 55, secondaries Snape grass, Limpwurt, Whiteberry, Potato cactus), and that unknown level falls back to the text. CHANGELOG: one player-facing line. README: one sentence after the "Fine-tune any seed" bullet.

- [ ] **Step 2: Build and commit**

Run: `JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew build`
Expected: BUILD SUCCESSFUL.

```bash
git add AGENTS.md CHANGELOG.md README.md
git commit -m "Document level-based modes"
```

### After the tasks

- Hand the in-game test to the user (RUNELITE_GUIDELINES "Testing"): toggle on/off restores modes; a level-up across a band edge flips modes; editing a keep with the toggle on leaves the text's mode alone; the Below keep list and badges agree with the panel.
- Before merging into `main`, remove `docs/superpowers/specs/` and `docs/superpowers/plans/` in their own commit (the repo does not keep specs or plans).
