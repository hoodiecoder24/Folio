# Folio: Play Data safety notes

Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.
Modified by Bilal Maisoor, 2026.

Checked against the code on 2026-11-30 (FOL-30 turns this into the final form answers).
Every class that opens a network connection is listed below; nothing else in the app
(including `parser-core`, `shared`, `core` and `feature` modules) talks to the network.

## What leaves the phone

| What | Code | Server | When | Data sent |
|---|---|---|---|---|
| Exchange rates | `data/currency/ExchangeRateProvider.kt` | open.er-api.com (third party) | When a currency other than the base one needs converting | The base currency code only (e.g. `LKR`). No user data. |
| On-device AI model download | `data/manager/ResumableFetch.kt` via `ModelDownloader` | huggingface.co (Google's official LiteRT build) | Only when the user taps download in AI chat settings | Nothing personal: a plain file download (about 1.5 GB). |
| Webhooks | `data/webhook/WebhookDeliveryService.kt` | A URL the user types in | Only after the user sets up a webhook | The financial data the user selects, to the user's own endpoint. User-initiated, user-chosen destination. |

## Turned off in Folio

| What | Code | Server | How it is off |
|---|---|---|---|
| AI access (Claude/ChatGPT connector) | `aiaccess/AiRelayClient.kt`, `AiSessionService.kt` | ai.pennywise.zynth.dev (upstream PennyWise) | `BuildConfig.FOLIO_AI_ACCESS = false`: settings row and search hidden, Quick Settings tile disabled, `AiSessionService.start/extend` refuse. |
| Pro licence keys | `billing/license/LicenseClient.kt` | dodopayments.com (upstream's store) | Unreachable in the F-Droid build (everything unlocked); FOL-24 removes the paywall and billing from the Play build. |
| Report unrecognised SMS | `utils/SmsReportUrlBuilder.kt` | none from the app | Now opens a pre-filled GitHub issue on Folio's repo in the browser; the user masks and submits it themselves. The app sends nothing. |
| On-device AI model | `core/Constants.kt` | upstream's Cloudflare R2 bucket | Replaced by the official Hugging Face file (hash-checked). |

## Data safety form, draft answers

- **Does the app collect or share user data?** No. Transactions, SMS-derived data,
  balances and settings stay on the device. Exchange-rate lookups send only a currency
  code. Webhooks send data only to a destination the user configures (user-initiated
  transfer; declare as "shared" if Play's reviewer treats it as such, with the purpose
  "App functionality" and "optional").
- **Is data encrypted in transit?** Yes: every endpoint above is HTTPS (webhooks accept
  only what the user enters; the UI warns about `http://`).
- **Can users request deletion?** Yes: Settings → Delete all data, or uninstalling the
  app, removes everything. There is no account and no server copy.
- **SMS:** read on the device only, for bank transaction alerts; never uploaded.
