import numpy as np
from PIL import Image
from scipy import ndimage

def load(p):
    return np.asarray(Image.open(p).convert('RGB')).astype(int)
def lum(a):
    return 0.299*a[:,:,0]+0.587*a[:,:,1]+0.114*a[:,:,2]
def wcag(c1, c2):
    def L(c):
        c = np.asarray(c, float)/255.0
        c = np.where(c <= 0.03928, c/12.92, ((c+0.055)/1.055)**2.4)
        return 0.2126*c[0]+0.7152*c[1]+0.0722*c[2]
    l1, l2 = L(c1), L(c2)
    hi, lo = max(l1,l2), min(l1,l2)
    return (hi+0.05)/(lo+0.05)
def comps(mask, min_area=3):
    lab, n = ndimage.label(mask)
    out = []
    for i in range(1, n+1):
        ys, xs = np.where(lab==i)
        if len(xs) < min_area: continue
        out.append((int(xs.min()), int(xs.max()), int(ys.min()), int(ys.max()), int(len(xs))))
    return out

for name, path in [("B21-mid","/home/hatch/workspace/pico-mac/b21-mid.png"),
                   ("B21-done","/home/hatch/workspace/pico-mac/b21-done.png"),
                   ("B20-mid","/home/hatch/workspace/pico-mac/b20-mid.png")]:
    a = load(path); L = lum(a); rg = a[:,:,0]-a[:,:,1]
    print(f"===== {name} =====")
    # LINE: rows y1682-1692, lum>180 runs (full width)
    for y in (1685,1686,1687,1688):
        row = L[y,:]
        b = np.where(row>180)[0]
        # runs
        runs=[]; 
        if len(b):
            s=b[0]; p=b[0]
            for v in b[1:]:
                if v==p+1: p=v
                else: runs.append((int(s),int(p))); s=v; p=v
            runs.append((int(s),int(p)))
        print(f"  line y{y}: lum>180 total {len(b)} runs {runs}")
    # WASH x700-1600 (note's range) R-G
    for y in (1665,1675,1685,1695,1705,1710):
        prof = rg[y, 700:1600]
        d = np.abs(np.diff(prof.astype(float)))
        steps = (np.where(d>10)[0]+700).tolist()
        print(f"  wash x700-1600 y{y}: mean {prof.mean():.1f} max|d| {d.max():.0f} p95 {np.percentile(d,95):.1f} steps>10 {len(steps)} at {steps}")
    # DISC grey strictly inside wash rows at disc x-range x1078-1128 (Loop12 bbox)
    mx = a.max(axis=2); mn = a.min(axis=2)
    for lab_, g in [("strict12", ((mx-mn)<12)&(L>70)&(L<170)),
                    ("broad20", ((mx-mn)<20)&(L>60)&(L<180))]:
        print(f"  DISC {lab_} grey in wash rows y1666-1799, disc x1078-1128: {int(g[1666:1800,1078:1129].sum())}; x1000-1200: {int(g[1666:1800,1000:1200].sum())}")
        # disc bottom: grey column profile at x1100
        col = g[:,1100]
        ys = np.where(col)[0]
        # restrict y1500-1750
        ys = [y for y in ys if 1500<=y<=1750]
        print(f"    disc col x1100 grey y-range 1500-1750: {min(ys) if ys else None}-{max(ys) if ys else None}")
    # TICK MARKS: dark pixels lum<80 in y1675-1700, x150-400 and x1850-2100
    dark = L < 80
    for x0,x1,lab_ in [(150,400,"left"),(1850,2100,"right")]:
        cs = comps(dark[1670:1702, x0:x1], min_area=5)
        print(f"  TICKMARK {lab_}: dark comps y1670-1702 x{x0}-{x1}: {[(c[0]+x0,c[1]+x0,c[2]+1670,c[3]+1670,c[4]) for c in cs]}")
    # tick label pills: paper comps y1700-1730
    pap = a[1700:1731].min(axis=2)>180
    cs = comps(pap, min_area=100)
    print(f"  TICK pills y1700-1730: {[(c[0],c[1],c[2]+1700,c[3]+1700,c[4]) for c in cs]}")
    # pill/chip assembly mid: paper x range at y1690-1705 and red chip
    # "#" MARGIN: for each closing/mid card, paper left edge (row scan min>150 at title rows) vs '#' dark comp
    # cards: (label, x0,x1,y0,y1)
    cards = []
    if "mid" in name:
        cards = [("mid#2",366,668,1956,2016),("mid#3",1619,1765,1960,2011)]
    else:
        cards = [("done#1",273,484,1813,1867),("done#2",1601,1856,1849,1899),("done#3",1654,1803,1948,1998)]
    for lab_, x0,x1,y0,y1 in cards:
        # title row: scan rows in upper half of card for dark text comps
        sub_dark = (L[y0:y1, x0:x1] < 120)
        cs = comps(sub_dark, min_area=3)
        # paper left edge per row: first x with min>150 in row
        edges = []
        for y in range(y0+5, y0+30):
            row = a[y, x0:x1].min(axis=1)
            idx = np.where(row>150)[0]
            if len(idx): edges.append(int(idx[0]+x0))
        print(f"  {lab_} card x{x0}-{x1} y{y0}-{y1}: paper-left edge (rows y{y0+5}-{y0+29}) median {int(np.median(edges)) if edges else None} range {min(edges) if edges else None}-{max(edges) if edges else None}; dark comps {[(c[0]+x0,c[1]+x0,c[2]+y0,c[3]+y0,c[4]) for c in cs[:12]]}")
