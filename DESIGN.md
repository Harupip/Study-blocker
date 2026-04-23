# Design System Integration

Source: Stitch project `projects/14546046670564786912`
Title: `Design System Integration`
Origin: `STITCH`
Project type: `TEXT_TO_UI_PRO`
Device type: `MOBILE`
Updated: `2026-04-22T09:21:31.687319Z`

## Overview

This document captures the design foundation extracted from the Stitch project so it can be reviewed before implementation in the app. The project direction is a soft nature-inspired mobile UI for a focus and app-blocking experience, with calm surfaces, friendly rounded components, and light gamification.

## Core Design Direction

- Calm, soft, and nature-led visual language
- Friendly discipline rather than punitive blocking
- Rounded surfaces with airy spacing
- Light and dark theme support
- Gentle, game-like feedback for challenge flows

## Color Palette

### Core semantic colors

| Token | Value |
| --- | --- |
| `primary` | `#246C31` |
| `on-primary` | `#FFFFFF` |
| `primary-container` | `#7BC47F` |
| `on-primary-container` | `#00511B` |
| `secondary` | `#446647` |
| `on-secondary` | `#FFFFFF` |
| `secondary-container` | `#C5EDC4` |
| `on-secondary-container` | `#496D4C` |
| `tertiary` | `#964261` |
| `on-tertiary` | `#FFFFFF` |
| `tertiary-container` | `#FB94B6` |
| `on-tertiary-container` | `#772948` |
| `error` | `#BA1A1A` |
| `on-error` | `#FFFFFF` |
| `error-container` | `#FFDAD6` |
| `on-error-container` | `#93000A` |

### Surface and text colors

| Token | Value |
| --- | --- |
| `background` | `#F7FBF2` |
| `on-background` | `#181D18` |
| `surface` | `#F7FBF2` |
| `surface-dim` | `#D8DBD3` |
| `surface-bright` | `#F7FBF2` |
| `surface-container-lowest` | `#FFFFFF` |
| `surface-container-low` | `#F1F5EC` |
| `surface-container` | `#ECEFE7` |
| `surface-container-high` | `#E6E9E1` |
| `surface-container-highest` | `#E0E4DB` |
| `surface-variant` | `#E0E4DB` |
| `surface-tint` | `#246C31` |
| `on-surface` | `#181D18` |
| `on-surface-variant` | `#40493F` |
| `outline` | `#707A6E` |
| `outline-variant` | `#C0C9BC` |
| `inverse-surface` | `#2D322C` |
| `inverse-on-surface` | `#EEF2E9` |
| `inverse-primary` | `#8ED891` |

### Fixed and extended semantic colors

| Token | Value |
| --- | --- |
| `primary-fixed` | `#A9F4AB` |
| `primary-fixed-dim` | `#8ED891` |
| `on-primary-fixed` | `#002107` |
| `on-primary-fixed-variant` | `#00531C` |
| `secondary-fixed` | `#C5EDC4` |
| `secondary-fixed-dim` | `#A9D0A9` |
| `on-secondary-fixed` | `#002108` |
| `on-secondary-fixed-variant` | `#2C4E30` |
| `tertiary-fixed` | `#FFD9E2` |
| `tertiary-fixed-dim` | `#FFB0C8` |
| `on-tertiary-fixed` | `#3E001D` |
| `on-tertiary-fixed-variant` | `#792A49` |

### Light mode accents

| Token | Value |
| --- | --- |
| `bg-primary-light` | `#F7FBF5` |
| `bg-secondary-light` | `#EEF6EA` |
| `surface-card-light` | `#FFFFFF` |
| `accent-peach` | `#F6C9A7` |
| `accent-sky` | `#B9E3F5` |
| `text-primary-light` | `#253328` |
| `text-secondary-light` | `#5B6B5E` |
| `success-light` | `#6FCF97` |
| `warning-light` | `#F2C94C` |
| `error-light` | `#EB8F8F` |

### Dark mode accents

| Token | Value |
| --- | --- |
| `bg-primary-dark` | `#101712` |
| `bg-secondary-dark` | `#162019` |
| `surface-card-dark` | `#1D2820` |
| `primary-green-dark` | `#8EDB92` |
| `secondary-moss` | `#5F8F68` |
| `accent-moon` | `#C7D7FF` |
| `accent-mist` | `#8FC9C2` |
| `text-primary-dark` | `#EEF6EE` |
| `text-secondary-dark` | `#A9B7AA` |

### Overrides from Stitch theme

| Token | Value |
| --- | --- |
| `overridePrimaryColor` | `#7BC47F` |
| `overrideSecondaryColor` | `#A8CFA8` |

## Typography

### Font families

| Role | Value |
| --- | --- |
| `headlineFont` | `PLUS_JAKARTA_SANS` |
| `bodyFont` | `PLUS_JAKARTA_SANS` |
| `labelFont` | `PLUS_JAKARTA_SANS` |

Resolved family name:

- `Plus Jakarta Sans`

### Type scale

| Token | Font family | Size | Weight | Line height |
| --- | --- | --- | --- | --- |
| `display` | `Plus Jakarta Sans` | `32px` | `700` | `1.2` |
| `title-1` | `Plus Jakarta Sans` | `24px` | `600` | `1.3` |
| `title-2` | `Plus Jakarta Sans` | `20px` | `600` | `1.4` |
| `section-head` | `Plus Jakarta Sans` | `18px` | `600` | `1.4` |
| `body-lg` | `Plus Jakarta Sans` | `16px` | `400` | `1.6` |
| `body-sm` | `Plus Jakarta Sans` | `14px` | `400` | `1.6` |
| `button` | `Plus Jakarta Sans` | `16px` | `600` | `1.2` |
| `caption` | `Plus Jakarta Sans` | `12px` | `500` | `1.4` |

## Shape and Spacing

### Corner radius

| Token | Value |
| --- | --- |
| `sm` | `0.25rem` |
| `default` | `0.5rem` |
| `md` | `0.75rem` |
| `lg` | `1rem` |
| `xl` | `1.5rem` |
| `full` | `9999px` |

Theme roundness:

- `ROUND_EIGHT`

### Spacing scale

| Token | Value |
| --- | --- |
| `xs` | `4px` |
| `sm` | `8px` |
| `md` | `12px` |
| `lg` | `16px` |
| `xl` | `20px` |
| `xxl` | `24px` |
| `huge` | `32px` |
| `edge-margin` | `24px` |
| `gutter` | `16px` |

Spacing scale factor:

- `2`

## Implementation Notes

- Base the app theme on a soft green primary with light botanical accent colors.
- Keep primary text dark and low-contrast enough to feel calm, but still readable.
- Use `Plus Jakarta Sans` across display, body, and controls unless the app already has a hard dependency on another font.
- Prefer rounded cards, pill buttons, soft section containers, and layered surfaces over harsh dividers.
- Preserve both light and dark token groups so the app can expand into full theme support later.

## Next Review Questions

- Are these tokens the right source of truth for the app theme?
- Do you want the eventual implementation to use only the extracted tokens, or also the larger product direction embedded in the Stitch project?
