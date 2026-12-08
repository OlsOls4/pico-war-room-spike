import subprocess, numpy as np, json, os
base="/home/hatch/workspace/pico-mac"
out="/home/hatch/workspace/hackathon-ideation/pico-space-program/council-loops/loop-13/scratch-innovation"
W,H=2160,220
cmd=["ffmpeg","-v","error","-i",os.path.join(base,"b21-glide.mp4"),
     "-vf","crop=2160:220:0:1600","-f","rawvideo","-pix_fmt","rgb24","-"]
p=subprocess.Popen(cmd, stdout=subprocess.PIPE)
chip=[]; pill=[]
fs=W*H*3
n=0
while True:
    buf=p.stdout.read(fs)
    if len(buf)<fs: break
    fr=np.frombuffer(buf,dtype=np.uint8).reshape(H,W,3).astype(int)
    band=fr[60:111,:,:]  # abs y1660-1710: pill/chip row band (line y1685)
    red=(band[:,:,0]>150)&(band[:,:,1]<110)&(band[:,:,2]<110)
    # chip = red blob; exclude FAULT (y1783+, not in band) ; wash G is high so excluded
    xs=np.where(red.any(axis=0))[0]
    if len(xs):
        # largest contiguous run of columns with red px
        colcount=red.sum(axis=0)
        # take columns with >=3 red px, find longest run
        good=colcount>=3
        best=(0,0,0)
        s=None
        for i,g in enumerate(good):
            if g and s is None: s=i
            elif not g and s is not None:
                if i-s>best[2]: best=(s,i-1,i-s)
                s=None
        if s is not None and len(good)-s>best[2]: best=(s,len(good)-1,len(good)-s)
        if best[2]>10:
            cx=(best[0]+best[1])/2
        else:
            cx=float('nan')
    else:
        cx=float('nan')
    chip.append(cx)
    # pill: bright paper run nearest the chip
    bright=(band[:,:,0]>205)&(band[:,:,1]>195)&(band[:,:,2]>180)
    colcount=bright.sum(axis=0)
    good=colcount>=3
    runs=[]; s=None
    for i,g in enumerate(good):
        if g and s is None: s=i
        elif not g and s is not None:
            runs.append((s,i-1)); s=None
    if s is not None: runs.append((s,len(good)-1))
    # pill run: width 50-160, centre within 220 of chip centre
    pc=float('nan')
    if np.isfinite(cx):
        cands=[r for r in runs if 40<=(r[1]-r[0]+1)<=200 and abs((r[0]+r[1])/2-cx)<230]
        if cands:
            r=max(cands, key=lambda r: r[1]-r[0])
            pc=(r[0]+r[1])/2
    pill.append(pc)
    n+=1
p.wait()
print("frames read:", n)
chip=np.array(chip); pill=np.array(pill)
np.save(os.path.join(out,"b21-chip.npy"), chip)
np.save(os.path.join(out,"b21-pill.npy"), pill)
json.dump({"chip":[None if not np.isfinite(v) else round(float(v),1) for v in chip],
           "pill":[None if not np.isfinite(v) else round(float(v),1) for v in pill]},
          open(os.path.join(out,"b21-pill-chip-track.json"),"w"))
fps=1301/44.573078
print("fps ~", round(fps,2))
print("chip x every 30 frames:", [chip[i] if np.isfinite(chip[i]) else None for i in range(0,1301,30)])
print("pill x every 30 frames:", [pill[i] if np.isfinite(pill[i]) else None for i in range(0,1301,30)])
# per-frame pill steps (teleport check): max |d| excluding NaN-adjacent
d=np.abs(np.diff(pill))
valid=np.isfinite(d)
print("pill: n valid diffs", int(valid.sum()), "max |step|", float(np.nanmax(d)) if valid.any() else None)
idx=np.argsort(-np.where(valid,d,-1))[:12]
print("largest pill steps (frame->frame, step):", sorted([(int(i), round(float(d[i]),1)) for i in idx if valid[i]], key=lambda t:-t[1]))
# t=12-15s window: frames 350-438
seg=pill[350:438]
print("pill t12-15s: first/last", seg[0], seg[-1], "max step in window:", float(np.nanmax(np.abs(np.diff(seg)))) if np.isfinite(seg).sum()>1 else None)
print("pill t12-15s every 5th:", [round(float(v),1) if np.isfinite(v) else None for v in seg[::5]])
# glide windows: pill monotonic runs
# find longest decreasing run (fast glide) and longest increasing run (re-target)
def longest_mono(a, direction):
    best=(0,0); s=0
    for i in range(1,len(a)):
        ok=np.isfinite(a[i]) and np.isfinite(a[i-1]) and ((a[i]<a[i-1]) if direction<0 else (a[i]>a[i-1]))
        if not ok:
            if i-1-s>best[1]-best[0]: best=(s,i-1)
            s=i
    if len(a)-1-s>best[1]-best[0]: best=(s,len(a)-1)
    return best
for name,dirn in [("decreasing",-1),("increasing",1)]:
    s,e=longest_mono(pill,dirn)
    print(f"longest {name} pill run: f{s}-f{e} (t {s/fps:.2f}-{e/fps:.2f}s) x {pill[s]:.0f} -> {pill[e]:.0f}, n={e-s+1}")
# chip-side flips: chip-pill offset sign changes
off=chip-pill
for i in range(1,len(off)):
    if np.isfinite(off[i]) and np.isfinite(off[i-1]) and np.sign(off[i])!=np.sign(off[i-1]) and abs(off[i])>20 and abs(off[i-1])>20:
        print("offset sign change at f",i,"t",round(i/fps,2),"off",round(float(off[i-1]),1),"->",round(float(off[i]),1))
