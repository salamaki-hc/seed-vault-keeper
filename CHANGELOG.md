# Changelog

Each version is a git tag on the commit that was sent to the RuneLite Plugin Hub.

## Unreleased

- Nothing yet.

## 0.2.2, 26 December 2026

- Also shares which seeds it tracks, so Guided Farm Runs no longer holds back seeds it doesn't cover, like hops.

## 0.2.1, 19 December 2026

- Shares which seeds are worth planting at your Farming level, so Farming Run Guide can suggest them.

## 0.2.0, 17 December 2026

- New "Pick modes by Farming level" toggle in the side panel, off by default. While it is on, each seed's `To bank` or `Vault` is picked for an ironman at your Farming level: the best fruit trees for your level, every herb from Ranarr up, and secondaries like Limpwurt, Whiteberry and Potato cactus. It updates as you level up, and your keep amounts stay as you set them. Turning it off brings back the modes you chose.
- A seed whose keep amount you changed shows a reset arrow next to it in the side panel, which puts back the default keep for the contracts you do without touching your other changes.
- Each seed in the side panel shows small E, M and H boxes under its icon for the contract tiers it is used in: bright for tiers you do, dark for tiers you don't, and empty for tiers it isn't in. Hover them for the details.
- Seed icons no longer cover part of the slot badges, a side effect of the 0.1.2 popup fix.

## 0.1.2, 10 December 2026

- Slot badges no longer draw on top of the lock settings popup and other windows that open over the seed vault.

## 0.1.1, 9 December 2026

First release on the Plugin Hub ([runelite/plugin-hub#22139](https://github.com/runelite/plugin-hub/pull/22139), merged 10 December 2026), with everything listed under 0.1.0.

- Set the Plugin Hub build type, so the Hub can build the plugin. No change for players.

## 0.1.0, 9 December 2026

Never shipped: the Plugin Hub build failed because the build type was missing. Fixed in 0.1.1.

- Green `+N` and red `-N` badges on seed vault slots for spare and missing seeds.
- A "Below keep" list of every seed under its keep amount while the vault is open.
- A side panel with keep amounts and modes per seed, grouped by patch type.
- Easy, Medium and Hard contract tier checkboxes that set every keep amount and mode.
- The last-seen vault is remembered per account, so the panel works away from the vault.
