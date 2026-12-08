import numpy as np
from PIL import Image
import os
from scipy import ndimage
base="/home/hatch/workspace/pico-mac"
def load(n): return np.asarray(Image.open(os.path.join(base,n)).convert("RGB")).astype(int)
for name in ["b21-mid.png","b21-done.png"]:
    a=load(name); R,G,B=a[:,:,0],a[:,:,1],a[:,:,2]
    lum=(R+G+B)//3
    # pill: white paper near line y1640-1720, x100-2100, exclude line itself? print white comps in band y1600-1730
    white=(lum>205)
    lab,n=ndimage.label(white)
    objs=ndimage.find_objects(lab)
    print(name,"white comps y1600-1730:")
    for i,sl in enumerate(objs):
        if sl is None: continue
        y0,y1,x0,x1=sl[0].start,sl[0].stop-1,sl[1].start,sl[1].stop-1
        if y0>=1600 and y0<=1730:
            cnt=int((lab[sl]==i+1).sum())
            if (x1-x0+1)>=20 and (y1-y0+1)>=8:
                print(f"   x{x0}-{x1} y{y0}-{y1} w{x1-x0+1} h{y1-y0+1} cnt{cnt}")
    # tick marks: dark pixels (lum<80) in y1670-1700, x150-300 and x1900-2060, excluding line row
    dark=(lum<90)
    for xr,lab_ in [(range(150,320),"left"),(range(1900,2070),"right")]:
        sub=dark[1670:1702, list(xr)]
        ys,xs=np.where(sub)
        if len(ys):
            print(f"  {lab_} tick dark px y{1670+ys.min()}-{1670+ys.max()} x{xr[0]+xs.min()}-{xr[0]+xs.max()} n={len(ys)}")
            # per-row counts
            for y in range(1670,1702):
                c=int(dark[y, list(xr)].sum())
                if c: print(f"    y{y}: {c} dark px, x {xr[0]+np.where(dark[y,list(xr)])[0].min()}-{xr[0]+np.where(dark[y,list(xr)])[0].max()}")
    # red chip near pill: red pixels R>150 G<100 B<100 in band y1640-1730
    red=((R>150)&(G<110)&(B<110))
    ys,xs=np.where(red[1640:1730,:])
    if len(ys):
        print(f"  red chip in band y1640-1730: x{xs.min()}-{xs.max()} y{1640+ys.min()}-{1640+ys.max()} n={len(ys)}")
    # stems: vertical line between line bottom y1691 and node tops y1747: look for dark/white vertical runs at node centres
    print()
