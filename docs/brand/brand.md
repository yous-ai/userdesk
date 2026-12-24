# UserDesk brand

**EN:** A tidy user manager built in Java: in-memory then JDBC, with protection against SQL injection.
**FR:** Un gestionnaire d'utilisateurs en Java : en mémoire puis JDBC, protégé contre l'injection SQL.

## Logo
An address book: a portrait on the cover, coloured index tabs, a ring binding. At 16-32 px the simplified drawing is used.

| file | use |
|---|---|
| `logo-light.svg` / `.png` | full logo on light backgrounds |
| `logo-dark.svg` / `.png` | full logo on dark backgrounds |
| `logo-mono.svg`, `mark-mono.svg` | one colour (`currentColor`) |
| `mark.svg`, `mark-dark.svg` | symbol alone, light and dark backgrounds |
| `favicon.svg`, `favicon-32.png`, `apple-touch-icon.png` | browser tab and home screen |
| `../og.png` | social preview, 1200 x 630 |

Wordmarks are outlines, no font needed. Clear space: a quarter of the mark on every side. Minimum: logo 26 px high, icon 16 px. Full board: `brand-board.png`.

## Theme
Light only (warm office)

## Palette
### Light
| token | hex |
|---|---|
| --bg | `#FBF8F3` |
| --surf | `#FFFFFF` |
| --ink | `#2A1F18` |
| --muted | `#5F5248` |
| --pri | `#6B3E26` |
| --acc | `#4F7A4A` |
| --pos | `#4F7A4A` |
| --neg | `#A63A2A` |

### Dark
| token | hex |
|---|---|
_not used_

## Type (Google Fonts)
- Display: **DM Serif Display**  - Body/UI: **DM Sans**
- `<link href="https://fonts.googleapis.com/css2?family=DM+Serif+Display&family=DM+Sans:wght@400;600&display=swap" rel="stylesheet">`

## UI mood
Warm desk: cream paper, coffee-brown ink, index cards, a terminal panel framed like a notepad.

## Components
User index cards with initials; console panel with typed commands; DAO switch (Memory / H2) as segmented control.

## Do / Don't
- Do: Keep it friendly and small.
- Don't: No Java cup logo (Oracle trademark).
- All text pairs must meet WCAG AA (4.5:1 body, 3:1 large). Small sizes: favicon.svg (drawn for 16-32 px, follows the light/dark setting).
