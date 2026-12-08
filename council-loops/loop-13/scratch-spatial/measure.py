import numpy as np
from PIL import Image
import os, json
base="/home/hatch/workspace/pico-mac"
def load(n):
    a=np.asarray(Image.open(os.path.join(base,n)).convert("RGB")).astype(int)
    print(n, a.shape)
    return a
for name in ["b21-mid.png","b21-done.png","b20-mid.png","b20-done.png"]:
    a=load(name)
    R,G,B=a[:,:,0],a[:,:,1],a[:,:,2]
    # line: bright rows y 1600-1750, mean lum >180 ?
    lum=(R+G+B)//3
    # per-row bright px count in x 100-2100
    for y in range(1670,1705):
        cnt=int(((lum[y,100:2100]>190)).sum())
        if cnt>100:
            print(f"  {name} row y={y} bright>190 count={cnt} x-range {np.where(lum[y,100:2100]>190)[0].min()+100}-{np.where(lum[y,100:2100]>190)[0].max()+100}")
    # wash: R-G mean in x600-1000 and 1200-1700 per row
    rg=R-G
    print(f"  {name} wash R-G mean (x600-1000,1200-1700):")
    for y in range(1655,1720,5):
        print(f"    y{y} {rg[y,600:1000].mean():.1f}/{rg[y,1200:1700].mean():.1f} max {rg[y,600:1700].max()}")
    # wash top: first row mean>10
    means=[rg[y,600:1000].mean() for y in range(1600,1750)]
    # use combined
    tops=[]
    for y in range(1600,1750):
        m=(rg[y,600:1000].mean()+rg[y,1200:1700].mean())/2
        if m>10:
            tops.append(y); break
    print(f"  {name} wash top (mean>10) y={tops}")
    # disc grey: 125-170 all channels spread<15, in region x1000-1200 y1550-1750
    grey=((R>=110)&(R<=180)&(np.abs(R-G)<18)&(np.abs(G-B)<18)&(np.abs(R-B)<18))
    sub=grey[1550:1750,1000:1200]
    ys,xs=np.where(sub)
    if len(ys):
        print(f"  {name} disc grey bbox x{1000+xs.min()}-{1000+xs.max()} y{1550+ys.min()}-{1550+ys.max()} count={len(ys)}")
        # grey strictly inside wash rows y1666-1799 at disc x-range
        x0,x1=1000+xs.min(),1000+xs.max()
        wash_grey=grey[1666:1800, x0:x1+1]
        print(f"    grey strictly inside wash rows y1666-1799 at disc x{x0}-{x1}: {int(wash_grey.sum())} px; rows present y {1666+np.where(wash_grey.any(axis=1))[0].min() if wash_grey.any() else None}-{1666+np.where(wash_grey.any(axis=1))[0].max() if wash_grey.any() else None}")
        # also broad net as note: maybe grey 100-180?
        grey2=((R>=100)&(R<=185)&(np.abs(R-G)<20)&(np.abs(G-B)<20))
        print(f"    broad-net grey inside wash rows: {int(grey2[1666:1800, x0:x1+1].sum())}")
    # FAULT strict red R>150 G<110 B<110 in y1750-1850 x1000-1300
    red=((R>150)&(G<110)&(B<110))
    sub=red[1750:1850,1000:1300]
    ys,xs=np.where(sub)
    if len(ys):
        print(f"  {name} FAULT red bbox x{1000+xs.min()}-{1000+xs.max()} y{1750+ys.min()}-{1750+ys.max()} count={len(ys)}")
    # strip white px y1595-1665 outside panel/disc: x? panel ends? check bright white lum>240 in y1595-1665 x0-2160 excluding disc x1000-1200?
    white=(lum>240)
    print(f"  {name} strip white y1595-1665 total {int(white[1595:1665,:].sum())} (excl disc x1000-1200: {int(white[1595:1665,0:1000].sum()+white[1595:1665,1200:].sum())})")
    print()
