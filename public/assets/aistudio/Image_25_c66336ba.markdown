---
name: CarePoint Surgical Supplies
colors:
  surface: '#f8f9ff'
  surface-dim: '#d0dbed'
  surface-bright: '#f8f9ff'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#eff4ff'
  surface-container: '#e6eeff'
  surface-container-high: '#dee9fc'
  surface-container-highest: '#d9e3f6'
  on-surface: '#121c2a'
  on-surface-variant: '#414752'
  inverse-surface: '#27313f'
  inverse-on-surface: '#eaf1ff'
  outline: '#717783'
  outline-variant: '#c1c6d4'
  surface-tint: '#005faf'
  primary: '#005dac'
  on-primary: '#ffffff'
  primary-container: '#1976d2'
  on-primary-container: '#fffdff'
  inverse-primary: '#a5c8ff'
  secondary: '#006b5f'
  on-secondary: '#ffffff'
  secondary-container: '#6df5e1'
  on-secondary-container: '#006f64'
  tertiary: '#006861'
  on-tertiary: '#ffffff'
  tertiary-container: '#24827a'
  on-tertiary-container: '#f8fffd'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#d4e3ff'
  primary-fixed-dim: '#a5c8ff'
  on-primary-fixed: '#001c3a'
  on-primary-fixed-variant: '#004786'
  secondary-fixed: '#71f8e4'
  secondary-fixed-dim: '#4fdbc8'
  on-secondary-fixed: '#00201c'
  on-secondary-fixed-variant: '#005048'
  tertiary-fixed: '#9cf2e8'
  tertiary-fixed-dim: '#80d5cb'
  on-tertiary-fixed: '#00201d'
  on-tertiary-fixed-variant: '#00504a'
  background: '#f8f9ff'
  on-background: '#121c2a'
  surface-variant: '#d9e3f6'
typography:
  headline-lg:
    fontFamily: Inter
    fontSize: 22px
    fontWeight: '600'
    lineHeight: 28px
    letterSpacing: -0.01em
  headline-md:
    fontFamily: Inter
    fontSize: 18px
    fontWeight: '600'
    lineHeight: 24px
    letterSpacing: -0.005em
  headline-sm:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '600'
    lineHeight: 22px
    letterSpacing: '0'
  body-lg:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
    letterSpacing: 0.01em
  body-md:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
    letterSpacing: 0.01em
  body-sm:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '400'
    lineHeight: 16px
    letterSpacing: 0.02em
  label-lg:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '600'
    lineHeight: 20px
    letterSpacing: 0.01em
  label-md:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '600'
    lineHeight: 16px
    letterSpacing: 0.02em
  label-sm:
    fontFamily: Inter
    fontSize: 11px
    fontWeight: '500'
    lineHeight: 14px
    letterSpacing: 0.03em
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  gutter: 1rem
  margin: 1rem
  space-xs: 0.25rem
  space-sm: 0.5rem
  space-md: 1rem
  space-lg: 1.5rem
  space-xl: 2rem
---

## Brand & Style
The design system establishes a clinical, high-trust, and hyper-reliable digital storefront for healthcare professionals, clinic managers, and retail patients in Indore, India. The personality is disciplined, authoritative, and direct—eschewing frivolous retail ornamentation in favor of crisp medical clarity, immediate stock transparency, and rapid procurement workflows. 

Rooted in modern Material Design 3 guidelines tailored for Android devices, the visual style combines structured flat surfaces, gentle ambient elevations, and clinical contrast. The target audience requires efficiency under urgency: clear prescription upload states, distinct sterile/non-sterile categorizations, explicit GST invoicing, and unambiguous availability indicators. Visual motifs rely on precise divider structures, tactile elevated cards, and calm clinical blues paired with antiseptic surgical teals to evoke hygiene, precision, and institutional dependability.

## Colors
The color palette communicates medical hygiene, trust, and rapid status assessment across clinical lighting conditions:

- **Primary (`#1976D2`)**: Governs core interaction points, top app bars, primary action buttons, and active bottom navigation states. Primary pressed transitions to deep cobalt (`#0D47A1`). Container fills utilize soft tint (`#E3F2FD`) for subtle emphasis.
- **Secondary Teal (`#14B8A6`)**: Reserved for immediate stock confirmations, sterile batch status tags, verified certifications, and highlighted clinical category icons. 
- **Tertiary Dark Teal (`#0F766E`)**: High-contrast typography layer on teal tinted surfaces, ensuring accessible AA/AAA compliance for badges and contextual pills.
- **Surface & Foundation**: Background canvas is set to cool mist (`#F5F7FA`) while cards, sheets, and dialog surfaces use pure medical white (`#FFFFFF`). Hairline dividers and bounding strokes use neutral gray (`#E5E7EB`).
- **Typography Tiers**: Primary reading copy is grounded in deep graphite (`#1F2937`), and secondary metadata, SKU strings, and auxiliary specs use cool slate (`#6B7280`).
- **Functional Semantics**: Verified positive and fulfillment cues use emerald (`#16A34A`), cold-chain or regulatory disclaimers use amber (`#F59E0B`), and critical out-of-stock or prescription rejection cues use crimson (`#DC2626`).

## Typography
The system uses Inter (with direct fallback to system Roboto and Noto Sans Devanagari) to maintain crisp legibility for complex clinical nomenclature, pharmacological dosages, pricing numerals, and Hindi script integration.

- **Title / Headline Large (`22px / 28px`, Semi-bold)**: Top app bars, department headers, and major checkout milestone titles.
- **Section / Headline Medium (`18px / 24px`, Semi-bold)**: Product catalog groupings, surgical categories, and card sectional dividers.
- **Body Large (`16px / 24px`, Regular)**: Product descriptions, sterilization instructions, and customer consultation dialogs.
- **Body Medium (`14px / 20px`, Regular)**: Technical specifications, order summary rows, and unit pricing breakdowns.
- **Caption / Label Tiers (`11px - 14px`, Medium to Semi-bold)**: Batch IDs, expiry tags, GST notices, and interactive button controls. Numerical values consistently use tabular lining to ensure uniform vertical alignment in cost and inventory tables.

## Layout & Spacing
The layout adheres strictly to an 8dp baseline grid (with 4dp sub-increments for compact badges and icon padding). 

- **Outer Margins**: Hard-coded to `16dp` (`1rem`) on standard Android mobile viewports, providing comfortable thumb clearance while maximizing horizontal density for multi-attribute surgical listings.
- **Columns & Gutters**: Fluid 4-column layout on standard hand-held devices with a consistent `16dp` gutter between product grid cells.
- **Reflow & Responsive Adaptations**:
  - *Compact (0 - 599dp)*: Standard single-store mobile experience. Single or 2-column product listing, sticky bottom action bar (`56dp` height container), and continuous list rows for carts.
  - *Medium / Foldables (600 - 839dp)*: 8-column layout with split-pane prescription viewing (document on left, basket curation on right) and an expanded `24dp` outer margin.
- **Touch Targets**: All interactive elements (toggles, counter buttons, back carats) maintain an inviolable minimum interactive hit area of `48dp x 48dp`, regardless of visual icon size.

## Elevation & Depth
Depth mimics Material Design 3 tonal surface tiers reinforced by subtle, medical-grade ambient diffusion to maintain clean layer separation without dark visual noise:

- **Level 0 (Flat)**: Background canvas (`#F5F7FA`). No elevation.
- **Level 1 (Card Default)**: Main product surfaces, medical record accordions, and list containers use pure `#FFFFFF` bounded by a crisp 1px stroke of `#E5E7EB`. A soft drop shadow provides presence: `0px 1px 3px rgba(31, 41, 55, 0.06), 0px 1px 2px rgba(31, 41, 55, 0.04)`.
- **Level 2 (Active Sheets & Cards)**: Filter chips, pressed cards, and dropdown menus utilize an elevated shadow: `0px 4px 6px -1px rgba(31, 41, 55, 0.08), 0px 2px 4px -2px rgba(31, 41, 55, 0.05)`.
- **Level 3 (Floating & Navigational)**: Bottom navigation bars, prescription upload floating action buttons, and modal checkout sheets utilize `0px 10px 15px -3px rgba(31, 41, 55, 0.1), 0px 4px 6px -4px rgba(31, 41, 55, 0.05)`.
- **Level 4 (Dialogs & Critical Alerts)**: Restock notifications and prescription confirmation dialogs center at `0px 20px 25px -5px rgba(31, 41, 55, 0.12)`.

## Shapes
A balanced geometric corner radius scheme balances contemporary Android software language with the disciplined structure expected of an institutional surgical distributor:

- **Standard Cards & Modal Surfaces**: Fixed `16dp` corner radius (`rounded-lg`), delivering soft, friendly boundaries for complex clinical data cards.
- **Buttons & Interactive Controls**: `12dp` radius provides a distinctive, tactile capsule shape that avoids full pill distortion while preserving large tap surfaces.
- **Chips, In-Stock Badges, & Quick Tags**: Fully rounded pill shapes (`9999px`) to distinguish categorical indicators from tappable rectangular containers.
- **Text Inputs**: `12dp` corner radius matching interactive buttons to create aesthetic cohesion across checkout and prescription intake forms.

## Components

- **Buttons**:
  - *Primary*: Height of `52dp`, radius of `12dp`, filled `#1976D2` with white label typography (`14px/20px`, Semi-bold). Active/pressed state shifts instantly to `#0D47A1`. Full-width layout within sticky bottom bars.
  - *Secondary / Outlined*: Height of `52dp`, 1.5px border `#1976D2`, background transparent, text `#1976D2`.
  - *Quantity Selectors*: Grouped segmented control with minimum `48dp` target per increment/decrement trigger, separated by `#E5E7EB` dividers.

- **Chips & Badges**:
  - *Stock Indicator*: Pill container with tinted teal background (`#14B8A6` at 12% opacity), 1px border (`#14B8A6`), accompanied by a 6dp solid teal dot and text in dark teal (`#0F766E`, `12px`, Semi-bold).
  - *Prescription Required Badge*: Amber tint fill (`#FEF3C7`), text (`#B45309`), pill roundedness, signaling verification steps before dispatch.

- **Lists & Table Rows**:
  - Item rows maintain an internal padding of `16dp` with strict horizontal division using 1px strokes of `#E5E7EB`. Key-value pairs for technical specs (e.g., "Gauge: 24G", "Material: Titanium") separate labels in `#6B7280` and values in `#1F2937`.

- **Form Fields & Inputs**:
  - Minimum container height of `52dp` with `12dp` corners, `#FFFFFF` fill, 1px default stroke in `#E5E7EB`, transitioning to a 2px `#1976D2` stroke on focus. Persistent floating label in `#6B7280` (active `#1976D2`). Integrated trailing icons for camera-based prescription scanning and search clearing.

- **Selection Controls (Checkboxes & Radios)**:
  - Checkboxes use rounded squares (`4dp` radius) with a 2px `#1976D2` active border and fill, containing a sharp white check glyph. Radio buttons use concentric circles with `#1976D2` selection rings. Both components enforce a dedicated `48dp` tap margin.

- **Product & Order Cards**:
  - Surface white (`#FFFFFF`) with `16dp` radius, Level 1 shadow, and a 1px border of `#E5E7EB`. Incorporates clear hierarchical separation: image chamber with aspect ratio 1:1, followed by title, SKU tag, stock status pill, bulk pricing tier table, and the `52dp` "Add to Cart" action.

- **Iconography**:
  - Integrated via Material Symbols Rounded line icons (`24dp` bounding box, optical size 24, weight 500), offering soft terminals that harmonize with the rounded corner geometry.