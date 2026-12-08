import numpy as np
from PIL import Image
import os
base="/home/hatch/workspace/pico-mac"
def load(n): return np.asarray(Image.open(os.path.join(base,n)).convert("RGB")).astype(int)
a=load("b21-mid.png"); R,G,B=a[:,:,0],a[:,:,1],a[:,:,2]
# sample columns through disc centre
for x in [1080,1103,1120]:
    print(f"col x={x} y1580-1700 RGB:")
    for y in range(1580,1701,10):
        print(f"  y{y} {a[y,x].tolist()}")
    print()
# grey mask stricter: 130-165, spread<12
grey=((R>=125)&(R<=170)&(np.abs(R-G)<15)&(np.abs(G-B)<15))
# connected components via scipy
try:
    from scipy import ndimage
    lab,n=ndimage.label(grey)
    print("components",n)
    objs=ndimage.find_objects(lab)
    comps=[]
    for i,sl in enumerate(objs):
        if sl is None: continue
        h=sl[0].stop-sl[0].start; w=sl[1].stop-sl[1].start
        cnt=int((lab[sl]==i+1).sum())
        comps.append((cnt, sl[1].start, sl[1].stop-1, sl[0].start, sl[0].stop-1, w,h))
    comps.sort(reverse=True)
    for c in comps[:12]: print(" comp count,x0,x1,y0,y1,w,h",c)
except Exception as e:
    print("scipy fail",e)
# wash seam: R-G along rows y1665,1670,1675,1680,1695,1700,1705 x700-1600, max|d|, steps>10, p95
rg=(R-G).astype(float)
for y in [1665,1670,1675,1680,1695,1700,1705]:
    row=rg[y,700:1600]
    d=np.abs(np.diff(row))
    steps=np.where(d>10)[0]
    print(f"wash y{y}: max|d|={d.max():.0f} p95={np.percentile(d,95):.1f} steps>10={len(steps)} at x={[(int(s+700),int(d[s])) for s in steps[:12]]}")
# wash bottom: mean R-G per row
for y in range(1700,1725):
    print(f" wash mean y{y}: {(rg[y,600:1000].mean()+rg[y,1200:1700].mean())/2:.1f}")
