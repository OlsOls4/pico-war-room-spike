import numpy as np
from PIL import Image
import hashlib, os
for name in ("b21-mid.png","b21-done.png"):
    p = f"/home/hatch/workspace/pico-mac/{name}"
    im = np.array(Image.open(p).convert("RGB")).astype(int)
    print(name, im.shape, "md5", hashlib.md5(open(p,'rb').read()).hexdigest()[:12])
    H,W,_ = im.shape
    R,G,B = im[:,:,0], im[:,:,1], im[:,:,2]
    # line: bright row scan near y1685
    for y in (1680,1683,1685,1687,1690):
        row = (R[y]>200)&(G[y]>200)&(B[y]>200)
        xs = np.where(row)[0]
        print(f"  y={y} bright-run x {xs.min() if len(xs) else '-'}..{xs.max() if len(xs) else '-'} n={len(xs)}")
    # wash R-G profile at x away from disc/pill
    for x in (700,900,1200,1300,1600):
        print(f"  x={x} R-G y1660..1710:", [int(R[y,x]-G[y,x]) for y in (1660,1667,1675,1685,1695,1705,1710)])
    # wash steps x700-1600
    for y in (1665,1675,1685,1695,1705):
        d = np.abs(np.diff((R[y,700:1600]-G[y,700:1600]).astype(float)))
        print(f"  wash y={y} max|d|={d.max():.0f} steps>10={int((d>10).sum())} p95={np.percentile(d,95):.1f}")
    # FAULT red
    m = (R>150)&(G<90)&(B<90)
    ys,xs = np.where(m)
    sel = (ys>1740)&(ys<1830)&(xs>1000)&(xs<1300)
    print(f"  FAULT red px in box: {int(sel.sum())} x {xs[sel].min() if sel.any() else '-'}..{xs[sel].max() if sel.any() else '-'} y {ys[sel].min() if sel.any() else '-'}..{ys[sel].max() if sel.any() else '-'}")
    # strip box white px (old strip box x1053-1137 y1703-1720)
    box = (R[1703:1720,1053:1137]>200)&(G[1703:1720,1053:1137]>200)&(B[1703:1720,1053:1137]>200)
    print(f"  strip-box white px: {int(box.sum())} / {box.size}")
    # disc: grey px strictly inside wash rows at disc x-range
    grey = (np.abs(R-G)<25)&(np.abs(G-B)<25)&(R>70)&(R<170)
    print(f"  grey px in wash rows y1666-1707 x1050-1160: {int(grey[1666:1707,1050:1160].sum())}")
    # disc extent: find dark-grey blob rows around x1100
    col = grey[:,1080:1130].sum(axis=1)
    ys2 = np.where(col>20)[0]
    print(f"  disc-ish rows (grey>20 in x1080-1130): {ys2.min() if len(ys2) else '-'}..{ys2.max() if len(ys2) else '-'}")
