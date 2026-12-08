import numpy as np
from PIL import Image
from scipy import ndimage

def load(p):
    return np.asarray(Image.open(p).convert('RGB')).astype(int)
def comps(mask, min_area=2):
    lab, n = ndimage.label(mask)
    out = []
    for i in range(1, n+1):
        ys, xs = np.where(lab==i)
        if len(xs) < min_area: continue
        out.append((int(xs.min()), int(xs.max()), int(ys.min()), int(ys.max()), int(len(xs))))
    return out

for name, path in [("B21-done","/home/hatch/workspace/pico-mac/b21-done.png"),
                   ("B20-done","/home/hatch/workspace/pico-mac/b20-done.png"),
                   ("B21-mid","/home/hatch/workspace/pico-mac/b21-mid.png")]:
    a = load(path)
    print(f"== {name} panel #1 card ==")
    # panel region x270-1930 y1300-1564: white card paper min>200
    sub = a[1300:1565, 270:1931]
    paper = sub.min(axis=2) > 200
    cs = comps(paper, min_area=500)
    print(f"  paper>200 comps in panel y1300-1564: {[(c[0]+270,c[1]+270,c[2]+1300,c[3]+1300,c[4]) for c in cs]}")
    # red text in panel lower half (the 87.5% / GRABBED line): R>150, R-G>50, R-B>40 in y1350-1564
    red = (a[:,:,0]>150)&(a[:,:,0]-a[:,:,1]>50)&(a[:,:,0]-a[:,:,2]>40)
    cs2 = comps(red[1350:1565, 270:1931], min_area=5)
    print(f"  red comps panel y1350-1564: {[(c[0]+270,c[1]+270,c[2]+1350,c[3]+1350,c[4]) for c in cs2]}")
    # green left stripe of #1 card: G>R+20 in panel y1400-1564 x270-330
    green = (a[:,:,1]>a[:,:,0]+20)&(a[:,:,1]>100)
    cs3 = comps(green[1400:1565, 270:400], min_area=20)
    print(f"  green-stripe comps x270-400 y1400-1564: {[(c[0]+270,c[1]+270,c[2]+1400,c[3]+1400,c[4]) for c in cs3]}")
    # where does the panel bottom cut? panel bottom edge row: find last row with panel cream (min>180, R~240) at x1000
    col = a[:, 1000].min(axis=1)
    print(f"  panel cream at x1000: last row min>180 below y1500: {max([y for y in range(1500,1600) if col[y]>180], default=None)}")
