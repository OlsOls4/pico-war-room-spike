import numpy as np
from PIL import Image
import glob, os, json

CLIP = os.path.expanduser('~/workspace/hackathon-ideation/pico-space-program/council-loops/loop-12/scratch/clip')
files = sorted(glob.glob(CLIP + '/f*.jpg'))
FPS = 873/44.385278
BAND = list(range(122,125))+list(range(131,147))  # pill/chip rows, excluding line rows 125-130

def runs(mask_row):
    out=[]; inr=False
    for i,v in enumerate(mask_row):
        if v and not inr: s=i; inr=True
        elif not v and inr: out.append((s,i-1)); inr=False
    if inr: out.append((s,len(mask_row)-1))
    return out

track=[]
for i,f in enumerate(files):
    a = np.asarray(Image.open(f).convert('RGB')).astype(np.int16)
    R,G,B = a[:,:,0], a[:,:,1], a[:,:,2]
    paper = (R>200)&(G>200)&(B>175)
    red = (R>150)&((R-G)>60)&((R-B)>40)
    pa = paper[BAND,:].any(axis=0)
    ra = red[BAND,:].any(axis=0)
    pr = [r for r in runs(pa) if r[1]-r[0] >= 25]
    rr = [r for r in runs(ra) if r[1]-r[0] >= 15]
    # pill: paper run nearest the chip / widest in 200..2100; chip: red run
    pill = None
    for r in pr:
        if 150 < r[0] < 2100:
            pill = r  # take the LAST such run (rightmost) -- pill is near chip; refine below
    chip = None
    for r in rr:
        if 150 < r[0] < 2100:
            chip = r
    # if multiple paper runs, pick the one closest to the chip centre
    if chip and len([r for r in pr if 150 < r[0] < 2100]) > 1:
        cc = (chip[0]+chip[1])/2
        cands = [r for r in pr if 150 < r[0] < 2100]
        pill = min(cands, key=lambda r: abs((r[0]+r[1])/2 - cc))
    off = None
    if pill and chip:
        off = (chip[0]+chip[1])/2 - (pill[0]+pill[1])/2
    track.append({'f': i+1, 't': round((i+1)/FPS,2), 'pill': pill, 'chip': chip, 'off': None if off is None else round(off,1)})

json.dump(track, open(CLIP + '/track.json','w'))
# sign changes (dedupe consecutive duplicates: only report when offset crosses zero between DISTINCT chip states)
prev=None; prevf=None
print('--- chip-offset sign changes (whole clip) ---')
for d in track:
    o=d['off']
    if o is None: continue
    if prev is not None and (o>0)!=(prev>0):
        print(f"sign change between f{prevf} (off {prev}) and f{d['f']} (off {o}) t={d['t']}")
    prev=o; prevf=d['f']
# print offset series around each sign change +-12 frames
print('--- offset series f160..f210 ---')
for d in track:
    if 160<=d['f']<=210:
        print(d)
