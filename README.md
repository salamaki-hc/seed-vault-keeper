![Jane and the seed vault in the Farming Guild](docs/images/banner.png)

# Seed Vault Keeper

**Never run out of seeds for a Farming Guild contract again.**

Seed Vault Keeper keeps a safe stockpile of every seed Jane can ask for, and tells you exactly how many of the rest you're free to plant. Open the seed vault and every slot tells you what to do.

![The seed vault with green and red badges, and the Below keep list beside it](docs/images/vault-badges.png)

## What you see

- **Green `+N`:** spare seeds. Move that many to your bank and plant them on normal runs. What stays behind still covers your contracts.
- **Red `-N`:** you are short of your stockpile by that many. Hold on to these, and pick more up when you can.
- **"Below keep" list:** every seed under its stockpile, including the ones you have none of, so a gap can't hide in an empty slot.

It only highlights. It never clicks or moves anything for you.

## Set it up once

The side panel lists every seed, grouped by patch type, with what you have and what you keep.

<img src="docs/images/side-panel.png" alt="The side panel" width="280" align="right">

- **Pick the contracts you do.** Tick Easy, Medium and Hard to match the contracts you take on, and every keep amount is set for you. Skip a tier and the seeds only that tier needs go back to being free to plant.
- **Fine-tune any seed.** Change how many to keep, and choose where the spares belong: `To bank` offers them for planting, `Vault` keeps every one for contracts. Changed a keep amount by mistake? Click the reset arrow (↺) next to it to put back the default.
- **Or let your level decide.** Tick "Pick modes by Farming level" and each seed's `To bank` or `Vault` is chosen for an ironman at your level: the best fruit trees, every herb from Ranarr up, and the secondaries you need. It updates as you level up, and your keep amounts stay as you set them.
- **Works from anywhere.** The panel remembers your vault from the last time you opened it, so you can plan a farm run from the bank or the login screen.
- **Works with Guided Farm Runs.** The seeds you mark `To bank` (and can plant at your level) are shared with Guided Farm Runs, which only plans with those. Seeds this plugin doesn't track, like hops, are left for Guided Farm Runs to offer as normal.

<br clear="right">

## How much it keeps

The defaults favour a safe stockpile over planting a few extra seeds early:

- 15 plantings of anything one contract tier can ask for, plus 5 more for each extra tier that uses it.
- Easy-only seeds keep 10 plantings while you also do Medium or Hard, and 15 when Easy is your highest tier.
- Amounts count seeds, not patches. Allotments and snape grass take 3 seeds a patch, and seeds and saplings of the same tree count together.
- Seeds above your Farming level still build up their stockpile, but are never offered for planting until you can plant them.

## Settings

| Setting | What it does |
|---|---|
| Show spare badges | The green `+N` on vault slots |
| Show missing badges | The red `-N` on vault slots |
| Show below-keep list | The list of short seeds while the vault is open |
| Show sidebar button | The side panel button |
