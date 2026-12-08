import numpy as np
from PIL import Image
import os
base="/home/hatch/workspace/pico-mac"
for name in ["b21-done.png","b21-mid.png","b20-done.png","b20-mid.png"]:
    im=np.array(Image.open(os.path.join(base,name)).convert("RGB")).astype(int)
    print(name, im.shape)
    # panel is roughly x 260-1900, y 650-1570 (cream). Dark ink: all channels < 80
    dark = (im[:,:,0]<90)&(im[:,:,1]<90)&(im[:,:,2]<90)
    # strip region x 300-1800, y 1100-1450 : row profile of dark px count
    sub = dark[1100:1500, 300:1800]
    counts = sub.sum(axis=1)
    # print rows with counts>5 grouped
    rows=[]
    inrun=False
    for i,c in enumerate(counts):
        if c>5 and not inrun:
            start=i; inrun=True
        elif c<=5 and inrun:
            rows.append((1100+start,1100+i-1,int(counts[start:i].max())))
            inrun=False
    if inrun: rows.append((1100+start,1499,int(counts[start:].max())))
    print("  dark-text row runs y1100-1500 (start,end,maxcount):", rows)
    # panel bottom edge: find last cream row at x=1000 (cream ~ R>235,G>230,B>215)
    cream=(im[:,:,0]>235)&(im[:,:,1]>228)&(im[:,:,2]>210)
    col=cream[:,1000]
    ys=np.where(col)[0]
    print("  cream col x1000 y-range:", ys.min(), ys.max() if len(ys) else None)
