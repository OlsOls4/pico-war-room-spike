# War-Room Council — Loop 1: Current Entries Research

**Researcher:** Researcher 3 of 3 (current entries lens)
**Date of research:** 29 Nov 2026 (all checks same day, ~14:17–14:19 UTC)
**Competition:** Build with AI — PICO Space Program Developer Competition 2027, sponsor XR Bootcamp GmbH
**Devpost:** https://pico-space-program.devpost.com/
**Rules:** https://pico-space-program.devpost.com/rules
**Deadline:** 1 Feb 2027, 12:00 PT. $50,000 cash, 32 prizes; Android top $10,000, Unity top $5,000.
**War-Room (for reference):** on-call incident room; AI triages 200 seeded log lines to 3 candidate causes with evidence pinned; time as a walkable axis (propagation wavefront); room re-arranges around the fix. Lanes: Android $10,000 + Best Use of Agentic Workflow $1,500.

---

## (a) Verdict

**Most consequential finding: the Devpost project gallery is STILL unpublished as of 29 Nov 2026 — there is no visible field to differentiate against yet, and no visible conflict.**

The gallery page exists as a nav item but carries the Devpost notice: *"The hackathon managers haven't published this gallery yet, but hang tight!"* (verified by direct fetch of https://pico-space-program.devpost.com/project-gallery, 29 Nov 2026 ~14:18 UTC, HTTP 200). That page also showed **497 participants** at that moment — up from ~420 registered on 26 Nov 2026, i.e. roughly +75 in three days, with the submission window only 11 days old (opened 18 Nov 2026).

Across every public surface I could search — Devpost, web search, Instagram / Facebook / Threads, YouTube-adjacent coverage — I found **exactly one identifiable entrant project with a public demo** (THE ARCANUM, a fantasy living desktop — no overlap with War-Room), **one high-profile pre-competition demo the organisers are showcasing** (Lucas Martinic's Super Mario 64 mixed-reality port, Oct 2026, pre-dates the competition and is not confirmed as an entry), and **zero public mentions of log triage, incident response, observability, DevOps/SRE, a "war room", or a propagation wavefront** by anyone in this competition.

That is good news for War-Room's novelty, but the confidence ceiling is low and must be stated plainly: **absence from a still-unpublished gallery plus thin early social chatter proves nothing about what ~497 registrants are building in private.** The real field will only become visible when the gallery publishes (typically at/after the deadline) or when entrants post their required public social posts. Any claim stronger than "no visible conflict as of 29 Nov" would be invented.

---

## (b) Current-entries map

### 1. Devpost gallery — status

| Fact | Value | Source / date |
|---|---|---|
| Gallery published? | **No.** Nav item "Project gallery" exists; page text: "The hackathon managers haven't published this gallery yet, but hang tight!" | Direct fetch, https://pico-space-program.devpost.com/project-gallery, 29 Nov 2026 ~14:18 UTC, HTTP 200 |
| Entries visible | **0** — no entry names, tracks, or descriptions are visible anywhere on the gallery page | Same fetch, 29 Nov 2026 |
| Participants | **497** (gallery page header, same fetch). Cross-checks: LaunchPanda recorded 495 "last checked on Nov 29, 2026" (https://www.launchpanda.dev/vibe-jams/build-with-ai-pico-space-program); Devpost portfolio pages crawled 27–28 Nov show 417–496, varying by crawl time — consistent with a fast-growing count, not a stable number | 29 Nov 2026 |
| Prior baseline | ~420 registered, gallery unpublished, 26 Nov 2026 (task brief) — **unchanged on gallery status, +~75 participants since** | 26 Nov → 29 Nov 2026 |
| Main Devpost page | Fetched 29 Nov 2026 14:17 UTC; lists tracks, prizes, judges, judging criteria (4 × 25%: Innovation & Creativity, Spatial Experience Design, Technical Implementation, Polish & Presentation). No submission list, no gallery link in the extracted page text. | https://pico-space-program.devpost.com/, crawled 29 Nov 2026 14:17 UTC |
| Submission window | 18 Nov 2026 06:00 PT – 1 Feb 2027 12:00 PT; judging 1–15 Feb 2027; winners ~25 Feb 2027 | https://pico-space-program.devpost.com/rules, crawled 27 Nov 2026 (search cache) |

**Implication:** with 64 days left at the time of writing, most entrants have not submitted anything yet — Devpost submissions typically land in the final 1–2 weeks. The gallery being unpublished 11 days in is normal for Devpost, not a signal.

### 2. The only identifiable entrant project found publicly

#### THE ARCANUM — Philip Ogg (Facebook, 19 Nov 2026) — CLOSEST THING TO A VISIBLE ENTRY

- **What it is (verified from the posts' own descriptions):** a fantasy-themed "living desktop you can talk to" for PICO. A wizard character named Eve stands in a wizard's room; the environment visualises PC activity as fantasy metaphors — bookshelf = folders (Projects, Documents, Pictures, Music), chest of drawers = apps (Browser, Claude, Blender, Unity), fireplace flare = CPU load ("CPU 74%"), potion bottle filling = download progress ("Download 89%"), letter icon = new email. Voice command: "Eve, open my browser".
- **Track / status:** described in the posts as "desktop mode — mockup for PICO", "concept teaser", "Coming February 2027 for PICO • built with Claude Code", tagged #PICOSpaceProgram. **It is a mockup/concept teaser, not a verified working emulator build** — no repo, APK, or Devpost submission link was visible in the search results.
- **Overlap with War-Room:** tangential only. It visualises *system activity* (CPU, downloads, email) as a spatial scene — the nearest conceptual neighbour to War-Room's "data made spatial" idea — but it is a whimsical consumer desktop, not incident triage, not logs, not on-call, not a wavefront, not evidence-pinned diagnosis. **No conflict.**
- **Sources (both 19 Nov 2026):**
  - https://www.facebook.com/reel/1180290427783808/ (demo video, 2 likes)
  - https://www.facebook.com/reel/1189662247066550/ (concept teaser, 1 like)
- **Caveat:** low-engagement Facebook reels; I could not verify from these posts alone whether Ogg has actually submitted to Devpost. Treat as "publicly building for the competition", not "confirmed submission".

### 3. High-profile demo the organisers showcase — NOT a confirmed entry

#### Super Mario 64 in Mixed Reality — Lucas Martinic (X, 27 Oct 2026; covered 27 Oct–2 Nov 2026)

- **What it is (verified):** full Super Mario 64 running in real 3D mixed reality on a PICO headset at a reported 90 FPS, in a floating "magic window" over a desk; the user grabs Mario by the cap/collar and sets him on the real desk. Built from the open-source SM64 decompilation, using Claude Opus 5.5 + PICO CLI. Posted on X 27 Oct 2026 — **three weeks before the competition opened (18 Nov)**.
- **Why it matters here:** StormXR's competition coverage (https://www.stormxr.tech/nextwavexr/articles/picospaceprogram, crawled 27 Nov 2026) explicitly highlights Martinic's work as what PICO/XR Bootcamp are showcasing; Road to VR / The Verge covered it 27–28 Oct 2026. It is the single most visible piece of "what good looks like" attached to the programme.
- **Overlap with War-Room:** none on subject matter (game port / XR App Port lane). **Competitive relevance is indirect but real:** it sets a very high bar for "wow in the first 10 seconds of the demo video" and is a natural favourite for Best XR App Port ($1,500) — *if* he enters at all, which is **not confirmed anywhere I found**. His site/GitHub said "coming soon" / repo not public as of late Oct coverage; Nintendo IP means it may never be distributable as a submission. Do not treat him as a confirmed rival.
- **Sources:**
  - https://roadtovr.com/mario-64-mixed-reality-mod-pico-quest/ (28 Oct 2026)
  - https://www.gadgetking.com/2026/11/02/mario-64-mixed-reality-pico/ (published 2 Nov 2026)
  - https://www.tweaktown.com/news/114351/super-mario-64-mixed-reality-port-lets-you-pull-mario-out-of-the-game-and-onto-your-desk/index.html (29 Oct 2026)

### 4. Adjacent / not-an-entry items found (do NOT count as entries)

| Item | What it is | Why it is not a War-Room rival |
|---|---|---|
| **Steal the Crowd** — thefuturist.co video (YouTube embed o6P1W8Mnum0) | Solo dev porting a rhythm festival game from Roblox to Meta Quest 3 using AI; video *breaks down* the Pico competition, prize split, and whether $50k is generous. https://www.thefuturist.co/vr-industry-loves-ai/, crawled 27 Nov 2026 | A commentary video about the competition, not a Pico submission. The dev's own project targets Quest 3, not PICO. |
| **PigeonRelay — Agent Messenger** (Instagram reel, 19 Nov 2026) | Promo video for the hackathon itself (Minecraft parkour background, cartoon narrators), 3 likes. https://www.instagram.com/reel/Df6L8a_xqcd/ | Marketing for the event, not an entry. |
| **"Pico Space Program" by nothke** (itch.io) | A PICO-8 fantasy-console demake ("less Kerbal, more pixelly"), source https://github.com/nothke/PicoSpaceProgram. https://nothke.itch.io/pico-space-program | **Name collision.** PICO-8 is a different platform from PICO XR; unrelated to this competition. Do not count. |
| **PICO Space Program 2026: China Developer Competition** | Separate competition, registration opened 29 Oct 2026, CNY 300,000+ / RMB 462,400 pool, deadline 19 Dec 2026, Beijing/Shanghai/Guangzhou in-person testing. https://developer-cn.picoxr.com/en/blog/pico-space-program-CN-is-now-live/ | **Different competition** (China, not the global Devpost one). Do not conflate its entries with this field. |
| **"Pico" by Boring Infra Co.** | Local-first security observability tool for AI agents (Rust, SQLite). https://www.boringinfra.company/docs/products/pico/overview | Unrelated product that happens to share the name "Pico". Not a competition entry. |

### 5. Public posts / social / community — what the field is saying

Searched 29 Nov 2026: `browser.search` (multiple queries), `social.search` (Instagram/Facebook/Threads, since 2026-11-18, top 15).

- **Organiser promo dominates.** Every high-visibility post is from XR Bootcamp / PICO XR / SensAI Hackademy / Devpost / HarvardXR / XR Women: launch graphics, kickoff (24 Nov, 10:00 PT, ~400 hackers per XR Bootcamp Threads post 25 Nov 2026, https://www.threads.com/@xrbootcamp/post/DgLHyTHkuFC), crash courses (Android: Matt Belland, ByteDance; Unity: Yagiz Hatay, PICO XR), timeline graphics (Nov 24 kickoff → early Dec perks → 1 Feb close → late Feb winners). No entrant debate, no build-log threads, no project showcases beyond THE ARCANUM above.
- **Kickoff scale:** XR Bootcamp's 25 Nov Threads post says the kickoff involved **400 hackers**; Devpost participants were 417 in a crawl ~27 Nov and 497 on 29 Nov. Consistent: a large, early, still-forming field.
- **Required social posts (rules):** every entrant *must* publish at least one public post tagging PICO (@PICOXR on X, etc.) with #PICOSpaceProgram between 18 Nov 2026 and 1 Feb 2027, and link it in the submission form. As of 29 Nov I found **no entrant project post on X** via web search — but X search coverage via these tools is weak, and entrants have 64 days left; the #PICOSpaceProgram stream will fill up late. **This is a gap in my coverage, not evidence of no entrants.**
- **Discord:** the official PICO Developer Discord is required by submission time (invite https://discord.gg/bCFgjmjKCr per the rules). I did **not** access Discord (no login / not in scope for this task) — its #showcase / build-log channels, if any, are the single biggest blind spot in this report. See Unknowns.
- **YouTube:** the only competition-related videos surfaced are the official setup/kickoff videos and thefuturist.co's explainer. No entrant demo videos found.
- **"First 200 submissions get free AI credits"** (picospaceprogram.com, updated 25 Nov 2026, https://picospaceprogram.com/): an incentive that may pull early submissions in December — worth re-checking the gallery in mid-December.

### 6. What the field is *expected* to look like (inference — labelled as such)

This section is inference from the competition design, **not** observed entries:

- The brief explicitly invites **ports** (Best Mobile App Port and Best XR App Port, $1,500 each) and the landing page says "build any spatial app you like: games, productivity, health and more" (https://picospaceprogram.com/, crawled 27 Nov 2026). The most likely bulk of the field is therefore: (a) Unity games / immersive experiences, (b) ported mobile apps in multi-window spatial layouts, (c) productivity/health demos built from the one-prompt starter.
- The judging criteria weight **Innovation & Creativity 25%, Spatial Experience Design 25%, Technical Implementation 25%, Polish & Presentation 25%** (Devpost main page, 29 Nov 2026). A utilitarian B2B tool like War-Room is an unusual shape for this field — that is both its differentiation and its risk (see §d).
- Nothing in the rules, landing page, or kickoff material mentions developer tools, observability, or incident response as a suggested category. War-Room is not competing against an organiser-blessed archetype; it is competing against whatever 497 people imagine "spatial app" means, which skews games and ports.

---

## (c) Conflict check

| War-Room element | Any visible current entry doing it? | Evidence |
|---|---|---|
| AI log triage (200 lines → 3 causes, evidence pinned) | **No** | Zero hits across Devpost gallery (unpublished), web search, and social search for "log triage / incident / observability / DevOps / SRE" + "PICO Space Program" (29 Nov 2026). No entry of any kind is visible to conflict with. |
| Incident / "war room" concept | **No** | No post, article, or entry uses "war room" / "incident response" in connection with this competition in any source searched. |
| Propagation wavefront / time as walkable axis | **No** | No visible entry describes a time axis, wavefront, or causal-propagation visualisation. THE ARCANUM maps *current* system state to a room, not time or causality — different mechanism, different purpose. |
| Room re-arranges around the fix | **No** | No visible entry describes an adaptive / re-arranging room. |
| AI agent / agentic workflow as the *product* (not just the build method) | **No visible entry; structural note:** *every* entrant is encouraged to build *with* an AI agent, and Best Use of Agentic Workflow ($1,500) rewards the build process. War-Room's edge must be that the agent is *in* the product (live triage), not just that an agent wrote the code — otherwise it is indistinguishable from the whole field on this axis. | Devpost main page, 29 Nov 2026: "Best Use of Agentic Workflow: your app built with an AI coding agent, for example the PICO CLI with Claude Code or Codex." |
| Spatial data dashboard (nearest neighbour) | **One partial neighbour:** THE ARCANUM visualises system metrics spatially (CPU/download/email as room objects). It is a concept mockup, consumer-facing, fantasy-themed, with no diagnosis, no logs, no time axis. **Differentiated.** | Facebook reels, 19 Nov 2026 (links in §b.2). |

**Overall conflict verdict: NO CONFLICT FOUND — with LOW confidence, because the gallery is unpublished.**

- What I can say with confidence: *as of 29 Nov 2026, no publicly visible entry does anything War-Room does.* The one visible entrant (THE ARCANUM) and the one showcased demo (Mario 64) are both far from incident triage.
- What I cannot say: that no other entrant is building this. ~497 people have registered; the Discord (unaccessed) and private repos are invisible; submissions cluster at the deadline. A DevOps-flavoured entry could appear in January without any public trace today.
- **War-Room is differentiated enough against the *visible* field** — by subject matter alone it is currently the only B2B/ops tool visible. The differentiation risk is not a clone; it is (a) a late-appearing similar tool, and (b) judges scoring a work tool against game/port polish on equal 25% weights (see §d).

---

## (d) Credible opportunities to stand out against the visible field

1. **Be the only serious B2B tool in a games-and-ports field.** The visible field is a fantasy desktop and a Mario port. A real workflow tool for a real professional (on-call engineer) is immediately memorable to judges who will watch dozens of games. Lean into this in the submission text and video — name the user and the 3 a.m. incident, don't just show panels.
2. **Make the wavefront the 10-second hook.** Mario 64's bar is "grab Mario off the desk in the first seconds". War-Room's equivalent is the propagation wave visibly sweeping the room and the 200→3 collapse. The demo video must open on that motion, not on setup or menus. Static dashboards will lose to games on Polish & Presentation; motion is the equaliser.
3. **Win the Agentic Workflow lane on substance, not process.** Every entrant will claim "built with Claude Code". War-Room can show the agent *doing the triage live in the product* (candidate causes, evidence pins, re-ranking as the user grabs) — that is a defensible reading of "Best Use of Agentic Workflow" that a port cannot match. The video must also explain the build agent workflow, per the rules for that category.
4. **Publish early, publicly, and repeatedly.** The Most Viral on Social prize ($500 × 4) is decided on public engagement, and the rules *require* a public post anyway. THE ARCANUM's posts got 1–2 likes — the bar for the viral prize is currently extremely low. An early War-Room clip (wavefront sweep, 200→3 collapse) posted with #PICOSpaceProgram in December could plausibly lead that lane while also making War-Room the *first* visible incident-triage entry — staking the claim before any clone appears.
5. **Target the Android $10,000, not just the $1,500 lanes.** Android top prize pays double Unity's ($10,000 vs $5,000) and the field's Unity side is where the game ports will concentrate. A polished native Android/Spatial SDK entry in a less crowded, more "app-shaped" lane is the highest-value slot; the $1,500 Agentic Workflow is a second bite, not the main bet.
6. **Pre-empt the "is this a flat dashboard in a headset?" objection.** The judging criteria reward spatial use (multi-window, passthrough, hand/eye input). The walkable time axis and the room re-arranging around the fix are the answers — make sure both are *used*, not just present, in the 60-second demo arc, and say so explicitly in the submission text.
7. **Re-check in mid-December.** The "first 200 submissions get free AI credits" incentive (picospaceprogram.com, 25 Nov 2026) should pull the first real wave of submissions. If the gallery publishes then, re-run this exact check — a December clone would still leave time to sharpen differentiation; a January clone would not.

---

## (e) Unknowns — what I could not see (do not treat as "none")

1. **The gallery itself** — unpublished; 0 of ~497 registrants' projects visible. Full coverage is impossible until it publishes (likely at/after the 1 Feb 2027 deadline, or earlier if organisers choose).
2. **Discord** — official PICO Developer Discord (required by submission; invite in the rules) not accessed. Build logs, showcase channels, and mentor feedback there are the largest blind spot. A "war room" or observability project could already be discussed there.
3. **X / TikTok coverage** — web/social tools used here index X and TikTok poorly. Entrant posts under #PICOSpaceProgram on X/TikTok were not retrievable; "no X posts found" is a tooling limit, not a finding.
4. **Private repos / unsubmitted work** — GitHub search found no competition repos beyond the PICO-8 name collision. Entrants are not required to make repos public (private + @picospaceprogram-judge collaborator is allowed), so most work is invisible by design.
5. **China competition crossover** — whether any China-track entrant also enters the global Devpost competition is unknown; treat the two fields as separate until shown otherwise.
6. **Judging / scoring** — no scores, rankings, or judge preferences are public. Nothing here infers how War-Room would score.
7. **Participant count precision** — 497 (gallery header, 29 Nov) vs 495 (LaunchPanda, "checked Nov 29") vs 417–496 in older crawls. The count moves daily; use ~500 as the working figure, not an exact headcount.
8. **THE ARCANUM's submission status** — public demo exists, Devpost submission not verified. It may or may not end up in the field.

---

## Method note

- Direct fetch of the Devpost main page (browser.open, crawled 29 Nov 2026 14:17 UTC) and of the project-gallery URL (curl, 29 Nov 2026 ~14:18 UTC, HTTP 200, page text quoted verbatim above).
- `browser.search`: 10+ queries (gallery, submissions, hashtag, "war room"/incident/log triage, Lucas Martinic, kickoff, YouTube, GitHub).
- `social.search`: Instagram/Facebook/Threads, semantic queries on "PICO Space Program hackathon project" / "PICOSpaceProgram building spatial app" / demo video / entry, since 2026-11-18, retrieved 29 Nov 2026 14:18 UTC — 15 results, all organiser promo or unrelated (NASA Space Apps) except as noted.
- No one was contacted; nothing was submitted; no money spent; no Discord login used.
- All URLs above are copied verbatim from tool results. Claims without a URL in this file are either the task brief's own facts or explicitly labelled inference.
