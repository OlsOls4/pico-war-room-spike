import numpy as np
from PIL import Image
import os

D = os.path.expanduser('~/workspace/pico-mac')
def load(n): return np.asarray(Image.open(f'{D}/{n}').convert('RGB')).astype(np.int16)

def runs(mask_row, minlen=1):
    out=[]; inr=False
    for i,v in enumerate(mask_row):
        if v and not inr: s=i; inr=True
        elif not v and inr:
            if i-s>=minlen: out.append((s,i-1))
            inr=False
    if inr and len(mask_row)-s>=minlen: out.append((s,len(mask_row)-1))
    return out

for n in ['b20-mid.png','b20-done.png','b19-mid.png','b19-done.png']:
    a = load(n)
    R,G,B = a[:,:,0], a[:,:,1], a[:,:,2]
    rg = R-G
    print(f'===== {n} =====')
    for y in [1665,1670,1675,1680,1700,1710]:
        row = rg[y,600:1700]
        d = np.abs(np.diff(row))
        print(f'  wash y{y}: max|d|={d.max()} steps>10={(d>10).sum()} p95={np.percentile(d,95):.1f} meanRG={row.mean():.1f}')
    bright = (R>200)&(G>200)&(B>200)
    print('  line y1687 bright runs>=20:', runs(bright[1687,:], 20))
    print('  R-G vertical profile x1100:', [(y, int(rg[y,1100])) for y in range(1655,1726,5)])
    red = (R>150)&((R-G)>60)
    sub = red[1740:1820, 1050:1250]
    print(f'  FAULT-window red px x1050-1250 y1740-1820: {sub.sum()}')
    cols = np.where(sub.any(axis=0))[0]
    if len(cols):
        groups=[]; s=cols[0]; p=cols[0]
        for c in cols[1:]:
            if c-p>3: groups.append((int(s+1050),int(p+1050))); s=c
            p=c
        groups.append((int(s+1050),int(p+1050)))
        print(f'    col groups: {groups}')
    rows = np.where(sub.any(axis=1))[0]
    if len(rows): print(f'    row span: {int(rows.min()+1740)}-{int(rows.max()+1740)}')
    white = (R>235)&(G>235)&(B>235)
    print('  strip white px y1700-1725 x1000-1150:', int(white[1700:1725,1000:1150].sum()))
    spread = np.maximum(np.maximum(R,G),B)-np.minimum(np.minimum(R,G),B)
    grey = (spread<=3)&(R>=138)&(R<=152)
    print('  disc grey strict bbox x1077-1128 y1587-1641:', int(grey[1587:1641,1077:1128].sum()), '/2860')
    ys = np.where(grey[1500:1700,1077:1128].any(axis=1))[0]
    print('  disc grey max row in bbox:', int(ys.max()+1500) if len(ys) else None)
    print('  disc grey inside wash band y1665-1709:', int(grey[1665:1709,1077:1128].sum()))
