# StudySprint brand — Page-S

The logo defines the whole theme. **Page-S**: two turning-page ribbons form
the letter S, split by a diagonal page-cut, with one small lemon star.
Tagline: **Turn the page. Sprint ahead.**

## Palette (no green)

| Token | Hex | Role |
| --- | --- | --- |
| Ink | `#241B4D` | Primary, headers, text, logo tile |
| Ink Deep | `#171233` | Primary variant, dark background base |
| Paper | `#FFF6E9` | Light background, upper page ribbon |
| Coral | `#FF7A66` | Secondary, actions, lower page ribbon |
| Coral Deep | `#E85D4A` | Coral text/profile accents |
| Lemon | `#FFC94D` | Highlights, star, progress accents |
| Amber | `#E8A33D` | Lemon deepened for contrast (accent/success) |
| Ink Violet | `#8B82D6` | Supporting tint for notes/secondary data |

Dark theme is deep ink (`#14102B` background, `#211B45` surface) with paper
text and the same coral/lemon accents. Success and "correct" states use
amber/lemon, never green.

## Shape and motion language

- Rounded cards and buttons (14/20/28dp shape scale), flat colour, no
  gradients except the ink → ink-violet → coral header sweep.
- Diagonal page-cut as a recurring motif (logo split, header sweep).
- Smooth slide/fade activity transitions, staggered list entrances, card
  press micro-interactions, flashcard flip, splash logo pop.

## Assets

- Master: `docs/assets/studysprint-logo.svg`
- Lockup: `docs/assets/studysprint-lockup.svg`
- Android: `ic_studysprint_logo` vector, adaptive launcher foreground/
  background, legacy mipmaps in every density.
- Web/PWA: `web/icon.svg`, `web/icon-192.png`, `web/icon-512.png`
  (synced to `app/src/main/assets/web/`).
