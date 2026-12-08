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

b20done = load("/home/hatch/workspace/pico-mac/b20-done.png")
b21mid = load("/home/hatch/workspace/pico-mac/b21-mid.png")
b21done = load("/home/hatch/workspace/pico-mac/b21-done.png")

print("== B20-done '#' margin, same method as B21 (sanity: expect 8/6/7 per Loop12) ==")
def hash_margin(a, lab_, x0,x1,y0,y1):
    L = lum(a)
    edges=[]
    for y in range(y0+3, y1-2):
        row = a[y, x0:x1].min(axis=1)
        idx = np.where(row>150)[0]
        if len(idx): edges.append(int(idx[0]+x0))
    edge = int(np.median(edges)) if edges else None
    dark = (L[y0+4:y1-3, x0:x1] < 120)
    rows = np.where(dark.any(axis=1))[0]
    groups=[]; s=rows[0]; p=rows[0]
    for r in rows[1:]:
        if r<=p+2: p=r
        else: groups.append((s,p)); s=r; p=r
    groups.append((s,p))
    for gi,(g0,g1) in enumerate(groups[:3]):
        band = dark[g0:g1+1, :]
        xs = np.where(band.any(axis=0))[0]
        xs70 = [x for x in xs if x < 70]
        print(f"  {lab_} group{gi} y{y0+4+g0}-{y0+4+g1}: edge {edge} leftmost70 {min(xs70)+x0 if xs70 else None} margin {((min(xs70)+x0)-edge) if xs70 and edge else None}")
hash_margin(b20done, "B20 done#1", 276,482,1813,1867)
hash_margin(b20done, "B20 done#2", 1603,1855,1849,1899)
hash_margin(b20done, "B20 done#3", 1656,1802,1948,1998)

print("== tick marks, near-black lum<40, y1675-1700 ==")
for name, a in [("B21-mid",b21mid),("B21-done",b21done),("B20-mid",load("/home/hatch/workspace/pico-mac/b20-mid.png"))]:
    L = lum(a)
    dark = L < 40
    for x0,x1,lab_ in [(150,400,"left"),(1900,2100,"right")]:
        cs = comps(dark[1675:1701, x0:x1], min_area=5)
        print(f"  {name} {lab_}: {[(c[0]+x0,c[1]+x0,c[2]+1675,c[3]+1675,c[4]) for c in cs]}")
    # also lum<80 for right, but only columns with dark both above (1678-84) and below (1691-98)
    above = (L[1678:1685, 1900:2100] < 80).sum(axis=0)
    below = (L[1691:1699, 1900:2100] < 80).sum(axis=0)
    both = [(int(x+1900), int(above[x]), int(below[x])) for x in range(200) if above[x]>=5 and below[x]>=6]
    print(f"  {name} right cols dark>=5 above AND >=6 below: {both}")

print("== pill/chip assembly B21-mid ==")
a = b21mid; L = lum(a)
# paper rows y1695-1705: pill paper run
for y in (1695,1700,1703):
    row = a[y, 400:900].min(axis=1)
    idx = np.where(row>200)[0]
    print(f"  y{y} paper>200 x400-900: runs min {idx.min()+400 if len(idx) else None} max {idx.max()+400 if len(idx) else None}")
red = (a[:,:,0]>180)&(a[:,:,0]-a[:,:,1]>90)
cs = comps(red[1680:1710, 400:900], min_area=50)
print(f"  red chip comps y1680-1710 x400-900: {[(c[0]+400,c[1]+400,c[2]+1680,c[3]+1680,c[4]) for c in cs]}")
# CONFIRMING white glyphs on red: white pixels inside chip bbox
chip = a[1684:1704, 633:720]
w = chip.min(axis=2)>200
cs2 = comps(w, min_area=2)
print(f"  CONFIRMING white comps in chip box: {[(c[0]+633,c[1]+633,c[2]+1684,c[3]+1684,c[4]) for c in cs2]}")
print(f"  CONFIRMING glyph heights: {sorted([c[3]-c[2]+1 for c in cs2 if c[1]-c[0]+1<=30])}")
# pill time dark glyphs: dark px inside pill paper x560-632 y1682-1706
sub = a[1682:1707, 560:633]
bg = np.median(sub.reshape(-1,3), axis=0)
dist = np.abs(sub-bg).max(axis=2)
text = dist>40
cs3 = comps(text, min_area=2)
print(f"  pill time: bg {bg.astype(int)} heights {sorted([c[3]-c[2]+1 for c in cs3 if c[1]-c[0]+1<=30])} ncomp {len(cs3)}")
# chip/pill gap: pill paper right edge vs chip left edge at y1695
row = a[1695, 500:800].min(axis=1)
print(f"  y1695 min-channel profile x560-730 (paper>200 runs): ", end="")
idx = np.where(row>200)[0]
print(f"{idx.min()+500}-{idx.max()+500}" if len(idx) else "none")
# red run at y1695
rrow = (a[1695,500:800,0]>180)&(a[1695,500:800,0]-a[1695,500:800,1]>90)
ridx = np.where(rrow)[0]
print(f"  y1695 red run x{ridx.min()+500 if len(ridx) else None}-{ridx.max()+500 if len(ridx) else None}")
