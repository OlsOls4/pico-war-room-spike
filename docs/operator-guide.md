# War-Room operator guide

How an on-call operator reads the room, beat by beat. Numbers are
from the frozen demo bundle (Build 28, 210/210 tests); the full
accounting behind them is in the
[frozen bundle contract](bundle-contract.md), and the step-by-step
reproduction is the [demo arc checklist](demo-arc-checklist.md).

## 1. The collapse

The room opens on 200 seeded log lines. War-Room collapses them
into three ranked causes, so the operator's first decision is not
"which line matters?" but "which cause do I trust?" Ranking is
shown, not hidden: the top cause carries the bulk of the evidence,
and the split is visible before anything is applied.

## 2. The reject path

Ranking alone is not proof. The reject path shows what the room
ruled out: in the frozen bundle, 88.4% of lines are accounted for
by the ranked causes and 11.6% are rejected as noise or
consequence rather than cause. If that rejected share looks wrong
for the incident in front of you, that is the moment to distrust
the ranking — before applying a fix, not after.

## 3. Grab the cause, apply the fix

Each ranked cause carries a prepared fix. Grabbing the cause
applies it: the gesture is deliberate and spatial, so applying a
fix is a physical commitment, not a stray click. Nothing is
applied automatically — the room proposes, the operator disposes.

## 4. Scrub the time axis

After the fix, the walkable time axis scrubs from fault to
recovery. This is the verification step: walk the timeline and
watch the incident state change, rather than trusting a green
tick. If recovery does not follow the fix on the axis, the cause
was wrong and the ranking needs a second look.

## What the room does not do

War-Room does not page anyone, open tickets, or apply fixes on its
own. It is a triage surface: collapse, reject, grab, scrub. The
operator stays accountable for every action taken in it.
