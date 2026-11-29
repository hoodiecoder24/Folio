# SMS permissions declaration (Play Console)

Play Console → App content → Sensitive permissions → SMS and Call Log permissions.

## Permissions requested

`READ_SMS` and `RECEIVE_SMS`. Folio does not request `SEND_SMS`, call log or contacts
permissions for SMS purposes, and never sends messages.

## Core functionality

Choose: **SMS-based money management** (the exception for apps that track and manage a
user's finances from SMS, e.g. budgeting and expense tracking).

## Description of how the app uses SMS (paste)

Folio is a personal expense tracker whose core feature is turning a user's bank and
payment SMS alerts into a spending record. With the user's permission, Folio reads incoming
and existing SMS on the device, identifies messages from banks and payment services, and
extracts the transaction amount, merchant, account (last digits only) and balance. From these
it builds the user's transaction list, daily safe-to-spend figure, budgets and bill reminders.
Without SMS access the app's main purpose (automatic tracking) cannot work; users who decline
can still add transactions by hand.

All parsing happens on the device. SMS content is never uploaded, shared or sold; Folio has no
server or account. Non-financial messages are ignored. The permission request is shown after
an in-app screen ("Why Folio reads your SMS") that explains this in plain language, and the
user can skip it.

## Demo video

Upload the 30-second video described in `demo-video-script.md` (shows the in-app explanation,
the system permission prompt, and a transaction appearing from a bank SMS).
