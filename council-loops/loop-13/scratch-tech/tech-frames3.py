import numpy as np
from PIL import Image
for name in ("b21-mid.png","b21-done.png"):
    im = np.array(Image.open(f"/home/hatch/workspace/pico-mac/{name}").convert("RGB")).astype(int)
    R,G,B = im[:,:,0], im[:,:,1], im[:,:,2]
    print("==", name)
    # button bottom: grey-button-like pixels (70<R<175, |R-G|<20, |G-B|<20) in x1085..1125, scan y1500..1720
    grey = (np.abs(R-G)<20)&(np.abs(G-B)<20)&(R>70)&(R<175)
    for x in (1095,1102,1110):
        col = np.where(grey[1500:1720, x])[0]
        print(f"  x={x} button-grey rows: {col.min()+1500 if len(col) else '-'}..{col.max()+1500 if len(col) else '-'} n={len(col)}")
    # wash top away from disc: first y where R-G>15 at x900, scanning y1600..1720
    for x in (900, 1300):
        col = R[1600:1750,x]-G[1600:1750,x]
        ys = np.where(col>15)[0]
        print(f"  x={x} wash top (R-G>15): y={ys.min()+1600 if len(ys) else '-'}")
    # tick marks: column mean luminance y1662..1682 (above line, in wash) - look for local dark minima
    lum = (R+G+B)/3
    for (x0,x1,label,expect) in ((180,280,"left",220),(1940,2050,"right",1997)):
        seg = lum[1662:1682, x0:x1].mean(axis=0)
        # smooth baseline: median
        med = np.median(seg)
        dark = np.where(seg < med-25)[0]
        print(f"  {label} mark scan x{x0}-{x1}: median lum {med:.0f}, dark cols {[int(d+x0) for d in dark]} (label centre ~{expect})")
        # also print the 5 darkest columns
        idx = np.argsort(seg)[:5]
        print(f"    darkest cols: {sorted([int(i+x0) for i in idx])} vals {[round(float(seg[i]),1) for i in sorted(idx)]}")
