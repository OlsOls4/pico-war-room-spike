import numpy as np
from PIL import Image
from scipy import ndimage
import os

D = os.path.expanduser('~/workspace/pico-mac')
def load(n): return np.asarray(Image.open(f'{D}/{n}').convert('RGB')).astype(np.int16)

def paper_comps(a, y0, y1, x0=0, x1=2160, min_area=50):
    """connected components of paper (bright, low saturation) in a band; returns (x0,x1,y0,y1,area)"""
    sub = a[y0:y1, x0:x1]
    R,G,B = sub[:,:,0], sub[:,:,1], sub[:,:,2]
    mask = (R>200)&(G>200)&(B>180)
    lab, n = ndimage.label(mask)
    out=[]
    for i in range(1, n+1):
        ys, xs = np.where(lab==i)
        if len(xs) < min_area: continue
        out.append((int(xs.min()+x0), int(xs.max()+x0), int(ys.min()+y0), int(ys.max()+y0), len(xs)))
    return sorted(out)

for n in ['b20-mid.png','b20-done.png']:
    a = load(n)
    print(f'===== {n} =====')
    # nodes band: y1700-1900 (discs hang below the line)
    print(' paper comps y1700-1900 (nodes + ticks + mirrors):')
    for c in paper_comps(a, 1700, 1900, min_area=100):
        print(f'   x{c[0]}-{c[1]} y{c[2]}-{c[3]} w{c[1]-c[0]+1} h{c[3]-c[2]+1} area{c[4]}')
    # closing stack band y1800-2100
    print(' paper comps y1800-2100 (closing stack + verify):')
    for c in paper_comps(a, 1800, 2100, min_area=100):
        print(f'   x{c[0]}-{c[1]} y{c[2]}-{c[3]} w{c[1]-c[0]+1} h{c[3]-c[2]+1} area{c[4]}')
    # pill band y1650-1740: find the pill (paper run near the line, not the line itself)
    print(' paper comps y1650-1740 (pill + chip zone):')
    for c in paper_comps(a, 1650, 1740, min_area=100):
        print(f'   x{c[0]}-{c[1]} y{c[2]}-{c[3]} w{c[1]-c[0]+1} h{c[3]-c[2]+1} area{c[4]}')
