import subprocess, numpy as np, json, os
from PIL import Image
base="/home/hatch/workspace/pico-mac"
out="/home/hatch/workspace/hackathon-ideation/pico-space-program/council-loops/loop-13/scratch-innovation"
# Part A: strip region at 1 fps, count text rows per sampled second
os.makedirs(os.path.join(out,"strip1fps"), exist_ok=True)
subprocess.run(["ffmpeg","-v","error","-y","-i",os.path.join(base,"b21-glide.mp4"),
  "-vf","fps=1,crop=1640:260:280:1170","-q:v","5",
  os.path.join(out,"strip1fps","s%03d.png")], check=True)
def count_rows(path):
    im=np.array(Image.open(path).convert("RGB")).astype(int)
    lum=im.mean(axis=2)
    ink=lum<130
    counts=ink.sum(axis=1)
    # text bands: contiguous rows with count>15, in the strip area (exclude header red? header is red text, lum<130 may miss it; count ink rows)
    groups=[]; s=None
    for i,c in enumerate(counts):
        if c>15 and s is None: s=i
        elif c<=15 and s is not None:
            groups.append((s,i-1)); s=None
    if s is not None: groups.append((s,len(counts)-1))
    # merge bands <6px apart (glyph parts), drop 1-2px noise
    merged=[]
    for g in groups:
        if g[1]-g[0]+1<3: continue
        if merged and g[0]-merged[-1][1]<=6: merged[-1]=(merged[-1][0],g[1])
        else: merged.append(g)
    return merged
files=sorted(os.listdir(os.path.join(out,"strip1fps")))
print("second: n_text_bands (incl header)  bands")
prev=None
for f in files:
    sec=int(f[1:4])-1
    bands=count_rows(os.path.join(out,"strip1fps",f))
    # header is the top band (~y30-40 in crop coords); rows below it
    print(f"t={sec:2d}s bands={len(bands)} {bands}")
