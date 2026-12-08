import numpy as np, glob, os
from PIL import Image
D = "/home/hatch/workspace/hackathon-ideation/pico-space-program/council-loops/loop-13/scratch-tech"
# frames f0001..f0182 map to clip n=100..200 (f1=n100) and n=440..520 (f102=n440)
def load(n):
    i = (n-100+1) if n<=200 else (n-440+102)
    return np.array(Image.open(f"{D}/f{i:04d}.png").convert("RGB")).astype(int)
rows = []
for n in list(range(100,201))+list(range(440,521)):
    im = load(n)
    R,G,B = im[:,:,0], im[:,:,1], im[:,:,2]
    band = slice(1655,1720)
    # chip: saturated red in band
    red = (R[band]>150)&(G[band]<100)&(B[band]<100)
    ys,xs = np.where(red)
    chip = (float(xs.mean()), int(len(xs))) if len(xs)>=20 else (None, int(len(xs)))
    # pill dark time-text: dark pixels in band, excluding chip x-range +-70
    dark = (R[band]<110)&(G[band]<110)&(B[band]<110)
    if chip[0] is not None:
        dark[:, max(0,int(chip[0]-70)):int(chip[0]+70)] = False
    ys2,xs2 = np.where(dark)
    pill = (float(xs2.mean()), int(len(xs2))) if len(xs2)>=15 else (None, int(len(xs2)))
    rows.append((n, chip[0], chip[1], pill[0], pill[1]))
# interpolate pill x across gaps (chip covering text) using bracketing good values
import math
px = {r[0]: r[3] for r in rows if r[3] is not None}
def pill_at(n):
    if n in px: return px[n]
    lo = max([k for k in px if k<n], default=None); hi = min([k for k in px if k>n], default=None)
    if lo is None: return px[hi]
    if hi is None: return px[lo]
    return px[lo] + (px[hi]-px[lo])*(n-lo)/(hi-lo)
print(" n   chip_x  npix  pill_x(raw)  pill_x(interp)  offset")
for (n,cx,cn,plx,pln) in rows:
    pi = pill_at(n)
    off = (cx-pi) if cx is not None else None
    print(f"{n}  {cx if cx is not None else float('nan'):7.1f} {cn:5d}  {plx if plx is not None else float('nan'):7.1f}({pln:4d})  {pi:7.1f}  {off if off is not None else float('nan'):7.1f}")
