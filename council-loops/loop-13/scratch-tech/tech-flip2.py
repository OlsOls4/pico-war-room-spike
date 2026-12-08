import numpy as np
from PIL import Image
D = "/home/hatch/workspace/hackathon-ideation/pico-space-program/council-loops/loop-13/scratch-tech"
def load(n):
    i = (n-100+1) if n<=200 else (n-440+102)
    im = Image.open(f"{D}/f{i:04d}.png").convert("RGB").crop((0,1655,2160,1720))
    return np.array(im).astype(int)
def clusters(xs, gap=12):
    if len(xs)==0: return []
    xs = np.sort(np.unique(xs)); out=[]; s=xs[0]; p=xs[0]
    for x in xs[1:]:
        if x-p>gap: out.append((s,p)); s=x
        p=x
    out.append((s,p)); return out
rows=[]
for n in list(range(100,201))+list(range(440,521)):
    im = load(n); R,G,B = im[:,:,0], im[:,:,1], im[:,:,2]
    # chip: saturated red anywhere in band
    red = (R>150)&(G<100)&(B<100)
    ys,xs = np.where(red)
    chip = float(xs.mean()) if len(xs)>=20 else None
    chipn = int(len(xs))
    # pill paper: bright paper in rows above/below the line (exclude line rows 27..36 -> y1682..1691)
    paper = (R>200)&(G>195)&(B>185)
    m = np.zeros_like(paper); m[0:25,:] = paper[0:25,:]; m[38:65,:] = paper[38:65,:]
    cols = np.where(m.sum(axis=0)>4)[0]
    cls = [(a,b) for (a,b) in clusters(cols) if 30 <= (b-a) <= 130]
    # pill cluster: not the fixed tick labels (centres ~220, ~1985)
    pill = None
    for (a,b) in cls:
        c = (a+b)/2
        if abs(c-220)>60 and abs(c-1985)>60:
            pill = c; break
    rows.append((n, chip, chipn, pill))
px = {r[0]: r[3] for r in rows if r[3] is not None}
def pill_at(n):
    if n in px: return px[n], False
    lo = max([k for k in px if k<n], default=None); hi = min([k for k in px if k>n], default=None)
    if lo is None: return px[hi], True
    if hi is None: return px[lo], True
    return px[lo]+(px[hi]-px[lo])*(n-lo)/(hi-lo), True
print("  n  chip_x  npix  pill_x  interp  offset")
for (n,cx,cn,plx) in rows:
    pi, interp = pill_at(n)
    off = (cx-pi) if cx is not None else None
    print(f"{n} {cx if cx is not None else float('nan'):7.1f} {cn:5d} {plx if plx is not None else float('nan'):7.1f} {'*' if interp else ' '} {pi:7.1f} {off if off is not None else float('nan'):7.1f}")
