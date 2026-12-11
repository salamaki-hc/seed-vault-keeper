# Level-based modes: design

## Why

The `+N` spare badges should only point at seeds worth planting. Today some defaults offer seeds no contract player would plant (Apple, Banana and Orange once Pineapple is plantable), and the right choice shifts as the player levels. The plugin is aimed at ironmen, so "worth planting" means Farming XP, or a herb or secondary that goes into a potion ironmen actually make. Never GP.

## Goals

- An optional toggle in the side panel, "Pick modes by Farming level". While it is on, the plugin decides each item's mode (Vault or To bank) from the player's real Farming level, and updates it on every level-up.
- Keep amounts are untouched: they still come from the keep-amounts text, and the player can still edit them.

## Non-goals and anti-goals

- The toggle never rewrites the keep-amounts text. Turning it off brings back exactly the modes written there.
- No GP or price data. No per-item pinning while the toggle is on (a possible later "Auto" keyword, not now).
- It must never touch the contract reserve: it only decides which spares above keep get offered. Vault items still build their reserve and show `-N` when short.

## Approaches

1. Rewrite the text on each level-up. Rejected: silently overwrites hand edits, and the plugin only rewrites the text behind a Yes/No warning.
2. **Chosen:** override the mode at calculation time while the toggle is on. Text keeps keep amounts; the mode in the text is set aside, not changed.
3. A per-item `auto` keyword in the text. More flexible, but a new format keyword and a third panel state for control nobody has asked for yet. Can be added on top of 2 later.

## The rule

While the toggle is on, each item's mode is:

**Fruit trees**, by level (the window grows because high levels take far longer, so a short list would run dry):

| Farming level | To bank | Vault |
|---|---|---|
| below 51 | Orange, Curry | Apple, Banana, Pineapple to Dragonfruit |
| 51–56 | Curry, Pineapple | the rest |
| 57–67 | Curry, Pineapple, Papaya | the rest |
| 68–80 | Pineapple, Papaya, Palm | the rest |
| 81+ | Pineapple, Papaya, Palm, Dragonfruit | the rest |

**Herbs:** Ranarr and every herb above it go To bank. Guam, Marrentill, Tarromin and Harralander stay in the Vault.

**Special trees:** Teak goes To bank below 55 and to the Vault from 55. Mahogany and Calquat go To bank. Celastrus and Redwood stay in the Vault.

**Secondaries:** Snape grass, Limpwurt, Whiteberry and Potato cactus go To bank.

**Everything else** stays in the Vault: normal trees, the other allotments, flowers and bushes (Jangerberry included), and Cactus.

The existing level gate still applies on top: nothing is offered before the player can plant it.

## Decided calls (mine, to check)

- The toggle is off by default, and sits in the side panel under the contract tier checkboxes. It is stored as a hidden config item in the `seedvaultkeeper` group, like the tiers. Flipping it shows no warning, because it changes nothing saved.
- While it is on, each panel row's mode is shown greyed out, with a tooltip saying the plugin picked it from the Farming level.
- If the Farming level is unknown (0, the vault never seen while logged in), the text's modes are used.
- The rule lives in a new pure class with no client dependency, unit tested per level band. The plugin applies it to the parsed settings before `WithdrawalCalculator.calculate`, so the badges, the Below keep overlay and the panel all see the same modes.
- The tier checkboxes and the reset button behave as today: they rebuild the text, which the toggle then overrides.
- Default modes in `TrackedItem` (the toggle-off behaviour) do not change in this work.

## Left to the builder

The exact class and config key names, and the label and tooltip wording.
