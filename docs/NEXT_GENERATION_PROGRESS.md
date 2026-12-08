# Block Boom — Next Generation Progress

**Session started:** 2026-11-26
**Working tree:** `/home/amiraligrr/Desktop/desktop/block boom`
**Repository note:** Git root is the home directory, not this project. The project itself is untracked; do not run destructive git commands.

## Initial state

- Version in `app/build.gradle.kts`: `versionCode 25`, `versionName 1.2.0`.
- Installed/live baseline: 1.2.0 (versionCode 24 on the server); v25 was registered as a draft for device testing.
- Existing uncommitted work from this session:
  - New V2 home: `ui/v2/HomeV2.kt`
  - New in-game HUD: `ui/v2/GameHudV2.kt`
  - New secondary screens: `ui/v2/SimpleScreens.kt`
  - New routes: Missions / Achievements / Free Coins
  - `GameMode` now includes `BOSS` and `TIME_ATTACK`
  - Top ad slot moved above the NavHost; hidden on Home/Game/Upgrade/Onboarding
  - Support now renders above the ban gate
  - Renderer no longer copies entity lists every frame
- Build status at session start: `:app:assembleMyketRelease` succeeds.

## Constraints observed

- No production deployment, no store upload, no database reset, no destructive migration.
- Backend fixes are source-only; deployment is left to the owner.
- No secrets are reproduced in docs.

## Work log

### 2026-11-26 — mode lifecycle fixes
- Boss Fight retry now restarts the boss that was just attempted instead of recomputing from the campaign checkpoint.
- BOSS/TIME_ATTACK no longer open unused server run sessions.
- Game-over mode label now distinguishes Boss/Time Attack from Stage.
- (continuing)

## Known blockers

- Production purchase verification and referral defects require backend deployment and/or schema migration; source fixes only in this session.
- Full data reset is intentionally not executed.
- Low-end performance profiling requires the physical test device.

---

## Final status — 2026-11-27

- Branch `next-generation` pushed to `origin`.
- Working tree clean.
- Release build: PASS (`:app:assembleMyketRelease`).
- Unit/UI suite: 74/74 PASS.
- PHP structural syntax: 37 files, 0 problems.
- On-device install: blocked — `adb devices` empty.
- Production deployment/migration/data reset: deliberately not executed.
- Added: account XP + cloud mirror, adaptive no-scroll Home, low-RAM static
  backdrop, mode-aware results, backend security fixes, additive schema
  migration, economy design, Robolectric harness repair.
- Next: device verification, mode result/reward completion, secondary screen
  reskin, staging deployment of backend fixes.

## 2026-11-27 — premium visual task + Deep Overhaul queue

- Cinematic cold-start intro wired (real launcher icon, exact creator line,
  process-scoped, skippable, reduced-motion/low-RAM variants).
- HomeV2 is theme-aware; light mode no longer uses the dark background.
- Home/nav icons use the vector AppIcon system; bottom nav is a rounded
  floating iOS/Telegram-style bar.
- Boss Fight removed from the menu; gems removed from UI and local save.
- Game Over is compact and scroll-free; heart is visible immediately.
- In-game header restored to the simpler preferred style.
- Added HomeV2 light/dark smoke tests.
- Full suite: 76/76 PASS. Release APK rebuilt.
- Deep Overhaul audit (`docs/DEEP_OVERHAUL_AUDIT.md`) and phase queue
  (`docs/DEEP_OVERHAUL_QUEUE.md`) created. Phase 2 is queued; no destructive
  changes, migrations, or deployments performed.

## 2026-11-27 — device verification + content loop

- Installed the latest build on the Xiaomi test device (versionCode 25).
- Verified the cold-start intro on-device: real launcher icon, BLOCK BOOM,
  exact creator line, transition into Home.
- Verified the new Home on-device: 3 modes, vector nav, rounded bottom bar,
  no Boss, no gems, top banner/house fallback.
- Added a real “رکورد من” card to Home (level, score, best combo, leaderboard).
- Added a server announcement modal queue, held back during gameplay/upgrade.
- Full suite: 76/76 PASS after the UI changes.
- Device disconnected again before the record-card build could be installed;
  the APK is built locally.
- Deep Overhaul: Phase 1 audit complete, Phase 2 queued.

## 2026-11-27 — Phase 2 slice: online startup gate

- Added `OnlineGate` + `OnlineGateScreen`: real API health check before Home,
  explicit offline vs server-error screens, exact Persian copy and retry.
- Deliberately does not require `NET_CAPABILITY_VALIDATED` (international
  validation can be blocked in Iran); only validated by our domestic API.
- Added `OnlineGateTest` (5 cases).
- Home: blocks now fall; typography centered/enlarged; quick actions moved
  below modes; all three modes visible.
- Sound: layered destruction/coin/boss/combo, stereo width, haptic additions.
- Full suite: 81/81 PASS.
- Ads decision recorded: keep standard Tapsell; no Tapsell Plus migration.
  Current code has banner + rewarded; no interstitial zone is configured yet.
- Latest build installed on the test device; visual re-check blocked by the
  device locking/sleeping.
- Phase 2 remains partially complete: account-sync gating and Stage/Ranked
  consolidation are still pending. No DB/migration/deploy changes.

## 2026-11-28 — two-mode Infinity / large-action pass

- Time Attack removed from enum, engine, HUD and result flow.
- Infinity now auto-advances without wave numbers or a wave-complete card.
- Added build/time pressure to Infinity (strong builds are challenged early;
  normal run targets roughly 90 seconds; not yet tuned on-device).
- Home: Play button removed; two large Classic/Infinity buttons.
- Achievements moved into the former weekly-league slot; leaderboard moved to
  the bottom navigation; quick actions and bottom nav enlarged.
- Tapsell decision recorded: standard SDK only, no Tapsell Plus. Banner and
  rewarded remain; no interstitial zone is configured, so none was faked.
- Full suite: 81/81 PASS. Release APK rebuilt with --rerun-tasks.
- Device disconnected; the final two-mode build could not be installed.

## 2026-11-28 — real news system + final one-screen Home

- Added a real game-news system:
  - `api/news.php` returns only published items, with `?id=` for one item.
  - `admin/news.php` is the only writer: create, edit, publish/unpublish,
    delete, with CSRF, length limits and escaped output.
  - `admin/layout.php` now links the news page.
  - Additive migration `api/migrations/2026_11_28_news.sql`; it was **not**
    executed by this session and can be rolled back with `DROP TABLE news`.
  - App: `NewsManager` fetches, `NewsScreen` swipes between items with page
    dots, scrolls long bodies and loads an optional remote image. The Home
    news card opens the reader; drafts never reach the app.
- Support: `from_admin` now accepts Boolean, 0/1 and yes/no; both speaker
  labels render. Added parser tests so an admin reply cannot regress into a
  player bubble.
- Home final layout:
  - One 820dp composition including quick actions, news and bottom nav,
    scaled exactly to the NavHost so there is no dead band and no scroll.
  - Top-aligned overflow keeps the profile row below the 60dp ad banner on
    short screens (AnimatedVisibility was centring the oversized content).
  - Mode cards 168dp with subtitles; quick actions 104dp; event cards 88dp;
    larger labels; Home clipped to its own bounds so no falling cube can
    cover the ad.
  - Removed the detached crown base line that rendered as a stray stroke.
  - Light/dark smoke tests now pin the same RTL layout direction the app uses.
- Online gate: added an explicit “ادامه با اطلاعات محلی” path; sync and the
  leaderboard stay unavailable until the domestic API answers.
- Full suite: 91/91 PASS. Release APK rebuilt and installed on the Xiaomi
  test device; final Home verified with a live top banner.
- Not verified on-device: Infinity run, support thread with a real admin
  reply, News reader via UI (touch injection is blocked by MIUI). Their
  logic is covered by tests.

## 2026-11-28 — boss 10 fix, support spacing, Instagram

- Fixed the empty level 10: `motherPendingSpawn` was set by `startLevel` but
  never read, so the first boss level opened with no queue and no boss. The
  update loop now spawns the MOTHER once a real field size exists. Covered by
  `BossLevelSpawnTest` (one mother, not duplicated; level 9 unchanged).
- Support screen: header shifted 8dp and list content 14–18dp down so the
  first row no longer sits against the top bar.
- Added a vector Instagram glyph and an Instagram card in Settings
  (`instagram.com/amiraligrr`), alongside the GitHub card.
- Known behaviour, intentionally unchanged: clearing app data does not wipe
  server progress; `PlayerSyncManager` max-merges the account back, so a
  player whose server checkpoint is 10 returns at level 10. A true campaign
  reset needs a server-side reset action and owner approval.
- 94/94 tests pass. Release APK rebuilt.
- On-device verification (2026-11-28, Xiaomi 21061110AG): the final release
  was installed and Home rendered with the live banner. Using a temporary,
  local-only route hook (reverted before the release build) the support screen
  and level 10 were opened: the header/list spacing is clear of the top bar,
  and level 10 shows "مرحله ۱۰" with the MOTHER and progress ۰/۱ instead of an
  empty board. The hook is not present in the shipped APK; release QA routes
  remain debug-only. Screenshots: `device-support-final.png`,
  `device-level10-boss.png`, `device-home-final.png`.

## 2026-11-28 — daily gift fix + one-ball hero pass

- Daily gift card was genuinely unwired after the day's claim: it called an
  empty `onDailyReward` callback instead of opening anything. The card now
  always opens the daily dialog. If the reward is already claimed the dialog
  explains that, shows the countdown to the next one, and disables the claim;
  the countdown comes from `SaveManager.millisUntilNextDailyReward()`.
  `HomeV2SmokeTest` covers the after-claim path.
- First gameplay-identity pass: the separate cannon is gone from the play
  field. The player is now one ball-on-wheels drawn with the equipped ball
  skin (`drawHeroBall`), with a chassis, spinning wheels, ground shadow,
  recoil squash and skin-tinted glow. Cannon skins are removed from the shop;
  only ball skins and backgrounds remain on sale.
- The engine still uses the `cannon` field name for the movement/launch
  position; renaming it would touch collision, coaching, scoring and tests
  without changing the player's experience.
- 95/95 tests pass. Release APK rebuilt.
- Still queued for the next gameplay slice: active tap ability (shockwave),
  manual aiming/charge, and replacing the remaining cannon terminology in
  internal coaching copy.

## 2026-11-29 — active shockwave and one-ball HUD

- Added the first active ability: **ضربه** (shockwave). A compact gold pill
  under pause becomes a countdown while cooling down; tapping it damages and
  lifts only the blocks close to the hero, so it is a rescue, not a level skip.
- Engine owns the 9s cooldown, range, damage and lift; the canvas draws an
  expanding ring from the hero, and the button reads the same cooldown state,
  so a ready-looking button can never be inert.
- No target in range does not burn the cooldown; pausing does not either.
- Tests: damage + lift, no-target, paused, and cooldown rejection. Full suite
  98/98 PASS. Release APK rebuilt.
- Next gameplay slice: manual aim/charge and a boss/wave pass; the automatic
  fire and the engine's internal `cannon` name are still present.

## 2026-11-29 — manual power shot + rolling wheels

- Upward drag on the play field now enters aim mode: auto-fire pauses, a
  trajectory line follows the finger, and releasing fires one charged ball
  (4× damage, +2 pierce, larger and with its own halo). Pausing or cancelling
  the gesture clears the aim; a downward/level aim does nothing.
- Wheels now roll from actual horizontal distance (`Cannon.wheelSpin`) rather
  than from absolute x, so a resize/teleport cannot jump them. Five spokes,
  rim treads and a bright marker replace the old 3-spoke wheel, whose 120°
  symmetry made rotation invisible.
- Coach copy now teaches the upward-drag power shot.
- Tests cover aim/no-auto-fire, release, downward rejection, pause cancellation
  and wheel roll direction. 103/103 PASS. Release APK rebuilt.

## 2026-11-29 — boss HUD and enrage phase

- Boss levels now replace the ordinary block counter with a dedicated MOTHER
  health bar (name, live percentage, red/gold track). Health is mirrored into
  snapshot state only when it visibly changes, so the header does not recompose
  every frame.
- Below 50% the MOTHER enters the enrage phase: the HUD label changes, the
  field shakes, a "خشم باس!" announcement fires once, and satellite spawns
  increase from 1 per bounce / 3 alive to 2 per bounce / 5 alive.
- Removed the emoji from boss and slam announcements; the copy is now plain
  text and the boss bar carries the identity.
- `BossLevelSpawnTest` now also covers full health, half health and the enrage
  transition. 104/104 tests pass. Release APK rebuilt.

## 2026-11-29 — stage waves

- Normal stages are now delivered in 2–3 groups. After a group is nearly
  cleared, a 1.2s break starts the next one with a "موج N از M" announcement;
  the level cannot complete while `blocksNotYetSpawned` is non-zero.
- Boss levels remain one wave. The HUD label shows `موج 1/2 · 0/8` on ordinary
  stages and the ordinary counter on single-wave levels.
- Wave pacing is tested: normal stage splits, boss is one wave, level 31 is
  three waves, and clearing group 1 actually starts group 2 while the run is
  still Playing. 108/108 tests pass. Release APK rebuilt.

## 2026-11-29 — boss completion reward

- Clearing a boss level in Stage now pays a completion bonus
  (`150 + level × 15` coins) on top of the chest and the coins dropped during
  the fight. Record mode does not pay it: its bosses are part of the endless
  score, not campaign progress.
- The level-complete card shows a dedicated "جایزهٔ باس" chip with the crown
  vector and the amount.
- The reward curve has a unit test; 109/109 tests pass. Release APK rebuilt.

## 2026-12-01 — remove the ضربه button

- The owner asked for the side "ضربه" button to be removed. The whole
  shockwave ability was retired (HUD button, engine cooldown/damage/lift,
  canvas ring and its tests). Active control is now the upward-drag power
  shot only.
- Release notes updated; 106/106 tests pass.

## 2026-12-02 — production deploy + news migration

- Backed up the live API/admin PHP files to `/tmp/opencode/bb-live-backup-*`
  (20 files) before changing anything.
- Ran `tools/deploy.sh all` with FTP; live `config.php` was protected by the
  script and not overwritten. Changed endpoints included `news.php`,
  `referral.php`, `submit_score.php`, `tickets.php`, `admin/db.php`,
  `admin/news.php`, `admin/layout.php`, `admin/monitor.php` and
  `admin/verify_purchase.php`.
- Executed the additive news migration through a one-time, token-protected
  runner that was deleted immediately afterwards. The `news` table exists and
  one welcome item is stored as a draft.
- Live checks: `health.php` 200, `news.php` 200 with an empty published list,
  `news.php?id=1` 404 for the draft, `admin/news.php` 200 after login and the
  draft is visible, and the submit-score plausibility response is 400 for an
  impossible score. The deploy script's own endpoint check passed.
- No data was deleted; the only database change was the additive news table
  plus the draft seed.

## 2026-12-08 — store rollout, update gate and notifications

- Public Myket still served 1.1.0/code 22 while the gate allowed 23+; testers
  correctly saw the update prompt but had no new store build. Versions 21 and
  22 were re-enabled temporarily (`min_version` 21); code 25 remains latest.
  Disable them again once 1.2 is live in both stores.
- v25 `store_url` now points at the landing page, so the update prompt opens
  the store buttons instead of a direct APK.
- The admin panel's live `ADMIN_API_KEY` was empty/different from the API key;
  alerts returned `Unauthorized`. Aligned the admin live key to the API key
  (API key unchanged). Auth test now returns 400 "Title and message required"
  instead of 401.
- Landing page: added an admin-managed store-link table/API/page and a top
  install bar. Hero and download CTAs are store-first; direct APK is secondary.
  Myket and Bazaar are enabled in the panel. Live DOM shows three Myket and
  three Bazaar buttons. The public Bazaar URL still returns 404 from this
  network, so it may need to be disabled until the listing is actually live.
- Deployed the updated API/admin PHP and the rebuilt static site.
