import numpy as np, glob, json
from PIL import Image

files = sorted(glob.glob("/home/hatch/workspace/hackathon-ideation/pico-space-program/council-loops/loop-12/scratch/clip20/f_*.jpg"))
print("frames:", len(files))
# frame 0 check: line lum + wash
def frame_stats(path):
    a = np.asarray(Image.open(path).convert('RGB')).astype(int)
    L = 0.299*a[:,:,0]+0.587*a[:,:,1]+0.114*a[:,:,2]
    rg = a[:,:,0]-a[:,:,1]
    return a, L, rg

for idx in (0, 1, 2, 3, 10):
    a, L, rg = frame_stats(files[idx])
    print(f"f{idx}: line y1687 lum mean {L[1687,150:2100].mean():.1f} max {L[1687,150:2100].max():.0f}; wash y1675 R-G mean {rg[1675,600:1700].mean():.1f}")

# track pill paper + red chip in band y1660-1720, x100-2150
track = []
prev = None
dups = 0
for i, f in enumerate(files):
    a = np.asarray(Image.open(f).convert('RGB')).astype(int)
    if prev is not None and np.array_equal(a, prev):
        dups += 1
    prev = a
    band = a[1660:1721, :]
    paper = band.min(axis=2) > 200
    red = (band[:,:,0]>150)&(band[:,:,0]-band[:,:,1]>50)
    # pill paper: largest paper run in the band excluding tick pills (small) - take paper comps
    from scipy import ndimage
    lab, n = ndimage.label(paper)
    pill = None
    for j in range(1, n+1):
        ys, xs = np.where(lab==j)
        if len(xs) < 300: continue
        # pill is near the line (y1682-1706 -> band rows 22-46)
        if ys.min() < 50 and ys.max() > 20:
            pill = (xs.min(), xs.max(), ys.min()+1660, ys.max()+1660, len(xs))
    lab2, n2 = ndimage.label(red)
    chips = []
    for j in range(1, n2+1):
        ys, xs = np.where(lab2==j)
        if len(xs) < 150: continue
        if ys.min() < 50:
            chips.append((xs.min(), xs.max(), ys.min()+1660, ys.max()+1660, len(xs)))
    track.append({"f": i, "pill": pill, "chips": chips})

print("exact-duplicate consecutive frames:", dups, f"of {len(files)-1}")
# pill centre track
centres = []
for t in track:
    if t["pill"]:
        centres.append((t["f"], (t["pill"][0]+t["pill"][1])/2))
    else:
        centres.append((t["f"], None))
# find max step between consecutive non-None centres
steps = []
for (f1,c1),(f2,c2) in zip(centres, centres[1:]):
    if c1 is not None and c2 is not None:
        steps.append((f2, c2-c1))
big = sorted(steps, key=lambda s: -abs(s[1]))[:10]
print("largest pill-centre steps (frame, dx):", big)
# monotonicity of the two glides: print pill centre every 10 frames
print("pill centre every 10 frames:", [(f, None if c is None else round(c)) for f,c in centres[::10]])
# chip side relative to pill: for frames with both, chip centre - pill centre
print("\nchip side flips (chip centre - pill centre sign changes):")
prev_side = None
for t in track:
    if not t["pill"] or not t["chips"]: continue
    pc = (t["pill"][0]+t["pill"][1])/2
    # take the largest red comp as the chip
    ch = max(t["chips"], key=lambda c: c[4])
    cc = (ch[0]+ch[1])/2
    side = "R" if cc > pc else "L"
    if prev_side is not None and side != prev_side[0]:
        print(f"  flip between f{prev_side[1]} and f{t['f']}: chip centre {prev_side[2]:.0f} -> {cc:.0f}, pill centre {prev_side[3]:.0f} -> {pc:.0f}")
    prev_side = (side, t["f"], cc, pc)
# detail around the flip windows: print pill/chip centres for f160-175 and f350-365
for lo, hi in [(160,175),(350,365)]:
    print(f"\nframes {lo}-{hi}:")
    for t in track[lo:hi+1]:
        if not t["pill"]:
            print(f"  f{t['f']}: no pill"); continue
        pc = (t["pill"][0]+t["pill"][1])/2
        chs = [(round((c[0]+c[1])/2), c[0], c[1], c[4]) for c in t["chips"]]
        print(f"  f{t['f']}: pill x{t['pill'][0]}-{t['pill'][1]} c={pc:.0f} chips(center,x0,x1,n)={chs}")
with open("/home/hatch/workspace/hackathon-ideation/pico-space-program/council-loops/loop-12/scratch/clip20-track.json","w") as fh:
    json.dump(track, fh)
print("\ntrack saved")
