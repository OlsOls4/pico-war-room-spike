import numpy as np
from PIL import Image
import os

D = os.path.expanduser('~/workspace/pico-mac')
def load(n): return np.asarray(Image.open(f'{D}/{n}').convert('RGB')).astype(np.int16)

a = load('b20-mid.png')
R,G,B = a[:,:,0], a[:,:,1], a[:,:,2]
rg = R-G
# coarse map of the disc region x1020-1180, y1560-1720: sample every 5 px, show R-G and grey-ness
print('disc region map: char per 5px sample; . = wash R-G>20, o = grey-ish (spread<=8, 100<R<180), # = bright line, space = other')
for y in range(1560, 1721, 5):
    line = ''
    for x in range(1020, 1181, 5):
        r,g,b = int(R[y,x]), int(G[y,x]), int(B[y,x])
        sp = max(r,g,b)-min(r,g,b)
        if r>200 and g>200 and b>200: ch='#'
        elif r-g>20: ch='.'
        elif sp<=8 and 100<r<180: ch='o'
        elif sp<=8 and 60<r<220: ch=':'
        else: ch=' '
        line += ch
    print(f'{y:5d} |{line}|')
print()
print('sample pixels on the disc vertical centre x=1100:')
for y in range(1580, 1701, 10):
    print(f'  y{y}: RGB=({int(R[y,1100])},{int(G[y,1100])},{int(B[y,1100])}) R-G={int(rg[y,1100])}')
print('sample pixels x=1090:')
for y in range(1580, 1701, 10):
    print(f'  y{y}: RGB=({int(R[y,1090])},{int(G[y,1090])},{int(B[y,1090])}) R-G={int(rg[y,1090])}')
