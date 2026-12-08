# War-Room UI — Design Specification (PICO SDK 6.2.8, Compose)

Olly's revised spec, received 30 Nov 2026 ~23:18 (from "the original UI
model", after the rendering-constraints doc). Reference image:
`~/workspace/user/files/14547_7_3jj7.jpg`. This file is the verbatim text
as Olly sent it. Binding target for Loop 17 (Build 25). Image/text
conflicts and their resolutions are recorded in the Loop 17 brief, not here.

## 1. Material & Rendering Model (No Backdrop Blur)
Because PICO SDK 6.2.8 has no `backdrop-filter` or blur pass and sits in front of a fixed bright backdrop (`222–233` luminance), the design uses **Apple Light-Mode Translucent Glass**: high-luminance milky-white tinted surfaces with **dark charcoal typography** (`#1C1C1E`), relying on opacity, `1dp` specular top-edge borders, and soft shadows for depth.

* **Main Window Slab (`1280×800dp`):**
  * **Shape:** Strictly **rectangular (`0dp` corner radius)** to avoid black corner artifacts.
  * **Fill:** Translucent cool-white tint (`#F7F8FA` at `78–82%` opacity via `setOpacity` / alpha blending). No blur.
  * **Edge & Depth:** `1dp` specular top-edge highlight (`#FFFFFF` at `85%` opacity), `1dp` subtle side/bottom hairline (`#FFFFFF` at `30%`), soft outer drop shadow.
  * **Top Clearance:** Root top padding `84dp` (clears the 128 px system ActionBar so the header is never occluded).
* **Inner Bento Cards (`20dp` corner radius):**
  * **Fill:** Clean translucent white (`#FFFFFF` at `62–70%` opacity) so cards lift softly off the main slab without muddying contrast.
  * **Edge:** `1dp` top-edge specular stroke (`#FFFFFF` at `90%`) transitioning to `#000000` at `8%` on the bottom edge, plus subtle `6dp` elevation shadow (`#000000` at `6%`).
* **Inset Left Navigation Rail (`9999dp` full capsule):**
  * Lives **inside** the rectangular main window on the far left (inset `20dp` from the window's left edge, `16dp` gap to main content) rather than as a second floating window.
  * Fill: `#FFFFFF` at `58%` opacity, `1dp` `#FFFFFF` @ `80%` border, `56dp` width.
* **Asset Rule:** Any pre-baked gradient textures or specular overlays used on 3D room attachments must be loaded from static files (assets/storage)—never generated at runtime via `TextureResource.create(Bitmap)`.

---

## 2. Text & Contrast Strategy (Light Glass + Dark Ink)
Hold a single contrast rule across the entire UI: **dark charcoal ink on light translucent glass**, and **crisp white ink only on solid (`≥85%`–`100%`) dark or semantic fills**. Never place white text or light pastel text on translucent light glass.

| Role | Fill / Opacity | Ink Color | Contrast Target |
| :--- | :--- | :--- | :--- |
| **Primary Text** | On light glass (`78–82%` white) | `#1C1C1E` (Charcoal) | > 10:1 |
| **Secondary / Metadata** | On light glass | `#52525B` (Slate) | > 5.5:1 |
| **Gradient Accent Text (`3 causes`)** | On light glass | Linear gradient `#C22014` → `#CC4B14` (via `AnnotatedString` `Brush`) | > 4.8:1 |
| **Primary Button (`New Incident`)** | Solid `#1C1C1E` (`100%`) | `#FFFFFF` | > 15:1 |
| **Secondary Button (`Reset`)** | Light glass `#FFFFFF` @ `75%`, `1dp` `#000000` @ `14%` border | `#1C1C1E` | > 10:1 |
| **Verified Badge (`✓ Fix Verified · 03:21`)** | Solid / `92%` Emerald `#1E7E3E` | `#FFFFFF` | > 5.1:1 |
| **Live / Fault Pill (`• LIVE`, `Fault`)** | Solid / `92%` Signal Red `#D93A1E` | `#FFFFFF` | 4.59:1 |
| **Service Pills (`✓ pay-gw`, etc.)** | Light glass `#FFFFFF` @ `72%`, `1dp` `#000000` @ `10%` border | `#1C1C1E` text + `#1E7E3E` checkmark | > 9:1 |
| **Canvas Data Accents (Ring, Spike Bars, Progress)** | Coral-to-amber Canvas gradient (`#E8432E` → `#F59E0B`) | N/A (graphical strokes/fills only) | High visual pop |

---

## 3. Typography & Layout Budget (`1280×800dp` Non-Scrolling Fit)
Use **Android/PICO system sans-serif** with `fontFeatureSettings = "tnum"` on every numeric readout, timestamp, tally, and trace row. Eliminate vertical dead space so all content fits cleanly inside the `800dp` window height with no scrolling or bottom clipping.

* **Vertical Budget (`800dp` total):**
  * Top ActionBar clearance: `84dp`
  * Header block: `88dp`
  * Header-to-grid gap: `16dp`
  * Bento grid height: `588dp` (Left Hero Card full `588dp`; Right column split into Top Telemetry Card `216dp` + `16dp` gap + Bottom 8-Step Agent Trace Card `356dp`)
  * Bottom window padding: `24dp`
* **Horizontal Budget (`1280dp` total):**
  * Left padding `20dp` → Inset Rail `56dp` → Gap `16dp` → Content Area `1164dp` → Right padding `24dp`.
  * Bento columns inside `1164dp`: Left Hero Card `492dp` (~42%) + `16dp` gap + Right Column `656dp` (~58%).

---

## 4. Panel Component Specifications

### A. Inset Left Rail
* Vertically centered pill (`56dp × 340dp`, full capsule) with 5 monochrome system vector icons (`22dp`, `#1C1C1E` at `75%`).
* Active icon (Home) sits inside a solid `#1C1C1E` `40dp` circle with `#FFFFFF` icon fill.

### B. Main Window Header
* **Left:**
  * `200 lines → ` (`30sp` Bold `#1C1C1E`) + `3 causes` (`30sp` Bold, deep crimson-to-orange `Brush` gradient `#C22014` → `#CC4B14`).
  * Subtitle: `INC-4815 · Seed 4815 · 03:14–03:16 UTC` (`13sp` Regular `#52525B`, `tnum`).
* **Right:**
  * Row 1: `Reset` (`38dp` height capsule, light glass, `#1C1C1E`) + `10dp` gap + `New Incident` (`38dp` height capsule, solid `#1C1C1E`, `#FFFFFF`).
  * Row 2 (right-aligned, `8dp` below Row 1): `✓ Fix Verified · 03:21` (`28dp` height capsule, solid `#1E7E3E`, `#FFFFFF`, `12sp` Medium, `tnum`).

### C. Left Hero Card (`492dp × 588dp`, `24dp` internal padding)
* **Top Block:**
  * Eyebrow: `FIX SELECTED` (`11sp` SemiBold, uppercase, `+0.08em` tracking, `#52525B`).
  * Headline: `#1 Payment gateway timeout` (`34sp` Bold, `38sp` line height, `#1C1C1E`).
  * Verbatim Fix Metric: `error rate 61% → 9% in 90s` (`15sp` Medium, `#C22014`, `tnum`, `8dp` below headline).
* **Center-Right Visual:**
  * `180dp` diameter Canvas ring (`14dp` stroke, rounded caps): neutral track (`#000000` at `10%`), coral-to-amber gradient arc (`#E8432E` → `#F59E0B`) sweeping to `87.5%`.
  * Centered readout: `87.5%` (`34sp` Bold `#1C1C1E`, `tnum`) over `Confidence` (`13sp` Regular `#52525B`).
* **Bottom Split Footer (fills remaining slack cleanly):**
  * Compact translucent inset pill (`#000000` at `5%`, `12dp` radius, `12dp` vertical padding) displaying the hypothesis revision verbatim:
    `82.9 / 10.9 / 6.2  →  87.5 / 11.5 / 1.0` (`13sp` Medium, pre-agent in `#52525B`, arrow and post-agent in `#1C1C1E`, `tnum`).

### D. Top-Right Telemetry Card (`656dp × 216dp`, `20dp` internal padding)
* **Row 1 (Tally + Sparkline):**
  * Left: `○ 64` (`#52525B` ring), `● 119` (`#1E7E3E`), `● 9` (`#E67E22`), `● 8` (`#2563EB`) — `16sp` SemiBold `#1C1C1E`, `tnum`.
  * Right: Canvas bar sparkline (`22` rounded-cap bars): baseline bars in `#1C1C1E` at `28%`, tallest 3–4 anomaly spike bars in coral-to-amber gradient (`#E8432E` → `#F59E0B`).
* **Row 2 (Progress):**
  * Left `03:21:30` (`18sp` SemiBold `#1C1C1E`, `tnum`), center `8dp` capsule track (`#000000` @ `10%`) with coral-to-amber gradient fill (`50%`), right `crossed 3 of 6` (`13sp` Medium `#52525B`, `tnum`).
* **Row 3 (Service Pills):**
  * Three `32dp`-tall capsules (`✓ pay-gw`, `✓ checkout`, `✓ inventory`), `#FFFFFF` @ `72%`, `#1E7E3E` checkmarks, `#1C1C1E` `13sp` Medium text.

### E. Bottom-Right Agent Trace Card (`656dp × 356dp`, `20dp` internal padding)
* **Header:** `Agent` (`17sp` SemiBold `#1C1C1E`) + `• LIVE` (`24dp` capsule, solid `#D93A1E`, `#FFFFFF`, `11sp` Bold) on left; single `8dp` `#D93A1E` status dot on right.
* **Body (8-Step Trace):**
  * 8 numbered rows (`1.`–`8.`), `13sp` Regular, `28dp` row pitch (fits cleanly inside `272dp` body height with zero clipping).
  * Format: `[#]. [HH:MM:SS]` (`#52525B`, `tnum`) + `[STAGE]` (`#1C1C1E` SemiBold: `SENSE`, `PULLED`, `TESTED`, `GRABBED`, `APPLIED`, `MONITOR`, `VERIFIED`, `CONCLUDED`) + `— [summary]` (`#1C1C1E`).

---

## 5. 3D Room Attachments & Room-Scale Sizing (~2× dp Rule)
Room attachments render at `~0.5–0.75 px/dp` (roughly half the panel's `1.31 px/dp`), so all room dp dimensions are scaled ~2× to match visual weight and pass legibility.

* **Detached Timeline Bar (3D Room Attachment):**
  * Positioned `~36 px` below the main window with real room space visible in the gap; wider than the main window (`~1893 px` rendered width).
  * Material: Matching light translucent glass capsule (`#F7F8FA` @ `80%`, `1dp` top specular border, soft drop shadow).
  * Endpoints: `03:12` (left) and `03:21:30` (right) in `#1C1C1E` (`≥ 24sp` in room units so rendered glyphs stay crisp).
  * Scrubber Track: Neutral `#000000` @ `14%` track with coral-to-amber fault gradient segment.
  * **Thumb:** Sized at **`88dp`** in room units (renders ~45 px / ~3.9% of frame height), solid `#FFFFFF` disc with subtle `#000000` @ `18%` ring and drop shadow.
  * **Sofa-Disc Tolerance:** Keep the center-top edge of the timeline bar free of labels, ticks, or callouts so the fixed ~50 px grey sofa tufting button at `~(1100, 1650)` never obscures data.
* **Service Filter Row (3D Room Attachment below Bar):**
  * Total container width: **`~2600dp`** in room units so pills span the full `1893 px` bar width evenly instead of bunching in the center third.
  * Pills (`✓ pay-gw`, `✓ inventory`, solid `#D93A1E` `Fault`, `✓ auth`, `✓ db`, `✓ shipping`): text sized so rendered glyphs are **`≥ 14 px`** (`~24–28sp` in room dp).
* **Floor Verdict Mirrors:** Retain the existing staggered-depth floating verdict mirrors on the floor plane below the timeline bar, matching the light translucent glass + dark ink palette for visual continuity.

---

## 6. Hands-Free Choreography & Cadence (< 30 fps)
* **Zero Interactive States:** Omit hover highlights, gaze focus rings, ripple effects, and drag handles—the emulator has no input attachment and the experience is driven autonomously by the in-app agent.
* **Step Cadence:** All state transitions (agent trace line reveals, confidence ring sweep from `82.9%` → `87.5%`, timeline thumb advance, pill status flips from fault to verified) must run at **`≥ 250–350 ms` per step** using stepped or eased keyframe transitions so every beat reads clearly at `< 30 fps` capture cadence.
