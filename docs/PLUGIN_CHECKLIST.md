# New or Edited Plugin Checklist

- Plugin name: `Death Depot`
- Slug: `death-depot`
- Repository: `carmelosantana/minecraft-death-depot`
- Owner: `Carmelo Santana`
- Target version: `1.1.1` (released; no new version is proposed by this file)
- Paper version: `26.1.2 build 74`
- Java version: `25`
- Updater destination: `death-depot.jar`
- External services: `none`
- Status: `active`

Maven `groupId`/`artifactId`: `org.xpfarm` / `death-depot`. `plugin.yml` name: `DeathDepot`
(main class `com.carmelosantana.deathdepot.DeathDepotPlugin`). Releasable JAR:
`death-depot-<version>.jar`. Latest tag in this clone: `v1.1.1`.

---

## READ THIS FIRST — this is a backfill, written 2026-07-21

This plugin **predates the checklist process**. It has never had a `docs/PLUGIN_CHECKLIST.md`,
and gates 1–6 and 8–12 were **never formally run or recorded** for it. This file is written after
the fact to record what is *actually known*, not to reconstruct a history that does not exist.

Accordingly:

- **Gate 7a carries real evidence**, produced by the docker-rig-consolidation effort's shared test
  rig on **2026-07-20**, quoted verbatim below from
  `xpfarm-plugin-toolkit/.superpowers/sdd/task-4-report.md`.
- **Gate 7b cites a real recorded run** (the 2026-07-19 ecosystem matrix) that lives in
  `xpfarm-plugin-toolkit/CURRENT_STATE.md`. It was not re-run for this backfill.
- Everything else is either an **observed fact** (something readable in the repo or manifest today,
  with the place it was read stated) or is marked **NOT RECORDED / NOT RUN / UNKNOWN**.
- An **observed fact is not a passed gate**. A checkbox is ticked only where a gate criterion is
  genuinely satisfied by evidence quoted here. Where a gate was never run, the box is left
  unchecked and says so.

---

## 1. Scope — NOT RECORDED

- [ ] Status is explicitly recorded as active, experimental, or excluded. **NOT RECORDED at the
      time.** `active` is asserted here from the plugin's presence in
      `minecraft-plugin-updater/plugins.json` and in the Active Plugin Releases table of
      `xpfarm-plugin-toolkit/CURRENT_STATE.md`. No scoping decision was ever written down.
- [ ] Purpose, commands, events, permissions, configuration, persistence, and acceptance checks are
      defined. **NOT RECORDED — predates the checklist process.** No requirements interview was
      run; no acceptance checks were ever defined for any released version. The surface below is
      **read out of `src/main/resources/plugin.yml` today** — a description of what shipped, not a
      specification anyone wrote.
- [ ] Known limitations and any intentionally withheld gates are recorded. **NOT RECORDED** for any
      released version. Gaps known *as of this backfill* are under Known gaps.

### Commands and permissions — observed from `src/main/resources/plugin.yml`

| Command | Usage | Permission | Aliases |
| --- | --- | --- | --- |
| `/deathdepot` | `/deathdepot <view\|set> [args...]` | `deathdepot.admin` | `dd` |

One permission is declared: `deathdepot.admin` (`default: op`). `description:` reads "Control what
happens to player inventory upon death". `plugin.yml` also declares `folia-supported: true` and
`prefix: DeathDepot`.

**The `folia-supported: true` claim is unverified.** No Folia run has ever been recorded for this
plugin; the ecosystem's stack is Paper. The declaration is stated in metadata, not demonstrated.

### Known gaps (as of this backfill)

- No unit tests exist: `src/test` is **absent** from the tracked tree.
- No acceptance criteria exist against which any release could be judged.
- Runtime evidence covers **load and enable only** (gate 7a). A plugin whose whole purpose is
  intervening in player death has **never had a death event exercised on a stack**.

## 2. Repository — PARTIAL (observed)

- [x] Repository is `carmelosantana/minecraft-death-depot` with an SSH `origin` and `main` branch.
      **Observed** via `git remote -v`:
      `origin git@github.com:carmelosantana/minecraft-death-depot.git`. This file is committed on
      `test/docker-rig-consolidation`, branched off `main`.
- [ ] Existing user-owned worktree changes were identified and preserved. **NOT RECORDED as a
      gate.** Observed today: `git status --short --branch` reports a clean tree on
      `test/docker-rig-consolidation`. The rig-migration report states the repo was
      `## main...origin/main` and clean before branching.
- [ ] No `herobrinesystems` references remain in source, metadata, workflows, remotes, or
      documentation. **PARTIALLY CHECKED, not a formal audit.** A case-insensitive grep of the
      working tree run on 2026-07-21 returned **zero hits**. Scope limits: it excluded `target/`,
      `.git/`, `releases/`, and `server/`, and therefore says **nothing about git history**.

## 3. Metadata — PARTIAL (observed)

- [x] AGPL-3.0-or-later `LICENSE` and Maven license metadata are present and consistent.
      **Observed:** `LICENSE` begins "GNU AFFERO GENERAL PUBLIC LICENSE / Version 3, 19 November
      2007"; `pom.xml` declares `<name>GNU Affero General Public License v3.0 or later</name>`.
- [ ] `https://xpfarm.org` metadata and Carmelo Santana author metadata are present. **HALF
      PRESENT.** Author metadata is there — `plugin.yml` `authors: [Carmelo Santana]`. The
      `xpfarm.org` URL is **not**: `pom.xml` `<url>` and `plugin.yml` `website:` both point at
      `https://github.com/carmelosantana/minecraft-death-depot`. Left unchecked deliberately; this
      backfill must not touch `pom.xml` or `plugin.yml` to fix it.
- [x] `play.xpfarm.org` is recorded as the public Minecraft server hostname where server identity
      is documented. **Observed:** `README.md:206` and `CONTRIBUTING.md:348` both name
      `play.xpfarm.org` as the public/test server.
- [x] New work uses the `org.xpfarm` Maven group, or an existing-coordinate compatibility decision
      is documented. **Observed:** `<groupId>org.xpfarm</groupId>`. Note the Java package is still
      `com.carmelosantana.deathdepot` — group and package **do not match**. No compatibility
      decision explaining that split is documented anywhere; it is recorded here as an
      inconsistency, not as a resolved choice.
- [x] Repository slug, artifact, releasable JAR, updater destination, and `plugin.yml` names are
      consistent. **Observed:** slug `death-depot`, artifact `death-depot`, JAR
      `death-depot-1.1.1.jar`, updater destination `death-depot.jar`, `plugin.yml` name
      `DeathDepot`. The manifest `asset_regex` `^death-depot-[0-9].*\.jar$` matches the JAR name.
- [ ] No secrets committed in source, defaults, tests, logs, history, or documentation.
      **NOT AUDITED.** No secret scan was run for this backfill.

**Observed drift note:** `pom.xml` sets `<maven.compiler.release>25</maven.compiler.release>` while
the `maven-compiler-plugin` block also carries `<source>21</source>`. Both are present; which wins
was **not investigated**.

## 4. Compatibility — PARTIAL

- [x] Java 25/Paper 26.1.2 build 74 compile succeeds and `plugin.yml` uses `api-version: '1.21'`.
      **Real evidence** from `task-4-report.md`: "Build: BUILD SUCCESS (death-depot-1.1.1.jar)."
      `pom.xml` depends on `io.papermc.paper:paper-api:26.1.2.build.74-stable` (`provided`);
      `plugin.yml` declares `api-version: '1.21'`.
- [x] Hard dependencies, soft dependencies, optional APIs, and load ordering were reviewed and
      declared. **Observed:** `plugin.yml` declares no `depend`, `softdepend`, `loadbefore`, or
      `libraries`. Non-test POM dependencies are exactly `paper-api` at `provided` scope. Nothing
      is bundled at runtime.
- [ ] Geyser/Floodgate/ViaVersion review covers Bedrock-safe input, UI, inventory, identity, and
      protocol behavior. **NEVER PERFORMED — NOT RECORDED.** This is a live concern rather than a
      formality for this plugin: it manipulates **player inventory on death**, exactly the surface
      where Bedrock clients diverge, and it takes a player argument in `/deathdepot <view|set>`,
      which is where Floodgate's `.`-prefixed Bedrock usernames bite (the defect fixed in `curse`
      `0.2.2`). Whether `DeathDepot` has the same lookup flaw is **UNKNOWN — not examined here**.
      The gate 7a boot shows coexistence with Geyser/Floodgate/ViaVersion; that is not a review.

## 5. External services — NOT APPLICABLE

- [x] External integrations are disabled by default or require explicit configuration and have
      bounded timeouts. **Not applicable** — no external integration; no HTTP client dependency in
      `pom.xml`.
- [x] Ollama/Umami-style external endpoints are optional and failure-tolerant. **Not applicable.**
- [x] Endpoint failure cannot fail server/plugin startup, and diagnostics redact secrets.
      **Not applicable.**

## 6. Tests and build — PARTIAL

- [ ] Unit tests cover separable logic, configuration, serialization, permissions, and failure
      paths. **NONE EXIST.** `src/test` is absent; `mvn verify` runs zero tests. For a plugin that
      decides inventory fate on death, there is no automated coverage of any rule.
- [x] `mvn --batch-mode --no-transfer-progress clean verify` succeeds. **Real evidence**, quoted
      from `task-4-report.md`: "Build: BUILD SUCCESS (death-depot-1.1.1.jar)." Note this is a build
      success with **no test coverage behind it**.
- [ ] The releasable JAR and embedded `plugin.yml` were inspected; `original-*` JARs are excluded.
      **NOT RECORDED.** The built JAR has never been unzipped and inspected, and no bytecode-version
      check exists. Observed instead: `pom.xml` configures `maven-shade-plugin`, and
      `.github/workflows/build.yml` filters `! -name 'original-*'` on the checksum,
      artifact-upload, and release-upload steps — so an `original-*` JAR cannot reach a release.

## 7. Matrix

### 7a — single-plugin runtime verification — PARTIAL (real evidence, narrow scope)

Evidence source: **this effort's shared test rig** (`xpfarm-plugin-toolkit/bin/xpfarm-test-stack`),
a disposable fresh-volume Legendary stack, run **2026-07-20** and recorded verbatim in
`xpfarm-plugin-toolkit/.superpowers/sdd/task-4-report.md`.

- [x] Paper, Geyser, Floodgate, and ViaVersion start successfully together, with the plugin loaded
      **and enabled**. **VERIFIED.** Three independent observations, quoted exactly:

      Paper's own completion line:

      ```
      minecraft-1  | >....^M^[[K[16:35:05 INFO]: Done (17.673s)! For help, type "help"^M
      ```

      A **real Minecraft protocol handshake** against the Java port — not a bare TCP connect:

      ```
      MOTD: "A Minecraft Server"
      VERSION: Paper 26.1.2 | protocol 775
      PLAYERS: 0 / 20
      ```

      RCON `plugins`, captured raw with `cat -v` so the `§` colour bytes are visible as `M-BM-'`:

      ```
      verifying the plugin is actually loaded (expecting 'DeathDepot')...
      AUTH OK
      $ plugins
      M-BM-'xM-BM-'3M-BM-'4M-BM-'9M-BM-'fM-BM-'dM-BM-'aM-bM-^DM-9 M-BM-'fServer Plugins (4):
      M-BM-'xM-BM-'eM-BM-'dM-BM-'8M-BM-'1M-BM-'0M-BM-'6Bukkit Plugins:
       M-BM-'8- M-BM-'aDeathDepotM-BM-'r, M-BM-'afloodgateM-BM-'r, M-BM-'aGeyser-SpigotM-BM-'r, M-BM-'aViaVersion
      ```

      `DeathDepot` is prefixed `M-BM-'a` = `§a` = **green = enabled**, not merely listed. The header
      count `(4)` matches the four names listed. Teardown: "stack down, slot released." with the
      slot list confirmed empty.

      No Geyser/Floodgate/ViaVersion **version strings** were recorded for this specific run — only
      their presence and green state. Do not quote versions for this run; there are none.

- [ ] Java and Bedrock smoke tests cover joins plus commands, events, permissions, persistence, and
      reloads. **NOT DONE — neither side.** No client joined; no player died; no `/deathdepot`
      subcommand was dispatched. Load-and-enable is the entire behavioral claim.
- [ ] Public deployment smoke tests verify `play.xpfarm.org` reaches the intended entry points.
      Belongs to gate 11; **NOT DONE**.
- [x] Ollama and Umami unavailable-endpoint tests. **Not applicable** — no external integrations.

**Why this gate previously had no evidence.** Per `xpfarm-plugin-toolkit/CURRENT_STATE.md`, this
repository's former `docker-compose.yml` was one of nine that bind-mounted a JAR path Docker
resolved to an **empty directory** — broken on **2026-07-13** during the Paper 26.1.2 sweep, which
bumped `pom.xml` versions but not the mount strings. The stack came up healthy with the plugin
absent. Any local "it works" impression formed from that compose file was worthless. It has since
been deleted in favour of `scripts/test-stack.sh`, which mounts the newest `target/*.jar` and
**asserts** the plugin is enabled.

### 7b — ten-plugin ecosystem matrix — PASSED, but recorded elsewhere and not re-run here

Not run by this backfill. `xpfarm-plugin-toolkit/CURRENT_STATE.md` records an
**Ecosystem Matrix Run (2026-07-19) — PASSED 11/11** on a fresh-volume Legendary stack, installing
every plugin through the one-shot updater from published release assets. Its row for this plugin:

| Plugin | Installed | Enabled in log | Result |
|---|---|---|---|
| Death Depot | 1.1.1 | DeathDepot | PASS |

That run reported `Done (18.076s)`, zero SEVERE or exception lines, and that each installed JAR's
SHA-256 matched its published `SHA256SUMS.txt` digest. Cited, not reproduced. That document also
states the matrix involved **no client join**, so it proves coexistence, not in-game correctness.

### 7b — ecosystem matrix (12 plugins) — PASSED 2026-07-21

Trigger: the updater manifest changed — Timber Blast `v1.0.0` was enrolled
(`carmelosantana/minecraft-plugin-updater` commit `6065b03`), taking the roster from 11 to 12.

- [x] Fresh-volume Legendary stack test covers all updater-managed plugins. **12/12 PRESENT.**
      Run via the shared rig (`xpfarm-test-stack matrix up --from-releases`) on a fresh volume,
      roster read from the live `plugins.json` rather than a hardcoded list. The rig cross-checks
      the plugin count the server announces against what it parsed, and asserts each plugin is
      **enabled**, not merely listed.
- [x] Each updater-managed plugin's manifest `enabled` value, default state, and expected
      fresh-volume behavior are recorded separately. All 12 entries have `enabled` absent
      (equivalent to `true`) and no `pin`; every one was therefore expected to install and enable,
      and every one did. No entry was disabled, so there is no intentional-absence row this run.
- [x] Paper, Geyser, Floodgate, and ViaVersion start successfully together.
      Paper reached `Done (15.543s)! For help, type "help"`; the Java port answered a real
      protocol handshake reporting `Paper 26.1.2 | protocol 775`, `PLAYERS: 0 / 20`. Companions:
      Geyser-Spigot 2.11.0-SNAPSHOT, floodgate 2.2.5-SNAPSHOT, ViaVersion 5.11.0.
- [ ] Java and Bedrock smoke tests cover joins. **Not performed — no client attaches to this
      stack by design.** Per `PLUGIN_LIFECYCLE.md` §7 this is not a blocker; client behavior is a
      tracked gate-12 play-test obligation, not a matrix result.
- [x] `play.xpfarm.org` reaches the intended Java and Bedrock entry points.
      Read-only production check, separate from the disposable stack: DNS `168.231.74.113`;
      Java `25565` answered a real handshake (`Paper 26.1.2 | protocol 775`, 1 player online);
      Bedrock UDP `19132` reachable.
- [x] Ollama and Umami unavailable-endpoint tests keep the server and plugins available.
      Neither service exists in this stack, so this is the negative path by construction. Both
      self-disabled cleanly: `Ollama integration is disabled; no API client or listeners were
      started.` and `Umami analytics is disabled; no tracking listeners or network clients were
      started.` Server stayed healthy (`list` responded) with all 12 enabled.

This plugin's row: the updater reported `DeathDepot: installed v1.1.1` from the published release
asset and Paper enabled it alongside the other 11. `--from-releases` was used deliberately — it
installs the real published assets through the real updater, so this is what production installs.

Co-resident: AguaDeFlorida 2.0.0, CopperKingdom 0.2.1, TheCurse 0.2.2, ElectricFurnace 0.2.1, GlutenFreeBread 1.1.3, Ollama 0.2.1, StarterPack 1.1.2, TimberBlast 1.0.0, Umami 1.1.1, WildWeatherUpdate 1.0.2, WorldCRUD 1.1.2.

Zero exceptions, SEVERE lines, or enable failures attributable to any plugin. No secrets in any
log line. Stack torn down with `matrix down`; lease released, no orphaned containers.

## 8. CI/CD — PARTIAL (observed)

- [x] Identical standard plugin Actions workflow is installed. **Observed:**
      `.github/workflows/build.yml` is **byte-identical** to the workflow in `copper-kingdom`,
      `ollama`, `umami`, and `curse` — md5 `df37a4e433a45b4cc999e14bb5997184` on all five, checked
      2026-07-21. It triggers on `push` to `main`, `push` of `v*` tags, `pull_request` to `main`,
      and `workflow_dispatch`; builds with `temurin` Java `25`; runs
      `mvn --batch-mode --no-transfer-progress clean verify`; writes bare-filename `SHA256SUMS.txt`;
      and uploads release assets only for `refs/tags/v`.
- [ ] Successful main Actions run is recorded before tagging. **NOT RECORDED per release in this
      repository.** `CURRENT_STATE.md` states the tag and `main`-branch runs observed on
      `2026-07-19` were successful for all ten repositories, which covers this repo at `v1.1.1` —
      but that is an ecosystem-wide observation of *outcome*, not a record that a green `main` run
      *preceded* each tag. The ordering was never recorded here.
- [x] Workflow permissions contain no broader access than the documented contract. **Observed:**
      exactly `permissions: contents: write` at the top level, no job-level escalation, and the
      only token used is `GH_TOKEN: ${{ github.token }}` for `gh release`.

## 9. Release — `v1.1.1` published; asset verification NOT RE-DONE here

- [x] Semantic version matches the POM, plugin metadata, and `v<version>` tag. **Observed:**
      `pom.xml` `<version>1.1.1</version>`; newest tag in this clone is `v1.1.1`; `plugin.yml` uses
      `version: '${project.version}'`, so it cannot drift from the POM. Tags present: `v1.1.0`,
      `v1.1.1`.
- [x] Successful tag Actions run and GitHub release are recorded. **Cited, not re-verified.**
      `CURRENT_STATE.md` lists Death Depot at release `v1.1.1` and records successful tag and
      `main` runs observed on 2026-07-19. GitHub was not queried for this backfill.
- [ ] Release contains exactly one updater-matching JAR plus `SHA256SUMS.txt` and no `original-*`
      JAR. **NOT VERIFIED here.** Published assets were not downloaded or listed. Indirect support
      only: the workflow's `! -name 'original-*'` filters, and the matrix run's checksum match.
- [ ] Downloaded release assets pass `sha256sum --check SHA256SUMS.txt`. **NOT RUN here.**

## 10. Updater — enrolled (observed); behaviors NOT RUN

- [x] Updater manifest covers repository, destination, anchored asset regex, legacy globs, enabled
      state, and optional pin. **Observed** in `minecraft-plugin-updater/plugins.json`:

      ```json
      {"name": "Death Depot", "repo": "carmelosantana/minecraft-death-depot", "destination": "death-depot.jar", "asset_regex": "^death-depot-[0-9].*\\.jar$", "legacy_globs": ["death-depot-[0-9]*.jar"]}
      ```

      The regex is anchored at both ends. `enabled` is **absent, which means true**. There is **no
      version pin**. No manifest change is proposed by this backfill.
- [ ] Fresh install, upgrade, no-op, legacy archival, endpoint failure, and checksum failure
      behaviors pass. **NOT RUN for this plugin.** The 2026-07-19 matrix exercised *fresh install*
      of this entry as a side effect; the other five behaviors were never tested per-plugin.
- [ ] Updater dry-run uses a disposable directory and never a production plugin directory.
      **NOT RUN.**
- [ ] Failure retains the installed JAR and default fail-open behavior permits Minecraft startup.
      **NOT RUN for this plugin.** Fail-open is a documented property of the updater
      (`CURRENT_STATE.md`), not something tested against this entry.

## 11. Deployment — NOT RECORDED

- [ ] Dokploy redeployment notes identify the full recreation used to rerun the one-shot updater.
      **NOT RECORDED.**
- [ ] Updater completion, Minecraft startup, destination JAR, and stack/plugin logs were inspected.
      **NOT RECORDED.**
- [ ] No production plugin hot reload was used. **UNKNOWN** — no deployment record exists for this
      plugin at any version.

No deployment was performed by this backfill, and this workstation has no Dokploy access, so no
production log could be inspected even in principle. Whether `v1.1.1` is live on `play.xpfarm.org`
is **not established by anything in this repository**.

**Rollback:** untested. The prior tag is `v1.1.0`; pinning the updater to it is the mechanical
path, but no rollback has ever been rehearsed for this plugin.

## 12. Handoff — PARTIAL

- [ ] Current-state documentation refreshed with release, CI, updater, deployment, and local
      pending state. **NOT DONE by this backfill** — `xpfarm-plugin-toolkit/CURRENT_STATE.md` was
      deliberately left untouched. It already flags this repo as one of four carrying no gate 7a
      checklist record; that flag is now stale in this repo's favour and should be updated by
      whoever owns that document.
- [x] Known limitations, skipped checks, migration notes, rollback guidance, and follow-up owner
      are recorded. This file is that record. Owner: Carmelo Santana.
- [x] Evidence distinguishes source commit, published tag/release, updater state, and deployed
      state without exposing secrets. Source: `test/docker-rig-consolidation`, **local and
      unpushed**. Published: `v1.1.1`. Updater: enrolled, unpinned, enabled. Deployed: **unknown**.

**Follow-ups, in priority order:**

1. Exercise a real death on a stack. The plugin's entire purpose — inventory handling on death —
   has never been observed running. Gate 7a proves only that `onEnable()` does not throw.
2. Audit `/deathdepot <view|set>`'s player lookup for the Floodgate `.`-prefix defect fixed in
   `curse` `0.2.2` (gate 4).
3. Add unit tests; the repository has none.
4. Either substantiate or drop `folia-supported: true`, which is currently an unverified claim.
5. Inspect the published `v1.1.1` release assets directly (gate 9) and run a secrets scan (gate 3).
6. Establish and record the deployed state (gate 11).

## Release log — v1.2.0 (2026-12-13, Paper 26.3 security and CPU pass)

- **Scope.** Retarget to Paper 26.3 (paper-api `26.3.build.273-stable`, `api-version: '26.3'`;
  26.1.2 unsupported since 2026-07-26), fixes from the Codex Sol 5.6 / Daybreak Blue security
  review (see this repo's commit log), and workflow actions pinned to commit SHAs.
- **Gate 6.** `mvn clean verify` on Java 25.0.3: Tests run: 12, Failures: 0, Errors: 0, Skipped: 0, BUILD SUCCESS.
- **Gate 7a/7b.** Full-roster `xpfarm-test-stack matrix up --from-local` on Paper 26.3
  (protocol 777): 23/23 PRESENT, no plugin errors in the boot log. Idle and synthetic-load
  JFR profiles via `tools/xpfarm-cpu-profile`; tick time 0.1 ms. No client join was performed.
- **Gate 8b/9.** Main run `49170977097` completed/success; tag run
  `49171448830` completed/success; assets are exactly one JAR plus `SHA256SUMS.txt`, no
  `original-*`; `sha256sum --check`: `death-depot-1.2.0.jar: OK`.
- **Published as a prerelease on purpose.** Production reported Paper 26.2 on 2026-12-13, and a
  26.3 `api-version` will not load there. The updater follows the latest *stable* release, so
  production keeps the previous version until the operator moves the server to 26.3 and the
  release is flipped with `gh release edit v1.2.0 --prerelease=false --latest`.
