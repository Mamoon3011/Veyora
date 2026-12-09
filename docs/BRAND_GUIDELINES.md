# Veyora Brand Guidelines

## Brand promise

**Designed for your everyday.**

Veyora is a considered shopping experience built around useful essentials, clear choices and understated quality.

## Identity direction

- Style: Quiet Luxury
- Logo: Ribbon-inspired geometric V monogram paired with the VEYORA wordmark
- Theme: Ivory-first light interface
- Brand tagline: Designed for your everyday.

## Core palette

| Token | Hex | Usage |
|---|---|---|
| Ivory | `#F7F4EE` | Main page background |
| Paper | `#FFFEFA` | Cards, panels and form surfaces |
| Obsidian | `#292621` | Primary type and CTA buttons |
| Champagne | `#B99A65` | Monogram accent, links and fine highlights |
| Champagne deep | `#8E7148` | Secondary emphasis |
| Warm line | `#E8E1D6` | Borders and dividers |
| Muted stone | `#837C72` | Secondary copy |

## Typography

- Display: DM Sans with restrained letter spacing; Georgia is used selectively for editorial italic/headline accents.
- Interface and body: DM Sans.
- Wordmark: Manrope, uppercase with expanded tracking.

## Logo assets

- `frontend/public/brand/veyora-monogram.svg` is the production-ready vector mark used by the React UI and browser favicon.
- `frontend/src/components/BrandLogo.jsx` renders the mark, VEYORA wordmark and optional tagline.
- `docs/brand/veyora-monogram-concept.png` is a visual concept render, not the production logo asset.

Use the SVG on light backgrounds with clear space around the circular mark. Do not stretch, recolour arbitrarily, add a drop shadow, or replace the symbol with a shopping-cart icon.

## Interface principles

1. Prioritise product name, price and stock availability.
2. Keep the customer journey calm and direct: discover, add to bag, checkout, order history.
3. Use champagne accents sparingly; reserve obsidian for high-contrast primary actions.
4. Prefer flat, fine borders over heavy shadows and excessive rounding.
5. Keep controls accessible with visible labels, focus states and mobile layouts.
