#!/usr/bin/env python3
"""Generates variant-a-done.html / variant-a-mid.html / variant-b-done.html
from the same layout constants as render.py, so PNG and HTML geometry stay
in sync by construction. The HTML uses real CSS backdrop-filter blur (the
PNGs simulate it with PIL); the built glass will be a half-step less
frosted than either (no true backdrop blur in PICO SDK 6.2.8)."""
import os

HERE = os.path.dirname(os.path.abspath(__file__))
HIST = [14, 13, 16, 14, 29, 37, 8, 5, 7, 6, 4, 4, 4, 4, 4, 8, 8, 7, 8]
TRACE_DONE = [
    ("03:21:30", "SENSE", "Working hypothesis: C1."),
    ("03:21:30", "PULLED", "L055 was C3's evidence, not C1's. C3 reduced to 1.0%."),
    ("03:14:00", "TESTED", "C2's evidence is real but weak: 4 lines, and db stayed ok."),
    ("03:14:00", "SCRUBBED", "Causal order confirms C1: fault started at pay-gw."),
    ("03:14:00", "TESTED", "The spike is real and attributed to C1's patterns."),
    ("03:14:00", "GRABBED", "Root cause: Payment gateway timeout (C1)."),
    ("03:21:30", "VERIFIED", "FIX VERIFIED — CHECKOUT RECOVERING 03:21."),
    ("03:21:30", "CONCLUDED", "Investigation complete."),
]
TRACE_MID = TRACE_DONE[:3]
TRACE_MID[2] = ("03:14:20", "TESTED", "C2's evidence is real but weak: 4 lines, and db stayed ok.")


def html(mid, tint_rgb, panel_alpha, out_name):
    plate = "plate-mid.png" if mid else "plate-done.png"
    tint = f"rgba({tint_rgb[0]},{tint_rgb[1]},{tint_rgb[2]}"
    rows = TRACE_MID if mid else TRACE_DONE
    clock = "03:14:18" if mid else "03:21:30"
    crossed = "crossed 2 of 6" if mid else "crossed 3 of 6"
    handle_left = 1070 + (int(0.24 * 760) if mid else 760) - 16
    chips = (("×", "pay-gw", "#D93A1E"), ("!", "checkout", "#D98E04"),
             ("○", "inventory", "#5A5852")) if mid else \
            (("✓", "pay-gw", "#2E7D32"), ("✓", "checkout", "#2E7D32"),
             ("✓", "inventory", "#2E7D32"))
    bars = "".join(
        f'<div class="bar" style="left:{1075 + i * 38}px; top:{1105 - max(3, int(v * 85 / 37))}px; '
        f'height:{max(3, int(v * 85 / 37))}px; background:{"#D93A1E" if i in (4, 5) else "rgba(26,29,33,.55)"};"></div>'
        for i, v in enumerate(HIST))
    trace = "".join(
        f'<div class="trow" style="top:{1305 + i * 29}px;">{i + 1}. {c} {v} — {t}</div>'
        for i, (c, v, t) in enumerate(rows))
    chip_html = "".join(
        f'<div class="chip" style="left:{30 + j * 150}px; top:308px;"><span style="color:{col}">{m}</span> {n}</div>'
        for j, (m, n, col) in enumerate(chips))

    # room below the bar (mirrors / done bar / tally / node chips / stems)
    if mid:
        room = """
  <div class="stem" style="left:1101px; top:1725px; height:169px;"></div>
  <div class="stem" style="left:650px; top:1725px; height:232px;"></div>
  <div class="stem" style="left:1692px; top:1725px; height:236px;"></div>
  <div class="glass" style="left:1042px; top:1894px; width:118px; height:23px;"><span class="green">✓</span> 64 · 115 · 9 · 8</div>
  <div class="glass" style="left:367px; top:1957px; width:300px; height:58px;"><div class="t">#2&nbsp; Database connection pool exhausted</div><div class="s amber">11.5%</div></div>
  <div class="glass" style="left:1620px; top:1961px; width:144px; height:49px;"><div class="t">#3&nbsp; Bad deploy v2.14.3</div><div class="s amber">1.0%</div></div>
  <div class="glass chip" style="left:513px; top:1753px;"><span class="red">×</span> pay-gw</div>
  <div class="glass chip" style="left:507px; top:1820px;"><span class="amber">!</span> checkout</div>
  <div class="glass chip" style="left:910px; top:1753px;"><span class="muted">○</span> inventory</div>
  <div class="glass chip" style="left:1755px; top:1747px;"><span class="green">✓</span> auth</div>
  <div class="glass chip" style="left:1872px; top:1747px;"><span class="green">✓</span> db</div>
  <div class="glass chip" style="left:1967px; top:1747px;"><span class="green">✓</span> shipping</div>"""
    else:
        room = """
  <div class="stem" style="left:378px; top:1725px; height:89px;"></div>
  <div class="stem" style="left:1729px; top:1725px; height:125px;"></div>
  <div class="stem" style="left:1729px; top:1898px; height:51px;"></div>
  <div class="stem" style="left:1103px; top:1725px; height:140px;"></div>
  <div class="glass" style="left:273px; top:1814px; width:210px; height:52px;"><div class="t">#1&nbsp; Payment gateway timeout</div><div class="s red">87.5%</div></div>
  <div class="glass" style="left:1602px; top:1850px; width:254px; height:48px;"><div class="t">#2&nbsp; Database connection pool exhausted</div><div class="s amber">11.5%</div></div>
  <div class="glass" style="left:1655px; top:1949px; width:147px; height:48px;"><div class="t">#3&nbsp; Bad deploy v2.14.3</div><div class="s amber">1.0%</div></div>
  <div class="glass" style="left:915px; top:1865px; width:376px; height:49px;"><div class="t green">FIX VERIFIED — CHECKOUT RECOVERING 03:21</div><div class="muted">200 lines → 1 decision</div></div>
  <div class="glass chip" style="left:513px; top:1753px;"><span class="green">✓</span> pay-gw</div>
  <div class="glass chip" style="left:507px; top:1820px;"><span class="green">✓</span> checkout</div>
  <div class="glass chip" style="left:910px; top:1753px;"><span class="green">✓</span> inventory</div>
  <div class="glass chip" style="left:1755px; top:1747px;"><span class="green">✓</span> auth</div>
  <div class="glass chip" style="left:1872px; top:1747px;"><span class="green">✓</span> db</div>
  <div class="glass chip" style="left:1967px; top:1747px;"><span class="green">✓</span> shipping</div>"""

    # hero card lower half (mid: tally + struck evidence + buttons; done: tally + fix)
    if mid:
        hero_lower = """
    <div style="position:absolute; left:30px; top:505px; font-size:22px; font-weight:700;"><span class="green">✓</span> 12 · × 0</div>
    <div style="position:absolute; left:30px; top:545px; font-size:15px; color:#5A5852; text-decoration:line-through red 2px;">L055 03:13:58 deploy v2.14.3: config drift — connect_timeout=30s</div>
    <div class="btn-red" style="left:30px; top:590px;">↓&nbsp; GRAB</div>
    <div class="btn" style="left:185px; top:590px;">×&nbsp; REJECT</div>"""
    else:
        hero_lower = """
    <div style="position:absolute; left:30px; top:505px; font-size:22px; font-weight:700;"><span class="green">✓</span> 48 · × 2</div>
    <div style="position:absolute; left:30px; top:545px; font-size:20px; color:#5A5852;">Fix: error rate 61% → 9% in 90s</div>"""

    # pill bar: playhead pill + CONFIRMING (mid) or pill at rest (done)
    if mid:
        playhead = """
  <div class="pill" style="left:575px; top:1668px; width:70px; height:34px;">03:14:18</div>
  <div class="confirm" style="left:644px; top:1684px; width:87px; height:20px;">CONFIRMING</div>
  <div class="endpill" style="left:1990px; top:1704px; width:95px; height:18px;">03:21:30</div>"""
    else:
        playhead = """
  <div class="pill" style="left:2058px; top:1668px; width:68px; height:34px;">03:21:30</div>"""

    status = ("" if mid else
              '<div class="btn-green" style="position:absolute; left:1560px; top:765px; width:295px; height:35px;">FIX VERIFIED 03:21</div>')

    doc = f"""<!DOCTYPE html>
<html><head><meta charset="utf-8"><style>
  * {{ margin:0; padding:0; box-sizing:border-box; }}
  html,body {{ width:2160px; height:2158px; overflow:hidden; }}
  body {{
    font-family:-apple-system,"SF Pro","Segoe UI",sans-serif;
    background:url("{plate}") 0 0 / 2160px 2158px no-repeat;
    position:relative; color:#1A1D21;
  }}
  /* Apple glass: translucent tint + real CSS backdrop blur.
     NOTE: the BUILT glass cannot blur (PICO SDK 6.2.8 has no backdrop blur)
     — it is tint + opacity, a half-step less frosted than this render. */
  .glass {{
    background:linear-gradient(180deg, {tint},.72), {tint},.55));
    -webkit-backdrop-filter:blur(16px) saturate(1.4); backdrop-filter:blur(16px) saturate(1.4);
    border:1px solid rgba(255,255,255,.7); border-radius:12px;
    box-shadow:0 8px 24px rgba(0,0,0,.22), inset 0 1px 0 rgba(255,255,255,.85);
    position:absolute; padding:7px 9px;
  }}
  .glass .t {{ font-size:15px; font-weight:700; white-space:nowrap; }}
  .glass .s {{ font-size:15px; font-weight:700; margin-top:4px; }}
  .red {{ color:#D93A1E; }} .amber {{ color:#D98E04; }} .green {{ color:#2E7D32; }}
  .muted {{ color:#5A5852; font-size:13px; font-weight:400; }}
  .stem {{ position:absolute; width:2px; background:rgba(26,29,33,.37); }}
  .stem::before {{ content:""; position:absolute; left:-3px; top:-4px; width:8px; height:8px;
    border-radius:50%; background:rgba(26,29,33,.6); }}
  .chip {{ position:absolute; border-radius:10px; padding:3px 6px; font-size:12px;
    font-weight:600; white-space:nowrap; }}
  .bar {{ position:absolute; width:26px; border-radius:4px 4px 0 0; }}
  .trow {{ position:absolute; left:1070px; font-size:15px; white-space:nowrap; }}
  .btn, .btn-red, .btn-green {{ position:absolute; border-radius:16px; text-align:center;
    font-size:20px; font-weight:700; line-height:50px; height:50px; padding:0 15px;
    border:2px solid rgba(255,255,255,.8); }}
  .btn-red {{ background:#D93A1E; color:#fff; border-color:#D93A1E; }}
  .btn-green {{ background:#DCEEDC; color:#2E7D32; border-color:#2E7D32; font-size:17px; line-height:35px; }}
  .pill {{ position:absolute; background:#F4EFE6; border:1px solid rgba(26,29,33,.6);
    border-radius:17px; text-align:center; font-size:15px; font-weight:700; line-height:34px; }}
  .confirm {{ position:absolute; background:rgba(217,58,30,.82); color:#fff; border-radius:11px;
    text-align:center; font-size:14px; font-weight:700; line-height:20px; }}
  .endpill {{ position:absolute; background:rgba(255,255,255,.47); border:1px solid rgba(26,29,33,.47);
    border-radius:9px; text-align:center; font-size:13px; font-weight:700; line-height:18px; }}
  .ring {{ position:absolute; left:725px; top:1140px; width:210px; height:210px; border-radius:50%;
    background:conic-gradient(#D93A1E 0deg 315deg, rgba(26,29,33,.15) 315deg 360deg);
    box-shadow:0 0 30px rgba(217,58,30,.45); }}
  .ring-in {{ position:absolute; left:16px; top:16px; width:178px; height:178px; border-radius:50%;
    background:#F4EFE6; text-align:center; font-size:42px; font-weight:700; line-height:178px; }}
</style></head><body>
  <!-- Vision Pro overhaul — {'mid (03:14:18, CONFIRMING)' if mid else 'done (03:21:30, verified)'}. -->
  <!-- hero panel slab: near-opaque paper (0.92/0.90) over the plate's old interior -->
  <div style="position:absolute; left:245px; top:645px; width:1650px; height:920px; border-radius:40px;
    background:{tint},{panel_alpha}); border:2px solid rgba(255,255,255,.55);
    box-shadow:inset 0 2px 0 rgba(255,255,255,.8);"></div>
  <div style="position:absolute; left:285px; top:700px; font-size:60px; font-weight:700;">200 lines → <span class="red">3 causes</span></div>
  <div style="position:absolute; left:285px; top:778px; font-size:20px; color:#5A5852;">INC-4815 · seed 4815 · 03:14–03:16 UTC</div>
  <div class="btn" style="left:1520px; top:700px;">NEW INCIDENT</div>
  <div class="btn" style="left:1730px; top:700px;">RESET</div>
  {status}
  <div style="position:absolute; left:285px; top:860px; width:1570px; height:2px; background:rgba(26,29,33,.24);"></div>
  <!-- hero #1 card -->
  <div class="glass" style="left:285px; top:880px; width:725px; height:665px; border-radius:24px;">
    <div style="font-size:20px; font-weight:700; color:{'#1A1D21' if mid else '#D93A1E'};">{'TOP CAUSE' if mid else 'GRABBED — FIX SELECTED'}</div>
    <div style="font-size:56px; font-weight:700; line-height:62px; margin-top:15px;">#1 Payment<br>gateway<br>timeout</div>
    {hero_lower}
  </div>
  <div class="ring"><div class="ring-in">87.5%</div></div>
  <!-- collapse histogram card -->
  <div class="glass" style="left:1040px; top:880px; width:835px; height:350px; border-radius:24px;">
    <div style="font-size:20px; font-weight:700;">○ 64 <span style="font-size:15px; color:#5A5852; font-weight:400;">kept</span>&nbsp;&nbsp;
    <span class="green">●</span> 119 <span style="font-size:15px; color:#5A5852; font-weight:400;">duplicate</span>&nbsp;&nbsp;
    <span class="amber">●</span> 9 <span style="font-size:15px; color:#5A5852; font-weight:400;">stale</span>&nbsp;&nbsp;
    <span style="color:#5A6E8C">●</span> 8 <span style="font-size:15px; color:#5A5852; font-weight:400;">unrelated</span></div>
    <div style="position:absolute; left:30px; top:245px; font-size:26px; font-weight:700;">{clock}</div>
    <div style="position:absolute; left:790px; top:252px; font-size:16px; color:#5A5852; transform:translateX(-100%);">{crossed}</div>
    <div style="position:absolute; left:30px; top:288px; width:760px; height:2px; background:rgba(26,29,33,.8);"></div>
    <div style="position:absolute; left:190px; top:281px; width:478px; height:14px; border-radius:7px; background:rgba(217,58,30,.28); filter:blur(5px);"></div>
    <div style="position:absolute; left:{handle_left - 1040}px; top:279px; width:32px; height:18px; border-radius:9px; background:#fff; border:1px solid rgba(26,29,33,.7);"></div>
    {chip_html}
  </div>
  {bars}
  <!-- AGENT — LIVE trace card -->
  <div class="glass" style="left:1040px; top:1250px; width:835px; height:295px; border-radius:24px;">
    <div style="font-size:20px; font-weight:700;">AGENT — <span class="red">LIVE</span></div>
    <div style="position:absolute; right:20px; top:14px; width:16px; height:16px; border-radius:50%; background:#D93A1E;"></div>
  </div>
  {trace}
  <!-- icon rail: exactly the three real mappings (+ NEW INCIDENT, ↻ RESET, pulse AGENT) -->
  <div style="position:absolute; left:150px; top:800px; width:80px; height:350px; border-radius:40px;
    background:linear-gradient(180deg, {tint},.72), {tint},.55));
    -webkit-backdrop-filter:blur(10px); backdrop-filter:blur(10px);
    border:1px solid rgba(255,255,255,.7); box-shadow:0 8px 24px rgba(0,0,0,.22), inset 0 1px 0 rgba(255,255,255,.85);"></div>
  <div style="position:absolute; left:190px; top:870px; font-size:34px; font-weight:700; transform:translateX(-50%);">+</div>
  <div style="position:absolute; left:190px; top:990px; font-size:30px; font-weight:700; transform:translateX(-50%);">↻</div>
  <div style="position:absolute; left:190px; top:1110px; font-size:26px; font-weight:700; transform:translateX(-50%);">∿<span style="color:#D93A1E; font-size:14px;">●</span></div>
  <!-- pill bar: the Hairline inside its glass housing -->
  <div style="position:absolute; left:140px; top:1635px; width:1990px; height:90px; border-radius:45px;
    background:linear-gradient(180deg, {tint},.72), {tint},.55));
    -webkit-backdrop-filter:blur(12px) saturate(1.4); backdrop-filter:blur(12px) saturate(1.4);
    border:1px solid rgba(255,255,255,.7); box-shadow:0 8px 24px rgba(0,0,0,.22), inset 0 1px 0 rgba(255,255,255,.85);"></div>
  <div style="position:absolute; left:560px; top:1666px; width:1222px; height:38px; border-radius:19px; background:rgba(217,58,30,.43); filter:blur(9px);"></div>
  <div style="position:absolute; left:153px; top:1682px; width:1939px; height:6px; background:rgba(26,29,33,.43);"></div>
  <div style="position:absolute; left:153px; top:1684px; width:1939px; height:2px; background:#fff;"></div>
  <div style="position:absolute; left:241px; top:1678px; width:2px; height:14px; background:rgba(26,29,33,.8);"></div>
  <div style="position:absolute; left:1997px; top:1678px; width:2px; height:14px; background:rgba(26,29,33,.8);"></div>
  <div class="endpill" style="left:170px; top:1704px; width:70px; height:18px;">03:12</div>
  <div style="position:absolute; left:1103px; top:1709px; font-size:15px; font-weight:700; color:#C05743; transform:translateX(-50%);">FAULT</div>
  {playhead}
  {room}
</body></html>
"""
    with open(os.path.join(HERE, out_name), "w") as f:
        f.write(doc)
    print(out_name, "done")


if __name__ == "__main__":
    html(mid=False, tint_rgb=(244, 239, 230), panel_alpha=0.92, out_name="variant-a-done.html")
    html(mid=True, tint_rgb=(244, 239, 230), panel_alpha=0.92, out_name="variant-a-mid.html")
    html(mid=False, tint_rgb=(248, 249, 248), panel_alpha=0.90, out_name="variant-b-done.html")
