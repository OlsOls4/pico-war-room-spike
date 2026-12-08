import numpy as np
from PIL import Image
import os

D = os.path.expanduser('~/workspace/pico-mac')
def load(n): return np.asarray(Image.open(f'{D}/{n}').convert('RGB')).astype(np.int16)

# probe geometries: panel x-range + line y
for n in ['b20-probe1.png','b20-probe2.png','b20-probe3.png','b20-probe-reboot.png','b20f1-mid.png','b20-probe-fresh.png']:
    a = load(n)
    R,G,B = a[:,:,0], a[:,:,1], a[:,:,2]
    bright = (R>200)&(G>200)&(B>200)
    # line: row with most bright px in y1000-1800
    counts = bright[1000:1800,:].sum(axis=1)
    y = int(counts.argmax()+1000)
    # panel: top white region rows 0-700: find x-range of bright panel (the control window)
    # use row 100: bright runs
    row = bright[100,:]
    xs = np.where(row)[0]
    print(f'{n}: brightest line row y={y} (bright px={counts.max()}); row100 bright x-range: {xs.min() if len(xs) else None}-{xs.max() if len(xs) else None}')
    # panel bottom edge: for x=1100, topmost dark-to-light? Instead: panel is the big white rect at top; find its bottom row by scanning column x=1100 from top for first non-bright run
    col = bright[:,1100]
    # find longest bright run starting near top
    runs=[]; inr=False
    for i,v in enumerate(col):
        if v and not inr: s=i; inr=True
        elif not v and inr: runs.append((s,i-1)); inr=False
    runs=[r for r in runs if r[1]-r[0]>50]
    print(f'   col x1100 long bright runs: {runs[:4]}')
