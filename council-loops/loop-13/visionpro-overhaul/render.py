#!/usr/bin/env python3
"""Vision Pro / spatial UI kit overhaul (Loop 14 design sprint, supersedes
the glass concepts Shelf/Threads/Baseline — those are DEAD, do not build).

Adapts Olly's reference image (~/workspace/user/files/14543_2_ydxm.jpg) to
War-Room, rendered IN SITU on the real Build 21 frames
(plate-done.png / plate-mid.png = b21v-done.png / b21v-mid.png,
parent-verified 30 Nov ~19:03, done byte-identical to the coordinator's).

Two variants, ONE layout (a tone pick, not a layout pick):
  A — warm paper glass (MAIN): paper #F4EFE6 tint, ink text (our palette).
  B — lighter neutral glass: near-white cool tint, same geometry, same text.

Method (stated plainly in OVERHAUL.md): PIL. Frosted glass is simulated by
Gaussian-blurring the underlying plate region and blending it with the tint,
plus a soft drop shadow, a 1px white border and a 1px top highlight. The
renders use real CSS-style blur only in the companion .html files. The built
glass (translucent tint + opacity, no true backdrop blur in PICO SDK 6.2.8)
will be a half-step less frosted than either.

All content is War-Room's REAL content — never invented:
  headline "200 lines -> 3 causes", INC-4815, seed 4815, 03:14-03:16 UTC;
  hero #1 "Payment gateway timeout" 87.5% (ring gauge = the share);
  collapse histogram = the real per-30s log-line counts from
  incident-4815.json (19 buckets over 03:12:00-03:21:30, sum 200; the
  03:14:00-03:15:00 error burst, 25+26 ERROR lines, is the red spike);
  tally 64 kept / 119 duplicate / 9 stale / 8 unrelated;
  scrubber 03:12:00-03:21:30, FAULT wash 03:14-03:20;
  service chips pay-gw, checkout, inventory, auth, db, shipping;
  AGENT - LIVE trace with ALL 8 real steps (done) / the 3 rows so far (mid),
  clocks exactly as in Build 21 (non-monotonic — the clock-coherence fix
  rides with the build, it is NOT pictured);
  cause mirrors #1 87.5% / #2 11.5% / #3 1.0%;
  done bar "FIX VERIFIED - CHECKOUT RECOVERING 03:21";
  NEW INCIDENT / RESET; GRAB / REJECT on the hero card (mid only).
Corrections to the reference image (it is itself a mock, with errors):
  "FIX VERIFIED 02:21" -> 03:21; 6 trace steps -> the real 8; "do" -> db.

Geometry (measured from the plates, not eyeballed):
  panel slab (245,645,1895,1565); line y1685, x153-2092;
  fault wash span 03:14-03:20 -> x560-1782; FAULT plate bbox (1135,1783,1180,1793);
  tick marks x241 / x1997; node chips, mirrors, done bar, tally as in
  ../glass-concepts/CONCEPTS.md; mid mirrors #2 (367,1957,667,2015),
  #3 (1620,1961,1764,2010); CONFIRMING chip mid (644,1684,731,1704).
"""
import math
import os
from PIL import Image, ImageDraw, ImageFont, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
REG = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
BOLD = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"

INK = (26, 29, 33)
PAPER = (244, 239, 230)
NEUTRAL = (248, 249, 248)
RED = (217, 58, 30)
RED_MUTED = (192, 87, 67)      # the plate's FAULT red (2.59:1 on wood)
AMBER = (217, 142, 4)
GREEN = (46, 125, 50)
BLUE = (90, 110, 140)
MUTED = (90, 88, 82)

# real per-30s log-line counts, incident-4815.json (200 lines, 03:12:00-03:21:30)
HIST = [14, 13, 16, 14, 29, 37, 8, 5, 7, 6, 4, 4, 4, 4, 4, 8, 8, 7, 8]
HIST_ERR_BARS = {4, 5}         # 03:14:00-03:15:00: 25+26 ERROR lines

# real trace rows (done plate / AgentInvestigator.kt); clocks as in Build 21
TRACE_DONE = [
    ("03:21:30", "SENSE", "Working hypothesis: C1."),
    ("03:21:30", "PULLED", "L055 was C3's evidence, not C1's. C3 reduced to 1.0%."),
    ("03:14:00", "TESTED", "C2's evidence is real but weak: 4 lines, and db stayed ok."),
    ("03:14:00", "SCRUBBED", "Causal order confirms C1: fault started at pay-gw."),
    ("03:14:00", "TESTED", "The spike is real and attributed to C1's patterns."),
    ("03:14:00", "GRABBED", "Root cause: Payment gateway timeout (C1)."),
    ("03:21:30", "VERIFIED", "FIX VERIFIED — CHECKOUT RECOVERING 03:21."),
    ("03:21:30", "CONCLUDED", "Investigation complete."),
]
TRACE_MID = TRACE_DONE[:3]
TRACE_MID[2] = ("03:14:20", "TESTED", "C2's evidence is real but weak: 4 lines, and db stayed ok.")

# measured bboxes (from ../glass-concepts, verified against these plates)
SLAB = (245, 645, 1895, 1565)
M1 = (273, 1814, 483, 1866)
M2 = (1602, 1850, 1856, 1898)
M3 = (1655, 1949, 1802, 1997)
BAR = (915, 1865, 1291, 1914)
M2_MID = (367, 1957, 667, 2015)
M3_MID = (1620, 1961, 1764, 2010)
TALLY_MID = (1042, 1894, 1160, 1917)
CONFIRM_MID = (644, 1684, 731, 1704)
CHIPS_DONE = [
    ((513, 1753, 577, 1773), "pay-gw", "ok"),
    ((507, 1820, 583, 1839), "checkout", "ok"),
    ((910, 1753, 988, 1773), "inventory", "ok"),
    ((1755, 1747, 1797, 1763), "auth", "ok"),
    ((1872, 1747, 1904, 1763), "db", "ok"),
    ((1967, 1747, 2035, 1763), "shipping", "ok"),
]
CHIPS_MID = [
    ((513, 1753, 577, 1773), "pay-gw", "down"),
    ((507, 1820, 583, 1839), "checkout", "warn"),
    ((910, 1753, 988, 1773), "inventory", "hollow"),
    ((1755, 1747, 1797, 1763), "auth", "ok"),
    ((1872, 1747, 1904, 1763), "db", "ok"),
    ((1967, 1747, 2035, 1763), "shipping", "ok"),
]


# ---------------------------------------------------------------- helpers
def font(size, bold=False):
    return ImageFont.truetype(BOLD if bold else REG, size)


def fit_font(text, max_w, start, bold=True, minimum=9):
    size = start
    while size > minimum:
        f = font(size, bold)
        if f.getlength(text) <= max_w:
            return f
        size -= 1
    return font(minimum, bold)


def rounded_mask(size, radius):
    m = Image.new("L", size, 0)
    d = ImageDraw.Draw(m)
    d.rounded_rectangle([0, 0, size[0] - 1, size[1] - 1], radius=radius, fill=255)
    return m


def glass(img, bbox, radius=14, tint=PAPER, tint_alpha=0.45, blur=14,
          shadow=True, shadow_alpha=55, shadow_dy=10, border_alpha=130):
    """Frosted-glass panel over bbox (in place)."""
    x0, y0, x1, y1 = bbox
    w, h = x1 - x0, y1 - y0
    if shadow:
        sh = Image.new("RGBA", (w + 40, h + 40), (0, 0, 0, 0))
        sd = ImageDraw.Draw(sh)
        sd.rounded_rectangle([20, 20 + shadow_dy, 20 + w - 1, 20 + h - 1 + shadow_dy],
                             radius=radius, fill=(0, 0, 0, shadow_alpha))
        sh = sh.filter(ImageFilter.GaussianBlur(12))
        img.alpha_composite(sh, (x0 - 20, y0 - 20))
    region = img.crop((x0, y0, x1, y1)).convert("RGBA")
    blurred = region.filter(ImageFilter.GaussianBlur(blur))
    tint_layer = Image.new("RGBA", (w, h), tint + (int(255 * tint_alpha),))
    frosted = Image.alpha_composite(blurred, tint_layer)
    mask = rounded_mask((w, h), radius)
    img.paste(frosted, (x0, y0), mask)
    ov = Image.new("RGBA", img.size, (0, 0, 0, 0))
    od = ImageDraw.Draw(ov)
    od.rounded_rectangle([x0, y0, x1 - 1, y1 - 1], radius=radius,
                         outline=(255, 255, 255, border_alpha), width=1)
    od.line([x0 + radius, y0 + 1, x1 - radius, y0 + 1], fill=(255, 255, 255, 210), width=2)
    img.alpha_composite(ov)
    return img


def stem(img, x, y0, y1, alpha=95, width=2, dot=True):
    ov = Image.new("RGBA", img.size, (0, 0, 0, 0))
    od = ImageDraw.Draw(ov)
    od.line([x, y0, x, y1], fill=INK + (alpha,), width=width)
    if dot:
        od.ellipse([x - 4, y0 - 4, x + 4, y0 + 4], fill=INK + (150,))
    img.alpha_composite(ov)
    return img


def pill_button(img, bbox, label, fill=None, outline=None, text_color=INK,
                size=20, radius=16):
    """A pill button: solid fill or glass; returns img."""
    x0, y0, x1, y1 = bbox
    ov = Image.new("RGBA", img.size, (0, 0, 0, 0))
    od = ImageDraw.Draw(ov)
    if fill is not None:
        od.rounded_rectangle([x0, y0, x1, y1], radius=radius, fill=fill + (255,))
    if outline is not None:
        od.rounded_rectangle([x0, y0, x1, y1], radius=radius,
                             outline=outline + (255,), width=2)
    img.alpha_composite(ov)
    d = ImageDraw.Draw(img)
    f = font(size, True)
    d.text(((x0 + x1) / 2, (y0 + y1) / 2), label, font=f,
           fill=text_color + (255,), anchor="mm")
    return img


def ring_gauge(img, cx, cy, r, frac, track_color=(26, 29, 33), width=16):
    """Glowing ring gauge: track + red arc (frac of 360, from top, clockwise)."""
    # glow pass
    glow = Image.new("RGBA", img.size, (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)
    pts = []
    steps = 64
    for i in range(steps + 1):
        a = math.radians(-90 + 360 * frac * i / steps)
        pts.append((cx + r * math.cos(a), cy + r * math.sin(a)))
    gd.line(pts, fill=RED + (70,), width=width + 12, joint="curve")
    glow = glow.filter(ImageFilter.GaussianBlur(10))
    img.alpha_composite(glow)
    # track + crisp arc
    ov = Image.new("RGBA", img.size, (0, 0, 0, 0))
    od = ImageDraw.Draw(ov)
    od.ellipse([cx - r, cy - r, cx + r, cy + r], outline=track_color + (40,), width=width)
    od.line(pts, fill=RED + (255,), width=width, joint="curve")
    img.alpha_composite(ov)
    return img


# ------------------------------------------------------- element redraws
def mirror(img, bbox, rank, title, share, share_color, tint):
    glass(img, bbox, radius=12, tint=tint, tint_alpha=0.5, blur=12)
    x0, y0, x1, y1 = bbox
    w, h = x1 - x0, y1 - y0
    d = ImageDraw.Draw(img)
    f = fit_font(f"{rank}  {title}", w - 18, 16, bold=True)
    d.text((x0 + 9, y0 + 7), f"{rank}  {title}", font=f, fill=INK + (255,))
    f2 = fit_font(share, w - 18, 16, bold=True)
    d.text((x0 + 9, y0 + h - 24), share, font=f2, fill=share_color + (255,))
    return img


def done_bar(img, bbox, tint):
    glass(img, bbox, radius=12, tint=tint, tint_alpha=0.5, blur=12)
    x0, y0, x1, y1 = bbox
    w = x1 - x0
    h = y1 - y0
    d = ImageDraw.Draw(img)
    f = fit_font("FIX VERIFIED — CHECKOUT RECOVERING 03:21", w - 20, 17, bold=True)
    d.text((x0 + 10, y0 + 7), "FIX VERIFIED — CHECKOUT RECOVERING 03:21",
           font=f, fill=GREEN + (255,))
    d.text((x0 + 10, y0 + h - 22), "200 lines → 1 decision",
           font=font(13), fill=MUTED + (255,))
    return img


def tally(img, bbox, tint):
    glass(img, bbox, radius=12, tint=tint, tint_alpha=0.5, blur=10)
    x0, y0, x1, y1 = bbox
    d = ImageDraw.Draw(img)
    f = fit_font("✓ 64 · 115 · 9 · 8", (x1 - x0) - 14, 14, bold=True)
    d.text((x0 + 7, y0 + 4), "✓", font=f, fill=GREEN + (255,))
    wcheck = f.getlength("✓ ")
    d.text((x0 + 7 + wcheck, y0 + 4), "64 · 115 · 9 · 8", font=f, fill=INK + (255,))
    return img


def node_chip(img, bbox, name, state, tint):
    glass(img, bbox, radius=10, tint=tint, tint_alpha=0.55, blur=8, shadow=False)
    x0, y0, x1, y1 = bbox
    d = ImageDraw.Draw(img)
    f = fit_font(f"✓ {name}", (x1 - x0) - 10, 13, bold=False)
    if state == "ok":
        d.text((x0 + 5, y0 + 3), "✓", font=f, fill=GREEN + (255,))
    elif state == "warn":
        d.text((x0 + 5, y0 + 3), "!", font=font(13, True), fill=AMBER + (255,))
    elif state == "down":
        d.text((x0 + 5, y0 + 3), "×", font=font(13, True), fill=RED + (255,))
    else:
        d.text((x0 + 5, y0 + 3), "○", font=f, fill=MUTED + (255,))
    mark_w = f.getlength("✓ ")
    d.text((x0 + 5 + mark_w, y0 + 3), name, font=f, fill=INK + (255,))
    return img


def confirming_chip(img, bbox):
    glass(img, bbox, radius=11, tint=RED, tint_alpha=0.82, blur=8, shadow=False)
    x0, y0, x1, y1 = bbox
    d = ImageDraw.Draw(img)
    f = fit_font("CONFIRMING", (x1 - x0) - 14, 14, bold=True)
    d.text((x0 + 7, y0 + 3), "CONFIRMING", font=f, fill=(255, 255, 255, 255))
    return img


# ------------------------------------------------------- the hero panel
def hero_panel(img, mid, tint, panel_alpha):
    """Redraw the control panel interior as the reference's hero layout.
    Same outer slab (245,645,1895,1565); new interior: header row, then
    left hero #1 card (ring gauge) + right column (histogram card on top,
    AGENT trace card below). The old interior is erased by the heavy-blur
    glass pass (blur 18 + high tint)."""
    # erase + frost the slab (blur 18 kills the old text; tint 0.80 dominates)
    glass(img, SLAB, radius=40, tint=tint, tint_alpha=panel_alpha, blur=18,
          shadow=False, border_alpha=150)
    d = ImageDraw.Draw(img)

    # ---- header row
    d.text((285, 700), "200 lines → ", font=font(60, True), fill=INK + (255,))
    w1 = font(60, True).getlength("200 lines → ")
    d.text((285 + w1, 700), "3 causes", font=font(60, True), fill=RED + (255,))
    d.text((285, 778), "INC-4815 · seed 4815 · 03:14–03:16 UTC",
           font=font(20), fill=MUTED + (255,))
    pill_button(img, (1520, 700, 1710, 750), "NEW INCIDENT", fill=None,
                outline=(255, 255, 255), text_color=INK, size=20)
    pill_button(img, (1730, 700, 1855, 750), "RESET", fill=None,
                outline=(255, 255, 255), text_color=INK, size=20)
    if not mid:
        # green status pill under the buttons (done only); the reference's
        # "FIX VERIFIED 02:21" is corrected to the real 03:21
        pill_button(img, (1560, 765, 1855, 800), "FIX VERIFIED 03:21",
                    fill=(220, 240, 220), outline=GREEN, text_color=GREEN, size=17)
    d.line([285, 860, 1855, 860], fill=INK + (60,), width=2)

    # ---- left: hero #1 card (285,880,1010,1545)
    glass(img, (285, 880, 1010, 1545), radius=24, tint=tint, tint_alpha=0.55,
          blur=10, shadow=False)
    hdr = "TOP CAUSE" if mid else "GRABBED — FIX SELECTED"
    d.text((315, 905), hdr, font=font(20, True),
           fill=(INK if mid else RED) + (255,))
    for i, line in enumerate(("#1 Payment", "gateway", "timeout")):
        d.text((315, 940 + i * 62), line, font=font(56, True), fill=INK + (255,))
    ring_gauge(img, 830, 1245, 105, 0.875)
    d.text((830, 1245), "87.5%", font=font(42, True), fill=INK + (255,), anchor="mm")
    tally_txt = "✓ 12 · × 0" if mid else "✓ 48 · × 2"
    d.text((315, 1385), "✓", font=font(22, True), fill=GREEN + (255,))
    d.text((315 + font(22, True).getlength("✓ "), 1385), tally_txt[2:],
           font=font(22, True), fill=INK + (255,))
    if mid:
        # the excluded star witness, struck through (real mid state)
        ev = "L055 03:13:58 deploy v2.14.3: config drift — connect_timeout=30s"
        f = fit_font(ev, 665, 15, bold=False)
        d.text((315, 1425), ev, font=f, fill=MUTED + (255,))
        tw = f.getlength(ev)
        d.line([315, 1433, 315 + tw, 1433], fill=RED + (200,), width=2)
        pill_button(img, (315, 1470, 450, 1525), "↓  GRAB", fill=RED,
                    text_color=(255, 255, 255), size=20)
        pill_button(img, (470, 1470, 620, 1525), "×  REJECT", fill=None,
                    outline=INK, text_color=INK, size=20)
    else:
        d.text((315, 1425), "Fix: error rate 61% → 9% in 90s",
               font=font(20), fill=MUTED + (255,))

    # ---- right column, top: collapse histogram card (1040,880,1875,1230)
    glass(img, (1040, 880, 1875, 1230), radius=24, tint=tint, tint_alpha=0.55,
          blur=10, shadow=False)
    # tally with short labels (real categories)
    x = 1070
    for mark, num, label, col in (("○", "64", "kept", INK),
                                  ("●", "119", "duplicate", GREEN),
                                  ("●", "9", "stale", AMBER),
                                  ("●", "8", "unrelated", BLUE)):
        f = font(20, True)
        d.text((x, 905), mark, font=f, fill=col + (255,))
        x += f.getlength(mark + " ")
        d.text((x, 905), num, font=f, fill=INK + (255,))
        x += f.getlength(num + " ")
        d.text((x, 908), label, font=font(15), fill=MUTED + (255,))
        x += font(15).getlength(label) + 28
    # the 19-bar histogram (real per-30s counts; bars 4-5 are the error burst)
    bx, baseline, scale = 1075, 1105, 85 / 37
    for i, v in enumerate(HIST):
        h = max(3, int(v * scale))
        x0 = bx + i * 38
        col = RED if i in HIST_ERR_BARS else (26, 29, 33)
        alpha = 255 if i in HIST_ERR_BARS else 140
        d.rounded_rectangle([x0, baseline - h, x0 + 26, baseline], radius=4,
                            fill=col + (alpha,))
    d.line([1070, baseline, 1835, baseline], fill=INK + (80,), width=2)
    clock = "03:14:18" if mid else "03:21:30"
    d.text((1070, 1125), clock, font=font(26, True), fill=INK + (255,))
    crossed = "crossed 2 of 6" if mid else "crossed 3 of 6"
    d.text((1830, 1132), crossed, font=font(16), fill=MUTED + (255,), anchor="ra")
    # mini-scrubber: ink line + red wash over the fault span + pill handle
    tx0, tx1, ty = 1070, 1830, 1168
    fx0 = tx0 + int(0.21 * (tx1 - tx0))   # 03:14:00
    fx1 = tx0 + int(0.84 * (tx1 - tx0))   # 03:20:00
    wash = Image.new("RGBA", img.size, (0, 0, 0, 0))
    wd = ImageDraw.Draw(wash)
    wd.rounded_rectangle([fx0, ty - 7, fx1, ty + 7], radius=7, fill=RED + (70,))
    wash = wash.filter(ImageFilter.GaussianBlur(5))
    img.alpha_composite(wash)
    ov = Image.new("RGBA", img.size, (0, 0, 0, 0))
    od = ImageDraw.Draw(ov)
    od.line([tx0, ty, tx1, ty], fill=INK + (200,), width=2)
    hx = tx0 + (int(0.24 * (tx1 - tx0)) if mid else (tx1 - tx0))
    od.rounded_rectangle([hx - 16, ty - 9, hx + 16, ty + 9], radius=9,
                         fill=(255, 255, 255, 255), outline=INK + (180,), width=1)
    od.ellipse([hx - 3, ty - 3, hx + 3, ty + 3], fill=RED + (255,))
    img.alpha_composite(ov)
    # service chips (the crossed / in-flux services, states from the plates)
    cx = 1070
    for name, state in ((("pay-gw", "down"), ("checkout", "warn"), ("inventory", "hollow"))
                        if mid else (("pay-gw", "ok"), ("checkout", "ok"), ("inventory", "ok"))):
        mark, col = {"ok": ("✓", GREEN), "warn": ("!", AMBER),
                     "down": ("×", RED), "hollow": ("○", MUTED)}[state]
        w = int(font(18).getlength(f"{mark} {name}") + 28)
        ov2 = Image.new("RGBA", img.size, (0, 0, 0, 0))
        od2 = ImageDraw.Draw(ov2)
        od2.rounded_rectangle([cx, 1188, cx + w, 1218], radius=15,
                              fill=(255, 255, 255, 90), outline=INK + (120,), width=1)
        img.alpha_composite(ov2)
        d.text((cx + 14, 1194), mark, font=font(18, True), fill=col + (255,))
        d.text((cx + 14 + font(18, True).getlength(mark + " "), 1194), name,
               font=font(18), fill=INK + (255,))
        cx += w + 14

    # ---- right column, bottom: AGENT - LIVE trace card (1040,1250,1875,1545)
    glass(img, (1040, 1250, 1875, 1545), radius=24, tint=tint, tint_alpha=0.55,
          blur=10, shadow=False)
    d.text((1070, 1270), "AGENT — ", font=font(20, True), fill=INK + (255,))
    w1 = font(20, True).getlength("AGENT — ")
    d.text((1070 + w1, 1270), "LIVE", font=font(20, True), fill=RED + (255,))
    d.ellipse([1818, 1276, 1834, 1292], fill=RED + (255,))
    rows = TRACE_MID if mid else TRACE_DONE
    for i, (clock, verb, concl) in enumerate(rows):
        y = 1305 + i * 29
        line = f"{i+1}. {clock} {verb} — {concl}"
        f = fit_font(line, 755, 15, bold=False)
        d.text((1070, y), line, font=f, fill=INK + (255,))
    return img


# ------------------------------------------------------- the icon rail
def icon_rail(img, tint):
    """Slim glass rail left of the panel (x150-230, y800-1150) with exactly
    the three real mappings: NEW INCIDENT (+), RESET (circular arrow),
    AGENT status (pulse + live dot). The reference's home/search/bell/
    settings have no War-Room destination and are NOT pictured."""
    glass(img, (150, 800, 230, 1150), radius=40, tint=tint, tint_alpha=0.60,
          blur=10, shadow_alpha=45)
    ov = Image.new("RGBA", img.size, (0, 0, 0, 0))
    od = ImageDraw.Draw(ov)
    cx = 190
    # NEW INCIDENT: plus
    od.line([cx - 13, 870, cx + 13, 870], fill=INK + (220,), width=4)
    od.line([cx, 857, cx, 883], fill=INK + (220,), width=4)
    # RESET: circular arrow (arc + head)
    od.arc([cx - 14, 976, cx + 14, 1004], start=40, end=300, fill=INK + (220,), width=4)
    od.polygon([(cx + 12, 972), (cx + 20, 982), (cx + 6, 986)], fill=INK + (220,))
    # AGENT: pulse polyline + live dot
    od.line([(cx - 15, 1110), (cx - 6, 1110), (cx - 2, 1096), (cx + 4, 1122),
             (cx + 8, 1104), (cx + 15, 1110)], fill=INK + (220,), width=4, joint="curve")
    od.ellipse([cx + 16, 1092, cx + 24, 1100], fill=RED + (255,))
    img.alpha_composite(ov)
    return img


# ------------------------------------------------------- the pill bar
def pill_bar(img, mid, tint, bar_alpha):
    """The Hairline lives INSIDE a glass pill bar (x140-2130, y1635-1725):
    thin white line + red wash + clock pill as playhead + FAULT + end pills.
    The bar is the timeline's housing, not a separate object; the node
    chips' existing stems end at its bottom edge, and the verdict boxes
    hang from it (Threads, folded in)."""
    # the bar glass over the plate (covers the old line/wash/pill in-band)
    glass(img, (140, 1635, 2130, 1725), radius=45, tint=tint,
          tint_alpha=bar_alpha, blur=12, shadow_alpha=45)
    # red wash over the fault span 03:14-03:20 (x560-1782), feathered
    wash = Image.new("RGBA", img.size, (0, 0, 0, 0))
    wd = ImageDraw.Draw(wash)
    wd.rounded_rectangle([560, 1666, 1782, 1704], radius=19, fill=RED + (110,))
    wash = wash.filter(ImageFilter.GaussianBlur(9))
    img.alpha_composite(wash)
    # the hairline itself: dark underlay + white core (Build 18's recipe —
    # the underlay is what makes the white line read on light glass)
    ov = Image.new("RGBA", img.size, (0, 0, 0, 0))
    od = ImageDraw.Draw(ov)
    od.line([153, 1685, 2092, 1685], fill=INK + (110,), width=6)
    od.line([153, 1685, 2092, 1685], fill=(255, 255, 255, 255), width=2)
    # tick marks on the line
    for tx in (241, 1997):
        od.line([tx, 1678, tx, 1692], fill=INK + (200,), width=2)
    img.alpha_composite(ov)
    d = ImageDraw.Draw(img)
    # end pills (static labels, below the line inside the bar). At rest the
    # playhead pill IS the right end label, so the static "03:21:30" pill is
    # drawn only mid-run (when the playhead is elsewhere).
    end_pills = ((170, 240, "03:12"),)
    if mid:
        end_pills += ((1990, 2085, "03:21:30"),)
    for (x0, x1, label) in end_pills:
        ov2 = Image.new("RGBA", img.size, (0, 0, 0, 0))
        od2 = ImageDraw.Draw(ov2)
        od2.rounded_rectangle([x0, 1704, x1, 1722], radius=9,
                              fill=(255, 255, 255, 120), outline=INK + (120,), width=1)
        img.alpha_composite(ov2)
        d.text(((x0 + x1) / 2, 1713), label, font=font(13, True),
               fill=INK + (255,), anchor="mm")
    # FAULT inside the bar, under the line at the fault point (moved from
    # y1783; the plate's FAULT below the bar is erased by the wood patch
    # in render() before this runs)
    d.text((1103, 1709), "FAULT", font=font(15, True), fill=RED_MUTED + (255,),
           anchor="mm")
    # the clock pill IS the playhead: opaque paper where it crosses the line
    if mid:
        ov3 = Image.new("RGBA", img.size, (0, 0, 0, 0))
        od3 = ImageDraw.Draw(ov3)
        od3.rounded_rectangle([575, 1668, 645, 1702], radius=17,
                              fill=PAPER + (255,), outline=INK + (160,), width=1)
        img.alpha_composite(ov3)
        d.text((610, 1685), "03:14:18", font=font(15, True), fill=INK + (255,),
               anchor="mm")
        confirming_chip(img, CONFIRM_MID)
    else:
        ov3 = Image.new("RGBA", img.size, (0, 0, 0, 0))
        od3 = ImageDraw.Draw(ov3)
        od3.rounded_rectangle([2058, 1668, 2126, 1702], radius=17,
                              fill=PAPER + (255,), outline=INK + (160,), width=1)
        img.alpha_composite(ov3)
        d.text((2092, 1685), "03:21:30", font=font(15, True), fill=INK + (255,),
               anchor="mm")
    return img


# ------------------------------------------------------- room below the bar
def redraw_room(img, mid, tint):
    """Re-skin the verdict floor in place + hang it from the pill bar.
    Stems run from the bar's bottom edge (y1725), not from the line —
    the bar IS the line's housing, so the chain reads line -> bar -> box."""
    if mid:
        stem(img, 1101, 1725, 1894)          # tally (centre stem)
        stem(img, 650, 1725, 1957)           # #2
        stem(img, 1692, 1725, 1961)          # #3
        tally(img, TALLY_MID, tint)
        mirror(img, M2_MID, "#2", "Database connection pool exhausted", "11.5%", AMBER, tint)
        mirror(img, M3_MID, "#3", "Bad deploy v2.14.3", "1.0%", AMBER, tint)
        chips = CHIPS_MID
    else:
        stem(img, 378, 1725, 1814)           # #1
        stem(img, 1729, 1725, 1850)          # #2 (shared column with #3)
        stem(img, 1729, 1898, 1949)          # #2 -> #3 connector
        stem(img, 1103, 1725, 1865)          # done bar
        mirror(img, M1, "#1", "Payment gateway timeout", "87.5%", RED, tint)
        mirror(img, M2, "#2", "Database connection pool exhausted", "11.5%", AMBER, tint)
        mirror(img, M3, "#3", "Bad deploy v2.14.3", "1.0%", AMBER, tint)
        done_bar(img, BAR, tint)
        chips = CHIPS_DONE
    for bbox, name, state in chips:
        node_chip(img, bbox, name, state, tint)
    return img


# ------------------------------------------------------------------ render
def fault_contrast(img):
    """Measure FAULT's contrast as rendered: sample the bar glass under the
    FAULT text (patch around (1103,1709), text excluded by sampling the
    gaps), then the WCAG ratio of RED_MUTED against it."""
    import statistics
    px = img.convert("RGB")
    samples = []
    for x in range(1075, 1135, 2):
        for y in (1704, 1705, 1714, 1715):
            samples.append(px.getpixel((x, y))[:3])
    bg = tuple(int(statistics.median(c[i] for c in samples)) for i in range(3))

    def lum(rgb):
        def f(v):
            v /= 255
            return v / 12.92 if v <= 0.03928 else ((v + 0.055) / 1.055) ** 2.4
        r, g, b = (f(v) for v in rgb)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    l1, l2 = lum(RED_MUTED), lum(bg)
    lo, hi = min(l1, l2), max(l1, l2)
    return (hi + 0.05) / (lo + 0.05), bg


def render(mid, tint, panel_alpha, bar_alpha, out_name):
    plate = "plate-mid.png" if mid else "plate-done.png"
    img = Image.open(os.path.join(HERE, plate)).convert("RGBA")
    # erase the plate's FAULT below the bar (it moves inside the bar):
    # sample the wood just left of it and paint the patch over
    wood = img.convert("RGB").getpixel((1230, 1788))[:3]
    d = ImageDraw.Draw(img)
    d.rectangle([1125, 1778, 1190, 1798], fill=wood + (255,))
    # the plate's old pill/chip at the line is covered by the bar glass;
    # the node stems below y1725 survive and now end at the bar's edge
    hero_panel(img, mid, tint, panel_alpha)
    icon_rail(img, tint)
    pill_bar(img, mid, tint, bar_alpha)
    redraw_room(img, mid, tint)
    ratio, bg = fault_contrast(img)
    print(f"{out_name}: FAULT contrast {ratio:.2f}:1 on bar glass {bg}")
    img.convert("RGB").save(os.path.join(HERE, out_name))
    print(f"{out_name} done")


if __name__ == "__main__":
    # Variant A (MAIN): warm paper glass
    render(mid=False, tint=PAPER, panel_alpha=0.92, bar_alpha=0.68,
           out_name="variant-a-done.png")
    render(mid=True, tint=PAPER, panel_alpha=0.92, bar_alpha=0.68,
           out_name="variant-a-mid.png")
    # Variant B: lighter neutral glass, same geometry
    render(mid=False, tint=NEUTRAL, panel_alpha=0.90, bar_alpha=0.62,
           out_name="variant-b-done.png")
