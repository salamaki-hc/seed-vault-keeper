---
name: release-to-plugin-hub
description: Release a new version of Seed Vault Keeper to the RuneLite Plugin Hub. Use when the user asks to release, ship, tag or publish a new version, or to update the plugin on the Plugin Hub, including a fix for a Hub PR whose CI failed or got review comments.
---

# Release to the Plugin Hub

Run every step below without stopping to ask. Stop early only when a check in step 1 fails: then say which check failed and why, and change nothing. At the end, open the Plugin Hub PR (step 6) and report it.

The user starts a release only after testing the change in game, so asking for one counts as that confirmation. Do not ask them to test again.

Background, from `AGENTS.md`: the Hub builds the commit pinned in `plugins/seed-vault-keeper` on `runelite/plugin-hub` master. Tags only label commits for us. GitHub releases are never created.

## 1. Check

All in this repo, on `main`:

- `git fetch origin` and check `main` is not behind `origin/main`.
- `CHANGELOG.md` has at least one note under `## Unreleased` other than `- Nothing yet.`
- `runelite-plugin.properties` contains `build=standard` and no `version=` line.
- Uncommitted changes are allowed only if they are what the "Unreleased" notes describe (the fix being released) or release docs. Anything unrelated: stop.
- `JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew build` passes. Send its output to a file in the scratchpad and read the tail.
- `../plugin-hub` has a clean working tree, with remotes `origin` (`salamaki-hc/plugin-hub`) and `upstream` (`runelite/plugin-hub`).

## 2. Pick the version

Use the version the user named. Otherwise take the highest `vX.Y.Z` from `git tag --list 'v*' --sort=-v:refname` and bump the patch number.

Never reuse or move an existing tag, even one whose Hub build failed. A failed release is fixed by the next patch version.

## 3. Release commit on `main`

- In `CHANGELOG.md`, move the "Unreleased" notes under a new heading `## X.Y.Z, <D Month YYYY>` (today, for example `10 December 2026`), placed directly under "Unreleased". Set "Unreleased" back to `- Nothing yet.`
- Never write the release commit's own hash anywhere in it: adding the hash would change the commit.
- Stage the changelog and any release changes, commit as `Release X.Y.Z: <short summary of the notes>`, and push `main`.

## 4. Tag

```bash
git tag -a vX.Y.Z -m "Seed Vault Keeper X.Y.Z"
git push origin vX.Y.Z
```

Check that `git rev-parse vX.Y.Z^{commit}` equals `HEAD` and the remote `main`.

## 5. Pin it in `../plugin-hub`

New release (no Hub PR open for this plugin):

```bash
git -C ../plugin-hub fetch upstream master
git -C ../plugin-hub switch -c seed-vault-keeper-vX.Y.Z upstream/master
```

Fix for an open Hub PR (the user says its CI failed or a reviewer asked for changes): reuse that PR's branch instead of making a new one. It is the newest `seed-vault-keeper*` branch in `../plugin-hub`. Switch to it.

Then write `plugins/seed-vault-keeper` as exactly these two lines, with the full hash of the tagged commit:

```
repository=https://github.com/salamaki-hc/seed-vault-keeper.git
commit=<full 40-character hash>
```

Check that `git diff upstream/master --stat` (or the diff against the branch's previous commit, for a fix) touches only that file. Commit as `update seed-vault-keeper to X.Y.Z` and push the branch to `origin` with `-u`.

## 6. Open the PR

A pushed fix to an open PR's branch needs no new PR: say that the existing PR updated and CI re-runs, and stop.

For a new PR, open it as `salamaki-hc`, never with plain `gh` (that is the user's work login). First check the login:

```bash
GH_CONFIG_DIR=~/.config/gh-salamaki gh api user --jq .login
```

Go on only if it prints `salamaki-hc`. Otherwise stop and give the user the link `https://github.com/salamaki-hc/plugin-hub/pull/new/<branch>` with the title and description below.

```bash
GH_CONFIG_DIR=~/.config/gh-salamaki gh pr create -R runelite/plugin-hub --base master \
  --head salamaki-hc:seed-vault-keeper-vX.Y.Z \
  --title "Update Seed Vault Keeper to X.Y.Z" --body "<description>"
```

- Ready for review, never `--draft`: OSRS PRs are not drafts.
- The description is the version's changelog notes as plain text, in a sentence or two, in salamaki-hc's own voice. No reserved summary space, no collapsed `<details>` block, no `Generated-by` footer and nothing saying it was AI-written: the global PR format does not apply to salamaki-hc, and `RUNELITE_GUIDELINES.md`'s footer was overruled.

Then report the PR link. Do not poll its CI.

If the Hub's CI fails or a reviewer asks for changes later, fix it on `main` and run this skill again as a fix for the open PR.
