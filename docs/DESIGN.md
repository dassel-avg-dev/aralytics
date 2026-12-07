---
name: Aralytics
description: Calm, scholarly warm-paper design system for Philippine Python/CS diagnostic classrooms.
colors:
  primary: "#422ec2"
  primary-container: "#5b4bdb"
  on-primary: "#ffffff"
  primary-fixed: "#e9e6ff"
  on-primary-fixed: "#150066"
  secondary: "#006b5f"
  on-secondary: "#ffffff"
  secondary-fixed: "#71f8e4"
  status-ok: "#1d8a5a"
  status-ok-tint: "#ddf5e8"
  tertiary: "#5f4700"
  tertiary-fixed: "#ffdf9a"
  on-tertiary-fixed: "#251a00"
  accent-yellow: "#ffc93c"
  warn: "#5f4700"
  warn-tint: "#ffefd1"
  error: "#ba1a1a"
  on-error: "#ffffff"
  danger: "#e5484d"
  danger-tint: "#fde4e5"
  surface: "#fff9f0"
  surface-container-lowest: "#ffffff"
  surface-container-low: "#f6f1ea"
  surface-container: "#f0ebf8"
  surface-container-high: "#e7e2f8"
  surface-container-highest: "#ddd7f5"
  inverse-surface: "#2a2e4c"
  inverse-on-surface: "#f0efff"
  on-surface: "#181b33"
  on-surface-variant: "#4e526e"
  outline: "#70748e"
  outline-variant: "#ddd6cc"
typography:
  display-lg:
    fontFamily: "Nunito Sans, sans-serif"
    fontSize: "40px"
    fontWeight: 800
    lineHeight: "48px"
    letterSpacing: "-0.02em"
  display-lg-mobile:
    fontFamily: "Nunito Sans, sans-serif"
    fontSize: "32px"
    fontWeight: 800
    lineHeight: "40px"
    letterSpacing: "-0.01em"
  headline-lg:
    fontFamily: "Nunito Sans, sans-serif"
    fontSize: "28px"
    fontWeight: 700
    lineHeight: "36px"
    letterSpacing: "-0.01em"
  headline-md:
    fontFamily: "Nunito Sans, sans-serif"
    fontSize: "22px"
    fontWeight: 700
    lineHeight: "28px"
  headline-sm:
    fontFamily: "Nunito Sans, sans-serif"
    fontSize: "18px"
    fontWeight: 700
    lineHeight: "24px"
  metric-number:
    fontFamily: "Nunito Sans, sans-serif"
    fontSize: "36px"
    fontWeight: 800
    lineHeight: "44px"
  body-lg:
    fontFamily: "Source Sans 3, sans-serif"
    fontSize: "16px"
    fontWeight: 400
    lineHeight: "24px"
  body-md:
    fontFamily: "Source Sans 3, sans-serif"
    fontSize: "14px"
    fontWeight: 400
    lineHeight: "20px"
  body-sm:
    fontFamily: "Source Sans 3, sans-serif"
    fontSize: "12px"
    fontWeight: 400
    lineHeight: "16px"
  label-lg:
    fontFamily: "Source Sans 3, sans-serif"
    fontSize: "14px"
    fontWeight: 600
    lineHeight: "20px"
  label-md:
    fontFamily: "Source Sans 3, sans-serif"
    fontSize: "12px"
    fontWeight: 600
    lineHeight: "16px"
    letterSpacing: "0.02em"
  label-sm:
    fontFamily: "Source Sans 3, sans-serif"
    fontSize: "11px"
    fontWeight: 500
    lineHeight: "14px"
    letterSpacing: "0.03em"
  mono:
    fontFamily: "JetBrains Mono, monospace"
    fontSize: "14px"
    fontWeight: 400
    lineHeight: "22px"
rounded:
  lg: "8px"
  xl: "12px"
  2xl: "16px"
  card: "20px"
  modal: "24px"
  full: "9999px"
spacing:
  space-xs: "4px"
  space-sm: "8px"
  space-md: "16px"
  space-lg: "24px"
  space-xl: "32px"
  gutter: "24px"
  gutter-mobile: "16px"
  margin: "32px"
  margin-mobile: "16px"
components:
  button-primary:
    backgroundColor: "{colors.primary}"
    textColor: "{colors.on-primary}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.xl}"
    padding: "10px 16px"
    height: "44px"
  button-primary-hover:
    backgroundColor: "{colors.primary-container}"
    textColor: "{colors.on-primary}"
  button-secondary:
    backgroundColor: "{colors.surface-container-lowest}"
    textColor: "{colors.on-surface}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.xl}"
    padding: "10px 16px"
    height: "44px"
  button-secondary-hover:
    backgroundColor: "{colors.surface-container-low}"
    textColor: "{colors.on-surface}"
  button-accent:
    backgroundColor: "{colors.accent-yellow}"
    textColor: "{colors.on-tertiary-fixed}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.xl}"
    padding: "10px 16px"
    height: "44px"
  button-ghost:
    backgroundColor: "transparent"
    textColor: "{colors.on-surface-variant}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.xl}"
    padding: "10px 16px"
    height: "44px"
  button-ghost-hover:
    backgroundColor: "{colors.surface-container}"
    textColor: "{colors.on-surface}"
  button-danger:
    backgroundColor: "{colors.danger-tint}"
    textColor: "{colors.error}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.xl}"
    padding: "10px 16px"
    height: "44px"
  button-danger-hover:
    backgroundColor: "{colors.error}"
    textColor: "{colors.on-error}"
  card-elevated:
    backgroundColor: "{colors.surface-container-lowest}"
    textColor: "{colors.on-surface}"
    rounded: "{rounded.card}"
    padding: "24px"
  card-tinted:
    backgroundColor: "{colors.surface-container}"
    textColor: "{colors.on-surface}"
    rounded: "{rounded.card}"
    padding: "24px"
  card-subtle:
    backgroundColor: "{colors.surface-container-low}"
    textColor: "{colors.on-surface}"
    rounded: "{rounded.card}"
    padding: "24px"
  badge-mastered:
    backgroundColor: "{colors.status-ok-tint}"
    textColor: "{colors.secondary}"
    typography: "{typography.label-md}"
    rounded: "{rounded.full}"
    padding: "4px 10px"
  badge-on-track:
    backgroundColor: "{colors.primary-fixed}"
    textColor: "{colors.primary}"
    typography: "{typography.label-md}"
    rounded: "{rounded.full}"
    padding: "4px 10px"
  badge-nudge:
    backgroundColor: "{colors.warn-tint}"
    textColor: "{colors.warn}"
    typography: "{typography.label-md}"
    rounded: "{rounded.full}"
    padding: "4px 10px"
  badge-help:
    backgroundColor: "{colors.danger-tint}"
    textColor: "{colors.error}"
    typography: "{typography.label-md}"
    rounded: "{rounded.full}"
    padding: "4px 10px"
  badge-ai:
    backgroundColor: "{colors.surface-container}"
    textColor: "{colors.primary}"
    typography: "{typography.label-md}"
    rounded: "{rounded.full}"
    padding: "4px 10px"
  badge-neutral:
    backgroundColor: "{colors.surface-container-low}"
    textColor: "{colors.on-surface-variant}"
    typography: "{typography.label-md}"
    rounded: "{rounded.full}"
    padding: "4px 10px"
  input-default:
    backgroundColor: "{colors.surface-container-low}"
    textColor: "{colors.on-surface}"
    typography: "{typography.body-lg}"
    rounded: "{rounded.xl}"
    padding: "10px 16px"
  input-focus:
    backgroundColor: "{colors.surface-container-lowest}"
    textColor: "{colors.on-surface}"
  nav-student-active:
    backgroundColor: "{colors.surface-container-high}"
    textColor: "{colors.primary}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.xl}"
    padding: "8px 14px"
  nav-sidebar-active:
    backgroundColor: "{colors.primary-container}"
    textColor: "{colors.on-primary}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.xl}"
    padding: "8px 16px"
    height: "44px"
  brand-mark:
    backgroundColor: "{colors.primary}"
    textColor: "{colors.accent-yellow}"
    rounded: "{rounded.xl}"
    width: "40px"
    height: "40px"
---

# Design System: Aralytics

## Overview

**Creative North Star: "The Sunlit Study Notebook"**

Aralytics is designed around quiet academic focus. Every surface begins on warm cream paper rather than sterile white or cold gray, paired with deep ink-navy typography and color-coded margin cues for mastery, nudges, and teacher intervention. The interface feels like a well-kept coding notebook on a sunlit desk: legible under classroom fluorescent light, calm during timed quizzes, and disciplined enough for dense teacher mastery rosters.

The system deliberately rejects flashy SaaS chrome and dark neon AI tropes. Diagnostic feedback from Aral Coach is framed as thoughtful academic guidance, never glowing sci-fi spectacle. Hierarchy is earned through tonal paper layers, calibrated typography, and generous whitespace rather than heavy borders, loud gradients, or theatrical motion.

**Key Characteristics:**
- Warm cream paper canvas paired with crisp white sheets and soft lavender tonal wells.
- Calm, scholarly typography pairing humanist Nunito Sans display headings with legible Source Sans 3 prose and JetBrains Mono code.
- Hybrid tonal-first depth where surface contrast and translucent hairlines group content, and soft indigo-tinted shadows float only elevated cards and dialogs.
- Tactile, deliberate controls with 44px primary touch targets, soft 12px/20px geometry, subtle 0.98 press feedback, and crisp indigo focus rings.

## Colors

An editorial classroom palette anchored in Scholar Indigo ink, Chalkboard Emerald mastery cues, and Sunlit Amber highlights over Warm Paper surfaces.

### Primary
- **Scholar Indigo** (`#422ec2`): Primary actions, brand mark, keyboard focus rings, text selection, and active student navigation labels.
- **Indigo Wash** (`#5b4bdb`): Primary button hover state and active teacher sidebar navigation fill.
- **Soft Indigo Tint** (`#e9e6ff`): On-track status pills, icon wells, and light brand accents paired with Deep Ink Indigo (`#150066`) or Scholar Indigo text.

### Secondary
- **Chalkboard Emerald** (`#006b5f`): Mastered badge ink and positive academic confirmation on Mint Paper (`#ddf5e8`).
- **Mastery Green** (`#1d8a5a`): Status indicator dots and passing progress cues.
- **Bright Mint** (`#71f8e4`): High-visibility accent on dark or primary-colored surfaces.

### Tertiary
- **Sunlit Amber** (`#ffc93c`): Accent button fill (paired strictly with dark `#251a00` ink) and the brand lockup status dot; reserved for momentum and encouragement callouts.
- **Ochre Ink** (`#5f4700`): High-contrast warning and nudge text on Warm Butter Tint (`#ffefd1`), maintaining WCAG AA contrast (>=7:1).
- **Error Crimson** (`#ba1a1a`) & **Alert Coral-Red** (`#e5484d`): Intervention flags, destructive buttons, and validation errors paired with Rose Tint (`#fde4e5`) backgrounds.

### Neutral
- **Warm Paper** (`#fff9f0`): Global page canvas across public, auth, student, and teacher views.
- **Crisp Sheet** (`#ffffff`): Elevated cards, fixed teacher sidebar, sticky top bar, and focused text inputs.
- **Sand Margin** (`#f6f1ea`): Subtle cards, resting form fields, neutral badges, and segmented navigation trays.
- **Lavender Mist** (`#f0ebf8`), **Lavender Well** (`#e7e2f8`), & **Deep Lavender** (`#ddd7f5`): Tinted analytical panels, active student nav pills, and secondary hover wells.
- **Ink Navy** (`#181b33`): Primary body and heading text.
- **Slate Pencil** (`#4e526e`): Secondary copy, inactive navigation items, and helper descriptions.
- **Muted Graphite** (`#70748e`): Placeholders, subtle icons, and neutral badge dots.
- **Parchment Hairline** (`#ddd6cc`): Structural 1px borders (typically at 50–60% opacity) and subtle scrollbar thumbs.
- **Night Slate** (`#2a2e4c`): Modal scrims (at 30% opacity) and inverse surface blocks paired with `#f0efff` ink.

### Dark Mode (Night Study Desk)
Activated via `html.dark` (persisted in `localStorage` under `aralytics-theme`, defaulting to `prefers-color-scheme: dark` before first paint). The dark counterpart swaps Warm Paper for deep indigo-slate (`#12131d`) with elevated cards at `#1a1c2b`, subtle wells at `#1f2233`–`#2d314a`, warm off-white ink (`#f3efe6`), and lifted accents (Scholar Indigo `#9185ff` with `#110c2b` on-primary ink, Chalkboard Emerald `#4fd8c4` on `#12332c`, Ochre `#f6c453` on `#382b12`, and Error Rose `#ff8589` on `#3d191e`) while pinning the canonical `BrandLogo` mark to Scholar Indigo (`#422ec2`).

### Named Rules
**The Warm Paper Canvas Rule.** Every screen rests on Warm Paper (`#fff9f0`), never cold gray or stark white; Crisp Sheet (`#ffffff`) is reserved for elevated cards, sidebars, and focused inputs.

**The Semantic Ink Rule.** Mastery, nudge, and intervention states always pair tinted surfaces with high-contrast semantic ink (Chalkboard Emerald on Mint Paper, Ochre Ink on Warm Butter Tint, Error Crimson on Rose Tint) — never raw yellow or pale green text on light backgrounds.

## Typography

**Display Font:** Nunito Sans (with sans-serif fallback)
**Body Font:** Source Sans 3 (with sans-serif fallback)
**Label/Mono Font:** Source Sans 3 (UI labels) and JetBrains Mono (with monospace fallback for Python code and institutional keys)

**Character:** Rounded-terminal Nunito Sans headings soften analytical scorecards and quiz headers without feeling juvenile, while Source Sans 3 keeps dense rosters, diagnostic paragraphs, and navigation labels effortless to scan.

### Hierarchy
- **Display** (800, 40px / 48px line-height, -0.02em; mobile 32px / 40px, -0.01em): Hero headlines and top-level page announcements.
- **Headline** (700, 28px/36px, 22px/28px, and 18px/24px): Section headers, card titles, modal titles, and the brand wordmark (`18px`).
- **Metric** (800, 36px / 44px line-height): KPI figures, mastery percentages, and class averages.
- **Body** (400, 16px/24px large, 14px/20px default, 12px/16px compact): Diagnostic prose, form inputs, table cells, and secondary metadata.
- **Label** (600, 14px/20px large, 12px/16px +0.02em medium; 500, 11px/14px +0.03em small): Buttons, navigation links, status pills, and role captions.
- **Code** (400–600, 14px / 22px line-height): Python snippets, quiz code scenarios, institution codes, and faculty PINs.

### Named Rules
**The Tabular Figures Rule.** Data tables enforce tabular numerals (`tabular-nums`), and hero KPI numbers use Nunito Sans 800 weight so class scores and percentages align cleanly for fast scanning.

## Layout

The layout follows a 4px spatial rhythm (`space-xs` 4px, `space-sm` 8px, `space-md` 16px, `space-lg` 24px, `space-xl` 32px) with `24px` desktop gutters (`16px` mobile) and `32px` outer margins (`16px` mobile).

- **Public & Auth Views:** Centered single-column and editorial sections capped at `1120px` max-width; auth cards center cleanly at `460px` max-width inside a full-height viewport (`min-h-dvh`).
- **Student Shell:** Sticky `72px` frosted Warm Paper top bar (`95%` opacity with backdrop blur) over a `1280px` max-width content container; desktop navigation sits inside a segmented Sand Margin rail and collapses into a slide-down drawer below `1024px`.
- **Teacher & Admin Shell:** Fixed `250px` Crisp Sheet left sidebar from `1024px` (`lg`) upward, paired with a sticky `72px` frosted top bar. Because the sidebar consumes `250px`, multi-column teacher grids and split headers switch at `1280px` (`xl`) rather than `1024px`, and dense mastery tables scroll horizontally below `xl`.
- **Scroll & Motion Hygiene:** Smooth scrolling is enabled by default with a thin `6px` Parchment Hairline scrollbar; under `prefers-reduced-motion: reduce`, smooth scroll, looping animations, and active press scale are disabled while preserving subtle `100ms` color/border/opacity state feedback.

## Elevation & Depth

Aralytics uses a hybrid tonal-first model with ambient indigo lift. Surface tone shifts (`#fff9f0` canvas -> `#f6f1ea` sand wells -> `#f0ebf8` lavender tint -> `#ffffff` crisp sheets) and 1px Parchment Hairline borders handle primary grouping without shadows. When a card, brand badge, or dialog needs lift, it casts a soft, wide indigo- or ink-tinted ambient shadow rather than a crisp black drop shadow.

### Shadow Vocabulary
- **Tonal Flat** (`none` + `1px solid rgba(221, 214, 204, 0.6)`): Subtle and tinted cards, segmented nav trays, filter wells, and resting inputs.
- **Control Lift** (`0 1px 2px rgba(24, 27, 51, 0.06)`): Primary and accent buttons, active sidebar items, and active segmented role tabs.
- **Card Ambient Glow** (`0 2px 6px rgba(24, 27, 51, 0.08), 0 16px 36px -6px rgba(24, 27, 51, 0.14), 0 6px 16px -2px rgba(66, 46, 194, 0.10)`): Elevated white content and form cards.
- **Brand Mark Lift** (`0 4px 16px rgba(66, 46, 194, 0.2)`): Header brand emblem.
- **Modal Cast** (`0 20px 40px rgba(31, 35, 64, 0.16)` over `rgba(42, 46, 76, 0.3)` blurred scrim): Modals and confirmation dialogs.

### Named Rules
**The Tinted-Ambient Rule.** Shadows are always indigo- or ink-tinted and soft — never harsh neutral-black drop shadows — and resting secondary containers stay flat on tonal fills.

## Shapes

Form language is softly rounded and consistent across every scale so classroom tools feel approachable without losing structure:

- **Inner Tabs & Compact Controls:** Gently curved (`8px` radius) inside segmented tab containers.
- **Buttons, Inputs, Nav Links, & Brand Mark:** Softly rounded (`12px` radius) across standard interactive controls.
- **Large Buttons, Alert Banners, & Segmented Trays:** Generously curved (`16px` radius).
- **Content Cards:** Pronounced notebook-card corners (`20px` radius) paired with a 1px Parchment Hairline border at 60% opacity.
- **Modals & Dialogs:** Soft container corners (`24px` radius).
- **Badges, Avatars, & Class Chips:** Full pill geometry (`9999px` radius).

## Components

Controls feel tactile, calm, and deliberate: primary interactive targets maintain a `44px` minimum height, buttons respond with a subtle `0.98` active press scale, and keyboard focus always displays a 2px Scholar Indigo ring with a 2px Warm Paper offset.

### Buttons
- **Shape:** Softly rounded (`12px` for small/medium, `16px` for large); sizes `sm` (`36px` min-height, `6px 12px` padding), `md` (`44px` min-height, `10px 16px` padding), and `lg` (`48px` min-height, `12px 24px` padding).
- **Primary:** Scholar Indigo (`#422ec2`) fill with Crisp Sheet (`#ffffff`) label and Control Lift shadow; hovers to Indigo Wash (`#5b4bdb`).
- **Secondary:** Crisp Sheet (`#ffffff`) fill, Ink Navy (`#181b33`) text, and 1px Parchment Hairline border at 60% opacity; hovers to Sand Margin (`#f6f1ea`).
- **Accent:** Sunlit Amber (`#ffc93c`) fill with `#251a00` ink and Control Lift shadow; hovers to `brightness(0.95)` for key momentum actions.
- **Ghost:** Transparent fill with Slate Pencil (`#4e526e`) text; hovers to Lavender Mist (`#f0ebf8`) with Ink Navy text.
- **Danger:** Rose Tint (`#fde4e5`) fill, Error Crimson (`#ba1a1a`) text, and 20% crimson border; hovers to solid Error Crimson (`#ba1a1a`) with white text.

### Chips
- **Style:** Full pill (`9999px` radius), `4px 10px` padding, `12px` semibold label, and an optional `6px` leading status dot.
- **State:** Six semantic tones — `neutral` (Sand Margin / Slate Pencil), `mastered` (Mint Paper / Chalkboard Emerald), `on-track` (Soft Indigo Tint / Scholar Indigo), `nudge` (Warm Butter Tint / Ochre Ink), `help` (Rose Tint / Error Crimson), and `ai` (Lavender Mist / Scholar Indigo with 20% indigo border).

### Cards / Containers
- **Corner Style:** Generously curved (`20px` radius).
- **Background:** Crisp Sheet (`#ffffff`) for `elevated`, Lavender Mist (`#f0ebf8`) for `tinted`, and Sand Margin (`#f6f1ea`) for `subtle`.
- **Shadow Strategy:** `elevated` carries Card Ambient Glow (`0 2px 6px rgba(24, 27, 51, 0.08), 0 16px 36px -6px rgba(24, 27, 51, 0.14), 0 6px 16px -2px rgba(66, 46, 194, 0.10)`); `tinted` and `subtle` remain tonally flat.
- **Border:** 1px Parchment Hairline (`#ddd6cc` at 60% opacity) on every variant.
- **Internal Padding:** `24px` (`space-lg`) on desktop, tightening to `16px`–`20px` on compact or mobile cards.

### Inputs / Fields
- **Style:** Resting Sand Margin (`#f6f1ea`) fill, 1px Parchment Hairline border at 50% opacity, `12px` radius, `10px 16px` (`12px 16px` on `sm+`) padding, Ink Navy text, and 70% Muted Graphite placeholder.
- **Focus:** Shifts background to Crisp Sheet (`#ffffff`), border to Scholar Indigo (`#422ec2`), and adds a 2px Scholar Indigo ring at 20% opacity.
- **Error / Disabled:** Validation banners pair Rose Tint (`#fde4e5`) or Warm Butter Tint (`#ffefd1`) with matching semantic ink and a 20% tinted border; disabled controls drop to 50% opacity.

### Navigation
- **Student Shell:** Sticky `72px` frosted Warm Paper top bar housing the brand lockup, a Sand Margin segmented pill tray (`16px` radius, `4px` padding) where the active route highlights in Lavender Well (`#e7e2f8`) with bold Scholar Indigo text, plus notification bell, profile pill, and sign-out action. Collapses to a slide-down drawer below `1024px`.
- **Teacher & Admin Shell:** Fixed `250px` Crisp Sheet left sidebar with `44px` nav rows; active items fill with Indigo Wash (`#5b4bdb`), white bold text, and Control Lift shadow while resting items hover to Lavender Well (`#e7e2f8`). Paired with a sticky `72px` frosted top bar showing the active class pill, `New Activity` primary link, notifications, and profile avatar.

### Brand Lockup & Avatars
- **Brand Lockup (`BrandLogo`):** Single canonical `40px` Scholar Indigo rounded square (`12px` radius) carrying the `school` glyph in Sunlit Amber (`#ffc93c`), a bottom-right Sunlit Amber status dot rimmed in 2px Warm Paper, Brand Mark Lift shadow, and `18px` bold Nunito Sans `Aralytics` wordmark. Scales to `1.05` on hover and always links to the home route; never duplicated in footers.
- **Avatars (`Avatar`):** Deterministic circular initials (`32px`, `36px`, or `48px`) hashed across five accessible tinted-surface/ink pairs (`primary-fixed`, `status-ok-tint`, `warn-tint`, `surface-container-high`, `danger-tint`).

## Do's and Don'ts

### Do:
- **Do** anchor every page on Warm Paper (`#fff9f0`) and reserve Crisp Sheet (`#ffffff`) for elevated cards, sidebars, and focused form fields.
- **Do** keep primary interactive controls at a minimum `44px` touch target (`36px` only for compact secondary `sm` buttons) with a 2px Scholar Indigo (`#422ec2`) focus-visible ring.
- **Do** pair status tints with their designated high-contrast inks (including Ochre Ink `#5f4700` on Warm Butter Tint `#ffefd1` for nudge states).
- **Do** switch teacher multi-column grids and split headers at `xl` (`1280px`), not `lg` (`1024px`), to account for the `250px` fixed sidebar.
- **Do** reuse the single canonical `BrandLogo` lockup in headers and the teacher sidebar.

### Don't:
- **Don't** introduce cold gray canvases, stark white page backgrounds, dark neon AI glows, or harsh neutral-black drop shadows.
- **Don't** place raw Sunlit Amber (`#ffc93c`) text on light surfaces or use Accent Yellow fills outside encouragement and momentum callouts.
- **Don't** hand-roll alternate logo marks, duplicate the wordmark in footers, or add an unrequested EN/FIL language switcher.
