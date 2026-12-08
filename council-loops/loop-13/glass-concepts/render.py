#!/usr/bin/env python3
"""Glass-concepts render script (Loop 14 design sprint, supersedes the Loop 14 build).

Renders 2-3 Apple-glass + connection concepts in situ on the real Build 21
frames (plate-done.png / plate-mid.png = b21v-done.png / b21v-mid.png).

Method (stated plainly in CONCEPTS.md): PIL. Frosted glass is simulated by
Gaussian-blurring the underlying plate region and blending it with the warm
paper tint, plus a soft drop shadow, a 1px white border and a 1px top
highlight. That is the honest simulation of the BUILT glass (translucent
tint + opacity, no true backdrop blur in PICO SDK 6.2.8) — the renders use
real CSS-style blur only in the companion .html files, which reproduce the
same geometry with backdrop-filter.

Element bboxes were measured from the plates with scipy connected components
(see /tmp/measure_elements.py); node-chip states read from the frames.
"""
import os
from PIL import Image, ImageDraw, ImageFont, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
REG = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
BOLD = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"

INK = (26, 29, 33)
PAPER = (244, 239, 230)
RED = (217, 58, 30)
AMBER = (217, 142, 4)
GREEN = (46, 125, 50)
MUTED = (90, 88, 82)

# ---------------------------------------------------------------- helpers
def font(size, bold=False):
    return ImageFont.truetype(BOLD if bold else REG, size)


def fit_font(text, max_w, start, bold=True, minimum=9):
    """Largest font size (<= start) at which text fits max_w px."""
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
    """Frosted-glass panel over bbox (in place). Returns img."""
    x0, y0, x1, y1 = bbox
    w, h = x1 - x0, y1 - y0
    # soft drop shadow (drawn first, underneath)
    if shadow:
        sh = Image.new("RGBA", (w + 40, h + 40), (0, 0, 0, 0))
        sd = ImageDraw.Draw(sh)
        sd.rounded_rectangle([20, 20 + shadow_dy, 20 + w - 1, 20 + h - 1 + shadow_dy],
                             radius=radius, fill=(0, 0, 0, shadow_alpha))
        sh = sh.filter(ImageFilter.GaussianBlur(12))
        img.alpha_composite(sh, (x0 - 20, y0 - 20))
    # blurred backdrop + paper tint
    region = img.crop((x0, y0, x1, y1)).convert("RGBA")
    blurred = region.filter(ImageFilter.GaussianBlur(blur))
    tint_layer = Image.new("RGBA", (w, h), tint + (int(255 * tint_alpha),))
    frosted = Image.alpha_composite(blurred, tint_layer)
    mask = rounded_mask((w, h), radius)
    img.paste(frosted, (x0, y0), mask)
    # 1px white border + 1px top highlight
    ov = Image.new("RGBA", img.size, (0, 0, 0, 0))
    od = ImageDraw.Draw(ov)
    od.rounded_rectangle([x0, y0, x1 - 1, y1 - 1], radius=radius,
                         outline=(255, 255, 255, border_alpha), width=1)
    # top highlight: short bright arc across the top inner edge
    od.line([x0 + radius, y0 + 1, x1 - radius, y0 + 1], fill=(255, 255, 255, 210), width=2)
    img.alpha_composite(ov)
    return img


def stem(img, x, y0, y1, alpha=95, width=2, dot=True):
    """Hairline connector, ink at low alpha, with an anchor dot on the line."""
    ov = Image.new("RGBA", img.size, (0, 0, 0, 0))
    od = ImageDraw.Draw(ov)
    od.line([x, y0, x, y1], fill=INK + (alpha,), width=width)
    if dot:
        od.ellipse([x - 4, y0 - 4, x + 4, y0 + 4], fill=INK + (150,))
    img.alpha_composite(ov)
    return img


def text(img, xy, s, size=14, color=INK, bold=False, anchor="la"):
    d = ImageDraw.Draw(img)
    d.text(xy, s, font=font(size, bold), fill=color + (255,), anchor=anchor)
    return img


# ------------------------------------------------------- element redraws
def mirror(img, bbox, rank, title, share, share_color):
    """A closing mirror as a glass cell: rank+title line, share line."""
    glass(img, bbox, radius=12, tint_alpha=0.5, blur=12)
    x0, y0, x1, y1 = bbox
    w = x1 - x0
    h = y1 - y0
    # title: "#1  Payment gateway timeout" — fit to width
    f = fit_font(f"{rank}  {title}", w - 18, 16, bold=True)
    d = ImageDraw.Draw(img)
    d.text((x0 + 9, y0 + 7), f"{rank}  {title}", font=f, fill=INK + (255,))
    # share, red/amber bold
    f2 = fit_font(share, w - 18, 16, bold=True)
    d.text((x0 + 9, y0 + h - 24), share, font=f2, fill=share_color + (255,))
    return img


def done_bar(img, bbox):
    glass(img, bbox, radius=12, tint_alpha=0.5, blur=12)
    x0, y0, x1, y1 = bbox
    w = x1 - x0
    h = y1 - y0
    f = fit_font("FIX VERIFIED — CHECKOUT RECOVERING 03:21", w - 20, 17, bold=True)
    d = ImageDraw.Draw(img)
    d.text((x0 + 10, y0 + 7), "FIX VERIFIED — CHECKOUT RECOVERING 03:21",
           font=f, fill=GREEN + (255,))
    d.text((x0 + 10, y0 + h - 22), "200 lines → 1 decision",
           font=font(13), fill=MUTED + (255,))
    return img


def tally(img, bbox):
    """Collapse tally pill (mid frame only)."""
    glass(img, bbox, radius=12, tint_alpha=0.5, blur=10)
    x0, y0, x1, y1 = bbox
    d = ImageDraw.Draw(img)
    # "✓ 64 · 115 · 9 · 8" — check green, rest ink
    f = fit_font("✓ 64 · 115 · 9 · 8", (x1 - x0) - 14, 14, bold=True)
    d.text((x0 + 7, y0 + 4), "✓", font=f, fill=GREEN + (255,))
    wcheck = f.getlength("✓ ")
    d.text((x0 + 7 + wcheck, y0 + 4), "64 · 115 · 9 · 8", font=f, fill=INK + (255,))
    return img


def node_chip(img, bbox, name, state):
    """A node chip as a glass pill: status mark + name. state: ok|warn|down|hollow."""
    glass(img, bbox, radius=10, tint_alpha=0.55, blur=8, shadow=False)
    x0, y0, x1, y1 = bbox
    d = ImageDraw.Draw(img)
    f = fit_font(f"✓ {name}", (x1 - x0) - 10, 13, bold=False)
    if state == "ok":
        d.text((x0 + 5, y0 + 3), "✓", font=f, fill=GREEN + (255,))
    elif state == "warn":
        d.text((x0 + 5, y0 + 3), "!", font=font(13, True), fill=AMBER + (255,))
    elif state == "down":
        d.text((x0 + 5, y0 + 3), "×", font=font(13, True), fill=RED + (255,))
    else:  # hollow
        d.text((x0 + 5, y0 + 3), "○", font=f, fill=MUTED + (255,))
    mark_w = f.getlength("✓ ")
    d.text((x0 + 5 + mark_w, y0 + 3), name, font=f, fill=INK + (255,))
    return img


def confirming_chip(img, bbox):
    """The red CONFIRMING chip as translucent red glass (mid frame)."""
    glass(img, bbox, radius=11, tint=RED, tint_alpha=0.82, blur=8, shadow=False)
    x0, y0, x1, y1 = bbox
    d = ImageDraw.Draw(img)
    f = fit_font("CONFIRMING", (x1 - x0) - 14, 14, bold=True)
    d.text((x0 + 7, y0 + 3), "CONFIRMING", font=f, fill=(255, 255, 255, 255))
    return img


def panel_mini_timeline(img, handle_x):
    """The control panel's scrub slider restyled as a miniature of the room
    hairline: ink line, soft red wash over the fault span, pill handle.
    Slider track centre y~1140, x300-1800 (measured from the plate: the
    chain labels end y~1115, the AGENT header starts y~1200).
    Fault span 03:14-03:20 -> x615-1560."""
    # erase the old slider (thumb included) with the track's own near-white
    track_px = img.getpixel((400, 1140))[:3]
    d = ImageDraw.Draw(img)
    d.rectangle([300, 1120, 1800, 1160], fill=track_px + (255,))
    # soft red wash over the fault span
    wash = Image.new("RGBA", img.size, (0, 0, 0, 0))
    wd = ImageDraw.Draw(wash)
    wd.rounded_rectangle([615, 1134, 1560, 1148], radius=7, fill=RED + (70,))
    wash = wash.filter(ImageFilter.GaussianBlur(5))
    img.alpha_composite(wash)
    # the mini hairline
    ov = Image.new("RGBA", img.size, (0, 0, 0, 0))
    od = ImageDraw.Draw(ov)
    od.line([300, 1140, 1800, 1140], fill=INK + (200,), width=2)
    # pill handle at the scrub position
    od.rounded_rectangle([handle_x - 18, 1130, handle_x + 18, 1150], radius=10,
                         fill=(255, 255, 255, 255), outline=INK + (180,), width=1)
    od.ellipse([handle_x - 4, 1136, handle_x + 4, 1144], fill=RED + (255,))
    img.alpha_composite(ov)
    return img


def panel_edge(img):
    """1px top highlight + border on the control panel slab (x245-1895, y645-1565)."""
    ov = Image.new("RGBA", img.size, (0, 0, 0, 0))
    od = ImageDraw.Draw(ov)
    od.rounded_rectangle([245, 645, 1895, 1565], radius=40,
                         outline=(255, 255, 255, 120), width=2)
    od.line([285, 647, 1855, 647], fill=(255, 255, 255, 200), width=2)
    img.alpha_composite(ov)
    return img


# ------------------------------------------------------------------ plates
DONE = os.path.join(HERE, "plate-done.png")
MID = os.path.join(HERE, "plate-mid.png")

# measured bboxes (done frame)
M1 = (273, 1814, 483, 1866)
M2 = (1602, 1850, 1856, 1898)
M3 = (1655, 1949, 1802, 1997)
BAR = (915, 1865, 1291, 1914)
# node chips (same in both frames)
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
TALLY_MID = (1042, 1894, 1160, 1917)
M2_MID = (367, 1957, 667, 2015)
M3_MID = (1620, 1961, 1764, 2010)
CONFIRM_MID = (644, 1684, 731, 1704)


def redraw_room_done(img, chips):
    mirror(img, M1, "#1", "Payment gateway timeout", "87.5%", RED)
    mirror(img, M2, "#2", "Database connection pool exhausted", "11.5%", AMBER)
    mirror(img, M3, "#3", "Bad deploy v2.14.3", "1.0%", AMBER)
    done_bar(img, BAR)
    for bbox, name, state in chips:
        node_chip(img, bbox, name, state)
    return img


# ============================================================== CONCEPT 1
def concept1():
    """The Shelf — one shared glass tray hung from the timeline; the verdict
    lives inside it as compartments. Stems at the two ends + centre."""
    img = Image.open(DONE).convert("RGBA")
    # stems first (shelf covers their bottom ends)
    for x in (300, 1103, 1850):
        stem(img, x, 1690, 1800)
    # the shelf: one tray, y1800-2015. High paper tint (0.70): over the dark
    # wood floor a 50% tint reads as a muddy solid tray, not frosted glass.
    glass(img, (250, 1800, 1900, 2015), radius=28, tint_alpha=0.70, blur=12,
          shadow_alpha=45)
    redraw_room_done(img, CHIPS_DONE)
    panel_edge(img)
    panel_mini_timeline(img, handle_x=1790)
    img.convert("RGB").save(os.path.join(HERE, "concept-1.png"))
    print("concept-1.png done")


# ============================================================== CONCEPT 2
def concept2(mid=False):
    """The Threads — nothing moves; every box gets its own hairline stem up
    to the line above it (the node chips' own language, extended)."""
    img = Image.open(MID if mid else DONE).convert("RGBA")
    if mid:
        # tally hangs from the centre stem; #2/#3 hang from their own stems
        stem(img, 1101, 1690, 1894)          # tally
        stem(img, 650, 1690, 1957)           # #2 (right of its span, clear of pay-gw)
        stem(img, 1692, 1690, 1961)          # #3
        confirming_chip(img, CONFIRM_MID)
        tally(img, TALLY_MID)
        mirror(img, M2_MID, "#2", "Database connection pool exhausted", "11.5%", AMBER)
        mirror(img, M3_MID, "#3", "Bad deploy v2.14.3", "1.0%", AMBER)
        for bbox, name, state in CHIPS_MID:
            node_chip(img, bbox, name, state)
        panel_edge(img)
        panel_mini_timeline(img, handle_x=663)
        img.convert("RGB").save(os.path.join(HERE, "concept-2-mid.png"))
        print("concept-2-mid.png done")
    else:
        # #1 hangs from the line above it; #2/#3 share one column stem;
        # the done bar hangs from the centre stem (through the fault point)
        stem(img, 378, 1690, 1814)           # #1
        stem(img, 1729, 1690, 1850)          # #2 (shared column with #3)
        stem(img, 1729, 1898, 1949)          # #2 -> #3 connector
        stem(img, 1103, 1690, 1865)          # done bar
        redraw_room_done(img, CHIPS_DONE)
        panel_edge(img)
        panel_mini_timeline(img, handle_x=1790)
        img.convert("RGB").save(os.path.join(HERE, "concept-2.png"))
        print("concept-2.png done")


# ============================================================== CONCEPT 3
def concept3():
    """The Baseline — the verdict gets its own second hairline: a slim glass
    rail at y1798-1808, hung from the main line by two end stems + centre;
    every box hangs from the rail by a short connector (varied drops)."""
    img = Image.open(DONE).convert("RGBA")
    # rail stems first (rail covers their bottom ends)
    for x in (300, 1103, 1850):
        stem(img, x, 1690, 1798)
    # the slim glass rail
    glass(img, (250, 1798, 1900, 1808), radius=5, tint_alpha=0.55, blur=8,
          shadow=False)
    # short connectors from the rail to each box
    stem(img, 378, 1808, 1814, dot=False)    # #1 stub
    stem(img, 1729, 1808, 1850, dot=False)   # #2
    stem(img, 1729, 1898, 1949, dot=False)   # #2 -> #3
    stem(img, 1103, 1808, 1865, dot=False)   # done bar
    redraw_room_done(img, CHIPS_DONE)
    panel_edge(img)
    panel_mini_timeline(img, handle_x=1790)
    img.convert("RGB").save(os.path.join(HERE, "concept-3.png"))
    print("concept-3.png done")


if __name__ == "__main__":
    concept1()
    concept2(mid=False)
    concept2(mid=True)
    concept3()
