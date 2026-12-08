import numpy as np
from PIL import Image
import os, glob
base="/home/hatch/workspace/pico-mac"
def load(p): return np.asarray(Image.open(p).convert("RGB")).astype(int)
a=load(os.path.join(base,"b21-mid.png"))
lum=(a[:,:,0].astype(int)+a[:,:,1].astype(int)+a[:,:,2].astype(int))//3
# column profiles at tick x vs neighbour x
for x in [220,235,241,250,1980,1989,1997,2010]:
    print(f"x={x} lum y1675-1700:", [int(lum[y,x]) for y in range(1675,1701)])
print()
# clip frames: line presence at y1685, disc bbox, pill?
for p in sorted(glob.glob("/home/hatch/workspace/hackathon-ideation/pico-space-program/council-loops/loop-13/scratch-spatial/clip/*.png")):
    im=load(p); R,G,B=im[:,:,0],im[:,:,1],im[:,:,2]
    l=(R.astype(int)+G.astype(int)+B.astype(int))//3
    cnt=int((l[1687,100:2100]>190).sum())
    grey=((R>=125)&(R<=170)&(np.abs(R-G)<15)&(np.abs(G-B)<15))
    from scipy import ndimage
    lab,n=ndimage.label(grey)
    lbl=lab[1650,1103]
    ys,xs=np.where(lab==lbl) if lbl else ([],[])
    print(p.split("/")[-1], im.shape, f"line y1687 bright count={cnt}", f"disc x{xs.min() if len(xs) else '-'}-{xs.max() if len(xs) else '-'} y{ys.min() if len(ys) else '-'}-{ys.max() if len(ys) else '-'} n={len(ys)}" if lbl else "disc label 0")
    # wash top
    rg=R.astype(int)-G.astype(int)
    print("   wash R-G mean y1665:", round(float((rg[1665,600:1000].mean()+rg[1665,1200:1700].mean())/2),1), "y1675:", round(float((rg[1675,600:1000].mean()+rg[1675,1200:1700].mean())/2),1))
