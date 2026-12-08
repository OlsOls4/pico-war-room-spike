from PIL import Image, ImageDraw
import os
D = "/home/hatch/workspace/hackathon-ideation/pico-space-program/council-loops/loop-13/scratch-polish/clip21"
OUT = "/home/hatch/workspace/hackathon-ideation/pico-space-program/council-loops/loop-13/scratch-polish"

def strip(idxs, name, box):
    ims = []
    for i in idxs:
        f = os.path.join(D, f"f_{i+1:04d}.jpg")
        im = Image.open(f).crop(box)
        ims.append(im)
    w, h = ims[0].size
    canvas = Image.new("RGB", (w, h*len(ims)), "white")
    d = ImageDraw.Draw(canvas)
    for k, im in enumerate(ims):
        canvas.paste(im, (0, k*h))
        d.text((8, k*h+4), f"f{idxs[k]:04d}", fill=(255,0,0))
    canvas.save(os.path.join(OUT, name))
    print("saved", name, canvas.size)

# flip 1 window: pill band x400-950 y1655-1725
strip(list(range(143, 168)), "flip1-strip.png", (400, 1655, 950, 1725))
# flip 2 window
strip(list(range(483, 500)), "flip2-strip.png", (400, 1655, 950, 1725))
# opening frame: panel top-right crossed line + panel #1 card share
f0 = Image.open(os.path.join(D, "f_0001.jpg"))
f0.crop((1300, 950, 1930, 1150)).resize((1260, 400), Image.LANCZOS).save(os.path.join(OUT, "clip-f0-crossed-2x.png"))
f0.crop((270, 1350, 1000, 1564)).resize((1460, 428), Image.LANCZOS).save(os.path.join(OUT, "clip-f0-card-2x.png"))
f0.crop((100, 1600, 2160, 1800)).resize((2060, 200), Image.LANCZOS).save(os.path.join(OUT, "clip-f0-timeline-1x.png"))
print("saved opening crops")
