from PIL import Image
import numpy as np, os
base="/home/hatch/workspace/pico-mac"
def rows(name, y0=1180, y1=1460):
    im=np.array(Image.open(os.path.join(base,name)).convert("RGB")).astype(int)
    lum=im.mean(axis=2)
    ink=lum<130
    sub=ink[y0:y1, 300:1800]
    counts=sub.sum(axis=1)
    # group contiguous rows with count>15
    groups=[]; s=None
    for i,c in enumerate(counts):
        if c>15 and s is None: s=i
        elif c<=15 and s is not None:
            groups.append((y0+s,y0+i-1)); s=None
    if s is not None: groups.append((y0+s,y1-1))
    print(name, "text bands:", groups)
    for (a,b) in groups:
        band=ink[a:b+1, 300:1800]
        xs=np.where(band.any(axis=0))[0]
        print(f"  y{a}-{b} h={b-a+1} x-range {300+xs.min()}-{300+xs.max()} width={xs.max()-xs.min()+1}")
rows("b21-done.png")
rows("b21-mid.png")
rows("b20-done.png")
# #1 card cut in b21-done: red "87.5%" text — red px R>150,G<100,B<100 in panel bottom region y1450-1564, x300-900
for name in ["b21-done.png","b20-done.png"]:
    im=np.array(Image.open(os.path.join(base,name)).convert("RGB")).astype(int)
    red=(im[:,:,0]>150)&(im[:,:,1]<100)&(im[:,:,2]<100)
    sub=red[1440:1570, 300:900]
    ys=np.where(sub.any(axis=1))[0]
    print(name, "red px y-range in panel bottom:", (1440+ys.min(),1440+ys.max()) if len(ys) else None, "total red:", int(sub.sum()))
    # also find the card's white box bottom: cream/white rows at x=1000 from y1400 down
    cream=(im[:,:,0]>235)&(im[:,:,1]>228)&(im[:,:,2]>210)
    col=cream[1400:1570,1000]
    print("  cream at x1000 y1400-1570 present:", bool(col.any()), "last cream y:", 1400+int(np.where(col)[0].max()) if col.any() else None)
