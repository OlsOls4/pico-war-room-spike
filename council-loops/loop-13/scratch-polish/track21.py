"""Loop 13 Polish judge — MY OWN clip tracker for b21-glide.mp4.
Full frames (f_0001.jpg = frame index 0). Shared offset definition:
pill centre = dark time-text centroid inside the pill paper run (else run centre);
chip centre = median x of strict-red chip pixels; offset = chip - pill.
Settled ~+/-85 px; intermediate |offset| < 50 px.
Cross-check: pill centre also by paper-run centre (method B).
"""
import glob, json
import numpy as np
from PIL import Image

files = sorted(glob.glob("/home/hatch/workspace/hackathon-ideation/pico-space-program/council-loops/loop-13/scratch-polish/clip21/f_*.jpg"))
print(f"{len(files)} frames")

def chip_cx(im):
    red = (im[:, :, 0] > 180) & (im[:, :, 1] < 100) & (im[:, :, 2] < 80)
    sub = red[1660:1711, :]
    ys, xs = np.where(sub)
    if len(xs) < 50:
        return None
    return float(np.median(xs)), int(len(xs))

def pill_x(im):
    dark = (im[:, :, 0] < 110) & (im[:, :, 1] < 110) & (im[:, :, 2] < 110)
    paper = (im[:, :, 0] > 200) & (im[:, :, 1] > 195) & (im[:, :, 2] > 185)
    below = paper[1692:1706, :]
    colcount = below.sum(axis=0)
    cols = np.where(colcount >= 8)[0]
    if len(cols) == 0:
        return None, None
    runs = []
    start = cols[0]; prev = cols[0]
    for c in cols[1:]:
        if c - prev > 10:
            runs.append((start, prev)); start = c
        prev = c
    runs.append((start, prev))
    best = None; best_n = 0
    for a, b in runs:
        n = int(colcount[a:b + 1].sum())
        if n > best_n:
            best_n = n; best = (a, b)
    if best is None:
        return None, None
    pa, pb = best
    run_c = (pa + pb) / 2.0
    dsub = dark[1670:1702, pa:pb + 1]
    ys, xs = np.where(dsub)
    if len(xs) >= 10:
        return pa + float(xs.mean()), run_c
    return run_c, run_c

chip, pill, pill_run, chipn = [], [], [], []
for f in files:
    im = np.array(Image.open(f).convert("RGB")).astype(int)
    c = chip_cx(im)
    chip.append(c[0] if c else None)
    chipn.append(c[1] if c else 0)
    p, pr = pill_x(im)
    pill.append(p); pill_run.append(pr)

pill_arr = np.array([p if p is not None else np.nan for p in pill], dtype=float)
idx = np.arange(len(pill_arr))
good = ~np.isnan(pill_arr)
pill_interp = np.interp(idx, idx[good], pill_arr[good])
print(f"pill detected directly in {int(good.sum())}/{len(files)} frames; chip in {sum(1 for c in chip if c is not None)}/{len(files)}")

# duplicates
import hashlib
prev = None; dup = 0
for f in files:
    h = hashlib.md5(open(f,'rb').read()).hexdigest()
    if h == prev: dup += 1
    prev = h
print(f"exact-duplicate consecutive frames: {dup}/{len(files)-1}")

# pill glide: largest steps (interpolated pill x)
steps = [(i, pill_interp[i]-pill_interp[i-1]) for i in range(1, len(pill_interp))]
big = sorted(steps, key=lambda s: -abs(s[1]))[:10]
print("largest pill-x steps (frame idx, dx):", [(i, round(d,1)) for i,d in big])
print("pill_x every 100 frames:", [(i, round(float(pill_interp[i]))) for i in range(0, len(files), 100)])
print("chip present frames: first/last:", next((i for i,c in enumerate(chip) if c is not None), None),
      max((i for i,c in enumerate(chip) if c is not None), default=None))

# offsets + census
offs = []
for i in range(len(files)):
    if chip[i] is None: continue
    offs.append((i, chip[i]-pill_interp[i], chip[i], pill_interp[i]))
mid = [o for o in offs if abs(o[1]) < 50]
print(f"chip frames: {len(offs)}; intermediate |offset|<50: {len(mid)} at frames {[o[0] for o in mid]}")
# side swaps: sign changes between consecutive chip frames with no intermediate in between
prev = None
print("side changes (prev idx -> idx, prev off -> off):")
for o in offs:
    if prev is not None and np.sign(o[1]) != np.sign(prev[1]) and prev[1] != 0:
        between = [m for m in mid if prev[0] < m[0] < o[0]]
        print(f"  f{prev[0]}->{o[0]}: off {prev[1]:+.0f} -> {o[1]:+.0f}, intermediates between: {len(between)}")
    prev = o

for name, (a, b) in [("FLIP 1", (135, 175)), ("FLIP 2", (475, 515))]:
    print(f"\n--- {name} (idx, pill_interp, chip, offset, chip_n) ---")
    for i in range(a, b+1):
        cx = chip[i]
        print(f"f{i:04d}  {pill_interp[i]:6.0f}  {cx if cx is None else round(cx):>6}  {(cx-pill_interp[i]) if cx is not None else float('nan'):+6.0f}  n={chipn[i]}")

# opening frames
print("\n--- opening f0000-f0010 ---")
for i in range(0, 11):
    cx = chip[i]
    print(f"f{i:04d} pill {pill_interp[i]:.0f} chip {cx if cx is None else round(cx)} off {(cx-pill_interp[i]) if cx is not None else float('nan'):+.0f}")
json.dump({"chip": chip, "pill": [float(x) for x in pill_interp], "pill_run": pill_run, "chipn": chipn},
          open("/home/hatch/workspace/hackathon-ideation/pico-space-program/council-loops/loop-13/scratch-polish/clip21-track.json","w"))
print("track saved")
