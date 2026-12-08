import subprocess, numpy as np, os
from PIL import Image
base="/home/hatch/workspace/pico-mac"
out="/home/hatch/workspace/hackathon-ideation/pico-space-program/council-loops/loop-13/scratch-innovation"
fps=1301/44.573078
# extract band crops (y1600-1820) at selected frames, as PNGs
frames=[350,379,409,439,500,515,530,545]
for f in frames:
    t=f/fps
    subprocess.run(["ffmpeg","-v","error","-y","-ss",str(t),"-i",os.path.join(base,"b21-glide.mp4"),
      "-frames:v","1","-vf","crop=2160:220:0:1600",os.path.join(out,f"band-f{f}.png")],check=True)
# contact sheet: 2 cols x 4 rows, each scaled 0.5 wide (1080) -> sheet 2160 wide
ims=[]
for f in frames:
    im=Image.open(os.path.join(out,f"band-f{f}.png")).convert("RGB")
    im=im.resize((1080,110), Image.LANCZOS)
    # label bar
    from PIL import ImageDraw
    d=ImageDraw.Draw(im)
    d.rectangle([0,0,300,22], fill=(0,0,0))
    d.text((6,5), f"f{f} t={f/fps:.2f}s", fill=(255,255,0))
    ims.append(im)
sheet=Image.new("RGB",(2160,440),(255,255,255))
for i,im in enumerate(ims):
    sheet.paste(im,((i%2)*1080,(i//2)*110))
sheet.save(os.path.join(out,"band-contact.png"))
print("sheet saved")
# pill centre via dark time-text in band rows y1660-1710 (local 60-110), per extracted frame
for f in frames:
    im=np.array(Image.open(os.path.join(out,f"band-f{f}.png")).convert("RGB")).astype(int)
    band=im[60:111,:,:]
    lum=band.mean(axis=2)
    dark=lum<120
    # column counts of dark px; clusters
    col=dark.sum(axis=0)
    good=col>=2
    runs=[]; s=None
    for i,g in enumerate(good):
        if g and s is None: s=i
        elif not g and s is not None:
            runs.append((s,i-1,int(col[s:i].sum()))); s=None
    if s is not None: runs.append((s,len(good)-1,int(col[s:].sum())))
    runs=[r for r in runs if r[1]-r[0]+1>=8]
    print(f"f{f} dark-text runs (x0,x1,total):", runs)
