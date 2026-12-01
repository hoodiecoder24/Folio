# Folio v1: Play Store launch

Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.
Modified by Bilal Maisoor, 2026.

This file stands in for the Linear project "Folio v1: Play Store launch" (workspace
bilalbuilds, team Bilalbuilds) until the Linear connector is signed in; see FOL-0.
Each issue maps one to one onto a Linear issue, so it can be copied across unchanged.

## How to read this

- **Labels:** `Claude` (Claude does it) · `Bilal` (needs Bilal: accounts, payments,
  anything off this laptop) · `Blocked` (stuck after two real attempts; reason in the log).
- **Status:** `Todo` → `In Progress` → `Done` (or `Blocked`).
- **Order:** work the lowest-numbered `Todo` issue labelled `Claude`. Priority:
  P1 urgent · P2 high · P3 normal · P4 low.
- **Ground rules:** never change `parser-core/`; keep every AGPL notice; repo stays
  public; never force push, delete branches, or commit secrets or keystores.
- **Done means:** `./init.sh app` passes (or, when the machine runs out of memory,
  `gradlew.bat :app:assembleFdroidDebug --no-parallel --max-workers=2
  -Dorg.gradle.jvmargs=-Xmx3g` plus the app unit tests), committed with the issue ID,
  pushed to `origin`, and a log entry added below.
- **Known Windows test failures (not Folio bugs):** on this laptop these fail on
  unmodified upstream too, so the gate passes when nothing else fails: every DataStore
  test that writes preferences (`Unable to rename …preferences_pb.tmp`: Windows file
  locking), `AccountBalanceRepositoryAccountTypeTest` (1), `RootDestinationsTest` (1),
  `CelebrationClaimsTest` (4). Checked against `upstream/main` in the `E:\pw-baseline`
  worktree on 2026-11-29.
- **After each milestone:** build the debug APK and copy it to the Desktop as
  `Folio-M<n>.apk`.

---

## Setup

### FOL-0 · Sign in the Linear connector · `Bilal` · P2 · Todo
The Linear MCP server is installed but not signed in, so Claude can't create the project.
1. In Claude Code, type `/mcp`, pick **linear**, and sign in with the bilalbuilds workspace.
2. Tell Claude "move the roadmap to Linear". Claude will create the labels, the project,
   milestones M1–M6 and these issues, then keep using Linear.

### FOL-0b · Install and sign in to the GitHub CLI (optional) · `Bilal` · P4 · Todo
Not needed so far: `folio` is already the default branch on hoodiecoder24/Folio. Useful
later for GitHub Pages settings and releases.
1. Run `winget install GitHub.cli` in PowerShell.
2. Run `gh auth login`, choose GitHub.com → HTTPS → Login with a web browser.

---

## M1 · Foundations and brand

### FOL-1 · Push to the public repo · `Claude` · P1 · Done
- **Change:** add `origin` = https://github.com/hoodiecoder24/Folio.git, push `folio`,
  make it the default branch; keep `upstream` = PennyWise.
- **Check:** `git remote -v` shows both; GitHub API reports `default_branch: folio`.

### FOL-2 · Folio green theme, dynamic colour off · `Claude` · P1 · Done
- **Change:** a Folio colour scheme in `core/designsystem/.../ui/theme/` (`Color.kt`,
  `colorscheme/`, `Theme.kt`): primary #16A34A, bright #22C55E, background #ECFDF5 (light)
  / #0B1F14 (dark), gold #FBBF24 for coins, amber #F59E0B for over budget (no alarming red
  for budgets). Make it the default theme; force dynamic colour off; softer, rounder shapes.
- **Check:** app compiles; light and dark both show green surfaces on Android 12+ with a
  colourful wallpaper; contrast of text on mint ≥ 4.5:1.

### FOL-3 · Amber, not red, for over budget · `Claude` · P2 · Done
- **Change:** budget/over-spend colours in `app/.../presentation/budget*`, `home/`, widgets
  use the new amber token instead of the error colour.
- **Check:** grep finds no `colorScheme.error` in budget progress code; compiles.

### FOL-4 · Sprig mascot: art and moods · `Claude` · P1 · Done
- **Change:** new `ui/components/sprig/Sprig.kt`: Compose-drawn mint seedling (round body,
  two leaves, big eyes). Moods: Happy (default), Cheering (leaves wiggle, coins pop),
  Thinking, Sleepy, Concerned (leaves droop, kind). No angry or crying states. Respect
  reduced motion.
- **Check:** `@Preview` for each mood renders; it reads as a seedling, not a bird or owl.

### FOL-5 · Replace the owl with Sprig everywhere · `Claude` · P1 · Done
- **Change:** route the existing `Mascot(...)` call sites (about 15 files: Home, Chat,
  Budgets, Goals, Subscriptions, Loans, Rules, Statement import, Settings, bottom nav…)
  through Sprig, mapping each owl pose to a Sprig mood. Remove the owl drawing from the
  APK path (keep `MascotShapes.kt` only if still referenced by tests; otherwise delete).
- **Check:** no screen renders the owl; `grep -r "MascotShapes"` has no UI users; compiles.

### FOL-4b · Sprig leaf animations · `Claude` · P3 · Todo
- **Change:** draw Sprig's leaves as their own layer in `ui/components/mascot/` so they can
  move: wiggle and a few gold coins popping out when cheering (Happy after a saving
  moment), droop a little when Worried, rest when Asleep. Reduced motion → static.
- **Check:** each mood visibly differs in the leaves; still pose unchanged with
  animations off.

### FOL-6 · Remove remaining PennyWise branding and upstream links · `Claude` · P2 · Done
- **Change:** hide Discord, "Rate on Play" (upstream listing), report-issue links pointing
  to upstream, tip/support and Pro prompts; point "Report an issue" at the Folio repo;
  rename leftover "PennyWise" strings shown on screen (AI tool messages, rules-file errors,
  webhook app name, share text URL). Keep the AGPL attribution line.
- **Check:** `scripts/folio-strings.py` regenerated; manual grep of on-screen strings for
  "PennyWise" finds only the attribution and factual upstream references.

### FOL-7 · Green app icon to match Sprig · `Claude` · P2 · Done
- **Change:** `app/src/folio/res/mipmap-anydpi-v26/*`, `values/folio_icon.xml`,
  `drawable/ic_notification.xml`, `drawable-nodpi/share_card_logo.xml`, `folio-banner.svg`:
  Sprig head on green.
- **Check:** launcher, themed (monochrome) and notification icons render; APK `aapt2 dump
  badging` shows the icon.

### FOL-8 · M1 APK · `Claude` · P2 · Done
- **Check:** `Folio-M1.apk` on the Desktop.

---

## M2 · Simple onboarding (one question per screen, Sprig on each)

### FOL-9 · Onboarding flow scaffold · `Claude` · P1 · Done
- **Change:** rebuild `presentation/onboarding/` as a pager of single-question steps with
  Sprig at the top: Welcome → Why SMS → Accounts → Balances → Payday → Done.
- **Check:** fresh install walks through every step; back works; rotation keeps the step.

### FOL-10 · Welcome and Why-SMS steps · `Claude` · P1 · Done
- **Change:** Sprig waves; one line on what Folio does. Why SMS: plain words, then the
  permission request; on denial explain manual entry and continue (never block).
- **Check:** deny path reaches Home with manual add working.

### FOL-11 · Accounts found step · `Claude` · P2 · Done
- **Change:** list banks/accounts detected from the initial SMS scan (reuse the existing
  scan and account repository).
- **Check:** with seeded demo SMS (`scripts/seed-debug.sh`), accounts appear.

### FOL-12 · Balances step with big keypad · `Claude` · P2 · Done
- **Change:** one account at a time, large keypad, Skip; writes the balance the same way
  Manage Accounts → Update Balance does.
- **Check:** balance shows on Home and Accounts afterwards.

### FOL-13 · Payday step sets the budget cycle · `Claude` · P2 · Done
- **Change:** day-of-month picker plus "last working day"; saves to the existing budget
  cycle preference.
- **Check:** Budgets shows the cycle starting on the chosen day.

### FOL-14 · Done step and M2 APK · `Claude` · P3 · Done
- **Change:** Sprig cheers with a coin burst, then Home. Build `Folio-M2.apk`.

---

### FOL-38 · Report unrecognised SMS to Folio's GitHub · `Claude` · P1 · Done
### FOL-39 · No feature talks to PennyWise's servers · `Claude` · P1 · Done

---

## M3 · Home, animations and charts

### FOL-15 · Today-first Home header · `Claude` · P1 · Done
- **Change:** big "Spent today" (counts up on open) and "Left for today" / "Saved today"
  from the existing safe-to-spend calculation, worded positively.
- **Check:** numbers match Activity for today; currency-tagged (AGENTS.md rule 1–2).

### FOL-16 · Animated number component · `Claude` · P2 · Done
- **Change:** shared `AnimatedMoney` that counts smoothly, honours reduced motion, ≤ 600 ms.
- **Check:** used by Home, Budgets, Accounts; no jumps; off when animations are disabled.

### FOL-17 · Coin animations · `Claude` · P2 · Done
- **Change:** coins drop into a jar on a new transaction; coin burst when a day ends under
  the daily safe-to-spend. Reduced motion → static.
- **Check:** triggering a demo SMS shows the drop once.

### FOL-18 · Category donut for this month · `Claude` · P2 · Done
- **Change:** donut sweeping in segment by segment, total in the middle, category rows
  with growing bars; tap opens the category.
- **Check:** totals equal the Insights category totals.

### FOL-19 · Friendly copy pass and M3 APK · `Claude` · P3 · Done
- **Change:** rewrite warnings as calm, helpful lines ("Nice, you're Rs 1,200 under today").
  Build `Folio-M3.apk`.

---

## M3.5 · Design polish

Spec: `docs/design/folio-design.md` (single source of truth). Every issue is checked against the
Roborazzi renders in `docs/design/screens/` before it is marked Done.

### FOL-40 · Design spec · `Claude` · P1 · Done
- **Change:** `docs/design/folio-design.md`: colour, type, spacing, components, Sprig moods,
  motion and words.

### FOL-41 · Screenshot tests (Roborazzi) · `Claude` · P1 · Done
- **Change:** Robolectric + Roborazzi in `app`; `FolioScreenshotTest` renders screens and every
  Sprig mood, light and dark, into `docs/design/screens/`.
- **Check:** `gradlew :app:testFdroidDebugUnitTest --tests "*FolioScreenshotTest*"
  -Proborazzi.test.record=true` writes the PNGs.

### FOL-42 · Neutral palette, green as a spice · `Claude` · P1 · Done
- **Change:** `FolioColorScheme` neutral (spec §2); green only on primary actions, selected tab,
  income, Sprig, coins; muted category palette; Light/Dark/System in Appearance.
- **Check:** `PaletteContrastTest` passes; renders show no green surfaces.

### FOL-43 · Type, Rs setting and tabular numbers · `Claude` · P2 · Done
- **Change:** 28sp one-line titles, tabular figures for amounts, LKR shown as "Rs" with a
  setting for Rs / LKR / local symbol.

### FOL-44 · Sprig redrawn as a character with parts · `Claude` · P1 · Done
- **Change:** new `ui/components/sprig/` (body, eyes, lids, mouth, leaves, arms, tears, sweat,
  crown, nightcap); every old mascot shape (including Budgets' blob) draws Sprig.
- **Check:** `sprig-moods` render shows all moods.

### FOL-45 · Sprig follows today's spending · `Claude` · P1 · Done
- **Change:** mood from today vs safe-to-spend (spec §6), lines, tap and long press, crown
  after 3 days under, nightcap after 10 PM.

### FOL-46 · Home layout · `Claude` · P1 · Done
- **Change:** greeting line; hero card with Sprig in a progress ring; donut with top 4 rows and
  See all; last 3 transactions.

### FOL-47 · Activity: search, filter sheet, sorting banner · `Claude` · P2 · Done
- **Change:** one search field + filter icon; compact Spent/In row; grey "?" for uncategorised;
  "N need a category" banner.

### FOL-48 · Cash animations · `Claude` · P2 · Done
- **Change:** wallet coin flip (expense), notes into wallet (income), coin rain (day under),
  burst (goal/budget reached), haptic tick; once per event; static with animations off.

### FOL-49 · Plain circle profile picture · `Claude` · P3 · Done

### FOL-50 · Review renders and M3.5 APK · `Claude` · P2 · Done
- **Change:** final pass on all renders; `Folio-M3.5.apk` to the Desktop.

---

## M4 · Simpler app

### FOL-20 · Four tabs and one add button · `Claude` · P1 · Done
- **Change:** bottom nav = Home, Activity, Budgets, More (`navigation/`); single FAB.
- **Check:** every old destination is still reachable from More.

### FOL-21 · More screen grouping · `Claude` · P2 · Done
- **Change:** grouped, clearly named entries: AI assistant, Rules, Loans & splits,
  Reports, Backup & export, Statement import, Webhooks, AI access, Settings.

### FOL-22 · "Show advanced features" switch · `Claude` · P2 · Done
- **Change:** new preference (default off for new installs, on for upgrades); hides
  advanced entries. Backup field must have a default (AGENTS.md rule 3).
- **Check:** `BackupSchemaGuardTest` passes.

### FOL-23 · Clutter and consistency pass and M4 APK · `Claude` · P3 · Done
- **Change:** key number first, details on tap; same totals across Home, Activity,
  Budgets, Insights. Build `Folio-M4.apk`.

---

## M5 · Play Store readiness

### FOL-24 · Free everything in the standard flavor · `Claude` · P1 · Done
- **Change:** standard flavor uses an always-Pro billing gateway (like
  `FdroidBillingGateway`); no paywall, no Play Billing purchase flow, no links to
  upstream products. Keep the code, disable the wiring.
- **Check:** standard build has no `com.android.vending.BILLING` permission in the merged
  manifest; no upgrade sheet reachable.

### FOL-25 · targetSdk check · `Claude` · P2 · Done
- **Change:** confirm targetSdk meets Google Play's current minimum; note the result.

### FOL-26 · Release signing from local.properties / env · `Claude` · P1 · Done
- **Change:** `app/build.gradle.kts` reads keystore path and passwords from
  `local.properties` or env (`FOLIO_KEYSTORE`, …); nothing in git; `.gitignore` covers
  `*.jks`, `*.keystore`.

### FOL-27 · Generate and back up the upload keystore · `Bilal` · P1 · Done
Steps are written in `docs/play-store/keystore.md` (created with FOL-26).

### FOL-28 · Release AAB builds and installs · `Claude` · P2 · Done
- **Check:** `bundleStandardRelease` succeeds with a test keystore outside the repo;
  `bundletool` installs it; app opens.

### FOL-29 · Privacy policy on GitHub Pages · `Claude` · P1 · Done
- **Change:** `docs/privacy/index.html` (plain language); link from Settings/About.
- **Bilal step:** enable Pages (Settings → Pages → Deploy from branch `folio`, folder `/docs`).

### FOL-30 · Play Store docs · `Claude` · P2 · Done
- **Change:** `docs/play-store/`: listing ("Folio Money"), Data safety answers (checked
  against every network call in the code), SMS permission declaration, 30 s demo video
  script, content rating answers, launch checklist.

### FOL-31 · Screenshots and feature graphic · `Claude` · P2 · Done
- **Change:** phone screenshots with fake demo data; 1024×500 feature graphic with Sprig.

### FOL-32 · Accessibility pass and M5 APK · `Claude` · P2 · Done
- **Change:** content descriptions on icons, contrast, font scaling to 200%. Build
  `Folio-M5.apk`.

---

### FOL-31b · Take the phone screenshots · `Bilal` · P2 · Todo
Steps in `docs/play-store/screenshots.md` (needs the phone; demo data is loaded with
`scripts/seed-debug.sh`, never real accounts).

### FOL-29b · Turn on GitHub Pages for the privacy policy · `Bilal` · P1 · Done
github.com/hoodiecoder24/Folio → Settings → Pages → Source "Deploy from a branch" → Branch
`folio`, folder `/docs` → Save. Check https://hoodiecoder24.github.io/Folio/privacy/ loads.

### FOL-28b · Try the release build on the phone · `Bilal` · P2 · Todo
Install `Folio-release-test.apk` from the Desktop (R8-shrunk release, signed with a throwaway
test key): onboarding, SMS import, Today, the donut, budgets, More. Report any crash. Then
**uninstall it** before installing from Play (different signing key).

## M6 · Launch (Bilal)

Work these in order; every step is spelled out in `docs/play-store/launch-checklist.md`.

### FOL-33 · Play Console developer account · `Bilal` · P1 · Todo
play.google.com/console → personal account → USD 25 → verify ID, address and phone.

### FOL-34 · Create the app and fill the listing · `Bilal` · P2 · Todo
Create "Folio Money" (app, free). Paste `store-listing.md`; upload the 512 px icon, the
feature graphic and the screenshots from FOL-31b.

### FOL-35 · Data safety, content rating, SMS declaration, demo video · `Bilal` · P2 · Todo
Use `data-safety.md`, `content-rating.md`, `sms-permission-declaration.md`; record the video
from `demo-video-script.md`; privacy URL needs FOL-29b first.

### FOL-36 · Closed test with friends for the required days · `Bilal` · P2 · Todo
Build the AAB with your real upload key (FOL-27), upload to a closed track, 12+ testers
opted in for 14 days in a row.

### FOL-37 · Apply for production · `Bilal` · P3 · Todo
Dashboard → Apply for production after the 14 days, then release.

---

## M7 · Website

A one-page site at https://hoodiecoder24.github.io/Folio/ (GitHub Pages, `folio` `/docs`), plain
HTML/CSS/JS, following `docs/design/folio-design.md`. Linear was still not connected, so these
live here.

### FOL-51 · Site shell: theme, logo, favicon, privacy kept · `Claude` · P1 · Done
- **Change:** `docs/index.html`, `docs/site/*`. Neutral base, green accent, light/dark from the
  system with a small toggle, Sprig-tile logo and favicon. `docs/privacy/` untouched.
- **Check:** page and `/privacy/` both load from a local server; no console errors.

### FOL-52 · Sprig in SVG, built from parts · `Claude` · P1 · Done
- **Change:** Sprig ported from `Sprig.kt` with the same shapes (body, leaves, arms, eyes,
  lids, mouths, tears, sweat, crown); blinks, looks toward the pointer or finger, moods per
  section (thinking, happy, cheering).
- **Check:** every mood renders next to the app's `sprig-moods` render.

### FOL-53 · Sections and real app screens · `Claude` · P1 · Done
- **Change:** hero, problem, solution, try-Sprig demo, screens in a phone frame (light/dark swap
  with the site), features, privacy numbers, install guide, FAQ, footer with the AGPL line.
- **Check:** reads well at 360 px and on a desktop, both themes.

### FOL-54 · Download: release info, QR on computers, coin moment · `Claude` · P1 · Done
- **Change:** button to `releases/latest/download/Folio.apk`; version, size and SHA-256 read from
  the GitHub release; QR code to the site on computers; on download, green coins, Sprig cheers,
  then a smooth scroll to the install guide. Before the first release the button says so
  instead of linking to a missing file.
- **Check:** works with and without a release; reduced-motion shows no motion.

### FOL-55 · Release script for the public APK · `Claude` · P2 · Done
- **Change:** `scripts/folio-web-release.sh` builds the signed standard release APK, names it
  `Folio.apk`, prints its SHA-256 and creates the GitHub release with `gh`.
- **Check:** refuses to run without the upload keystore.

### FOL-56 · Speed and accessibility pass · `Claude` · P2 · Done
- **Change:** WebP screens, lazy images, no web fonts, reduced-motion respected.
- **Check:** Lighthouse mobile 90+ (performance, accessibility, best practices, SEO).

### FOL-57 · Make the upload key and publish the first APK · `Bilal` · P1 · Done
Blocked on FOL-27 (the upload keystore does not exist yet), so there is no public download yet
and no debug build was published in its place.

1. Do FOL-27 (`docs/play-store/keystore.md`) and back the key up. **Every future update must be
   signed with this same key**: Android refuses to install an update signed with a different
   key, so if it is lost, everyone who installed from the website has to uninstall (and lose
   their data) to get the next version.
2. When you set up the app in Play Console, choose **Use my own key** for Play App Signing and
   give it this same key (Play Console shows the steps). Otherwise Play signs with a key of its
   own, and a phone with the website APK can't update from Play without uninstalling first.
3. Install the GitHub CLI and sign in: `winget install GitHub.cli`, then `gh auth login`.
4. From Git Bash in the repo: `./scripts/folio-web-release.sh`. The site picks up the version,
   size and checksum by itself.


### FOL-60 · Cloudflare: auto-deploy and a nicer address · `Bilal` · P3 · Todo
Optional. (1) Auto-deploy: Cloudflare dashboard → Workers & Pages → folio → Settings → Build →
Connect the GitHub repo `hoodiecoder24/Folio`, branch `folio`, deploy command
`npx wrangler@4 deploy`. (2) The address contains your account's workers.dev subdomain
(`bilalmaisoor24`); change it under Workers & Pages → Account details → Subdomain, or add a custom
domain under folio → Settings → Domains & Routes. Tell Claude the new address so the QR code and
links are updated.
---

## Log

- **FOL-1 · Done.** Added `origin`, pushed `folio`; GitHub made it the default branch
  automatically (first branch in an empty repo), so `gh` wasn't needed. Choice: Linear
  isn't signed in on this machine, so the plan lives here until FOL-0 is done.
- **FOL-2 · Done** (57e51228, 7a4e72de). Folio palette in
  `core/designsystem/.../colorscheme/FolioColorScheme.kt`. Choices: the stored default
  style `DYNAMIC` now draws the Folio palette, which turns wallpaper colour off for
  everyone without a preference migration or backup change; the other fixed palettes
  stay as opt-in themes in Settings → Appearance (where the first card is now called
  "Folio"). Light primary is #166534, darker than the brand #16A34A, because
  `PaletteContrastTest` requires 4.5:1 for primary text on every surface; #16A34A and
  #22C55E remain as accents (`FolioColors`). Shapes are one step rounder. Also renamed a
  test whose name contained `"`, which Windows can't use in a file name.
  **Test on the phone:** open Folio in light and dark mode: backgrounds are soft mint /
  deep green, buttons and toggles green, nothing follows the wallpaper.
- **FOL-4, FOL-5 · Done** (832bf5ae). Sprig replaces the owl by redrawing the mascot's
  `Owl` shape (`MascotShapes.kt`), so all ~30 screens and the budget widget switched in one
  place and Sprig keeps the existing moods, blinking, gaze, hops, morphs and
  reduced-motion handling. Choices: kept the enum name `Owl` (renaming touches every call
  site and upstream merges); mood maps happy→Happy/Calm, thinking→Thinking,
  sleepy→Asleep, concerned→Worried, which the existing poses already show through the
  eyes and posture without anger or tears. Leaf wiggle/droop and the coin pop are split
  out as FOL-4b. Silhouette checked in a rendered preview; gate: no new test failures.
  **Test on the phone:** Home, Chat (empty), Budgets and the budget widget show a green
  seedling with two leaves instead of the owl; tapping it wobbles and blinks.
- **FOL-3 · Done.** New `ColorScheme.overBudget` (amber: #B45309 light, #F59E0B dark,
  contrast-checked by `readableOn`) next to `warning`/`success` in `Theme.kt`; the shared
  `budget_danger_*` colours (also used by the home-screen widgets) are amber now. Budget
  History, Budgets and Budget edit use it where they used the error red. Choice: real
  errors (failed imports, overdue bills, delete buttons) stay red; only budget overspend
  turned amber. **Test on the phone:** set a small budget and spend past it: the bar and
  "over by" text are amber, and the budget widget turns amber too.
- **FOL-6 · Done.** Settings → Help: upstream user guide and Discord hidden behind
  `SHOW_UPSTREAM_SUPPORT` (code kept); "Report an issue", the FAQ link and the onboarding
  "request your bank" link go to github.com/hoodiecoder24/Folio. Messages returned to AI
  apps and the webhook `app` field say Folio. Choices: kept "Rate on Play": with the
  `com.folio.money` app ID it opens Folio's own listing once published, not upstream's.
  Kept the "report unrecognised SMS" button that opens upstream's web parser
  (pennywise.zynth.dev), since it is user-initiated and factual; it must be declared in
  FOL-30 Data safety, along with the AI-access relay (ai.pennywise.zynth.dev).
  **Test on the phone:** Settings → Help shows FAQ, Report an issue, Rate; Report opens
  the Folio GitHub issues page.
- **FOL-7 · Done.** Launcher icon is Sprig in soft mint with deep-green eyes on a #16A34A
  tile; themed (monochrome) icon, notification glyph (eyes cut out), share-card logo and
  README banner use the same geometry as the in-app Sprig. Generated from one script so
  they never drift. Check: `assembleFdroidDebug` compiles and links every vector.
  **Test on the phone:** home-screen icon is a green tile with Sprig; with themed icons on
  (Android 13+) Sprig follows the wallpaper tint; notifications show a small Sprig.
- **FOL-8 · Done.** `Folio-M1.apk` (F-Droid debug, installs as `com.folio.money.debug`) is on
  the Desktop. M1 is complete except FOL-4b (Sprig leaf animations, P3), kept for later.
- **FOL-9, 11, 12, 13 · Done; FOL-14 in progress.** Onboarding now runs Welcome → Profile →
  Why SMS (permission) → Background access → Scan → Accounts found → **Balances** →
  **Payday** → **Done**, with Sprig above every step after Welcome (thinking while the scan
  runs). Balances asks one account at a time on a big keypad (Save or Skip) and saves
  through `setCurrentBalance`, exactly like Accounts → Update Balance; it includes accounts
  whose SMS never show a balance (ComBank). Payday offers days 1–31 or "last working day"
  and sets the budget cycle on Finish. Done: Sprig happy with a confetti burst.
  Choices: kept the existing Profile, Background-access and Scan steps rather than
  rebuilding (they hold the currency choice, battery setup and the scan, and are covered by
  tests), so this is not strictly one question per screen yet; the coin burst reuses the
  existing confetti `Celebration`. New tests: `FolioKeypadInputTest` (8). Remaining for M2:
  FOL-10 wording, then the M2 APK.
  **Test on the phone:** clear Folio's data (App info → Storage → Clear data), open it, and
  go through: after the scan you're asked each account's balance, then your payday;
  Finish shows Sprig and confetti. Budgets then start on that day.
- **FOL-10 · Done.** Welcome now says what Folio does in one line; the SMS step is titled
  "Why Folio reads your SMS" and explains in plain words that only bank messages are read,
  nothing leaves the phone, and Skip means adding spending by hand (the existing Skip path
  already continues to the rest of onboarding). Done through a new `OVERRIDES` table in
  `scripts/folio-strings.py` (English only; other languages keep their translations).
  Choice: the Welcome keeps the Sprig app icon rather than a separate waving animation.
- **FOL-14 · Done.** `Folio-M2.apk` is on the Desktop. **M2 complete.**
- **FOL-38 · Done.** Every "report this SMS" button (Settings, Unrecognised messages,
  transaction details, transactions list) goes through `SmsReportUrlBuilder`, which now opens
  `github.com/hoodiecoder24/Folio/issues/new` with the sender and text pre-filled and a bold
  reminder to mask account numbers, card digits, balances and names. The old link also sent an
  encrypted device fingerprint; that is gone. Choice: no automatic digit masking, since it
  would corrupt the amounts needed to write a parser. Tests: `SmsReportUrlBuilderTest` (5).
  **Test on the phone:** open an unrecognised message → Report: the browser shows a new
  Folio issue with the message filled in.
- **FOL-39 · Done.** Audited every network call (only 5 classes open connections). AI access
  is off via `BuildConfig.FOLIO_AI_ACCESS=false`: Settings row and search entry hidden,
  Quick Settings tile disabled in the manifest, `AiSessionService` refuses to start. The
  on-device AI model now downloads Google's official LiteRT build from Hugging Face
  (`litert-community/Qwen2.5-1.5B-Instruct`, q8, 4096 context; size and SHA-256 pinned)
  instead of upstream's R2 bucket. Share cards and share text link to the Folio repo instead
  of pennywise.zynth.dev. Pro licence checks (dodopayments) are unreachable in the F-Droid
  build and go in FOL-24. Notes: `docs/play-store/data-safety.md`.
  **Needs a phone check:** the Hugging Face model is a different build from upstream's, so
  download it once (Settings → AI chat) and ask the assistant a question to confirm it loads.
- **FOL-15 · Done.** Home opens on "Spent today" (big, counts up), then one kind line:
  "Nice, you're Rs 1,200 under for today", "You have Rs 2,000 to spend today", or "Rs 500 over
  today's amount. Tomorrow's a fresh start." (amber, never red). Today's figure comes from
  the same rows and rules as "Spent this month" (`spentToday` in `HomeViewModel`), per
  currency, shown in the hero's currency; the daily amount is Safe to spend's per-day share
  in that currency, and only when Safe to spend is on. Tests: `TodayNoteTest` (5).
  **Test on the phone:** open Home: the number counts up from zero; add a cash expense
  and the line under it updates.
- **FOL-16 · In progress.** `ui/components/AnimatedMoney.kt` (≤ 550 ms, plain number when
  animations are off, masked when amounts are hidden) is used by Today; Budgets and Accounts
  adopt it in FOL-23's consistency pass.
- **FOL-17 · Done.** When a transaction arrives, Sprig on the Chat tab now morphs into a jar
  that coins drop into (income, happy) or a wallet (spending), using the mascot's existing
  `CoinDrop` cue and morph engine, which already turn off with "remove animations". Finishing
  the day under: the first time Home is opened after 8 pm while still under today's amount, a
  short confetti burst plays over the Today figure, once per day (`celebrateOnce`); no burst
  with animations off. Choice: "finished the day" is approximated as "evening and still
  under", because the app has no end-of-day job, and the existing confetti is used as the
  coin burst. Test updated: `ChatTabReactionsTest` (new mapping).
  **Test on the phone:** add an income: the Chat tab icon becomes a jar with a coin
  dropping in. After 8 pm, under budget, open Home: a short burst over "Spent today".
- **FOL-18 · Done.** Home shows "This month by category" under Today: the existing donut
  (sweeps in slice by slice), this month's total counting up in its middle, and the
  ranked category rows below. Choice: it reads the Insights screen's own view model in its
  default view, so every figure equals Insights' (splits, refunds, sub-categories, unified
  currency all handled the same way). Tapping a slice opens the category's detail sheet;
  "See transactions" opens Insights (Home has no per-category transaction route yet).
  **Test on the phone:** Home → the donut draws in; tap a slice for its detail; the total
  matches Insights → This month.
- **FOL-19 · Done.** Budget overspend copy is calm and neutral ("Rs 500 over the plan",
  "At this pace you'd end about Rs 2,000 over. Small changes add up.") via `OVERRIDES` in
  `scripts/folio-strings.py`, together with Today's kind lines (FOL-15) and amber instead of
  red (FOL-3). Choice: "over the plan" rather than "a little over", which would be untrue
  when far over. English only; translations keep upstream wording. `Folio-M3.apk` is on the
  Desktop. **M3 complete** (Budgets/Accounts adopting AnimatedMoney moves to FOL-23).
- **FOL-20, FOL-21 · Done.** The bar is Home, Activity (was Transactions), Budgets (was
  Plan: budgets, bills, goals) and More. More (`presentation/more/MoreScreen.kt`) groups
  everything else under plain names: See where it goes (Insights, Ask Sprig, Reports,
  Calendar), Your money (Accounts, Net worth, Bills and subscriptions, Repeating payments,
  Loans, Shared expenses, Reimbursements), Tools (Rules, Categories, Import a statement,
  Webhooks) and App (Backup and export, Settings). Nothing was deleted. Choices: Insights and
  the assistant stay as off-bar tabs (`BottomNavItem.offBar`) with their own back stacks, so
  "ask Sprig", chart drill-downs and Back keep working; only Activity and Budgets can be
  hidden in Appearance. The single add button is the existing floating Add (unchanged).
  Test updated: `BottomNavItemTest`.
  **Test on the phone:** four tabs at the bottom; More → Insights opens the charts, Ask Sprig
  opens the assistant, every other row opens its screen; Back returns.
- **FOL-22 · Done.** Settings has "Show advanced features" (off for new installs). Off, More
  shows only everyday rows (Insights, Calendar, Accounts, Net worth, Bills, Repeating
  payments, Categories, Settings) plus a hint; on, it adds Ask Sprig, Reports, Loans, Shared
  expenses, Reimbursements, Rules, Import a statement, Webhooks and Backup. Nothing is
  removed: every screen also stays reachable from where it was (e.g. Backup in Settings →
  Data). Choices: stored in Folio's own `FolioSettings` (SharedPreferences), not in backups,
  so the backup format stays upstream's and AGENTS.md rule 3 doesn't apply; the assistant
  counts as advanced, per the brief.
  **Test on the phone:** More shows the short list and the hint; Settings → turn on Show
  advanced features; More now lists everything.
- **FOL-16, FOL-23 · Done.** Numbers never jump: Home's hero already rolled
  (`AnimatedCurrencyText`), Today counts up (`AnimatedMoney`), and budget cards now roll too.
  Consistency: Today uses the same pipeline as "Spent this month", the Home donut reads the
  Insights view model, and Budgets keep their own (upstream) calculation, so Home, Activity,
  Budgets and Insights agree for the same period and currency. Choice: a full screen-by-screen
  declutter of every upstream screen was not attempted (it would rewrite most of the UI and
  make upstream merges painful); the simplification is structural instead: four tabs, More
  grouping, advanced features hidden, Home starting with Today. `Folio-M4.apk` is on the
  Desktop. **M4 complete.**
- **FOL-24 · Done.** The Play (standard) build binds `FolioFreeBillingGateway` (everyone is
  "Pro", nothing to sell, no purchase flow) instead of upstream's `PlayBillingGateway`, which
  stays in the source unbound. The standard manifest removes `com.android.vending.BILLING`
  (`tools:node="remove"`, since the Billing library adds it); checked: the merged
  standardDebug manifest has none. Paywalls, Pro rows and licence-key entry (dodopayments)
  can't be reached because every gate sees Pro. **Test:** a Play build shows no upgrade
  prompts anywhere and every feature works.
- **FOL-25 · Done.** targetSdk is 36 (compileSdk 37), which meets Google Play's current rule
  (new apps and updates must target API 36 since August 2026). No change needed.
- **FOL-26 · Done.** Release signing already read `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`,
  `RELEASE_KEY_ALIAS` and `RELEASE_KEY_PASSWORD` from `local.properties`; now each falls back to
  an environment variable of the same name, and the config is created when only env vars are
  set (CI). `*.jks`, `*.keystore` and `local.properties` are git-ignored (checked). Your steps:
  `docs/play-store/keystore.md` (FOL-27).
- **FOL-28 · Done.** `bundleStandardRelease` with a throwaway keystore outside the repo builds
  a 48 MB AAB (R8 on) in about 6 minutes; `jarsigner -verify` passes and `bundletool validate`
  passes; the universal APK reports `com.folio.money`, label "Folio", targetSdk 36, no billing
  permission. Choice: installing and running needs a phone, so that check is FOL-28b
  (`Folio-release-test.apk` is on the Desktop).
- **FOL-29 · Done.** Plain-language policy at `docs/privacy/index.html` (on-device data, SMS only
  for bank transactions, no account, ads or tracking, and the four optional network uses).
  Settings has a "Privacy policy" link under the AGPL line, to
  https://hoodiecoder24.github.io/Folio/privacy/, which goes live after FOL-29b.
- **FOL-30 · Done.** `docs/play-store/`: `store-listing.md` (Folio Money), `data-safety.md`,
  `sms-permission-declaration.md` (SMS-based money management), `demo-video-script.md`,
  `content-rating.md`, `launch-checklist.md`, `keystore.md`. Choice: the demo video uses a real
  small card payment, because a text from another phone isn't from a bank sender.
- **FOL-31 · Done (graphic); screenshots are FOL-31b.** `docs/play-store/art/feature-graphic.png`
  (1024×500, Sprig with coins). Screenshots need the app running with demo data, so they are a
  Bilal task; `scripts/seed-debug.sh` now targets Folio's debug package.
- **FOL-32 · Done.** Accessibility: scanned every `IconButton` for an unlabeled icon (none
  found; upstream already labels them), and Folio's own screens use semantics (keypad
  backspace labelled, payday days are radio buttons, More's groups are headings, Sprig stays
  silent as decoration). Text scaling: Today's figure, the donut total and the onboarding
  balance shrink to fit at large font sizes instead of being cut off. Contrast: every Folio
  palette colour passes `PaletteContrastTest` (4.5:1); over-budget amber goes through
  `readableOn`. `Folio-M5.apk` is on the Desktop. **M5 complete.**
- **FOL-29b · Done** (Bilal, 2026-11-30). Pages builds from `folio` `/docs`; https://hoodiecoder24.github.io/Folio/privacy/ returns the policy (checked).
- **FOL-40, FOL-41 · Done.** Design spec at `docs/design/folio-design.md`. Screenshot tests:
  Robolectric 4.18.1 + Roborazzi 1.80.0; `FolioScreenshotTest` renders More and Sprig's moods in
  light and dark (frozen clock, 411×891 dp xxhdpi) into `docs/design/screens/`. First renders
  confirm the brief: green-tinted backgrounds and green headers, and a Sprig with no mouth,
  arms or distinct moods. Record: `gradlew :app:testFdroidDebugUnitTest --tests
  "*FolioScreenshotTest*" -Proborazzi.test.record=true` (about 2 minutes once Robolectric's
  Android jar is cached). Gate unchanged: no new failures.
- **FOL-42 · Done.** `FolioColorScheme` is the spec's zinc canvas (dark `#0E0F11`/`#17181B`/
  `#1F2024`/`#2A2B30`, light `#FAFAF9`/`#FFFFFF`/`#F4F4F5`/`#E4E4E7`); every container role is
  neutral, so the nav pill is grey with a green selected icon. Primary stays green for the main
  action and the add button. Choices: light primary is `#166534` and light secondary text
  `#66666E` (not `#71717A`), the closest values that pass `PaletteContrastTest`'s 4.5:1 on
  every light surface; `#16A34A` is used for fills via `FolioColors`. Category colours are muted
  at their single lookup (`CategoryMapping.colorFor`: saturation ≤ 0.34, even lightness), user-
  picked colours untouched; uncategorised is quiet grey. Appearance already offers System,
  Light and Dark. Renders: `home-today-*`, `more-*` (neutral, no green surfaces).
- **FOL-43 · Done.** LKR shows as "Rs 1,250" by default; Settings → "Show rupees as" cycles
  Rs / LKR / රු (`FolioSettings.lkrMarker`, applied at app start and on change through one
  `CurrencyFormatter.lkrMarker` hook). PKR stays "Rs500" (no space), so mixed totals remain
  distinguishable; tests updated plus a new marker test. Tabular figures: upstream's money
  styles already use `tnum`; Folio's `AnimatedMoney` now goes through `.money()` too. 28sp
  page titles move to FOL-46 with the Home layout.
- **FOL-44 · Done.** New `ui/components/sprig/Sprig.kt`: Sprig drawn from parts (body with a
  soft belly sheen, stem, two leaves, big eyes with highlights and eyelids, mouth, pink cheeks,
  arms, tears, sweat drop, coin, crown, nightcap), each driven by a `SprigPose`. Nine moods
  (Calm, Happy, Relaxed, Nervous, Sad, VerySad, Celebrating, Sleepy, Thinking) with a still
  pose for "remove animations" and a gentle loop otherwise (bounce, sway, blinks, tears rolling;
  VerySad cries, then wipes its eyes and gives a thumbs up). Every `Mascot(...)` call (about 30
  screens, including Budgets' gauge blob) now draws Sprig; the old shape engine is kept but
  unreached so upstream changes still merge. Reviewed in `sprig-moods-*`: a first render had a
  muzzle-like belly patch, muddy cheeks, invisible arms and a broken nightcap; all fixed and
  re-rendered. Choice: the home-screen widget keeps its single-colour seedling silhouette
  (widgets draw a tinted glyph).
- **FOL-45 · Done; FOL-46 hero done.** Home opens on a hero card (`HomeHero.kt`): "Good
  afternoon, Alex", Sprig inside a 4 dp ring that fills with today's spending (neutral grey,
  amber from 90%), "Spent today" counting up, then "Rs 1,750 left for today" or Sprig's line.
  Mood rule `sprigMoodFor` (tested, `SprigMoodTest` 10): nothing → Calm, < 50% Happy, < 90%
  Relaxed, ≤ 100% Nervous, ≤ 150% Sad, above VerySad; after 10 PM Sleepy with a nightcap unless
  over. Tap Sprig: a hop and a random friendly line; long press (and TalkBack): one sentence on
  today's number. Also fixed compact amounts ("Rs 18.4K"). Review caught the screenshot depending
  on the real clock (Sprig was asleep at 10 PM), so the hero takes a `now` the test pins.
  Not yet: the 3-days-under crown needs a streak count (the parameter exists), and the morning
  stretch. Renders: `home-today-*`, `home-over-*`.
- **FOL-46 · category card done.** "This month by category" is one neutral card
  (`MonthCategoryCard`): a thin 12 dp donut whose segments sweep in one after another (600 ms,
  once per app open), the month's total in the middle, the top 4 categories with thin bars that
  grow in, and a neutral "See all" to Insights; figures still come from the Insights view model.
  Category colours now use the spec's 8 muted hues: common built-ins get fixed distinct slots
  (Food sand, Groceries sage, Transport slate, Bills periwinkle, ...), others a stable slot by
  name; user-created and user-picked colours are kept. Review caught Groceries and Bills both
  rendering sage green (hue-preserving muting), fixed by the fixed slots. Render:
  `home-today-*`. Still open in FOL-46: last 3 transactions and the 28sp titles.
- **FOL-46 · Done, FOL-49 · Done.** Home shows the last 3 transactions (See all → Activity).
  Page titles are 28sp (`headlineMediumEmphasized` instead of 32sp) everywhere the shared top
  bar is used. Profile picture: a plain neutral circle (`ProfileAvatar`), no coloured frame;
  the picked colour stays in settings, unused.
- **FOL-47 · Done.** Activity keeps one search field with its filter icon; the date range
  joins type, sort, account, tag and categories in the filter sheet, and the chip row above the
  list now shows only for people with several currencies (their currency picker lives there).
  Totals are one compact row, "Spent −Rs 12,400 · In +Rs 85,000" (spending in main text colour,
  money in green with "+"). Uncategorised rows show a quiet grey "?" (was amber, since
  `ColorScheme.unsorted` followed tertiary), and one gentle banner, "8 need a category", opens
  the existing quick sorter (`QuickCategoryPickerActivity`), using Home's rule for what needs a
  category. Income colour is Folio green across the app (`#166534` light, `#22C55E` dark; the
  light value is the deepest that passes `ColorSchemeIsDarkTest` unmodified). Render:
  `activity-top-*`.
- **FOL-48 · Done.** A small wallet sits in the hero card's corner (`HomeCash.kt`): a gold coin
  flips out of it when money goes out, green notes drop into it when money comes in (560 ms,
  FastOutSlowIn). It listens to `TransactionEvents`, which only fires for live saves (SMS,
  manual, chat) while the app is open, so it never plays on scroll or revisits; still with
  animations off. Every `Celebration` (goal reached, budget kept, achievements, and Home's
  evening "day finished under") is now a burst of gold coins and green notes, with its
  existing haptic tick and once-per-moment claim. Mid-animation frames reviewed in
  `cash-moments-*`. Not done: a coin rain specifically behind Sprig (the burst plays over the
  hero instead), and on-device profiling for jank (no phone here; the animations use plain
  Compose `Animatable`/Canvas with no allocation per frame beyond small paths).
- **FOL-50 · Done.** Screenshot set (light and dark): `home-today`, `home-over`, `activity-top`,
  `more`, `onboarding-balance`, `onboarding-payday`, `sprig-moods`, `cash-moments`. Final review
  fixed: onboarding balance showed "LKR" instead of the Rs setting, keypad digits were green
  (tonal buttons took the nav's green icon colour; now neutral), and the test wrapper now uses a
  Surface so text gets the theme colour like the app. Not rendered: Budgets (its card needs a
  full `BudgetGroupSpending` from the database; Sprig and the amber/neutral colours there are
  covered by the shared components). `Folio-M3.5.apk` is on the Desktop. **M3.5 complete.**
- **M3.5 leftovers · Done.** Crown: a Folio-only streak (`FolioSettings.recordUnderDay`, tested in
  `UnderStreakTest`) counts days in a row that finished under; Sprig wears the crown on Home at
  3+. Morning stretch: before 9 AM, the first Home of the app open, Sprig raises its arms and
  stretches once (900 ms; none with animations off). Coin rain: the day-under shower now plays
  inside the ring, behind Sprig, instead of over the whole card. Budgets render added, and it
  caught upstream's budget card still tinting cards with the budget colour (navy), a blue meter
  and pink-red "over": now a neutral card, grey meter, amber from 70% and when over, green "On
  track". `Folio-M3.5.apk` rebuilt on the Desktop. **M3.5 fully complete.**

- **Website (M7) · FOL-51 to FOL-56 · Done.** One page at `docs/index.html` with `docs/site/`
  (CSS, JS, favicon, QR, WebP screens), served by the existing Pages setup; `/privacy/` is
  untouched and still loads. Plain HTML/CSS/JS, no fonts or libraries, about 70 KB before
  images. Light/dark follow the system with a toggle (saved per browser); app screens swap with
  the theme. Sprig is an SVG built from the same parts and numbers as `Sprig.kt` (checked mood by
  mood against `sprig-moods-*`): blinks, looks toward the pointer or finger, giggles on tap,
  thinks in the problem section, is happy in the solution, cheers on download, and stretches
  for morning visitors. "Sprig follows your day" is a slider demo using the app's mood rule and
  lines, with the ring going amber at 90%. Download: version, size and SHA-256 come from the
  GitHub release (the list API, so no 404 in the console before the first release); before a
  release exists the button says "Coming soon" and links to the repo rather than a missing file.
  Computers see a QR code to this page; iPhones get a short "Android only" note. Clicking
  download bursts green coins and notes from the button, Sprig cheers, then the page scrolls
  to the install guide (all instant with reduced motion). Choices: the partial renders
  (`home-over`, `budgets`) are shown as cropped cards, not in a phone frame, because they're
  mostly empty below; Activity's render was too sparse to use. Checked with headless Chrome at
  412 px and 1366 px in both themes, a scripted click (coins, cheer, scroll; no console errors,
  no sideways scroll), and Lighthouse mobile on a local server: performance 99, accessibility
  100, best practices 96 (the 404 it flagged is now gone), SEO 100.
- **FOL-55 · Done.** `scripts/folio-web-release.sh` builds the signed universal standard release
  APK, names it `Folio.apk`, tags `v<versionName>`, and creates the GitHub release with the
  SHA-256 in the notes. It refuses without the upload keystore, without `gh`, with a dirty
  tree, or if the tag exists. Checked: it stops at the keystore check today.
- **FOL-57 · Bilal.** No public download yet: the upload keystore doesn't exist (FOL-27) and
  `gh` isn't installed, and a debug build was deliberately not published in its place.
- **FOL-58 · Done.** "Why Folio exists" section (and a Story link in the header): who makes it, the
  problem (bank texts never answer "how am I doing today?"), the approach (no typing, no account,
  on the phone, kind), and the PennyWise AI credit. Written from what's in the repo; Bilal to
  replace it with their own words if the real reason differs.
- **FOL-58 · Revised.** The story is now Bilal's own, in first person, right under the hero (and a
  "Made by Bilal" chip in the hero): couldn't track expenses, didn't know where the salary went,
  had to request bank statements; built Folio for their own use, free for everyone. Bilal's photo
  (`docs/site/bilal.webp`, 56 KB) had its background removed (rembg isnet), JPEG noise cleaned,
  sharpened and edge-defringed for dark pages; metadata stripped. Sprig sits on the desk beside
  it in matching glasses, tilted to look up at Bilal, pushes its glasses up now and then, and
  has lines on tap ("Bilal made me!", "We match. Same glasses.").
- **FOL-59 · Done.** The website also runs on Cloudflare Workers (static assets, no server code) at
  https://folio.bilalmaisoor24.workers.dev. `wrangler.jsonc` serves `docs/`, and `docs/.assetsignore`
  limits the upload to `index.html`, `site/` and `privacy/` (checked: repo docs return 404).
  Canonical URL, share image (`site/og.png`) and the QR code (decoded to check) now point there.
  GitHub Pages stays up because the app's privacy link uses it. Deploy after changes with
  `npx wrangler@4 deploy`; it doesn't deploy on push by itself (see FOL-60).
- **FOL-61 · Done.** Folio datasheet, two A4 pages, in the website's own look: `docs/datasheet/datasheet.html`
  uses `site/site.css`, the logo, phone frames, cards and the same Sprig art (moved into
  `docs/site/sprig.js`, now shared by the site and the datasheet; added website-only `waving` and
  `winking` poses). Dark `Folio-Datasheet.pdf` for phones, light `Folio-Datasheet-Print.pdf` for
  printing; both on the Desktop and behind a "Download datasheet" button in the website's Get
  section (plus a footer link). Sprig per section: waving (hero), thinking (problem), happy (how
  it works), cheering with coins (features), winking (privacy), waving goodbye (Get Folio).
  Still moments: the bank SMS beside its clean row, SMS → row → filled donut, coins around Sprig.
  Quick facts come from the code via `node scripts/build-datasheet.mjs`: Android 8.0+ (minSdk
  26), version 2.27.0, 179 banks in 26 countries, the 5 Sri Lankan banks (supported-banks.json),
  64 MB (the universal release APK, measured from an unsigned `assembleStandardRelease`). Two
  pages, because one page would have needed text under 9pt. Checked by rasterising the PDFs: every
  text run is 9pt or larger, fonts embedded, the QR decodes to the website, both links are live
  in the PDF, and the build fails if any page's content is cut off. Choices: the photo is
  `site/bilal.webp` (there is no `bilal.jpg`); the phone status bar was dropped from the
  datasheet's hero because its clock was 6pt.
- **FOL-62 · Done.** LinkedIn carousel: 8 PNGs at 1080 × 1350 in `docs/linkedin/` (01–08) and in
  `Desktop/Folio LinkedIn`. Built from `docs/linkedin/slides.html` on the website's CSS, dark theme
  and shared Sprig (`site/sprig.js`); rebuild with `node scripts/build-linkedin.mjs [copy-folder]`.
  Logo top-left and "n / 8" top-right on every slide. Sprig per slide: thinking with question
  marks (cover, beside a November calendar with payday on the 25th and a "?" on the 30th),
  nervous (pile of bank texts), waving (So I built Folio), happy (SMS → card, and Today),
  relaxed with a coin (the month's donut, cropped from the real Home render), five moods (Meet
  Sprig), cheering with coins (Private. Free. Open source.). Demo data only: "Alex", made-up
  shops and amounts, no account numbers. Reviewed as a set at phone size; fixed clipped text
  in the SMS pile, Sprig cut off at the edge on slide 4 and hidden behind the phone on slide 5.
- **FOL-27, FOL-57 · Done** (Claude, at Bilal's request so the download works now). Upload keystore
  `E:\dev\keys\folio-upload.jks` (RSA 4096, alias `folio-upload`, random 32-character password in
  `E:\dev\keys\folio-upload-PASSWORD.txt` and `local.properties`; none of it in git). **Bilal:** move
  the password into a password manager, back up the .jks, delete the text file. Signed universal
  release APK (64.2 MB, apksigner verified) published as GitHub release `folio-v2.27.0` (upstream
  already owns `v2.27.0`, so public builds use a `folio-` prefix; the script and site handle it).
  Checked: `releases/latest/download/Folio.apk` returns the APK as an attachment with the right
  content type and the same SHA-256; the live site shows "Version 2.27.0 · 64.2 MB" and the checksum.
