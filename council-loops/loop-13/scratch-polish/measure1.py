import numpy as np, json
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
        out.append((int(xs.min()), int(xs.max()), int(ys.min()), int(ys.max()), int(len(xs))))
    return out
def paper_regions(a, y0, y1, x0=0, x1=2160, thresh=180, min_area=200):
    sub = a[y0:y1, x0:x1]
    m = sub.min(axis=2) > thresh
    lab, n = ndimage.label(m)
    regs = []
    for i in range(1, n+1):
        ys, xs = np.where(lab==i)
        if len(xs) < min_area: continue
        regs.append((int(xs.min()+x0), int(xs.max()+x0), int(ys.min()+y0), int(ys.max()+y0), int(len(xs))))
    return sorted(regs)

for name, path in [("B21-mid","/home/hatch/workspace/pico-mac/b21-mid.png"),
                   ("B21-done","/home/hatch/workspace/pico-mac/b21-done.png"),
                   ("B20-mid","/home/hatch/workspace/pico-mac/b20-mid.png"),
                   ("B20-done","/home/hatch/workspace/pico-mac/b20-done.png")]:
    a = load(path)
    print(f"===== {name} {a.shape} =====")
    L = lum(a)
    # line: scan rows y1670-1700 for longest lum>180 run in x100-2100
    best = None
    for y in range(1670, 1701):
        row = L[y, 100:2100]
        b = np.where(row > 180)[0]
        if len(b):
            # longest consecutive run
            runs=[]; s=b[0]; p=b[0]
            for v in b[1:]:
                if v==p+1: p=v
                else: runs.append((s,p)); s=v; p=v
            runs.append((s,p))
            r = max(runs, key=lambda t: t[1]-t[0])
            if best is None or (r[1]-r[0]) > (best[1]-best[0]):
                best = (y, r[0]+100, r[1]+100, len(b))
    print(f"  LINE brightest row: y{best[0]} longest lum>180 run x{best[1]}-{best[2]} total>180 {best[3]}")
    # wash rows R-G
    rg = a[:,:,0]-a[:,:,1]
    for y in (1665,1675,1685,1695,1705,1710):
        prof = rg[y, 150:2100]
        d = np.abs(np.diff(prof.astype(float)))
        steps = (np.where(d>10)[0]+150).tolist()
        print(f"  wash y{y}: meanR-G {prof.mean():.1f} max|d| {d.max():.0f} p95|d| {np.percentile(d,95):.1f} steps>10 {len(steps)} at {steps[:20]}")
    # FAULT: region x1000-1300 y1750-1850, three methods
    reg = a[1750:1850, 1000:1300]
    m1 = (reg[:,:,0]>150)&(reg[:,:,0]-reg[:,:,1]>50)&(reg[:,:,0]-reg[:,:,2]>40)
    m2 = (reg[:,:,0]>150)&(reg[:,:,1]<90)&(reg[:,:,2]<90)
    m3 = (reg[:,:,0]>150)&(reg[:,:,1]<110)&(reg[:,:,2]<110)
    for lab_, m in [("L11",m1),("strict90",m2),("strict110",m3)]:
        cs = comps(m, min_area=2)
        print(f"  FAULT {lab_}: {int(m.sum())} px comps {[(c[0]+1000,c[1]+1000,c[2]+1750,c[3]+1750,c[4]) for c in cs]}")
    # FAULT contrast: median red text vs local wood bg (annulus around bbox)
    cs1 = comps(m1, min_area=2)
    if cs1:
        x0 = min(c[0] for c in cs1)+1000; x1 = max(c[1] for c in cs1)+1000
        y0 = min(c[2] for c in cs1)+1750; y1 = max(c[3] for c in cs1)+1750
        txt = a[y0:y1+1, x0:x1+1][m1[y0-1750:y1-1750+1, x0-1000:x1-1000+1]]
        bg = a[max(0,y0-25):y0-5, x0-10:x1+11].reshape(-1,3)
        bg2 = a[y1+6:y1+26, x0-10:x1+11].reshape(-1,3)
        bgm = np.median(np.vstack([bg,bg2]), axis=0)
        print(f"  FAULT bbox x{x0}-{x1} y{y0}-{y1} glyph_h {y1-y0+1} txt_med {np.median(txt,axis=0).astype(int)} bg_med {bgm.astype(int)} contrast {wcag(np.median(txt,axis=0), bgm):.2f}:1")
    # disc: grey masks in whole frame + inside wash rows
    mx = a.max(axis=2); mn = a.min(axis=2)
    grey_strict = ((mx-mn)<12)&(L>70)&(L<170)
    grey_broad = ((mx-mn)<20)&(L>60)&(L<180)
    for lab_, g in [("strict",grey_strict),("broad",grey_broad)]:
        sub = g[1600:1700, 1000:1200]
        cs = comps(g[1550:1720, 1000:1200], min_area=20)
        print(f"  DISC {lab_}: wash-rows y1666-1799 x1000-1200 grey {int(g[1666:1800,1000:1200].sum())}; comps y1550-1720 x1000-1200 {[(c[0]+1000,c[1]+1000,c[2]+1550,c[3]+1550,c[4]) for c in cs]}")
    # strip box white px
    box = a[1703:1721, 1053:1138]
    print(f"  STRIP box x1053-1137 y1703-1720 white min>240: {int((box.min(axis=2)>240).sum())} of {box.size//3}")
    # paper regions below line
    regs = paper_regions(a, 1700, 2158, thresh=180)
    print(f"  paper>180 y1700-2158: {regs}")
    regs150 = paper_regions(a, 1700, 2158, thresh=150, min_area=500)
    print(f"  paper>150 y1700-2158: {regs150}")
    # pill/chip assembly: band y1660-1730
    band = a[1660:1731, 100:2150]
    red = (band[:,:,0]>180)&(band[:,:,0]-band[:,:,1]>90)
    cs = comps(red, min_area=50)
    print(f"  RED comps band y1660-1730: {[(c[0]+100,c[1]+100,c[2]+1660,c[3]+1660,c[4]) for c in cs]}")
    pap = band.min(axis=2)>200
    cs2 = comps(pap, min_area=200)
    print(f"  PAPER comps band y1660-1730: {[(c[0]+100,c[1]+100,c[2]+1660,c[3]+1660,c[4]) for c in cs2]}")
