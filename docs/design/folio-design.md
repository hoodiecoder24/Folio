# Folio design spec

The single source of truth for how Folio looks, moves and talks. Every UI change follows
this file; if the code and this file disagree, fix one of them in the same commit.

Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.
Modified by Bilal Maisoor, 2026.

## 1. Principles

1. **Calm by default.** A neutral canvas; colour means something. If everything is green,
   nothing is.
2. **One number first.** Every screen leads with the one figure that matters, details on tap.
3. **Kind, never guilt.** Over budget is information, said warmly. No red for money, no
   shaming copy, no crying-for-effect.
4. **Motion is a reward, not decoration.** Animations play on real events, briefly, once.
5. **Sprig is a friend.** It reacts to the user's day; it never nags.

## 2. Colour

### Neutral base

| Role | Dark (default follows system) | Light |
|---|---|---|
| Background | `#0E0F11` | `#FAFAF9` |
| Card (surface container) | `#17181B` | `#FFFFFF` |
| Raised card | `#1F2024` | `#F4F4F5` |
| Border / divider | `#2A2B30` | `#E4E4E7` |
| Main text | `#F4F4F5` | `#18181B` |
| Secondary text | `#A1A1AA` | `#71717A` |

### Folio green: a spice, not a sauce

| | Dark | Light |
|---|---|---|
| Folio green | `#22C55E` | `#16A34A` |
| Text on green | `#052E16` | `#FFFFFF` |

Green is used **only** for:
- Sprig the mascot
- cash and coin animations
- money coming in (income amounts, always with "+")
- the add button, the selected tab icon, and the one main button on a screen
- positive messages ("You're under today")

Never: green backgrounds, green-tinted cards, green chips, a green nav bar, green progress
tracks, green text for ordinary labels.

### Other colours

| Use | Colour | Rule |
|---|---|---|
| Spending amounts | main text colour | Always with "−". Never red or pink. |
| Close to / over today's amount | Amber `#F59E0B` (dark) / `#B45309` (light, text-safe) | Only for today's amount and budgets near or over. |
| Errors | Material error red | Only real errors (failed import, invalid input). |
| Categories | Muted palette (below) | Uncategorised is quiet grey. |

Category palette (muted, balanced, same lightness so no slice shouts; dark / light):

| # | Dark | Light |
|---|---|---|
| 1 | `#7C9CBF` slate blue | `#4F6F94` |
| 2 | `#C49A6C` sand | `#9A6B3A` |
| 3 | `#8FB59A` sage | `#4E7D5C` |
| 4 | `#B58DB6` mauve | `#835A86` |
| 5 | `#C7A35A` ochre | `#8F6B1E` |
| 6 | `#7FB2B0` teal grey | `#3F7C79` |
| 7 | `#C48585` clay | `#9A5050` |
| 8 | `#9A9BC9` periwinkle | `#5E5FA0` |
| Uncategorised | `#71717A` | `#A1A1AA` |

### Contrast

Text on its surface meets **4.5:1** (`PaletteContrastTest` checks every palette in light, dark
and AMOLED). Icons and large figures meet 3:1.

## 3. Type

- Page titles: one line, **28sp**, semibold. No subtitle or eyebrow above the title.
- Section titles: 16sp semibold. Body 15–16sp. Secondary 13–14sp.
- **All amounts use tabular figures** (`fontFeatureSettings = "tnum"`), so columns and
  counting numbers don't wobble.
- Money format: currency marker + space + amount, e.g. `Rs 1,250.00`. For LKR the marker is a
  setting: **Rs** (default), **LKR**, or the local symbol (රු). Income: `+Rs 5,000`;
  spending: `−Rs 1,250`.

## 4. Spacing and shape

- 8 dp grid; screen side padding 16 dp; space between cards 12 dp.
- Cards: 20 dp corners, no shadows, 1 dp border only where two cards touch the same colour.
- Buttons: full pill. Touch targets at least 48 dp.
- Profile picture: plain circle, no coloured ring.

## 5. Components

- **Hero card (Home):** Sprig centred inside a thin progress ring (4 dp) that fills with today's
  spending against today's amount. Ring is neutral (secondary text colour), turns amber at
  90%+. Under it "Spent today" (counts up once per app open), then the left/over line.
- **Category donut:** thin ring (12 dp), segments sweep in one after another, total in the
  middle, top 4 rows with thin bars below, then "See all".
- **Activity:** one search field with a filter icon; date range and type live in the filter
  sheet; "Spent −Rs X · In +Rs Y" as one compact row. Uncategorised rows show a small grey
  "?" icon. One gentle banner on top when any need sorting: "8 need a category" → quick sort.
- **Lists:** row = icon (40 dp circle, category colour at 16% on neutral), merchant, sub-line,
  amount right-aligned in tabular figures.

## 6. Sprig

A round, soft seedling creature: a squashy round body, two leaves on a short stem, big
expressive eyes with lids, a small mouth, tiny arms. Original; not a bird or any known
mascot. Built from separate parts so each can move: **body, eyes, eyelids, mouth, leaves,
arms, tears, sweat drop, accessories (crown, nightcap)**.

Body `#22C55E` / `#16A34A`, leaves a shade deeper, eyes and mouth near-black `#0E0F11`,
cheeks a soft pink at 35%.

### Moods (from today's spending against today's safe-to-spend)

| State | Face and body | Line |
|---|---|---|
| Nothing spent yet | calm, slow blink, small smile | "Nothing spent yet today." |
| Under 50% | happy, little bounce, leaves sway | "Looking good!" |
| 50% to 90% | relaxed, glances at a coin | "You're doing fine." |
| 90% to 100% | nervous: one sweat drop, leaves stiffen | "Careful, almost at today's amount." |
| Over | sad face, one cartoon tear, leaves droop | "A bit over today. Tomorrow's a fresh start." |
| Way over (> 150%) | two little tear streams, then wipes its eyes and gives a thumbs up | "Oops! We'll get it back tomorrow." |

### Moments

- Income arrives: happy dance, a few green notes float down.
- A day finished under: coin shower behind Sprig.
- 3+ days under in a row: tiny crown on Home.
- After 10 PM: sleepy, with a nightcap. Before 9 AM: stretches when Home opens.
- Tap: a quick giggle or jump and a random friendly line. Long press: one sentence explaining
  today's number.

## 7. Motion

- Only on real events (new transaction, day under, goal reached) or the first open of the day;
  never on scroll or on every visit.
- 300–600 ms, spring easing (`spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow)`)
  or `FastOutSlowInEasing` for counters.
- Count-up numbers: once per app open.
- Light haptic tick on celebrations only.
- "Remove animations" on: show the final state, no motion, no haptic.
- Cash animations are green and small: coin flips out of a wallet (expense), notes drop into
  the wallet (income), coins rain behind Sprig (day under), a short burst of notes and coins
  (budget or goal reached).

## 8. Words

- Short, warm, plain. "You're Rs 1,200 under today", not "Remaining daily allowance: 1,200".
- No exclamation marks except Sprig's happy lines. No guilt, no "you failed".
- Numbers in sentences use the same money format as the UI.

## 9. Review

Screenshot tests (Roborazzi) render Home, Activity, Budgets, More, onboarding and every Sprig
mood in light and dark with fake data; reference images live in `docs/design/screens/`. Look
at them before calling a design issue done.
