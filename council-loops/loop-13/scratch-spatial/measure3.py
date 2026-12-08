import numpy as np
from PIL import Image
import os
from scipy import ndimage
base="/home/hatch/workspace/pico-mac"
def load(n): return np.asarray(Image.open(os.path.join(base,n)).convert("RGB")).astype(int)
for name in ["b21-mid.png","b21-done.png"]:
    a=load(name); R,G,B=a[:,:,0],a[:,:,1],a[:,:,2]
    grey=((R>=125)&(R<=170)&(np.abs(R-G)<15)&(np.abs(G-B)<15))
    lab,n=ndimage.label(grey)
    # disc component: find label at (1650,1103)
    lbl=lab[1650,1103]
    ys,xs=np.where(lab==lbl)
    print(name, f"disc label comp x{xs.min()}-{xs.max()} y{ys.min()}-{ys.max()} n={len(ys)}")
    inside=ys[ys>=1666]
    print(f"  disc px strictly inside wash rows y1666-1709: {int(((ys>=1666)&(ys<=1709)).sum())} (y1666-1683: {int((ys>=1666).sum())}); grey px in wash rows at disc x-range (any grey comp): {int(grey[1666:1710,1078:1129].sum())}")
    # also note's band y1666-1799
    print(f"  grey px y1666-1799 at disc x1078-1128: {int(grey[1666:1800,1078:1129].sum())} (disc comp only: {int(((ys>=1666)&(ys<=1799)).sum())})")
    # B20 comparison for disc comp in done/mid already same; check pixel equality of disc region vs b20
    b=load(name.replace("b21","b20"))
    print(f"  disc region identical to B20: {bool(np.array_equal(a[1600:1700,1050:1160], b[1600:1700,1050:1160]))}; wash region y1660-1715 x600-1700 identical: {bool(np.array_equal(a[1660:1715,600:1700], b[1660:1715,600:1700]))}")
    # white paper components below line: lum>200, y1720-2150, exclude panel x? panel is left? Actually panel is top-left? In frames panel y658-1564 x~? room below y1564. Use whole frame white comps
    lum=(R+G+B)//3
    white=(lum>210)
    lab2,n2=ndimage.label(white)
    objs=ndimage.find_objects(lab2)
    comps=[]
    for i,sl in enumerate(objs):
        if sl is None: continue
        h=sl[0].stop-sl[0].start; w=sl[1].stop-sl[1].start
        cnt=int((lab2[sl]==i+1).sum())
        if 15<=h<=70 and 30<=w<=400 and cnt>300:
            comps.append((sl[0].start, sl[1].start, sl[1].stop-1, sl[0].stop-1, w,h,cnt))
    comps.sort()
    print(f"  white paper comps y>=1700 (y0,x0,x1,y1,w,h,cnt):")
    for c in comps:
        if c[0]>=1700: print("   ",c)
    print()
