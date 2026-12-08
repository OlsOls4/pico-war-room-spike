import numpy as np, glob, os
from PIL import Image

S='/home/hatch/workspace/hackathon-ideation/pico-space-program/council-loops/loop-12/scratch-spatial'

def diag(path, label):
    a=np.asarray(Image.open(path).convert('RGB')).astype(np.int16)
    R,G,B=a[:,:,0],a[:,:,1],a[:,:,2]
    red=(R>150)&(G<110)&(B<110)
    bright=(R>200)&(G>200)&(B>200)
    print(f"--- {label} ---")
    print(" red px/row y1680-1712:", [(int(y),int(red[y].sum())) for y in range(1680,1713,2)])
    print(" bright px/row y1682-1708:", [(int(y),int(bright[y].sum())) for y in range(1682,1709,2)])
    ys,xs=np.where(red[1660:1730,:])
    if len(xs): print(" red bbox y1660-1730: x",int(xs.min()),int(xs.max()),"y",int(ys.min())+1660,int(ys.max())+1660,"count",len(xs))
    rowsum=bright.sum(axis=1)
    idx=np.argsort(rowsum)[-4:]
    print(" brightest rows:", sorted([(int(y),int(rowsum[y])) for y in idx]))

diag(S+'/clip2fps/f017.jpg','2fps t=8.0')
diag(S+'/flip/f00.jpg','flip t=8.0')
diag(S+'/clip2fps/f019.jpg','2fps t=9.0')
diag(S+'/flip/f20.jpg','flip t=9.0')
diag(S+'/clip2fps/f001.jpg','2fps t=0.0')
diag(S+'/f1.jpg','clip frame 0')

def runs(mask):
    xs=np.where(mask)[0]; out=[]
    if len(xs)==0: return out
    s=xs[0]; prev=xs[0]
    for x in xs[1:]:
        if x>prev+1: out.append((int(s),int(prev))); s=x
        prev=x
    out.append((int(s),int(prev))); return out

def analyze(path):
    a=np.asarray(Image.open(path).convert('RGB')).astype(np.int16)
    R,G,B=a[:,:,0],a[:,:,1],a[:,:,2]
    bright=(R>200)&(G>200)&(B>200)
    red=(R>150)&(G<110)&(B<110)
    rowsum=bright.sum(axis=1)
    top=int(np.argmax(rowsum))
    pr=[(s,e) for s,e in runs(bright[1695,:]) if 40<=e-s+1<=140]
    cr=[(s,e) for s,e in runs(red[1695,:]) if 20<=e-s+1<=140]
    # chip anywhere in band: 2D label
    from scipy import ndimage
    lab,n=ndimage.label(red[1680:1712,:])
    objs=ndimage.find_objects(lab)
    chips=[]
    for o in objs:
        if o is None: continue
        w=o[1].stop-o[1].start; h=o[0].stop-o[0].start
        if w>20 and h>5:
            chips.append((int(o[1].start),int(o[1].stop-1),1680+int(o[0].start),1680+int(o[0].stop-1)))
    return top, int(rowsum[top]), pr, cr, chips

print("== flip window t=8.0-10.5 @20fps ==")
for i,f in enumerate(sorted(glob.glob(S+'/flip/f*.jpg'))):
    t=8.0+i*0.05
    top,n,pr,cr,chips=analyze(f)
    note=''
    if pr and chips:
        pc=(pr[0][0]+pr[0][1])/2; cc=(chips[0][0]+chips[0][1])/2
        note=f"chip {'LEFT' if cc<pc else 'RIGHT'} gap={abs(cc-pc):.0f} chipy={chips[0][2]}-{chips[0][3]}"
    print(f"f{i:02d} t={t:.2f} topRow={top} n={n} pill1695={pr} chip1695={cr} chips2D={chips} {note}")
