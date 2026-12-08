import numpy as np, glob, json
from PIL import Image
from scipy import ndimage

files = sorted(glob.glob("/home/hatch/workspace/hackathon-ideation/pico-space-program/council-loops/loop-12/scratch/clip20/f_*.jpg"))
print("frames:", len(files))
track = []
for i, f in enumerate(files):
    a = np.asarray(Image.open(f).convert('RGB')).astype(int)
    # pill paper: sub-band below the line, above the ticks (ticks start y1708)
    sub = a[1693:1708, 100:2150]
    paper = sub.min(axis=2) > 200
    lab, n = ndimage.label(paper)
    pill = None
    for j in range(1, n+1):
        ys, xs = np.where(lab==j)
        if len(xs) < 200: continue
        pill = (int(xs.min()+100), int(xs.max()+100), int(ys.min()+1693), int(ys.max()+1693), int(len(xs)))
    # chip: strict red (wash R-G max ~77) in band y1670-1712
    band = a[1670:1713, 100:2150]
    red = (band[:,:,0]>180)&(band[:,:,0]-band[:,:,1]>90)
    lab2, n2 = ndimage.label(red)
    chips = []
    for j in range(1, n2+1):
        ys, xs = np.where(lab2==j)
        if len(xs) < 100: continue
        chips.append((int(xs.min()+100), int(xs.max()+100), int(ys.min()+1670), int(ys.max()+1670), int(len(xs))))
    track.append({"f": i, "pill": pill, "chips": chips})

# pill centre track + largest steps
centres = [(t["f"], None if not t["pill"] else (t["pill"][0]+t["pill"][1])/2) for t in track]
steps = [(f2, c2-c1) for (f1,c1),(f2,c2) in zip(centres, centres[1:]) if c1 is not None and c2 is not None]
big = sorted(steps, key=lambda s: -abs(s[1]))[:8]
print("largest pill-centre steps (frame, dx):", [(f, round(d,1)) for f,d in big])
print("pill centre every 20 frames:", [(f, None if c is None else round(c)) for f,c in centres[::20]])
missing = [f for f,c in centres if c is None]
print("frames with no pill detected:", len(missing), missing[:20])

# chip side flips: largest red comp vs pill centre
prev = None
print("\nchip side flips:")
for t in track:
    if not t["pill"] or not t["chips"]: continue
    pc = (t["pill"][0]+t["pill"][1])/2
    ch = max(t["chips"], key=lambda c: c[4])
    cc = (ch[0]+ch[1])/2
    side = "R" if cc > pc else "L"
    if prev is not None and side != prev[0]:
        print(f"  flip f{prev[1]}->{t['f']}: chip {prev[2]:.0f}->{cc:.0f} (dx {cc-prev[2]:+.0f}), pill {prev[3]:.0f}->{pc:.0f}")
    prev = (side, t["f"], cc, pc)

# detail windows: fast glide flip zone and re-target flip zone
# find frames where chip offset changes sign: print all (pill_c, chip_c, offset) for f150-180 and f350-370
for lo, hi in [(150,180),(350,370)]:
    print(f"\nframes {lo}-{hi} (pill_c, chip_c, offset, chip_x0-x1):")
    for t in track[lo:hi+1]:
        if not t["pill"]:
            print(f"  f{t['f']}: no pill, chips={[( (c[0]+c[1])//2, c[0], c[1]) for c in t['chips']]}")
            continue
        pc = (t["pill"][0]+t["pill"][1])/2
        if t["chips"]:
            ch = max(t["chips"], key=lambda c: c[4])
            cc = (ch[0]+ch[1])/2
            print(f"  f{t['f']}: pill_c={pc:.0f} chip_c={cc:.0f} off={cc-pc:+.0f} chip_x{ch[0]}-{ch[1]}")
        else:
            print(f"  f{t['f']}: pill_c={pc:.0f} no chip")
with open("/home/hatch/workspace/hackathon-ideation/pico-space-program/council-loops/loop-12/scratch/clip20-track.json","w") as fh:
    json.dump(track, fh)
print("track saved")
