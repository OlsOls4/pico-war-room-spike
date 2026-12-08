import numpy as np
from PIL import Image
from scipy import ndimage

def load(p):
    return np.asarray(Image.open(p).convert('RGB')).astype(int)

def lum(a):
    return 0.299*a[:,:,0]+0.587*a[:,:,1]+0.114*a[:,:,2]

def wcag(c1, c2):
    def L(c):
        c = np.asarray(c, float)/255.0
        c = np.where(c <= 0.03928, c/12.92, ((c+0.055)/1.055)**2.4)
        return 0.2126*c[0]+0.7152*c[1]+0.0722*c[2]
    l1, l2 = L(c1), L(c2)
    hi, lo = max(l1,l2), min(l1,l2)
    return (hi+0.05)/(lo+0.05)

def comps(mask, min_area=3):
    lab, n = ndimage.label(mask)
    out = []
    for i in range(1, n+1):
        ys, xs = np.where(lab==i)
        if len(xs) < min_area: continue
        out.append((xs.min(), xs.max(), ys.min(), ys.max(), len(xs)))
    return out

def paper_regions(a, y0, y1, x0=0, x1=2160, thresh=180):
    sub = a[y0:y1, x0:x1]
    m = sub.min(axis=2) > thresh
    lab, n = ndimage.label(m)
    regs = []
    for i in range(1, n+1):
        ys, xs = np.where(lab==i)
        if len(xs) < 200: continue
        regs.append((xs.min()+x0, xs.max()+x0, ys.min()+y0, ys.max()+y0, len(xs)))
    return sorted(regs)

def glyph_stats(a, x0, x1, y0, y1, label):
    """Dark text glyphs inside a paper box: pixels far from paper median."""
    box = a[y0:y1+1, x0:x1+1]
    bg = np.median(box.reshape(-1,3), axis=0)
    dist = np.abs(box - bg).max(axis=2)
    text = dist > 40
    cs = comps(text, min_area=2)
    # glyph heights: component heights, excluding very wide bars (rules) > 30px wide
    heights = [c[3]-c[2]+1 for c in cs if (c[1]-c[0]+1) <= 30 and (c[3]-c[2]+1) >= 2]
    core = box[text & (dist > 80)] if (text & (dist>80)).any() else box[text]
    txt_med = np.median(core, axis=0) if len(core) else bg
    ratio = wcag(txt_med, bg)
    print(f"  {label}: box x{x0}-{x1} y{y0}-{y1} bg={bg.astype(int)} txt_med={txt_med.astype(int)} contrast={ratio:.2f}:1 glyph_heights={sorted(heights)} ncomp={len(cs)}")
    return heights, ratio

for name, path in [("B20-mid","/home/hatch/workspace/pico-mac/b20-mid.png"),
                   ("B20-done","/home/hatch/workspace/pico-mac/b20-done.png"),
                   ("B19-mid","/home/hatch/workspace/pico-mac/b19-mid.png"),
                   ("B19-done","/home/hatch/workspace/pico-mac/b19-done.png")]:
    a = load(path)
    print(f"===== {name} {a.shape} =====")
    # line
    L = lum(a)
    row = L[1687, :]
    bright = np.where(row > 180)[0]
    print(f"  line y1687: lum>180 runs x {bright.min()}-{bright.max()} count {len(bright)}")
    # wash rows
    rg = a[:,:,0]-a[:,:,1]
    for y in (1670,1680,1700,1710):
        prof = rg[y, 150:2100]
        d = np.abs(np.diff(prof))
        steps = np.where(d>10)[0]+150
        print(f"  wash y{y}: mean R-G {prof.mean():.1f} max|d| {d.max()} steps>10: {len(steps)} at x {steps[:20].tolist()}")
    # FAULT red px
    red = (a[:,:,0]>150)&(a[:,:,0]-a[:,:,1]>50)&(a[:,:,0]-a[:,:,2]>40)
    sub = red[1700:1900, 900:1400]
    cs = comps(sub, min_area=2)
    print(f"  FAULT region x900-1400 y1700-1900: red px {sub.sum()} comps {[(c[0]+900,c[1]+900,c[2]+1700,c[3]+1700,c[4]) for c in cs]}")
    # paper regions below line
    regs = paper_regions(a, 1700, 2158, thresh=180)
    print(f"  paper regions (min>180, y1700-2158): {[(r[0],r[1],r[2],r[3],r[4]) for r in regs]}")
    # strip: white px min>240 whole frame
    white = (a.min(axis=2)>240)
    print(f"  white px min>240 whole frame: {white.sum()}")
