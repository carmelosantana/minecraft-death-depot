# Changelog

All notable changes to Death Depot are documented here.

## [1.2.0] - 2026-12-13

- Requires a Paper 26.3 server: built against paper-api 26.3, api-version '26.3'.

### Fixed

- Death chests are now placed, filled, locked and verified synchronously during the death
  event. Drops are cleared only for stacks verified inside a chest; on any failure (block
  changed, no chest state, plugin disabled) the items stay on the ground instead of being lost.
- Deaths with more than 27 stacks no longer lose everything past the 27th: a second chest is
  placed nearby, and anything that still does not fit stays on the ground.
- Owner and creation-time lock data is now persisted with `update()` and checked against a
  freshly read chest, so locks survive reliably.
- Hoppers and hopper minecarts can no longer pull items out of (or push into) a locked death
  chest.
- A chest can no longer be placed next to a death chest to merge it into a double chest, and
  protection checks look at both halves of any existing double chest.
- Death chests are protected from explosions and withers.
- Removed the chest-item spawn and pickup filters that deleted any chest item (including a
  player's own dropped chests) near a death chest, and the per-spawn scan they ran.
- The death handler now runs at HIGH priority, skips cancelled deaths and deaths that already
  keep inventory, so it sees the final drop list and can't duplicate items.

## 1.1.1 - 2026-07-19

### Fixed

- SHA256SUMS.txt now records bare JAR filenames instead of the build-time
  `target/` path, so `sha256sum --check` works against downloaded release assets.

## 1.1.0 - 2026-07-13

### Changed

- Updated the build baseline to Paper 26.1.2 and Java 25.
- Updated Maven compiler and shading plugins for Java 25 bytecode.
- Added GitHub Actions for tests, release JARs, SHA-256 checksums, and tagged releases.
- Verified plugin startup and command registration on the current server stack.

### Tested

- Paper 26.1.2 build 74
- Geyser 2.11.0
- Floodgate 2.2.5 build 138
- ViaVersion 5.11.0
