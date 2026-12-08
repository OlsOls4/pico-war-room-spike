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
    return (max(l1,l2)+0.05)/(min(l1,l2)+0.05)

def comps(mask, min_area=2):
    lab, n = ndimage.label(mask)
    out = []
    for i in range(1, n+1):
        ys, xs = np.where(lab==i)
        if len(xs) < min_area: continue
        out.append((xs.min(), xs.max(), ys.min(), ys.max(), len(xs)))
    return out

def line_stats(a, x0, x1, y0, y1, label):
    """Glyph stats for one text line: median contrast + core-stroke (darkest-decile) contrast."""
    box = a[y0:y1+1, x0:x1+1]
    bg = np.median(box.reshape(-1,3), axis=0)
    dist = np.abs(box - bg).max(axis=2)
    text = dist > 40
    cs = comps(text)
    gh = sorted(set(c[3]-c[2]+1 for c in cs if (c[1]-c[0]+1) <= 25 and 2 <= (c[3]-c[2]+1) <= 16))
    core = box[text & (dist > 80)]
    txt_med = np.median(core, axis=0) if len(core) else bg
    # core-stroke: darkest 10% of text pixels by luminance
    if len(core):
        lcore = 0.299*core[:,0]+0.587*core[:,1]+0.114*core[:,2]
        dk = core[lcore <= np.percentile(lcore, 10)]
        txt_dk = np.median(dk, axis=0)
    else:
        txt_dk = txt_med
    print(f"  {label}: bg={bg.astype(int)} med_txt={txt_med.astype(int)} {wcag(txt_med,bg):.2f}:1 | core_txt={txt_dk.astype(int)} {wcag(txt_dk,bg):.2f}:1 | glyph_h={gh}")
    return gh

mid = load("/home/hatch/workspace/pico-mac/b20-mid.png")
done = load("/home/hatch/workspace/pico-mac/b20-done.png")

print("== nodes: core-stroke contrast (darkest decile) ==")
for (x0,x1,y0,y1,lab) in [(513,577,1753,1773,"pay-gw"),(507,583,1820,1839,"checkout"),(910,988,1753,1773,"inventory"),(1754,1798,1746,1764,"auth"),(1872,1906,1746,1764,"db"),(1966,2035,1746,1764,"shipping")]:
    line_stats(mid, x0,x1,y0,y1,lab)
print("== ticks ==")
line_stats(mid, 202,238,1708,1725,"tick 03:12")
line_stats(mid, 1959,2012,1708,1725,"tick 03:21:30")
print("== pill time ==")
line_stats(mid, 568,640,1682,1706,"pill 03:14:16 mid")
line_stats(done, 2028,2093,1682,1706,"pill 03:21:30 done")
print("== CONFIRMING white-on-red ==")
box = mid[1684:1705, 639:728]
bg = np.median(box.reshape(-1,3), axis=0)
light = box.min(axis=2) > 200
lcs = comps(light)
gh = sorted(set(c[3]-c[2]+1 for c in lcs if (c[1]-c[0]+1)<=25 and 2<=(c[3]-c[2]+1)<=16))
txt = np.median(box[light], axis=0)
print(f"  CONFIRMING: chip_bg={bg.astype(int)} white_txt={txt.astype(int)} {wcag(txt,bg):.2f}:1 glyph_h={gh}")

print("== closing cards per-line (done) ==")
# #1 x276-481 y1814-1866: title row top, % row below. Split by y bands from component rows.
for (x0,x1,y0,y1,lab) in [(276,481,1814,1866,"#1"),(1603,1854,1850,1898,"#2"),(1656,1801,1949,1997,"#3")]:
    box = done[y0:y1+1, x0:x1+1]
    bg = np.median(box.reshape(-1,3), axis=0)
    dist = np.abs(box-bg).max(axis=2)
    text = dist>40
    cs = comps(text)
    # letter-like comps: width<=14, height 4..16; group by y-centre into rows
    letters = [c for c in cs if (c[1]-c[0]+1)<=14 and 4<=(c[3]-c[2]+1)<=16]
    rows = {}
    for c in letters:
        yc = (c[2]+c[3])//2
        key = round(yc/8)*8
        rows.setdefault(key, []).append(c)
    print(f"  {lab} card x{x0}-{x1} y{y0}-{y1}:")
    for k in sorted(rows):
        cs2 = rows[k]
        hs = sorted(set(c[3]-c[2]+1 for c in cs2))
        xs = [c[0]+x0 for c in cs2]
        print(f"    row y~{k+y0}: n={len(cs2)} glyph_h={hs} x_range {min(xs)}-{max(xs)}")
    # '#' margin: leftmost letter-like comp in the top row
    if rows:
        top = rows[sorted(rows)[0]]
        leftmost = min(c[0]+x0 for c in top)
        print(f"    '#' margin: leftmost title glyph x{leftmost}, card left x{x0} -> {leftmost-x0} px")

print("== mid mirrors per-line ==")
for (x0,x1,y0,y1,lab) in [(366,667,1956,2015,"#2 mid"),(1620,1764,1961,2010,"#3 mid")]:
    box = mid[y0:y1+1, x0:x1+1]
    bg = np.median(box.reshape(-1,3), axis=0)
    dist = np.abs(box-bg).max(axis=2)
    text = dist>40
    cs = comps(text)
    letters = [c for c in cs if (c[1]-c[0]+1)<=14 and 4<=(c[3]-c[2]+1)<=16]
    rows = {}
    for c in letters:
        yc = (c[2]+c[3])//2
        key = round(yc/8)*8
        rows.setdefault(key, []).append(c)
    print(f"  {lab} card x{x0}-{x1} y{y0}-{y1}:")
    for k in sorted(rows):
        cs2 = rows[k]
        hs = sorted(set(c[3]-c[2]+1 for c in cs2))
        print(f"    row y~{k+y0}: n={len(cs2)} glyph_h={hs} x {min(c[0]+x0 for c in cs2)}-{max(c[1]+x0 for c in cs2)}")
    if rows:
        top = rows[sorted(rows)[0]]
        print(f"    '#' margin: leftmost title glyph x{min(c[0]+x0 for c in top)}, card left x{x0} -> {min(c[0]+x0 for c in top)-x0} px")

print("== FIX VERIFIED per-line (done) ==")
box = done[1865:1915, 915:1292]
bg = np.median(box.reshape(-1,3), axis=0)
dist = np.abs(box-bg).max(axis=2)
text = dist>40
cs = comps(text)
letters = [c for c in cs if (c[1]-c[0]+1)<=16 and 4<=(c[3]-c[2]+1)<=18]
rows = {}
for c in letters:
    yc = (c[2]+c[3])//2
    key = round(yc/10)*10
    rows.setdefault(key, []).append(c)
for k in sorted(rows):
    cs2 = rows[k]
    hs = sorted(set(c[3]-c[2]+1 for c in cs2))
    print(f"  row y~{k+1865}: n={len(cs2)} glyph_h={hs}")
# headline green contrast
green = (done[:,:,1]>100)&(done[:,:,1]-done[:,:,0]>20)
sub = green[1865:1915, 915:1292]
gcs = comps(sub)
print(f"  green headline comps: {[(c[0]+915,c[1]+915,c[2]+1865,c[3]+1865) for c in gcs if c[4]>5]}")
if gcs:
    gh = sorted(set(c[3]-c[2]+1 for c in gcs if c[4]>5))
    print(f"  green headline glyph heights: {gh}")

print("== FAULT halo check (annulus around glyph bbox) ==")
for arr, nm in [(mid,"B20"),]:
    L = lum(arr)
    inner = L[1780:1797, 1132:1184]
    ring = L[1775:1802, 1125:1190].copy()
    ring[5:22, 7:59] = -1  # mask inner
    vals = ring[ring>=0]
    print(f"  {nm} FAULT: glyph-box lum median {np.median(inner):.0f}, annulus median {np.median(vals):.0f}, annulus p90 {np.percentile(vals,90):.0f} (paper halo would be ~200+)")
    # wood far from FAULT for comparison
    print(f"  wood 100px away lum median: {np.median(L[1775:1802, 1000:1100]):.0f}")

print("== tick MARKS: luminance dips on the line ==")
L = lum(mid)
for xc, lab in [(220,"left tick"), (1985,"right tick")]:
    print(f"  {lab} line-row y1687 lum x{xc-20}-{xc+20}: {L[1687, xc-20:xc+21].astype(int).tolist()}")
    print(f"  {lab} column x{xc} lum y1678-1698: {L[1678:1699, xc].astype(int).tolist()}")
    # mark extent: dark (lum<150) run straddling line at tick x
    col = L[1660:1720, xc-6:xc+7]
    dark = col < 150
    print(f"  {lab} dark(lum<150) map y1660-1719 x{xc-6}-{xc+6} rows with dark: {[ (1660+i, np.where(r)[0].tolist()) for i,r in enumerate(dark) if r.any()][:25]}")

print("== wash max|d| excluding button/pill/chip ==")
rg = mid[:,:,0]-mid[:,:,1]; rgd = done[:,:,0]-done[:,:,1]
for y in (1670,1680,1700,1710):
    for arr, nm in [(rg,"mid"),(rgd,"done")]:
        prof = arr[y, 150:2100].astype(float)
        d = np.abs(np.diff(prof))
        xs = np.arange(150, 2099)
        keep = np.ones(len(d), bool)
        keep[(xs>=1075)&(xs<=1130)] = False
        keep[(xs>=555)&(xs<=745)] = False
        keep[(xs>=318)&(xs<=326)] = False
        print(f"  y{y} {nm}: max|d| excl={d[keep].max():.0f} steps>10 excl={(d[keep]>10).sum()} p95={np.percentile(d[keep],95):.1f}")

print("== disc clearance ==")
for arr, nm in [(mid,"mid"),(done,"done")]:
    grey = (np.abs(arr[:,:,0]-arr[:,:,1])<12)&(np.abs(arr[:,:,1]-arr[:,:,2])<12)&(arr[:,:,0]>120)&(arr[:,:,0]<170)
    sub = grey[1600:1700, 1000:1200]
    ys, xs = np.where(sub)
    print(f"  {nm}: disc grey px {len(xs)} bbox x{xs.min()+1000}-{xs.max()+1000} y{ys.min()+1600}-{ys.max()+1600}" if len(xs) else f"  {nm}: no disc grey px in region")
    col = arr[:,1000,0]-arr[:,1000,1]
    ys2 = np.where(col[1600:1750]>20)[0]
    print(f"  {nm}: wash top at x1000 y{ys2.min()+1600 if len(ys2) else None}; grey px inside wash band y1680-1720 at disc x: {grey[1680:1721,1000:1200].sum()}")

print("== strip band: white px y1590-1660 ==")
for arr, nm in [(mid,"mid"),(done,"done")]:
    band = arr[1590:1660, 150:2100]
    print(f"  {nm}: min>240: {(band.min(axis=2)>240).sum()}, min>200: {(band.min(axis=2)>200).sum()}")
print("== collapse mirror mid: light region y1890-1925 x1000-1200 ==")
sub = mid[1890:1925, 1000:1200]
print(f"  min>200 px: {(sub.min(axis=2)>200).sum()}, bbox:", end=" ")
m2 = sub.min(axis=2)>200
ys, xs = np.where(m2)
print(f"x{xs.min()+1000}-{xs.max()+1000} y{ys.min()+1890}-{ys.max()+1890}" if len(xs) else "none")
