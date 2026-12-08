import numpy as np
from PIL import Image
from scipy import ndimage
import os

D = os.path.expanduser('~/workspace/pico-mac')
def load(n): return np.asarray(Image.open(f'{D}/{n}').convert('RGB')).astype(np.int16)

def glyph_heights(a, x0,x1,y0,y1, name):
    sub = a[y0:y1, x0:x1]
    ink = (sub[:,:,0]<120)&(sub[:,:,1]<120)&(sub[:,:,2]<120)
    lab, n = ndimage.label(ink)
    hs=[]
    for i in range(1, n+1):
        ys, xs = np.where(lab==i)
        h = ys.max()-ys.min()+1; w = xs.max()-xs.min()+1
        if 3<=h<=16 and 2<=w<=14 and len(xs)>=4:
            hs.append(h)
    if hs:
        hs = sorted(hs)
        print(f'  {name}: glyph-like comps n={len(hs)} heights={hs} median={float(np.median(hs)):.1f}')
    else:
        print(f'  {name}: no glyph-like comps')

a = load('b20-mid.png')
print('== b20-mid glyph heights (ink components) ==')
glyph_heights(a, 565,646,1682,1707, 'pill 03:14:16')
glyph_heights(a, 513,578,1753,1774, 'node pay-gw')
glyph_heights(a, 507,584,1820,1840, 'node checkout')
glyph_heights(a, 910,989,1753,1774, 'node inventory')
glyph_heights(a, 1754,1798,1747,1765, 'node auth')
glyph_heights(a, 203,238,1708,1726, 'tick 03:12')
glyph_heights(a, 1959,2012,1708,1725, 'tick 03:21:30')
# chip CONFIRMING white glyphs on red
sub = a[1682:1707, 650:741]
white = (sub[:,:,0]>220)&(sub[:,:,1]>220)&(sub[:,:,2]>220)
lab, n = ndimage.label(white)
hs=[]
for i in range(1, n+1):
    ys, xs = np.where(lab==i)
    h = ys.max()-ys.min()+1; w = xs.max()-xs.min()+1
    if 3<=h<=16 and 2<=w<=14 and len(xs)>=4: hs.append(h)
print(f'  chip CONFIRMING white glyphs: n={len(hs)} heights={sorted(hs)} median={float(np.median(hs)) if hs else 0:.1f}')
# FAULT red glyphs: red px comps in FAULT window
sub = a[1775:1800, 1130:1185]
red = (sub[:,:,0]>150)&((sub[:,:,0]-sub[:,:,1])>60)
lab, n = ndimage.label(red)
hs=[]
for i in range(1, n+1):
    ys, xs = np.where(lab==i)
    h = ys.max()-ys.min()+1; w = xs.max()-xs.min()+1
    if 3<=h<=20 and 2<=w<=20 and len(xs)>=4: hs.append((h,len(xs)))
print(f'  FAULT red-glyph comps (h,px): {hs}')
# mid mirrors: title glyphs (top line of card)
glyph_heights(a, 367,668,1957,1985, 'mid #2 title zone')
glyph_heights(a, 1620,1765,1961,1985, 'mid #3 title zone')

a = load('b20-done.png')
print('== b20-done glyph heights ==')
glyph_heights(a, 2028,2094,1682,1707, 'pill 03:21:30')
glyph_heights(a, 276,482,1814,1845, 'closing #1 title zone')
glyph_heights(a, 276,482,1845,1867, 'closing #1 share zone')
glyph_heights(a, 915,1292,1865,1890, 'closing #2 title zone')
glyph_heights(a, 1603,1855,1850,1875, 'closing #3 title zone')
# B19 comparison: node + pill glyph heights
a = load('b19-mid.png')
print('== b19-mid glyph heights (comparison) ==')
glyph_heights(a, 500,700,1680,1710, 'b19 pill zone (approx)')
