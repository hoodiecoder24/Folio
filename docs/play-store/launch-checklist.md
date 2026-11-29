# Folio Money: launch checklist

Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.
Modified by Bilal Maisoor, 2026.

Ticks marked **(done)** were completed in the repo; everything else is for Bilal (Linear issues
labelled "Bilal", FOL-27 and FOL-33 to FOL-37).

## Before Play Console

- [x] Every feature free, no Play Billing, no billing permission (done, FOL-24)
- [x] targetSdk 36 meets Play's requirement (done, FOL-25)
- [x] Release signing reads the keystore from `local.properties` or env, never git (done, FOL-26)
- [x] Signed release AAB builds and validates with bundletool (done, FOL-28)
- [x] No feature talks to PennyWise's servers; Data safety notes match the code (done, FOL-39)
- [x] Privacy policy written (`docs/privacy/index.html`) and linked in Settings (done, FOL-29)
- [ ] **Enable GitHub Pages**: github.com/hoodiecoder24/Folio → Settings → Pages → Source
      "Deploy from a branch" → Branch `folio`, folder `/docs` → Save. After a minute,
      https://hoodiecoder24.github.io/Folio/privacy/ should load.
- [ ] Generate and back up the upload keystore (`keystore.md`, FOL-27)
- [ ] Test `Folio-release-test.apk` on your phone: SMS import, Today, budgets, More, no crashes.
      It's signed with a throwaway test key, so **uninstall it before installing from Play**.

## Play Console (FOL-33 to FOL-37)

1. **Developer account** (FOL-33): play.google.com/console → sign up as an individual, pay
   the one-time USD 25 fee, verify your identity (ID + address) and your phone number. New
   personal accounts must run a closed test before production (step 5).
2. **Create the app** (FOL-34): All apps → Create app → name "Folio Money", default language
   English, App, Free. Accept the declarations.
3. **Store listing** (FOL-34): paste `store-listing.md`; upload the icon (512×512, export from
   `app/src/folio/res`), the feature graphic and phone screenshots from `docs/play-store/art/`.
4. **App content** (FOL-35):
   - Privacy policy URL: https://hoodiecoder24.github.io/Folio/privacy/
   - Ads: No. Target audience: 18+. Content rating: `content-rating.md`.
   - Data safety: `data-safety.md` (no data collected or shared; webhooks are optional and
     user-initiated).
   - Sensitive permissions → SMS: `sms-permission-declaration.md` + the demo video
     (`demo-video-script.md`).
   - Financial features: personal finance management only.
5. **Closed test** (FOL-36): Testing → Closed testing → create a track, upload the AAB
   (`app/build/outputs/bundle/standardRelease/app-standard-release.aab` built with your real
   upload key), add at least 12 testers by email (friends with Android phones), share the
   opt-in link, and keep at least 12 of them opted in for **14 days in a row**. Ask them to
   actually use it (Play checks engagement).
6. **Production** (FOL-37): after the 14 days, Dashboard → "Apply for production", answer the
   questions about the test, then create a production release with the same AAB (or a newer
   one with a higher versionCode).

## Each later release

- Pull upstream (`git fetch upstream && git merge upstream/main`), run
  `python scripts/folio-strings.py`, build, test on the phone.
- versionCode must go up for every upload (it follows upstream's `app/build.gradle.kts`).
