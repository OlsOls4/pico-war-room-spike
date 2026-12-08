import numpy as np
from PIL import Image
im = np.array(Image.open("/home/hatch/workspace/pico-mac/b21-mid.png").convert("RGB")).astype(int)
lum = (im[:,:,0]+im[:,:,1]+im[:,:,2])/3
# mark = dark dash crossing the bright line: per-column min luminance in y1680..1692
for (x0,x1,label) in ((150,330,"left"),(1900,2120,"right")):
    seg = lum[1680:1693, x0:x1].min(axis=0)
    idx = np.argsort(seg)[:6]
    print(label, "darkest line-band cols:", sorted([(int(i+x0), round(float(seg[i]),1)) for i in idx]))
    # text centre: dark ink pixels inside tick label pills y1708..1726
    ink = (im[1708:1726, x0:x1,0]<120)&(im[1708:1726, x0:x1,1]<120)&(im[1708:1726, x0:x1,2]<120)
    ys,xs = np.where(ink)
    if len(xs): print(f"  {label} label ink x {xs.min()+x0}..{xs.max()+x0} centre {(xs.min()+xs.max())/2+x0:.1f} n={len(xs)}")
    # paper pill bbox same rows
    paper = (im[1700:1730, x0:x1,0]>200)&(im[1700:1730, x0:x1,1]>195)
    ys2,xs2 = np.where(paper)
    if len(xs2): print(f"  {label} label paper x {xs2.min()+x0}..{xs2.max()+x0} centre {(xs2.min()+xs2.max())/2+x0:.1f}")
# projected anchors by harness: sx = 947 + atan2(x+0.29, -z) deg * 29
import math
def sx(x,z): return 947 + math.degrees(math.atan2(x+0.29, -z))*29.0
print("projected left label", round(sx(-1.23,-2.05),1), "left mark", round(sx(-1.303,-2.209),1))
print("projected right label", round(sx(1.23,-2.05),1), "right mark", round(sx(1.348,-2.209),1))
