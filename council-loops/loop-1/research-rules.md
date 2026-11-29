# War-Room — Rules & Organizer Announcements (Loop 1, Researcher 1)

**Access date:** 29 Nov 2026 (all pages fetched/crawled 29 Nov 2026, ~14:17 UTC).
**Sources read in full:** Devpost Official Rules, Devpost main page, picospaceprogram.com, app.picospaceprogram.com.
**Prior baseline:** facts as re-verified 26 Nov 2026 (per task brief).

## Verdict

**No rule change blocks War-Room, but two gotchas are now sharper than the 26 Nov summary had them, and one is new.**

1. **Most consequential — the "Best use of OpenAI" prize does not exist in the binding rules.** picospaceprogram.com still lists "Best use of OpenAI" ($1,500 + $1,000) in its bonus-awards section, but the Devpost Official Rules §8 prize table has no OpenAI prize at all — it has Best Use of Agentic Workflow instead. The landing page is internally inconsistent (its first bonus list omits Agentic Workflow; its second prize-pool section includes Agentic Workflow but not OpenAI). Rules §11.6 states the Official Rules prevail over all other hackathon materials in any discrepancy. **Plan on 32 prizes / $50,000 exactly as the rules table states; do not count on an OpenAI lane.** War-Room's real bonus lane is Agentic Workflow ($1,500 winner / $1,000 runner-up).
2. **The social post is worded as a general entry requirement on the Devpost main page, while the rules treat it as Most Viral-only.** Main page "WHAT TO SUBMIT" says "To enter, publish at least one public post … tagging PICO … and including #PICOSpaceProgram." Rules §6 makes the post a condition only of the Most Viral prize. Rules prevail (§11.6), so it is probably not a hard entry gate — but the cost of publishing one post is ~zero and it also enters the $500 Most Viral lane, so **publish the post and link it in the form regardless**.
3. **New since 26 Nov: Mission Control now names a "Claude subscription" as a perk, but sign-in is still not open.** Finale invitations (up to 20 finalists) require registration at app.picospaceprogram.com by 1 Feb 2027 (Rules §8). If sign-in stays closed into January, that gate becomes a risk to chase on Discord — it is not a risk today.

Everything else material is unchanged from 26 Nov: deadlines, 4×25% rubric, emulator-only submissions, $50,000 / 32 prizes, UK eligibility.

---

## 1. Mandatory gates vs scored criteria

### Mandatory gates (fail = disqualification / Stage One pass-fail)

| # | Gate | Source | War-Room |
|---|------|--------|----------|
| G1 | 18+, legal resident of UK (or other listed country) at time of entry; solo OK | Rules §3 — https://pico-space-program.devpost.com/rules | **PASS** — Olly, UK, 18+ |
| G2 | Devpost account + registration ("Join Hackathon"); active PICO developer account; join official Discord by time of submission | Rules §4 — https://pico-space-program.devpost.com/rules | **PASS (to confirm at submit)** — PICO developer account and Discord join are required; verify both are done before 1 Feb |
| G3 | Working spatial app for PICO Platform, built with PICO Spatial SDK (Android/Kotlin) or Unity/other engine building for PICO; runs on PICO Platform **or official PICO emulator** | Rules §4 — https://pico-space-program.devpost.com/rules | **PASS** — Android/Kotlin + Spatial SDK, running on official emulator (emulator-5554, confirmed 29 Nov) |
| G4 | **Emulator-only per main page:** "Only PICO emulator-based submissions are accepted. Submissions with headset-based apps or videos are not required." Rules say Platform *or* emulator — both satisfied by emulator | Main page — https://pico-space-program.devpost.com/ | **PASS** — emulator build + emulator screen recording |
| G5 | Project newly created during Submission Period (from 18 Nov 2026) or, if pre-existing, ported/significantly updated after 18 Nov, with explanation | Rules §4 — https://pico-space-program.devpost.com/rules | **PASS** — built from 26 Nov 2026, entirely inside the period |
| G6 | GitHub repo URL with source, assets, build/run instructions; **relevant license visible in the About section**; public or private (private → add `@picospaceprogram-judge` as read-only collaborator). Repo **must remain accessible and contents unchanged until Winner Announcement** (except §5 permitted mods) | Rules §4 — https://pico-space-program.devpost.com/rules | **TO DO at submit** — repo exists; confirm license in About section + collaborator if private; freeze after submit |
| G7 | Installable APK as a repo release or download link; **must remain available and unchanged until Winner Announcement** | Rules §4 — https://pico-space-program.devpost.com/rules | **TO DO at submit** — APK (md5 f1ac339f) exists; attach as release, do not rebuild/replace after submit |
| G8 | Testing instructions sufficient for judges to install and run on PICO Platform or official emulator; project free of charge, without restriction, until winners announced | Rules §4 — https://pico-space-program.devpost.com/rules | **TO DO at submit** — write install/run instructions into repo + form |
| G9 | Demo video: **< 3 minutes** (judges not required to watch beyond 3 min), **publicly visible on YouTube**, link in form, **must include footage of the project running on the PICO Platform or official emulator**; no third-party trademarks / copyrighted music without permission | Rules §4 — https://pico-space-program.devpost.com/rules | **PASS (to confirm at submit)** — 60s screen recording is real captured emulator footage, under 3 min; must be public on YouTube, not unlisted |
| G10 | Text description: inspiration, **how built including which AI tools and models were used and how (if any)**, track + award categories, future plans | Rules §4 — https://pico-space-program.devpost.com/rules | **TO DO at submit** — AI disclosure is mandatory text; Agentic lane additionally requires the video to explain AI-agent use (see G12) |
| G11 | All materials in English or with English translation | Rules §4 — https://pico-space-program.devpost.com/rules | **PASS** |
| G12 | **Agentic Workflow lane gate (Stage One):** project built with AI-assisted development workflows "such as the PICO CLI with an AI coding agent". Sponsor **may request prompt logs or chat history** as evidence. Entrants in this lane **must also explain in the demo video how they used the AI agent** to build the project | Rules §4, §6 Stage One — https://pico-space-program.devpost.com/rules | **PASS, with evidence to preserve** — built by AI agents (Muse) with pico-cli 0.7.0 installed/used for emulator setup; "such as" is non-exclusive, so Muse + pico-cli qualifies. Must: (a) keep prompt logs / build history retrievable, (b) add a video segment explaining the agent build, (c) name tools/models in the text description |
| G13 | Content standards: comply with PICO Developer Terms + Content Guidelines; no malware, **false or deceptive content**, hate, porn, unlawful material; suitable for public audience; no commercial advertising / third-party branding; no identifiable people other than entrants | Rules §4 — https://pico-space-program.devpost.com/rules | **PASS, with one labelling action** — see §3 below on seeded data |
| G14 | Public tools only; **unreleased PICO tools/features not permitted** | Rules §4 — https://pico-space-program.devpost.com/rules | **PASS** — pico-cli / SDK / emulator are public releases |
| G15 | Original work; entrant owns original contributions; all licences/permissions for third-party materials; open source allowed if licence complied with and submission enhances/builds on it. Sponsor may request written proof of ownership/licensing | Rules §4 — https://pico-space-program.devpost.com/rules | **PASS (presumed)** — original code; confirm third-party licences (SDK, any libraries) are complied with and listed |
| G16 | No financial/preferential support from Sponsor/Administrator/PICO in developing the project (funding, contract, commercial licence). **Expressly not** preferential support: access to curriculum, AI credits, demo devices, developer tools, program benefits | Rules §4 — https://pico-space-program.devpost.com/rules | **PASS** — no sponsor funding; any future AI credits would not count against this |
| G17 | Up to 5 submissions per entrant, each unique and substantially different | Rules §4 — https://pico-space-program.devpost.com/rules | **PASS** — one submission planned |
| G18 | Submission must function as depicted in video/description; must install and run consistently | Rules §4 — https://pico-space-program.devpost.com/rules | **PASS (as of 29 Nov emulator run)** — re-verify the exact submitted APK before submitting, from a clean copy |
| G19 | Judges need not test; may judge on text, images, video alone | Rules §4 — https://pico-space-program.devpost.com/rules | **Implication, not a gate** — video + description must carry the entry even if nobody installs the APK |

### Scored criteria (Stage Two, after Stage One pass/fail)

Stage One is pass/fail: project complete, runs as submitted, reasonably fits theme, reasonably applies required PICO tools (+ Agentic/Frontier check that AI-assisted workflows were used). Stage Two scores all passers on four **equally weighted** criteria, 25% each (Rules §6; identical on main page and picospaceprogram.com):

| Criterion (25% each) | What it rewards | War-Room read |
|---|---|---|
| Innovation & Creativity | Originality; use of PICO spatial capabilities (multi-window layouts, passthrough, hand/eye input, scene understanding) | Concept is original (on-call incident room); spatial use is multi-window layout — the weakest spatial element vs passthrough/hand-tracking entries. The triage/time-axis is the differentiator, not spatial novelty |
| Spatial Experience Design | User journey: intuitive navigation, clear onboarding, interactions that make sense in space, not a flat screen | 200→3 triage + collapse + time axis reads as a spatial dashboard; grab/scrub interaction still unproven (adb tap did not register 29 Nov) — this is the criterion it hits |
| Technical Implementation | Reliability/performance on PICO Platform or emulator; correct use of Spatial SDK / engine; where used, effective use of AI-assisted workflows and PICO CLI (required for Agentic + Frontier lanes) | Emulator run confirmed live 29 Nov; SDK use is standard; agentic workflow is the lane story |
| Polish & Presentation | Visual cohesion, sound, UI/UX, quality of submission materials. **"Videos should show real captured gameplay, not AI-generated footage standing in for the app"** | Real emulator footage exists (60s recording); no AI-generated footage may substitute. Sound is an open gap (no audio noted in build) |

Judging notes: AI tools may assist screening/evaluation, but **all judging decisions are made by human judges**; judges may change before/during judging; judging may run in multiple rounds/panels (Rules §6). Tie-break: judges vote on tied submissions. Most Viral is judged separately, on total public engagement counted in a single review on **2 Feb 2027** (engagement after a post's count is recorded does not count; paid/bought/bot engagement = disqualification).

### Prize conditions

- Total **$50,000, 32 prizes** (Rules §8): Android 1st $10,000 / 2nd $5,000 / 3rd–10th $1,000×8; Unity 1st $5,000 / 2nd $2,000 / 3rd–10th $1,000×8; Best Use of Frontier Models $1,500/$1,000; **Best Use of Agentic Workflow $1,500/$1,000**; Best Mobile App Port $1,500/$1,000; Best XR App Port $1,500/$1,000; Most Viral on Social $500×4.
- **Max 2 prizes per entrant, max 1 per track/category**, regardless of number of submissions (Rules §8). War-Room's realistic ceiling: Android track prize + Agentic Workflow = 2.
- Sponsor may reassign a project to another track at any time (Rules §4).
- Winner verification: identity/qualifications/role verified; prize affidavit + required forms due **within 10 business days** of receipt; **respond to winner notification within 7 days** or risk disqualification; government ID may be required; prizes delivered within ~60 days of completed forms; non-US winners may need **W-8BEN** (UK winner — expect this); US winners $600+ paid by Devpost get a 1099 (Rules §8).
- Finale: up to **20 finalists**, selected from the highest-scoring **potential prize winners** whose entrant/representative **registered at app.picospaceprogram.com by 1 Feb 2027**; notified by email no later than 7 days after judging ends; 1 person per finalist, travel covered as stated in invitation; **presenting at the finale does not affect judging, prize eligibility or placement**; travel open to finalists based in North America & Europe per landing page (UK qualifies). (Rules §8; https://picospaceprogram.com/)
- Program benefits (curriculum, AI credits, demo-device access, finale invite) are **not prizes**: no cash value, non-transferable, at sponsor's discretion, subject to availability (Rules §8).
- Rules prevail over any other hackathon material in a discrepancy (Rules §11.6); sponsor may amend rules for legitimate reasons if not materially disadvantaging entrants, posted on the hackathon website (Rules §11.5).

### Edit-after-submission policy

- Drafts may be saved/edited on Devpost **before the end of the Submission Period**; once the period ends, **no changes or alterations** to the submission (portfolio updates still allowed) (Rules §5).
- After the period, sponsor/Devpost may permit modification only to add/remove/replace material that potentially infringes a third-party mark/right, discloses PII/confidential info, or is otherwise inappropriate — modified submission must remain substantively the same (Rules §5).
- Repo + APK must remain accessible and **unchanged until the Winner Announcement** (Rules §4). Practical consequence: freeze the repo/APK at submit; any post-submit fix needs sponsor permission and is effectively unavailable.
- **Opt-out worth knowing:** non-public source code may be uploaded to an external AI service for screening/evaluation unless the entrant notifies the sponsor at [email protected] **before the end of the Submission Period** (Rules §7). If Olly objects, email before 1 Feb.

---

## 2. What changed since 26 Nov 2026

| Item | 26 Nov baseline | 29 Nov status | Meaning |
|---|---|---|---|
| Mission Control registration | "Coming soon" | **Still "Coming soon — Sign in with GitHub opens shortly"** (https://app.picospaceprogram.com/, fetched 29 Nov). Wording changed: perks now listed as "Claude subscription ✦ Generative AI credits ✦ Badges and perks ✦ Get featured by PICO" (was "Free AI credits ✦ Badges and rewards ✦ Get featured by PICO") | No action possible yet. Watch item: finale eligibility requires Mission Control registration by 1 Feb 2027 (Rules §8). If still closed in January, raise on Discord |
| AI-credit terms | Unpublished, expected first week of December | **Still unpublished.** picospaceprogram.com (updated 2026-11-25T15:31:33+01:00): "Frontier model credits. Eligibility and application details coming in December." / "In December, the first 200 submissions get free AI credits from leading providers." / ">$100" frontier credits. Devpost main page: "How the conditions and distribution work will be published on Discord" | No change; still a December announcement to watch. War-Room does not depend on credits (build already done with Olly's own models) |
| Devpost gallery / entries | Gallery unpublished, ~420 registered participants | **Gallery status NOT confirmed.** No submissions gallery surfaced in the fetched main page text or in search; no gallery URL was returned by search, so it could not be verified by text fetch (Devpost galleries are JS-driven). **Participants up: ~495 registered** (LaunchPanda, checked 29 Nov 2026 — https://www.launchpanda.dev/vibe-jams/build-with-ai-pico-space-program; Devpost portfolio-page crawls from the last 2–4 days show 417–495, rising) | Field grew ~420 → ~495 in 3 days. Gallery needs a live-browser check to confirm whether entries are visible yet |
| Kickoff / schedule | Kickoff pending (24 Nov) | **Kickoff held 24 Nov 2026, 10:00–12:15 PT** (Luma — https://luma.com/g2wipwwq). XR Bootcamp Threads post 25 Nov: kickoff with **400 hackers**; timeline graphic: NOV 24 kickoff, **EARLY DEC program perks announced**, FEB 1 submissions close 12 PM PT, LATE FEB winners announced (https://www.threads.com/@xrbootcamp/post/DgLHyTHkuFC) | Confirms "early Dec" as the perks/credits announcement window. No deadline or track change |
| Team matchmaking | Not noted | **Online team matchmaking Mon, Nov 30** (Devpost main page) | Irrelevant to solo War-Room; confirms organiser activity |
| picospaceprogram.com | — | **Updated 2026-11-25T15:31:33+01:00** (page footer). Content now includes the "Best use of OpenAI" bonus award in one section and "Best use of Agentic Work" in the prize-pool section — internally inconsistent (see verdict) | Landing-page prize lists cannot be trusted; rules table governs |
| Rules text | As summarised 26 Nov | **No material change detected** in the sections re-read (dates, eligibility, tracks, prizes, rubric, submission requirements all match the 26 Nov summary). Note: no line-by-line diff against a 26 Nov snapshot was possible — this is a match against the brief's summary, not a formal diff | No action; re-check rules again in January in case of amendment under §11.5 |
| "Best use of OpenAI" | Appears only on picospaceprogram.com, not in Devpost rules | **Still true, and now confirmed sharper:** OpenAI award appears twice on the landing page but nowhere in Rules §8; conversely Agentic Workflow is in the rules and in one landing-page section but missing from the landing page's first bonus list | Do not pitch War-Room at an OpenAI lane; Agentic Workflow is the binding lane |

No new announcements, deadline changes, or track changes were found in search (queries: XR Bootcamp / PICO Space Program December 2026 announcements; Devpost submissions gallery; Mission Control / AI credits).

---

## 3. Rules affecting War-Room specifically

1. **Agentic Workflow lane — what it requires.** Rules §4/§6/§8: built "through agentic AI development workflows, such as the PICO CLI with an AI coding agent". The "such as" makes PICO CLI + a named agent (Claude Code, Codex, Cursor, Copilot on the main page) illustrative, not exclusive — Muse agent + pico-cli qualifies. But Stage One explicitly checks the workflow was used, and the sponsor may demand prompt logs/chat history. **Actions: preserve the build prompt history; name the agent + pico-cli version in the description; include a video segment explaining how the AI agent built the project.**
2. **Seeded/synthetic incident data — no rule requires real data, and none bans synthetic data.** No rule mentions real vs synthetic/seeded data. The only adjacent rule is the content standard banning "false or deceptive content" (Rules §4). War-Room's 200 log lines are openly a seeded demo scenario, not presented as a real incident — that is not deceptive. **Action: label the data as seeded/synthetic demo data in the video and description** ("200 seeded log lines, simulated incident") so no judge reads it as fabricated real-world evidence. Do not claim real users, real incidents, or real triage outcomes.
3. **AI-generated UI / AI assistance disclosure.** There is no separate "AI-generated UI" disclosure rule. The disclosure duty is: list AI tools and models used in the text description (mandatory if any were used; required for Agentic/Frontier lanes), explain agent use in the video (Agentic/Frontier lanes), and keep prompt logs available on request (Rules §4). **There is no rule requiring disclosure that UI art/layout was AI-generated**, and no rule against AI-generated UI. Note the video rule cuts the other way: the video must show **real captured** app footage, not AI-generated footage standing in for the app (Rules §6, Polish & Presentation) — the 60s emulator recording satisfies this; do not use AI-generated video in the demo.
4. **Frontier Models lane — do NOT claim it.** "Best Use of Frontier Models" requires frontier AI models **integrated into the app**, powering what users see/do in the spatial experience (Rules §8; main page). War-Room's triage is a local deterministic/seeded computation, not a live frontier model inside the app — the model was used to *build* the app, which is the Agentic Workflow lane, not Frontier Models. Claiming Frontier Models would fail Stage One's lane check.
5. **Social post — publish it.** See verdict item 2: main page words it as an entry requirement; rules make it Most Viral-only. Publish one public post (X @PICOXR + #PICOSpaceProgram, in-window 18 Nov 2026–1 Feb 2027), put the link in the form. It costs nothing and covers both readings plus the $500 lane.
6. **Freeze discipline.** Repo + APK frozen from submit to winner announcement (~25 Feb). Any "one more fix" after 1 Feb needs sponsor permission and is effectively impossible. The 29 Nov emulator run is the clean-copy verification — re-run it against the exact APK that will be submitted, before submitting.
7. **Finale gate.** Top-20 finalist invite requires Mission Control registration by 1 Feb 2027. Mission Control sign-in is still closed — calendar watch for December/January.
8. **No headset needed — confirmed twice.** Main page (emulator-only) and rules (Platform or emulator). War-Room's emulator-only evidence is fully compliant; do not spend effort on device footage.

---

## 4. Unknowns / not verified

- **Devpost submissions gallery:** could not verify whether the gallery is live or how many entries are visible — no gallery URL was returned by search and the text fetch of the main page shows no entries list. Needs a live-browser check (subagent cannot do this).
- **Formal rules diff vs 26 Nov:** no 26 Nov snapshot of the rules text was available to diff against; "no material change" is judged against the brief's summary, not a line diff.
- **Discord announcements:** Discord is not accessible to this research (no login); AI-credit terms and perks are promised "on Discord" in December — anything announced there only is not covered here.
- **PICO Developer Terms / Content Guidelines:** incorporated by reference (Rules §14) but not read; War-Room is a benign productivity demo, so no specific conflict is expected, but they were not verified line by line.
- **Whether pico-cli was used in the *build* workflow vs only emulator launch:** memory records pico-cli 0.7.0 installed and used to boot the emulator/AVD. If the Agentic lane evidence is ever challenged, the strongest proof is agent build logs + pico-cli invocation history — confirm what is actually on disk before submitting.
- **Participant count precision:** ~495 is from LaunchPanda (checked 29 Nov) and corroborated by rising Devpost crawl figures (417–495 across recent crawls); Devpost's own live counter was not read directly.
- **"Best use of OpenAI" prize:** unresolved discrepancy between landing page and binding rules; rules prevail, but the organiser could amend the rules (§11.5) or clarify on Discord. Worth one Discord question only if the lane matters — it does not for War-Room.

---

## Sources (all accessed 29 Nov 2026)

- Official Rules: https://pico-space-program.devpost.com/rules
- Devpost main page: https://pico-space-program.devpost.com/
- Program site: https://picospaceprogram.com/ (updated 2026-11-25T15:31:33+01:00)
- Mission Control: https://app.picospaceprogram.com/
- Kickoff event: https://luma.com/g2wipwwq (24 Nov 2026, 10:00–12:15 PT)
- XR Bootcamp timeline/kickoff post: https://www.threads.com/@xrbootcamp/post/DgLHyTHkuFC (25 Nov 2026)
- Participant count: https://www.launchpanda.dev/vibe-jams/build-with-ai-pico-space-program (checked 29 Nov 2026, 495 registered)
