# Seed Vault Keeper: agent notes

This file is ours: keep it current as the project changes.

[RUNELITE_GUIDELINES.md](RUNELITE_GUIDELINES.md) holds the RuneLite plugin template's own agent guidelines, copied verbatim. Follow them, but never edit that file. If upstream changes, replace it whole with the new upstream copy.

The workspace rules in `../../AGENTS.md` (git account, `gh` only through the salamaki-hc config) also apply.

## What the plugin does

A RuneLite Plugin Hub plugin that keeps a stockpile of seeds in the seed vault for Farming Guild contracts, and shows what is spare. It only suggests and highlights. It never clicks, withdraws or moves anything.

- While the vault is open, each slot gets a green `+N` (spare, can go to the bank) or a red `-N` (short of the keep amount).
- A "Below keep" overlay lists every tracked item under its keep amount, including items with 0 in the vault, which have no slot to badge.
- A side panel lists every tracked item by group, with its vault count, keep amount and mode, and E, M and H tier pips under its icon, plus Easy, Medium and Hard contract tier checkboxes.

## Code map

All under `src/main/java/com/salamaki/seedvaultkeeper/`.

- `TrackedItem`: the table of tracked seeds, with item IDs (seed and sapling), planting level, seeds per planting, contract tiers, default mode and group. Defaults are worked out from the ticked tiers in `defaultKeep(Set<ContractTier>)` and `defaultSetting(...)`.
- `KeepSettings`: parses and formats the keep-amounts text (`name = keep`, or `name = contract keep` for the Vault mode). This text is the single source of truth for keep amounts and modes.
- `WithdrawalCalculator`: pure logic, from vault quantities, settings and Farming level to a `WithdrawalPlan` (badges and shortfalls). It has no client dependency, so it is unit tested directly.
- `LevelModes`: pure logic, the "Pick modes by Farming level" rule from item and level to a mode. Also unit tested directly.
- `TierPips` paints a row's E, M and H contract tier boxes.
- `SeedVaultSlotOverlay` draws the badges, `BelowKeepOverlay` the list, and `SeedVaultKeeperPanel` the side panel.
- `PlantableSet`: pure logic, the seed and sapling IDs worth planting now (`To bank` mode, plantable at the real Farming level, or any level while it is unknown). The plugin writes it, comma-separated and ascending, to RS profile config `plantable` whenever it changes. Next to it, key `tracked` holds every seed and sapling ID in `TrackedItem`, whatever its mode, in the same format. Guided Farm Runs applies `plantable` only to the IDs in `tracked`, so a seed this plugin does not track (hops, for example) stays plantable there. Guided Farm Runs reads both keys, so never rename them or change their format without updating that plugin.
- `VaultSnapshot` encodes the last-seen vault as `id:qty,...` for saving per RuneScape account.
- `SeedVaultKeeperPlugin` wires it all up: it reads the vault container, saves the snapshot, recomputes the plan and pushes it to the panel.

## Design decisions

These came from the original design work. The specs and plans themselves were not kept in the repo.

- **The vault is the contract reserve.** Open-world patches are farmed from seeds in the bank. Everything in the vault above the keep amount is spare, and is worked out again every time the vault opens, since seed packs refill it. The plugin does not track the bank.
- **Modes:** `To bank` (`ItemMode.WITHDRAWABLE`) offers spares. `Vault` (`ItemMode.CONTRACT_ONLY`, the `contract` keyword in the text) never offers spares, but still warns when short.
- **Above the player's level:** an item still builds its reserve and shows `-N` when short, but is never offered to the bank until the player's real (unboosted) Farming level can plant it.
- **Seeds and saplings count together.** One seed or one sapling is one planting, so an item's vault quantity is the sum of all its IDs. Spare badges split N across the slots that exist, seed slot first, so the total never goes below keep.
- **Default keep formula, by ticked contract tiers:**
  - 15 plantings for an item in one ticked tier, plus 5 for each extra ticked tier it appears in.
  - An item only in Easy keeps 10 while Medium or Hard is also ticked, and 15 when Easy is the highest ticked tier.
  - An item in no ticked tier goes to the bank with a keep of 0.
  - Then multiply by seeds per planting (3 for allotments and snape grass).
- **No per-item exceptions.** Ranarr was once fixed at 5 and Limpwurt at 20. Both now follow the formula, because a safe stockpile matters more than planting a few seeds early.
- **Contract tier checkboxes** live in the side panel, not on the RuneLite settings page, so that a change can show a warning first. Changing a tier rebuilds the whole keep-amounts text from the formula and clears hand edits, after a Yes/No warning. They are stored as hidden config items. To undo one item's hand edit, its row shows a reset arrow button while its keep differs from the default for the ticked tiers. It restores only the keep, not the mode, and asks for no confirmation since it touches one value.
- **No other plugin is needed.** The vault is remembered per RuneScape account (RS profile config: `vault`, `vaultSeenAt`, `farmingLevel`), so the panel works from anywhere once the vault has been opened once. Seed Vault Memory is not a dependency.
- **Level-based modes** (side panel toggle, off by default, hidden config key `levelModes`): while it is on, each item's mode is picked from the real Farming level when the plan is worked out, and follows level-ups. It never writes the keep-amounts text, so turning it off brings back the text's modes, and keep amounts always come from the text. An unknown level (0) falls back to the text. The measure is ironman usefulness, never GP: fruit trees by XP, with a window that grows with level (Orange and Curry below 51; Curry, Pineapple to 56; plus Papaya to 67; Pineapple, Papaya, Palm to 80; plus Dragonfruit from 81). Herbs from Ranarr up go to the bank and the four low herbs stay in the vault. Teak goes to the bank until 55, Mahogany and Calquat always. The secondaries Snape grass, Limpwurt (super strength), Whiteberry (super defence) and Potato cactus (magic potion) go to the bank. Everything else stays in the vault. Keep edits in the panel save only the amount, so a level-picked mode is never written into the text.
- **Display choices:** a red outline on short slots was removed, because the `-N` badge says it better. The single badge toggle was split into "Show spare badges" and "Show missing badges". Tier pips are green, yellow and red for E, M and H, with letters so colour is never the only cue: filled for a ticked tier, a dark tint of the same hue for an unticked one (an outline ran into the letter at 11px). Letters are centred on the glyph's visual bounds, because pixel bounds are in device pixels and land wrong on a HiDPI screen, and a faint empty box for a tier the item is not in, so the columns line up down the list.
- **Icons are original pixel art:** a terracotta pot with a red flower. The 16×16 sidebar icon is in `src/main/resources/`. The Hub `icon.png` is that same icon scaled up 3× with nearest neighbour to 48×48, then centred in 48×72. The 10×10 reset arrow, `reset.png` next to it, is drawn in white and tinted in code. Only the README screenshots in `docs/images/` come from the game.

## Config compatibility

The config group is `seedvaultkeeper`. The plugin was renamed from a placeholder name before it was published, so no migration was written for that. Once the plugin is on the Plugin Hub, never rename the group or a key without a migration, because players would lose their saved keep amounts and vault snapshot.

## Releases

The Plugin Hub builds from a pinned commit, not from tags or GitHub releases. That pin lives in `plugins/seed-vault-keeper` on `runelite/plugin-hub` master. Changes to it go through PRs from the `salamaki-hc/plugin-hub` fork, cloned at `../plugin-hub` with `upstream` set to `runelite/plugin-hub`. The plugin was added in [runelite/plugin-hub#22139](https://github.com/runelite/plugin-hub/pull/22139), merged on 10 December 2026. The file holds `repository=https://github.com/salamaki-hc/seed-vault-keeper.git` and `commit=<full hash>`.

- `runelite-plugin.properties` must have `build=standard`, or the Hub build fails with `"build" must be set`. Standard mode replaces our `build.gradle` and `settings.gradle` with the Hub's own, so any change to those files has no effect on the Hub build.
- There is no `version=` in `runelite-plugin.properties` and none in `build.gradle`. The Hub then uses the commit as the version.
- Never create GitHub releases. An annotated tag is the whole release.
- Each release gets an annotated tag `vX.Y.Z` on the exact commit sent to the Hub. A tag only labels a commit, so tagging never changes what the Hub builds. Never move or reuse a tag, even for a release the Hub rejected: cut the next patch version instead. `v0.1.0` failed the Hub build and was never shipped, so `v0.1.1` is the first version released on the Hub. A changelog entry never names its own commit hash, since adding the hash would change the commit.
- [CHANGELOG.md](CHANGELOG.md) records what changed in each release. Add player-facing changes under "Unreleased" as they land.
- Commits on `main` after a release do not reach players until the pin is updated, so docs-only commits need no release.
- Plugin Hub PR descriptions are plain text: the version's changelog notes. They never get a `Generated-by: Claude Code` footer, even though `RUNELITE_GUIDELINES.md` asks for one, and never the `<details>` "AI description" block from the user's global PR format, which is only for Hedvig repos.

To release, follow the [release-to-plugin-hub](.claude/skills/release-to-plugin-hub/SKILL.md) skill. It runs every step (checks, changelog, release commit, tag, Plugin Hub branch) and then opens the Plugin Hub PR as salamaki-hc, ready for review.

## Testing

- Run `./gradlew build` with `JAVA_HOME=$(/usr/libexec/java_home -v 21)`.
- Only the user can test in game. Never drive RuneScape with screen or input tools.
- Debug runs use JBR 17 with enhanced class redefinition through the IntelliJ "RuneLite (hot swap)" run configuration, which launches `SeedVaultKeeperPluginTest`.
- After a hot swap, turn the plugin off and on. Static, field, constructor, config interface and resource changes need a full restart.
