import numpy as np, glob
from PIL import Image
from scipy import ndimage

S='/home/hatch/workspace/hackathon-ideation/pico-space-program/council-loops/loop-12/scratch-spatial'

def track(path):
    a=np.asarray(Image.open(path).convert('RGB')).astype(np.int16)
    R,G,B=a[:,:,0],a[:,:,1],a[:,:,2]
    bright=(R>200)&(G>200)&(B>200)
    red=(R>150)&(G<110)&(B<110)
    # pill: bright in band y1692-1706, close horizontally to bridge digit gaps
    band=bright[1692:1707,:]
    closed=ndimage.binary_closing(band, structure=np.ones((3,7)))
    lab,n=ndimage.label(closed)
    objs=ndimage.find_objects(lab)
    pill=None
    for o in objs:
        if o is None: continue
        w=o[1].stop-o[1].start; h=o[0].stop-o[0].start
        if 40<=w<=160 and h>=8:
            pill=(int(o[1].start),int(o[1].stop-1))
    # chip: 2D red label in y1680-1712
    lab2,n2=ndimage.label(red[1680:1712,:])
    objs2=ndimage.find_objects(lab2)
    chip=None
    for o in objs2:
        if o is None: continue
        w=o[1].stop-o[1].start; h=o[0].stop-o[0].start
        if w>20 and h>5:
            chip=(int(o[1].start),int(o[1].stop-1),1680+int(o[0].start),1680+int(o[0].stop-1))
    return pill, chip

def report(files, t0, dt, label):
    print(f"== {label} ==")
    prev=None
    for i,f in enumerate(files):
        t=t0+i*dt
        pill,chip=track(f)
        s=f"t={t:5.2f}"
        if pill and chip:
            pc=(pill[0]+pill[1])/2; cc=(chip[0]+chip[1])/2
            side='L' if cc<pc else ('R' if cc>pc else 'C')
            # overlap: chip straddling pill?
            overlap = 'STRADDLE' if (chip[0]<pc<chip[1]) else ''
            s+=f" pill={pill[0]}-{pill[1]} c={pc:.0f} chip={chip[0]}-{chip[1]} c={cc:.0f} {side} gap={abs(cc-pc):.0f} {overlap}"
            if prev is not None:
                s+=f" dChip={cc-prev:+.0f}"
            prev=cc
        elif chip:
            cc=(chip[0]+chip[1])/2
            s+=f" pill=? chip={chip[0]}-{chip[1]} c={cc:.0f}"
            if prev is not None: s+=f" dChip={cc-prev:+.0f}"
            prev=cc
        else:
            s+=f" pill={pill} chip=None"
        print(s)

report(sorted(glob.glob(S+'/flip/f*.jpg')), 8.0, 0.05, 'FLIP WINDOW t=8.0-10.5 @20fps')
report(sorted(glob.glob(S+'/retarget/f*.jpg')), 18.0, 0.05, 'RE-TARGET t=18.0-26.0 @20fps')
