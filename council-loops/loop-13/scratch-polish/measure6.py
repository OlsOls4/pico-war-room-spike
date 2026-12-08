import numpy as np
from PIL import Image

def load(p):
    return np.asarray(Image.open(p).convert('RGB')).astype(int)

def title_margin(a, lab_, x0,x1, ty0,ty1):
    box = a[ty0:ty1+1, x0:x1+1]
    bg = np.median(a[ty0-40:ty1+40, x0:x1+1].reshape(-1,3), axis=0) if ty0>=40 else np.median(box.reshape(-1,3),axis=0)
    # bg from whole card instead: use card box median passed via bg param below
    return bg

# Title bands determined from B20/B21 row groups (title text rows):
# done#1 y1826-1835, done#2 y1861-1870, done#3 y1960-1969, mid#2 y1967-1978, mid#3 y1971-1978
bands = {
 ("B21","done#1"): (273,484,1826,1835), ("B21","done#2"): (1601,1856,1861,1870), ("B21","done#3"): (1654,1803,1960,1969),
 ("B20","done#1"): (276,482,1826,1835), ("B20","done#2"): (1603,1855,1861,1870), ("B20","done#3"): (1656,1802,1960,1969),
 ("B21","mid#2"): (366,668,1967,1978), ("B21","mid#3"): (1619,1765,1971,1978),
 ("B20","mid#2"): (366,668,1967,1978), ("B20","mid#3"): (1619,1765,1971,1978),
}
imgs = {"B21": (load("/home/hatch/workspace/pico-mac/b21-mid.png"), load("/home/hatch/workspace/pico-mac/b21-done.png")),
        "B20": (load("/home/hatch/workspace/pico-mac/b20-mid.png"), load("/home/hatch/workspace/pico-mac/b20-done.png"))}
for (b, lab_), (x0,x1,ty0,ty1) in bands.items():
    a = imgs[b][0] if "mid" in lab_ else imgs[b][1]
    # card bg: median of card interior (exclude 6px border)
    # card y-range: use paper region y from earlier: done#1 1813-1867 etc; approximate with ty band +/-25
    card = a[ty0-15:ty1+25, x0+10:x1-10]
    bg = np.median(card.reshape(-1,3), axis=0)
    sub = a[ty0:ty1+1, x0:x1+1].astype(float)
    dist = np.abs(sub - bg).max(axis=2)
    text40 = dist > 40
    text25 = dist > 25
    L = 0.299*a[ty0:ty1+1, x0:x1+1,0]+0.587*a[ty0:ty1+1, x0:x1+1,1]+0.114*a[ty0:ty1+1, x0:x1+1,2]
    dark120 = L < 120
    # paper edge: first x with min-channel>150 in title rows
    edges=[]
    for y in range(ty0, ty1+1):
        row = a[y, x0:x1].min(axis=1)
        idx = np.where(row>150)[0]
        if len(idx): edges.append(int(idx[0]+x0))
    edge = int(np.median(edges))
    def leftmost(m):
        xs = np.where(m.any(axis=0))[0]
        return int(xs.min()+x0) if len(xs) else None
    l40, l25, l120 = leftmost(text40), leftmost(text25), leftmost(dark120)
    print(f"{b} {lab_}: edge {edge} | dist>40 left {l40} margin {l40-edge if l40 else None} | dist>25 left {l25} margin {l25-edge if l25 else None} | L<120 left {l120} margin {l120-edge if l120 else None}")

# crops for visual check (3x)
import os
out = "/home/hatch/workspace/hackathon-ideation/pico-space-program/council-loops/loop-13/scratch-polish"
def crop(src, name, box, scale=3):
    im = Image.open(src).crop(box)
    im = im.resize((im.width*scale, im.height*scale), Image.LANCZOS)
    im.save(os.path.join(out, name))
    print("saved", name, im.size)
b21m = "/home/hatch/workspace/pico-mac/b21-mid.png"; b21d = "/home/hatch/workspace/pico-mac/b21-done.png"
crop(b21d, "closing1-3x.png", (260,1800,500,1880))
crop(b21d, "closing2-3x.png", (1590,1840,1870,1910))
crop(b21d, "closing3-3x.png", (1640,1935,1820,2010))
crop(b21m, "midmirror2-3x.png", (355,1945,680,2025))
crop(b21m, "midmirror3-3x.png", (1610,1950,1780,2020))
crop(b21m, "pill-mid-3x.png", (520,1655,760,1735))
crop(b21m, "tally-3x.png", (1020,1875,1180,1935))
crop(b21d, "strip-done-2x.png", (270,1140,1940,1340), scale=2)
crop(b21m, "strip-mid-2x.png", (270,1140,1940,1260), scale=2)
crop(b21m, "disc-3x.png", (1020,1560,1200,1730))
crop(b21d, "donebar-3x.png", (900,1850,1310,1930))
crop(b21m, "nodes-left-2x.png", (480,1730,1010,1860), scale=2)
crop(b21m, "nodes-right-2x.png", (1730,1720,2060,1790), scale=2)
crop(b21m, "ticks-3x.png", (150,1660,420,1740))
crop(b21m, "tick-right-3x.png", (1900,1660,2100,1740))
