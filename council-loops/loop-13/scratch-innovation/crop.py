from PIL import Image
import numpy as np, os
base="/home/hatch/workspace/pico-mac"
out="/home/hatch/workspace/hackathon-ideation/pico-space-program/council-loops/loop-13/scratch-innovation"
for name,box in [("b21-done.png",(280,1170,1920,1420)),("b21-mid.png",(280,1170,1920,1420)),("b20-done.png",(280,1170,1920,1420))]:
    im=Image.open(os.path.join(base,name)).convert("RGB")
    c=im.crop(box)
    c=c.resize((c.width*2,c.height*2), Image.LANCZOS)
    c.save(os.path.join(out, name.replace(".png","-strip2x.png")))
    print(name, "saved")
# glyph height: strip text rows in b21-done. Ink = dark grey: use luminance < 120 in strip x 300-1750
im=np.array(Image.open(os.path.join(base,"b21-done.png")).convert("RGB")).astype(int)
lum=im.mean(axis=2)
ink = lum<130
# restrict to strip text x-range (exclude RESET button x<400? rows start x~300)
sub=ink[1180:1400, 300:1750]
counts=sub.sum(axis=1)
for i,c in enumerate(counts):
    if c>20:
        print("y",1180+i,"ink px",int(c))
