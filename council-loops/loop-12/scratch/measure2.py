import numpy as np
from PIL import Image
from scipy import ndimage

def load(p):
    return np.asarray(Image.open(p).convert('RGB')).astype(int)

def wcag(c1, c2):
    def L(c):
        c = np.asarray(c, float)/255.0
        c = np.where(c <= 0.03928, c/12.92, ((c+0.055)/1.055)**2.4)
        return 0.2126*c[0]+0.7152*c[1]+0.0722*c[2]
    l1, l2 = L(c1), L(c2)
    return (max(l1,l2)+0.05)/(min(l1,l2)+0.05)

def comps(mask, min_area=2):
    lab, n = ndimage.label(mask)
    out = []
    for i in range(1, n+1):
        ys, xs = np.where(lab==i)
        if len(xs) < min_area: continue
        out.append((xs.min(), xs.max(), ys.min(), ys.max(), len(xs)))
    return out

def glyphs(a, x0, x1, y0, y1, label, thresh=40, core=80):
    box = a[y0:y1+1, x0:x1+1]
    bg = np.median(box.reshape(-1,3), axis=0)
    dist = np.abs(box - bg).max(axis=2)
    text = dist > thresh
    cs = comps(text)
    # glyph components: exclude wide bars (rules/edges) and 1px noise
    gh = sorted(set(c[3]-c[2]+1 for c in cs if (c[1]-c[0]+1) <= 25 and 2 <= (c[3]-c[2]+1)))
    core_px = box[text & (dist > core)]
    txt = np.median(core_px, axis=0) if len(core_px) else np.median(box[text], axis=0)
    print(f"  {label}: bg={bg.astype(int)} txt={txt.astype(int)} contrast={wcag(txt,bg):.2f}:1 glyph_h={gh} comps={len(cs)}")
    return gh, wcag(txt,bg)

mid = load("/home/hatch/workspace/pico-mac/b20-mid.png")
done = load("/home/hatch/workspace/pico-mac/b20-done.png")
b19m = load("/home/hatch/workspace/pico-mac/b19-mid.png")

print("== B20 MID nodes (paper boxes from measure1) ==")
glyphs(mid, 513, 577, 1753, 1773, "pay-gw 65x21")
glyphs(mid, 507, 583, 1820, 1839, "checkout 77x20 (tied)")
glyphs(mid, 910, 988, 1753, 1773, "inventory 79x21")
glyphs(mid, 1754, 1798, 1746, 1764, "auth 45x19")
glyphs(mid, 1872, 1906, 1746, 1764, "db 35x19")
glyphs(mid, 1966, 2035, 1746, 1764, "shipping 70x19")
print("== B19 MID nodes (comparison) ==")
glyphs(b19m, 522, 568, 1745, 1761, "pay-gw B19 47x17")
glyphs(b19m, 517, 572, 1812, 1828, "checkout B19 56x17")
glyphs(b19m, 921, 977, 1745, 1761, "inventory B19 57x17")
glyphs(b19m, 1760, 1791, 1740, 1753, "auth B19")
glyphs(b19m, 1878, 1900, 1740, 1753, "db B19")
glyphs(b19m, 1977, 2026, 1740, 1753, "shipping B19")

print("== ticks ==")
glyphs(mid, 202, 238, 1708, 1725, "tick 03:12 B20")
glyphs(mid, 1959, 2012, 1708, 1725, "tick 03:21:30 B20")
# B19 ticks: bare text on wood — measure dark text on wood background
for (x0,x1,y0,y1,lab) in [(206,235,1721,1728,"tick 03:12 B19"),(1980,2045,1721,1728,"tick 03:21:30 B19")]:
    box = b19m[y0:y1+1, x0:x1+1]
    bg = np.median(box.reshape(-1,3), axis=0)
    dist = np.abs(box-bg).max(axis=2)
    text = dist>40
    cs = comps(text)
    gh = sorted(set(c[3]-c[2]+1 for c in cs if (c[1]-c[0]+1)<=25 and 2<=(c[3]-c[2]+1)))
    core_px = box[text&(dist>80)]
    txt = np.median(core_px,axis=0) if len(core_px) else bg
    print(f"  {lab}: bg={bg.astype(int)} txt={txt.astype(int)} contrast={wcag(txt,bg):.2f}:1 glyph_h={gh}")

print("== pill time + CONFIRMING (mid) ==")
# pill paper: find paper around x560-720 y1670-1710
sub = mid[1670:1712, 560:730]
m = sub.min(axis=2) > 180
lab, n = ndimage.label(m)
for i in range(1, n+1):
    ys, xs = np.where(lab==i)
    if len(xs) < 100: continue
    print(f"  pill-region comp x{xs.min()+560}-{xs.max()+560} y{ys.min()+1670}-{ys.max()+1670} n={len(xs)}")
glyphs(mid, 568, 633, 1680, 1706, "pill time 03:14:16 (approx box)")
# CONFIRMING chip: red region near pill
red = (mid[:,:,0]>150)&(mid[:,:,0]-mid[:,:,1]>50)
sub2 = red[1670:1715, 600:760]
cs = comps(sub2)
print(f"  red comps near pill mid: {[(c[0]+600,c[1]+600,c[2]+1670,c[3]+1670,c[4]) for c in cs]}")
# white glyphs on red chip: light pixels inside red bbox
for c in cs:
    if c[4] < 200: continue
    x0,x1,y0,y1 = c[0]+600, c[1]+600, c[2]+1670, c[3]+1670
    box = mid[y0:y1+1, x0:x1+1]
    bg = np.median(box.reshape(-1,3), axis=0)
    light = box.min(axis=2) > 200
    lcs = comps(light)
    gh = sorted(set(c2[3]-c2[2]+1 for c2 in lcs if (c2[1]-c2[0]+1)<=25 and 2<=(c2[3]-c2[2]+1)))
    txt = np.median(box[light], axis=0) if light.any() else bg
    print(f"  CONFIRMING chip x{x0}-{x1} y{y0}-{y1}: bg={bg.astype(int)} txt={txt.astype(int)} contrast={wcag(txt,bg):.2f}:1 white-glyph_h={gh}")

print("== pill time done ==")
glyphs(done, 2028, 2093, 1680, 1706, "pill time 03:21:30 done (approx)")

print("== FAULT contrast ==")
box = mid[1783:1794, 1135:1181]
# bg = wood around FAULT
bgbox = mid[1770:1800, 1120:1200]
# sample wood away from red letters
red = (mid[:,:,0]>150)&(mid[:,:,0]-mid[:,:,1]>50)
mask = ~red[1770:1800, 1120:1200]
bg = np.median(bgbox[mask], axis=0)
txt = np.median(box[red[1783:1794,1135:1181]], axis=0)
print(f"  FAULT mid: txt={txt.astype(int)} wood_bg={bg.astype(int)} contrast={wcag(txt,bg):.2f}:1 glyph_h=11 (5 comps y1783-1793)")
box19 = b19m[1751:1759, 1143:1173]
red19 = (b19m[:,:,0]>150)&(b19m[:,:,0]-b19m[:,:,1]>50)
bgbox19 = b19m[1740:1770, 1130:1190]
mask19 = ~red19[1740:1770, 1130:1190]
bg19 = np.median(bgbox19[mask19], axis=0)
txt19 = np.median(box19[red19[1751:1759,1143:1173]], axis=0)
print(f"  FAULT B19: txt={txt19.astype(int)} wood_bg={bg19.astype(int)} contrast={wcag(txt19,bg19):.2f}:1 glyph_h=7-8")

print("== closing mirrors done ==")
glyphs(done, 276, 481, 1814, 1866, "#1 closing 206x53")
glyphs(done, 1603, 1854, 1850, 1898, "#2 closing 252x49")
glyphs(done, 1656, 1801, 1949, 1997, "#3 closing 146x49")
print("== mid mirrors ==")
glyphs(mid, 366, 667, 1956, 2015, "#2 mid 302x60")
glyphs(mid, 1620, 1764, 1961, 2010, "#3 mid 145x50")
print("== FIX VERIFIED pill done ==")
glyphs(done, 915, 1291, 1865, 1914, "FIX VERIFIED 377x50")

print("== '#' margin in closing cards (done) ==")
for (x0,x1,y0,y1,lab) in [(276,481,1814,1866,"#1"),(1603,1854,1850,1898,"#2"),(1656,1801,1949,1997,"#3")]:
    box = done[y0:y1+1, x0:x1+1]
    bg = np.median(box.reshape(-1,3), axis=0)
    dist = np.abs(box-bg).max(axis=2)
    text = dist>40
    ys, xs = np.where(text)
    print(f"  {lab}: card left x{x0}, leftmost text px x{xs.min()+x0} -> margin {xs.min()} px; topmost text y{ys.min()+y0} (card top {y0})")

print("== tick MARKS (dark runs straddling line y1687) ==")
for (xc, lab) in [(220, "left tick x~220"), (1985, "right tick x~1985")]:
    for y in (1680, 1684, 1687, 1690, 1694):
        row = mid[y, xc-15:xc+16]
        dark = np.where(row.min(axis=1) if row.ndim==2 else row < 100)[0]
        print(f"  {lab} y{y}: dark px (lum<100) at offsets {dark.tolist()}")
    # column profile at tick centre x
    col = lum(mid)[1675:1700, xc]
    print(f"  {lab} lum column x{xc} y1675-1699: {col.astype(int).tolist()}")

print("== wash max|d| excluding button/pill/chip ==")
rg = mid[:,:,0]-mid[:,:,1]
rgd = done[:,:,0]-done[:,:,1]
for y in (1670,1680,1700,1710):
    for arr, nm in [(rg,"mid"),(rgd,"done")]:
        prof = arr[y, 150:2100].copy().astype(float)
        d = np.abs(np.diff(prof))
        # exclude button x1080-1125, pill/chip x560-740, x322 wood edge +-3
        keep = np.ones(len(d), bool)
        xs = np.arange(150, 2099)
        keep[(xs>=1075)&(xs<=1130)] = False
        keep[(xs>=555)&(xs<=745)] = False
        keep[(xs>=318)&(xs<=326)] = False
        print(f"  y{y} {nm}: max|d| excl = {d[keep].max():.0f}, steps>10 excl = {(d[keep]>10).sum()}, p95|d| excl = {np.percentile(d[keep],95):.1f}")

print("== disc clearance ==")
# grey disc: pixels 138-152 grey in bbox region above wash
for arr, nm in [(mid,"mid"),(done,"done")]:
    grey = (np.abs(arr[:,:,0]-arr[:,:,1])<12)&(np.abs(arr[:,:,1]-arr[:,:,2])<12)&(arr[:,:,0]>120)&(arr[:,:,0]<170)
    sub = grey[1600:1700, 1000:1200]
    ys, xs = np.where(sub)
    if len(xs):
        print(f"  {nm}: disc grey px {len(xs)} bbox x{xs.min()+1000}-{xs.max()+1000} y{ys.min()+1600}-{ys.max()+1600}")
    # wash top: first y where R-G > 20 at x1000
    col = arr[:,1000,0]-arr[:,1000,1]
    ys2 = np.where(col[1600:1750]>20)[0]
    print(f"  {nm}: wash top at x1000: y{ys2.min()+1600 if len(ys2) else None}")

print("== strip band check: white px min>240, y1590-1660 (above line, below panel) ==")
for arr, nm in [(mid,"mid"),(done,"done")]:
    band = arr[1590:1660, 150:2100]
    w = band.min(axis=2)>240
    ys, xs = np.where(w)
    print(f"  {nm}: white px in band: {w.sum()}", f"bbox x{xs.min()+150}-{xs.max()+150} y{ys.min()+1590}-{ys.max()+1590}" if len(xs) else "")
    # also min>200
    w2 = band.min(axis=2)>200
    print(f"  {nm}: min>200 px in band: {w2.sum()}")
