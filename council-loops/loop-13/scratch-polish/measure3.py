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
def comps(mask, min_area=2):
    lab, n = ndimage.label(mask)
    out = []
    for i in range(1, n+1):
        ys, xs = np.where(lab==i)
        if len(xs) < min_area: continue
        out.append((int(xs.min()), int(xs.max()), int(ys.min()), int(ys.max()), int(len(xs))))
    return out
def glyph_stats(a, x0, x1, y0, y1, label):
    box = a[y0:y1+1, x0:x1+1]
    bg = np.median(box.reshape(-1,3), axis=0)
    dist = np.abs(box - bg).max(axis=2)
    text = dist > 40
    cs = comps(text, min_area=2)
    heights = sorted([c[3]-c[2]+1 for c in cs if (c[1]-c[0]+1) <= 30 and (c[3]-c[2]+1) >= 2])
    core = box[text & (dist > 80)] if (text & (dist>80)).any() else box[text]
    txt_med = np.median(core, axis=0) if len(core) else bg
    ratio = wcag(txt_med, bg)
    # core-stroke contrast: darkest decile of text pixels
    core2 = box[text]
    if len(core2):
        dl = lum(core2.reshape(-1,1,3)) if False else (0.299*core2[:,0]+0.587*core2[:,1]+0.114*core2[:,2])
        dk = core2[dl <= np.percentile(dl, 10)]
        core_ratio = wcag(np.median(dk, axis=0), bg)
    else:
        core_ratio = float('nan')
    print(f"  {label}: box x{x0}-{x1} y{y0}-{y1} bg={bg.astype(int)} txt_med={txt_med.astype(int)} contrast={ratio:.2f}:1 core={core_ratio:.2f}:1 heights={heights} ncomp={len(cs)}")
    return heights, ratio

mid = load("/home/hatch/workspace/pico-mac/b21-mid.png")
done = load("/home/hatch/workspace/pico-mac/b21-done.png")
print("== B21-mid glyphs ==")
glyph_stats(mid, 507,583,1820,1839,"node pay-gw (tied low)")
glyph_stats(mid, 513,577,1753,1773,"node checkout")
glyph_stats(mid, 910,988,1753,1773,"node inventory")
glyph_stats(mid, 1754,1798,1746,1764,"node auth")
glyph_stats(mid, 1872,1906,1746,1764,"node db")
glyph_stats(mid, 1966,2035,1746,1764,"node shipping")
glyph_stats(mid, 202,238,1708,1725,"tick 03:12")
glyph_stats(mid, 1959,2012,1708,1725,"tick 03:21:30")
glyph_stats(mid, 560,626,1693,1706,"pill time 03:14:14 (partial box)")
glyph_stats(mid, 1042,1160,1894,1917,"tally pill")
glyph_stats(mid, 366,667,1956,2015,"mid mirror #2")
glyph_stats(mid, 1620,1764,1961,2010,"mid mirror #3")
print("== B21-done glyphs ==")
glyph_stats(done, 273,483,1814,1866,"closing #1")
glyph_stats(done, 1601,1856,1850,1898,"closing #2")
glyph_stats(done, 1655,1802,1949,1997,"closing #3")
glyph_stats(done, 915,1291,1865,1914,"FIX VERIFIED pill")
glyph_stats(done, 507,583,1820,1839,"node pay-gw done")
glyph_stats(done, 202,238,1708,1725,"tick 03:12 done")
glyph_stats(done, 1959,2012,1708,1725,"tick 03:21:30 done")

print("== '#' margin: title-band leftmost dark pixel vs card paper edge ==")
# For each card: find title rows = rows with dark px in card; take the upper text band (first band of dark rows after top 8px), then leftmost dark px within first 60px of card left, and paper edge via min>150 row scan at those rows.
def hash_margin(a, lab_, x0,x1,y0,y1):
    L = lum(a)
    # paper edge: for rows y0+3..y1-3, first x with min>150
    edges=[]
    for y in range(y0+3, y1-2):
        row = a[y, x0:x1].min(axis=1)
        idx = np.where(row>150)[0]
        if len(idx): edges.append(int(idx[0]+x0))
    edge = int(np.median(edges)) if edges else None
    # dark pixels in card, exclude top/bottom border rows (first/last 4)
    dark = (L[y0+4:y1-3, x0:x1] < 120)
    # row profile: rows containing dark px
    rows = np.where(dark.any(axis=1))[0]
    # title band: first contiguous group of rows (title), take its rows
    if len(rows)==0:
        print(f"  {lab_}: no dark rows"); return
    # group rows
    groups=[]; s=rows[0]; p=rows[0]
    for r in rows[1:]:
        if r<=p+2: p=r
        else: groups.append((s,p)); s=r; p=r
    groups.append((s,p))
    print(f"  {lab_}: paper edge med {edge} (n={len(edges)}); dark row groups (rel y): {groups}")
    for gi,(g0,g1) in enumerate(groups[:3]):
        band = dark[g0:g1+1, :]
        xs = np.where(band.any(axis=0))[0]
        # leftmost dark in first 70 px
        xs70 = [x for x in xs if x < 70]
        print(f"    group{gi} rows y{y0+4+g0}-{y0+4+g1}: leftmost dark x rel {xs.min()+x0 if len(xs) else None} (abs), within-first-70px leftmost {min(xs70)+x0 if xs70 else None}; margin vs edge {((min(xs70)+x0)-edge) if xs70 and edge else None}")
hash_margin(mid, "mid#2", 366,668,1956,2016)
hash_margin(mid, "mid#3", 1619,1765,1960,2011)
hash_margin(done, "done#1", 273,484,1813,1867)
hash_margin(done, "done#2", 1601,1856,1849,1899)
hash_margin(done, "done#3", 1654,1803,1948,1998)

print("== RIGHT tick mark: dark-pixel column profile y1678-1684 (above line) and y1691-1698 (below) ==")
for name, a in [("B21-mid",mid),("B21-done",done)]:
    L = lum(a)
    for y0,y1,lab_ in [(1678,1684,"above"),(1691,1698,"below")]:
        cnt = (L[y0:y1+1, 1900:2100] < 80).sum(axis=0)
        top = np.argsort(cnt)[::-1][:8]
        print(f"  {name} {lab_}: top dark columns x1900-2100: {[(int(t+1900), int(cnt[t])) for t in sorted(top)]}")
    # also left side above-line profile for comparison
    cnt = (L[1678:1685, 150:400] < 80).sum(axis=0)
    top = np.argsort(cnt)[::-1][:5]
    print(f"  {name} above-left: top dark cols x150-400: {[(int(t+150), int(cnt[t])) for t in sorted(top)]}")
    cnt = (L[1691:1699, 150:400] < 80).sum(axis=0)
    top = np.argsort(cnt)[::-1][:5]
    print(f"  {name} below-left: top dark cols x150-400: {[(int(t+150), int(cnt[t])) for t in sorted(top)]}")
