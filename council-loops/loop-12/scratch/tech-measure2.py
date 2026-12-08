import numpy as np
from PIL import Image
import os

D = os.path.expanduser('~/workspace/pico-mac')
def load(n): return np.asarray(Image.open(f'{D}/{n}').convert('RGB')).astype(np.int16)

for n in ['b20-mid.png','b20-done.png']:
    a = load(n)
    R,G,B = a[:,:,0], a[:,:,1], a[:,:,2]
    rg = R-G
    print(f'===== {n} =====')
    # where are the steps>10 in each wash row?
    for y in [1670,1675,1680,1700]:
        d = np.abs(np.diff(rg[y,600:1700].astype(int)))
        xs = np.where(d>10)[0]+600
        print(f'  y{y} steps>10 at x: {xs.tolist()}')
    # wash top edge vs x: topmost y in 1600-1690 with R-G>20
    tops = []
    for x in range(150, 2100, 50):
        col = rg[1600:1692, x]
        ys = np.where(col>20)[0]
        tops.append((x, int(ys.min()+1600) if len(ys) else None))
    print('  wash top edge (R-G>20) by x:', tops)
    # wash bottom edge vs x: bottommost y in 1690-1760 with R-G>20
    bots = []
    for x in range(150, 2100, 50):
        col = rg[1692:1760, x]
        ys = np.where(col>20)[0]
        bots.append((x, int(ys.max()+1692) if len(ys) else None))
    print('  wash bottom edge (R-G>20) by x:', bots)
    # locate the disc: grey pixels spread<=5, value 90-180, above the line y1500-1680
    spread = np.maximum(np.maximum(R,G),B)-np.minimum(np.minimum(R,G),B)
    grey = (spread<=5)&(R>=90)&(R<=180)
    sub = grey[1500:1680, :]
    ys, xs = np.where(sub)
    if len(xs):
        print(f'  grey px y1500-1680: {len(xs)} bbox x{xs.min()}-{xs.max()} y{ys.min()+1500}-{ys.max()+1500}')
        # densest x-band: histogram of grey px by x in 20px bins
        import collections
        h = collections.Counter((xs//50)*50)
        print('  grey x-hist (50px bins):', sorted(h.items()))
    # R-G at x1100 vs x900 vs x1300, y1660-1690
    for x in [900, 1000, 1100, 1200, 1300]:
        print(f'  x{x} R-G y1660-1690:', [(y,int(rg[y,x])) for y in range(1660,1691,5)])
