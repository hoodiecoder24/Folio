# Phone screenshots (Bilal)

Play needs 2 to 8 phone screenshots (16:9 or 9:16, at least 1080 px on the short side).
Use fake demo data, never your real accounts.

1. Plug the phone in with USB debugging on and check `adb devices` lists it.
2. Install the debug build: `adb install -r Folio-M4.apk` (or the latest `Folio-M*.apk`).
3. Open it once and finish onboarding with **Skip** on the SMS step (so no real SMS is read).
4. Load the demo data, in Git Bash from `E:\pennywiseTRACKER`: `./scripts/seed-debug.sh`
   (it fills the app with made-up accounts, transactions, budgets and goals, then reopens it).
5. Take screenshots (power + volume down) of:
   1. Home: Spent today and the category donut
   2. Activity: the transaction list
   3. Budgets: a budget card with its daily amount
   4. Insights (More → Insights)
   5. Onboarding: the "Why Folio reads your SMS" screen (from a fresh install)
   6. Light and dark: one of the above in dark mode
6. Copy them into `docs/play-store/art/screenshots/` and upload them in Play Console.
7. Afterwards: App info → Storage → Clear data, so the demo data is gone.

The feature graphic (1024×500) is ready: `docs/play-store/art/feature-graphic.png`.
