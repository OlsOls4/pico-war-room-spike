import numpy as np
from PIL import Image
from scipy import ndimage

def load(p):
    return np.asarray(Image.open(p).convert('RGB')).astype(int)
def lum(a):
    return 0.299*a[:,:,0]+0.587*a[:,:,1]+0.114*a[:,:,2]
def comps(mask, min_area=2):
    lab, n = ndimage.label(mask)
    out = []
    for i in range(1, n+1):
        ys, xs = np.where(lab==i)
        if len(xs) < min_area: continue
        out.append((int(xs.min()), int(xs.max()), int(ys.min()), int(ys.max()), int(len(xs))))
    return out

def hash_margin2(a, lab_, x0,x1,y0,y1):
    """Text = pixels with max-channel distance >40 from card bg median.
    Paper edge: first x with min-channel >150 per row (median over title rows).
    Margin = leftmost text px in the TITLE band minus paper edge."""
    box = a[y0:y1+1, x0:x1+1]
    bg = np.median(box.reshape(-1,3), axis=0)
    dist = np.abs(a[y0:y1+1, x0:x1+1].astype(float) - bg).max(axis=2)
    text = dist > 40
    # row groups of text
    rows = np.where(text.any(axis=1))[0]
    groups=[]; s=rows[0]; p=rows[0]
    for r in rows[1:]:
        if r<=p+2: p=r
        else: groups.append((s,p)); s=r; p=r
    groups.append((s,p))
    # paper edge per title-band row
    print(f"  {lab_}: bg={bg.astype(int)} text row groups (rel): {groups}")
    for gi,(g0,g1) in enumerate(groups):
        band = text[g0:g1+1, :]
        xs = np.where(band.any(axis=0))[0]
        # paper edge at these rows
        edges=[]
        for y in range(y0+g0, y0+g1+1):
            row = a[y, x0:x1].min(axis=1)
            idx = np.where(row>150)[0]
            if len(idx): edges.append(int(idx[0]+x0))
        edge = int(np.median(edges)) if edges else None
        print(f"    group{gi} y{y0+g0}-{y0+g1}: leftmost text x {xs.min()+x0 if len(xs) else None}, paper edge {edge}, margin {((xs.min()+x0)-edge) if len(xs) and edge else None}; leftmost-10 text xs: {sorted(set((xs[:20]+x0).tolist()))[:10] if len(xs) else []}")
    # also raw pixel profile of title band row: print min-channel values x edge..edge+25 at middle title row
    g0,g1 = groups[0] if groups else (0,0)
    ym = y0 + (g0+g1)//2
    print(f"    title mid-row y{ym} min-channel x{x0}-{x0+30}: {a[ym, x0:x0+31].min(axis=1).tolist()}")

b21mid = load("/home/hatch/workspace/pico-mac/b21-mid.png")
b21done = load("/home/hatch/workspace/pico-mac/b21-done.png")
b20mid = load("/home/hatch/workspace/pico-mac/b20-mid.png")
b20done = load("/home/hatch/workspace/pico-mac/b20-done.png")
print("== B21 =="); hash_margin2(b21mid, "B21 mid#2", 366,668,1956,2016); hash_margin2(b21mid, "B21 mid#3", 1619,1765,1960,2011)
hash_margin2(b21done, "B21 done#1", 273,484,1813,1867); hash_margin2(b21done, "B21 done#2", 1601,1856,1849,1899); hash_margin2(b21done, "B21 done#3", 1654,1803,1948,1998)
print("== B20 (same method) =="); hash_margin2(b20mid, "B20 mid#2", 366,668,1956,2016); hash_margin2(b20mid, "B20 mid#3", 1619,1765,1960,2011)
hash_margin2(b20done, "B20 done#1", 276,482,1813,1867); hash_margin2(b20done, "B20 done#2", 1603,1855,1849,1899); hash_margin2(b20done, "B20 done#3", 1656,1802,1948,1998)
