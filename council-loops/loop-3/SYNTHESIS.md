# Loop 3 re-score — Build 7 (v2 fix round)

**Date:** 29 Nov 2026. **Build scored:** Build 7, APK md5 `70794550e74841b426c62c30d077b151`, 13,140,964 bytes, 98/98 tests (canonical `./gradlew testDebugUnitTest` passed on the Mac in 11s). **Judges:** three FRESH independent judges (innovation, technical, spatial lenses), each scoring all four criteria. **Live verification:** NOT done — the parent verifies on the emulator after this re-score; all three judges state explicitly what is unverified.

## Scores

| Criterion | Loop 1 | Loop 2 | Loop 3 (consensus) | Loop 3 range |
|---|---|---|---|---|
| Innovation & Creativity | 6 | 7–8 | **7–8** (mean 7.3) | 7, 7, 8 |
| Spatial Experience Design | 4–5 | 4 | **5–6** (mean 5.7) | 5, 6, 6 |
| Technical Implementation | 6–7 | 8 | **8** (unanimous) | 8, 8, 8 |
| Polish & Presentation | 6–7 | 7 | **7** (unanimous) | 7, 7, 7 |
| **Total** | 23–25 | 26–27 | **27–29 / 40** (mean 28) | 27, 28, 29 |

**Stopping condition (9/10 everywhere) NOT met on any criterion.**

## What the judges verified in code
- APK md5 and size match the fix note exactly (technical judge computed locally).
- Patch touches exactly 5 files; all 7 frozen files untouched.
- Both `StageStyle.Full` sites → `Mixed`; testTag + contentDescription + `WarRoomTap` bounds logging on every button and the L055 line; new `causeSummariesAreBundleTrueFragments` test present (97+1=98 consistent).
- Word-count arithmetic re-computed independently and checks out (49/50/49).
- Arc/services circle radii and rail angles re-computed and check out (technical judge).
- All three summaries checked word-by-word against `incident-4815.json` — bundle-true, nothing invented (innovation judge).
- FOV math, both circle checks, and APK md5/size reproduce exactly (spatial judge).

## What is NOT verified (pending the parent's live pass)
- The canonical Gradle run: no build log in the workspace — "BUILD SUCCESSFUL in 11s, 98/98" is the coordinator's claim; the differing APK md5 corroborates a rebuild, not the test count (technical judge).
- Anything on screen: room under Mixed, one-sweep readability, tap hooks (all three judges).
- The PICO SDK doc wording on Mixed (innovation and spatial judges could not independently confirm the quote via web search).
- Summary line refs L058/L062 etc. against the bundle (technical judge; innovation judge did verify the summaries word-by-word).

## Headline finding — Fix 3 fails its own geometry (spatial judge)
Using the fix note's own measurements (window x 273–1929 / y 613–1544, focal ≈1468 px, eye ≈1.4 m, window plane z −1.5 m), the spatial judge projected every placement to screen space. The lower fan is sound (C2/C3, verify, collapse all project below the window, in-frame). **But the middle four service chips — checkout, inventory, auth, db — project to x ≈ 513–1687, y ≈ 1462–1481, i.e. inside the window rectangle and behind the window plane: occluded, not "all six in one sweep".** Only pay-gw/shipping (≈ px 199/2001, matching the note's own measurements) are visible in the side strips — the note measured only the outer two. The rail's middle and scrub marker's mid-travel share the same problem. This is a derived finding, not a live screenshot, and the report flags it as pending live disproof — but the margin (~0.13 m) and the note's own Build 6 occlusion account make it hard to explain away.
**Fix:** move the services row below the window's bottom edge (y ≲ 0.70 m at z ≈ −2.0 m) — a one-line change per slot, and the difference between Spatial 6 and 7.

## Other convergent findings
- **Lower fan = compromise, not the v2 04 arc (spatial + innovation judges).** v2 04 has C2/C3 at eye level flanking C1; Build 7 stacks verdict above, alternatives below. One-sweep readability is preserved in principle, but the spatial gesture changed from flanking to stacking. Spatial is capped at 6 on this ground; conditional 7 if live verification confirms room + fan readable, 5 if still black/clipped (innovation judge).
- **StageStyle.Mixed is sound in principle** (consistent with `SeeThrough needsPass=false` under Full), but whether the emulator's simulated room actually shows under Mixed is unverified — no live credit taken (spatial judge).
- **Service chips read identically at the initial frame (innovation judge).** The FIX note's service-chip example uses words that aren't bundle words, and at the initial frame (scrub at 03:21:30) all six chips will read identical "ok" — the differentiated row only appears when scrubbed into the fault.
- **Build 7 APK is byte-for-byte the same size as Build 6 (technical judge).** 13,140,964 bytes despite different content (md5 differs) — an odd coincidence; confirm the on-disk APK is really Build 7 during the live pass.
- **Carried gaps (technical judge):** `LEGACY_V1_PATTERNS` still in `Model.kt`; generator still 3/5 templates; mid-verify rotation edge unaddressed.

## 9/10 achievability
- Innovation, Technical, Polish: achievable with the work listed in the individual judge reports.
- Spatial: ceiling after fixes is 7–8 (spatial judge) — needs envelopment beyond the frontal cone for 9. The Loop 2 claim that 9/10 was "not achievable without Wave 3" is now overtaken (Wave 3 exists), but 9/10 still requires more than a frontal arc: the room must surround, not just face.

## Single most important next move
Move the services row below the window's bottom edge (y ≲ 0.70 m at z ≈ −2.0 m) — a one-line change per slot (spatial judge). Then run the live emulator pass before writing more room code: if Mixed still shows black or the fan doesn't read in one sweep, Spatial falls back to 4–5 (technical + innovation judges).

## Judge reports
- `judge-innovation.md` — 29/40 (Innovation 8, Spatial 6, Technical 8, Polish 7)
- `judge-technical.md` — 27/40 (Innovation 7, Spatial 5, Technical 8, Polish 7)
- `judge-spatial.md` — 28/40 (Innovation 7, Spatial 6, Technical 8, Polish 7)
