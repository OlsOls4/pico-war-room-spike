import numpy as np
from PIL import Image
import os

D = os.path.expanduser('~/workspace/pico-mac')
def load(n): return np.asarray(Image.open(f'{D}/{n}').convert('RGB')).astype(np.int16)

def glyph_rows(a, x0,x1,y0,y1, name):
    """ink glyph row span: dark pixels (all channels <120) inside bbox"""
    sub = a[y0:y1, x0:x1]
    ink = (sub[:,:,0]<120)&(sub[:,:,1]<120)&(sub[:,:,2]<120)
    ys = np.where(ink.any(axis=1))[0]
    xs = np.where(ink.any(axis=0))[0]
    if len(ys):
        print(f'  {name}: ink rows {ys.min()+y0}-{ys.max()+y0} h={ys.max()-ys.min()+1} | ink cols {xs.min()+x0}-{xs.max()+x0} w={xs.max()-xs.min()+1} | ink px {ink.sum()}')
    else:
        print(f'  {name}: no ink')

a = load('b20-mid.png')
print('== b20-mid glyph heights (ink) ==')
glyph_rows(a, 565,646,1682,1707, 'pill 03:14:16')
glyph_rows(a, 513,578,1753,1774, 'node pay-gw')
glyph_rows(a, 507,584,1820,1840, 'node checkout')
glyph_rows(a, 910,989,1753,1774, 'node inventory')
glyph_rows(a, 203,238,1708,1726, 'tick 03:12')
glyph_rows(a, 1959,2012,1708,1725, 'tick 03:21:30')
glyph_rows(a, 367,668,1957,2016, 'mid mirror #2')
glyph_rows(a, 1620,1765,1961,2011, 'mid mirror #3')
# red glyph height for chip CONFIRMING (white glyphs on red): white px inside chip bbox
sub = a[1682:1707, 650:741]
white = (sub[:,:,0]>220)&(sub[:,:,1]>220)&(sub[:,:,2]>220)
ys = np.where(white.any(axis=1))[0]
print(f'  chip CONFIRMING white-glyph rows: {ys.min()+1682}-{ys.max()+1682} h={ys.max()-ys.min()+1} px={white.sum()}')

a = load('b20-done.png')
print('== b20-done glyph heights (ink) ==')
glyph_rows(a, 2028,2094,1682,1707, 'pill 03:21:30 (rest)')
glyph_rows(a, 276,482,1814,1867, 'closing #1')
glyph_rows(a, 915,1292,1865,1900, 'closing #2 (top part)')
glyph_rows(a, 1603,1855,1850,1899, 'closing #3')
glyph_rows(a, 1657,1801,1949,1997, 'closing #3 lower / verify?')
# FIX VERIFIED pill: find green pill bbox via green px
sub = a[1750:2000, 0:2160]
green = (sub[:,:,1]>120)&(sub[:,:,0]<110)&((sub[:,:,1]-sub[:,:,0])>40)
ys,xs = np.where(green)
if len(xs):
    print(f'  FIX VERIFIED green bbox x{xs.min()}-{xs.max()} y{ys.min()+1750}-{ys.max()+1750}')
    glyph_rows(a, int(xs.min()), int(xs.max())+1, int(ys.min())+1750, int(ys.max())+1751, 'FIX VERIFIED pill ink')
# closing mirror live heights (paper comps from measure4): #1 206x53, #2 377x50 (partial), #3 252x49
# model check: 0.087m at z -2.4 -> px? harness: sy = 1170 - atan2(y-1.395, -z)*30.92 ; height px = 0.087m in y at z
# compute model heights for the closing mirrors from their placements
print('== closing-mirror model (0.087m) vs live ==')
import math
def proj_y(y, z):
    return 1170 - math.degrees(math.atan2(y-1.395, -z))*30.92
# #1 at (-1.20, 0.38, -2.4, 0.7): centre y 0.38, height 0.087 -> top 0.38+0.0435, bottom 0.38-0.0435
for name, cy, z in [('#1', 0.38, -2.4), ('#2/#3', 0.20, -2.6)]:
    top = proj_y(cy+0.0435, z); bot = proj_y(cy-0.0435, z)
    print(f'  {name} z{z}: model top {top:.1f} bottom {bot:.1f} height {bot-top:.1f} px')
    # old model 0.065m
    top2 = proj_y(cy+0.0325, z); bot2 = proj_y(cy-0.0325, z)
    print(f'    old 0.065m: height {bot2-top2:.1f} px')
