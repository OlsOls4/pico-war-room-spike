import numpy as np
from PIL import Image
D = "/home/hatch/workspace/hackathon-ideation/pico-space-program/council-loops/loop-13/scratch-tech"
def load_s(i):
    # s%04d.png: select not(mod(n,10)) -> s0001 = clip n=0, s0002 = n=10, ...
    return np.array(Image.open(f"{D}/s{i:04d}.png").convert("RGB").crop((0,1655,2160,1720))).astype(int)
def clusters(xs, gap=12):
    if len(xs)==0: return []
    xs = np.sort(np.unique(xs)); out=[]; s=xs[0]; p=xs[0]
    for x in xs[1:]:
        if x-p>gap: out.append((s,p)); s=x
        p=x
    out.append((s,p)); return out
def track(im):
    R,G,B = im[:,:,0], im[:,:,1], im[:,:,2]
    red = (R>150)&(G<100)&(B<100)
    ys,xs = np.where(red)
    chip = float(xs.mean()) if len(xs)>=20 else None
    chipn = int(len(xs))
    paper = (R>200)&(G>195)&(B>185)
    m = np.zeros_like(paper); m[0:25,:] = paper[0:25,:]; m[38:65,:] = paper[38:65,:]
    if chip is not None:
        m[:, max(0,int(chip-70)):int(chip+70)] = False
    cols = np.where(m.sum(axis=0)>4)[0]
    cls = [(a,b) for (a,b) in clusters(cols) if 30 <= (b-a) <= 130]
    pill = None
    for (a,b) in cls:
        c = (a+b)/2
        if abs(c-220)>60 and abs(c-1985)>60:
            pill = c; break
    return chip, chipn, pill
print(" clip_n  chip_x  npix  pill_x  offset")
prev_pill = None
for i in range(1,132):
    n = (i-1)*10
    chip, chipn, pill = track(load_s(i))
    off = (chip-pill) if (chip is not None and pill is not None) else None
    print(f"{n:5d} {chip if chip is not None else float('nan'):7.1f} {chipn:5d} {pill if pill is not None else float('nan'):7.1f} {off if off is not None else float('nan'):7.1f}")
