import numpy as np
from PIL import Image
for name in ("b21-mid.png","b21-done.png"):
    im = np.array(Image.open(f"/home/hatch/workspace/pico-mac/{name}").convert("RGB")).astype(int)
    R,G,B = im[:,:,0], im[:,:,1], im[:,:,2]
    print("==", name)
    # attribute steps>10 in mid wash rows
    for y in (1675,1685,1695,1705):
        d = np.abs(np.diff((R[y,700:1600]-G[y,700:1600]).astype(float)))
        xs = np.where(d>10)[0]+700
        print(f"  y={y} steps>10 at x={list(xs)}")
    # disc column profile at x1102 (button centre) and x900 (clean wash)
    for x in (1102, 1150, 900):
        col = R[1600:1720, x]-G[1600:1720, x]
        print(f"  x={x} R-G y1600..1720 every 10:", [int(col[i]) for i in range(0,120,10)])
    # disc bottom: grey button pixels R 70..170, low saturation, in x1075..1135; scan rows
    grey = (np.abs(R-G)<25)&(np.abs(G-B)<25)&(R>70)&(R<175)
    band = grey[1500:1720, 1075:1135]
    rows = np.where(band.sum(axis=1)>15)[0]
    print(f"  button rows (dense grey x1075-1135): {rows.min()+1500 if len(rows) else '-'}..{rows.max()+1500 if len(rows) else '-'}")
    # tick labels: paper pills below line - bright rects y1710..1780
    bright = (R>200)&(G>195)&(B>185)
    # left tick label region x150..350, right x1900..2100
    for (x0,x1,label) in ((150,400,"left"),(1850,2120,"right")):
        sub = bright[1700:1800, x0:x1]
        ys,xs = np.where(sub)
        if len(xs): print(f"  {label} tick paper: x {xs.min()+x0}..{xs.max()+x0} y {ys.min()+1700}..{ys.max()+1700} n={len(xs)}")
    # tick marks: dark vertical dashes just above line y1660..1685
    dark = (R<120)&(G<120)&(B<120)
    for (x0,x1,label) in ((150,400,"left"),(1850,2120,"right")):
        sub = dark[1655:1685, x0:x1]
        cols = np.where(sub.sum(axis=0)>=8)[0]
        print(f"  {label} tick-mark dark cols y1655-1685: {[int(c+x0) for c in cols]}")
    # closing # margin in done: find dimmed cards bottom-left; search dark '#' glyphs? use ink text rows y1810..2000 x100..700
    if "done" in name:
        ink = (R<90)&(G<90)&(B<90)
        # card paper: translucent; find rows with ink runs in x100..800, y1800..2050
        for y0 in range(1800, 2060, 10):
            row = ink[y0, 100:800]
            xs = np.where(row)[0]
            if len(xs)>3: print(f"  done ink row y={y0}: x {xs.min()+100}..{xs.max()+100} n={len(xs)}")
