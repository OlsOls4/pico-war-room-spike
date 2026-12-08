package com.pico.warroom

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Loop 1, Rank 1 acceptance tests: the generalised scorer + seeded
 * incident generator. These are NEW tests — no existing test was
 * modified. All expectations are derived from the generator/scorer
 * themselves (two-seed difference, 4815 parity, perturbation flip,
 * ground-truth invariance, 20-seed decoy margin); no threshold is
 * invented — the 20-seed test reports the observed minimum margin.
 */
class GeneratorTest {

    private fun load4815(): IncidentBundle {
        val text = javaClass.classLoader!!
            .getResourceAsStream("incident-4815.json")!!
            .readBytes().decodeToString()
        return IncidentBundle.fromJson(JsonParser.parse(text) as Json.Obj)
    }

    private fun load4815Text(): String =
        javaClass.classLoader!!
            .getResourceAsStream("incident-4815.json")!!
            .readBytes().decodeToString()

    private fun topCause(bundle: IncidentBundle): RankedCause =
        Scorer.scoreBundle(bundle).ranking[0]

    private fun margin(result: ScoreResult): Double {
        val sorted = result.ranking.sortedByDescending { it.sharePercent }
        return sorted[0].sharePercent - sorted[1].sharePercent
    }

    @Test
    fun generatedBundleHasV11Shape() {
        val bundle = IncidentGenerator.generate(7L)
        assertEquals("1.1.0", bundle.formatVersion)
        assertEquals("INC-7", bundle.incidentId)
        assertEquals(7L, bundle.seed)
        assertEquals(200, bundle.logLines.size)
        assertEquals(3, bundle.causes.size)
        assertEquals("Checkout failing — 03:14", bundle.title)
        // Every cause carries its own scoring patterns.
        for (cause in bundle.causes) {
            assertTrue("${cause.id} has no support patterns", cause.supportPatterns.isNotEmpty())
            assertTrue("${cause.id} has no contradict patterns", cause.contradictPatterns.isNotEmpty())
        }
        // Ground truth is stored, and the scorer agrees with it.
        val truth = bundle.groundTruthCauseId
        assertTrue("no ground truth stored", truth != null)
        assertEquals(truth, topCause(bundle).causeId)
        // Collapse accounting still sums to 200.
        val collapse = Scorer.collapseAccounting(bundle)
        assertEquals(
            200,
            collapse.keptLines + collapse.discardedDuplicate +
                collapse.discardedStale + collapse.discardedUnrelated,
        )
    }

    @Test
    fun sameSeedIsDeterministic() {
        val a = IncidentGenerator.generate(42L)
        val b = IncidentGenerator.generate(42L)
        assertEquals(a, b)
        assertEquals(a.toJsonString(), b.toJsonString())
    }

    @Test
    fun jsonRoundTripPreservesBundleAndRanking() {
        val bundle = IncidentGenerator.generate(11L)
        val reparsed = IncidentBundle.fromJson(
            JsonParser.parse(bundle.toJsonString()) as Json.Obj,
        )
        assertEquals(bundle, reparsed)
        assertEquals(Scorer.scoreBundle(bundle), Scorer.scoreBundle(reparsed))
    }

    @Test
    fun twoSeedsProduceDifferentCorrectTopCause() {
        // Scan seeds in order; the first seed is the reference, the
        // first later seed whose correct #1 differs is the proof.
        var first: Pair<Long, String>? = null
        var second: Pair<Long, String>? = null
        for (seed in 1L..100L) {
            val bundle = IncidentGenerator.generate(seed)
            val top = topCause(bundle).causeId
            assertEquals("seed $seed: scorer top != ground truth", bundle.groundTruthCauseId, top)
            if (first == null) {
                first = seed to top
            } else if (top != first.second) {
                second = seed to top
                break
            }
        }
        assertTrue("no second seed with a different #1 in 1..100", second != null)
        val (seed1, top1) = first!!
        val (seed2, top2) = second!!
        assertNotEquals(top1, top2)
        // Different pinned evidence lines, not just a different label.
        val pinned1 = IncidentGenerator.generate(seed1).causes
            .first { it.id == top1 }.pinnedEvidence.toSet()
        val pinned2 = IncidentGenerator.generate(seed2).causes
            .first { it.id == top2 }.pinnedEvidence.toSet()
        assertNotEquals(pinned1, pinned2)
        println("TWO-SEED PROOF: seed $seed1 -> #1 $top1; seed $seed2 -> #1 $top2")
    }

    @Test
    fun parity4815StillScoresExactly() {
        // The frozen v1.0 bundle, scored through the generalised scorer
        // (patterns from the parse-time shim): same numbers as before.
        val result = Scorer.scoreBundle(load4815())
        assertEquals("C1", result.ranking[0].causeId)
        assertEquals(79.78, result.ranking[0].score, 0.001)
        assertEquals(82.9, result.ranking[0].sharePercent, 0.001)
        assertEquals("C2", result.ranking[1].causeId)
        assertEquals(10.9, result.ranking[1].sharePercent, 0.001)
        assertEquals("C3", result.ranking[2].causeId)
        assertEquals(6.2, result.ranking[2].sharePercent, 0.001)
        assertEquals(64, result.collapse.keptLines)
        assertEquals(119, result.collapse.discardedDuplicate)
        assertEquals(9, result.collapse.discardedStale)
        assertEquals(8, result.collapse.discardedUnrelated)
    }

    @Test
    fun perturbationFlipsGeneratedRanking() {
        // Neutralise the true cause's key evidence lines on a generated
        // seed: every log line matching the true cause's support
        // patterns becomes a healthy INFO line. The ranking must flip.
        var found: Triple<Long, String, Int>? = null
        for (seed in 1L..50L) {
            val bundle = IncidentGenerator.generate(seed)
            val truth = bundle.groundTruthCauseId!!
            val patterns = bundle.causes.first { it.id == truth }.supportPatterns
            fun matches(msg: String) =
                patterns.any { it.lowercase() in msg.lowercase() }
            var neutralised = 0
            val perturbed = bundle.copy(
                logLines = bundle.logLines.map { ln ->
                    if (matches(ln.message)) {
                        neutralised++
                        ln.copy(message = "${ln.service} ok 200 36ms", level = "INFO")
                    } else ln
                },
            )
            if (neutralised > 0 && topCause(perturbed).causeId != truth) {
                found = Triple(seed, truth, neutralised)
                break
            }
        }
        assertTrue("no seed in 1..50 flipped under perturbation", found != null)
        val (seed, truth, neutralised) = found!!
        println(
            "PERTURBATION PROOF: seed $seed, true cause $truth, " +
                "$neutralised evidence lines neutralised -> #1 flipped",
        )
    }

    @Test
    fun groundTruthInvarianceOnGeneratedBundle() {
        val bundle = IncidentGenerator.generate(7L)
        val expected = Scorer.scoreBundle(bundle)
        val truth = bundle.groundTruthCauseId!!
        val other = bundle.causes.first { it.id != truth }.id

        // Flip the ground-truth field: ranking must not move.
        assertEquals(expected, Scorer.scoreBundle(bundle.copy(groundTruthCauseId = other)))
        // Delete the ground-truth field: ranking must not move.
        assertEquals(expected, Scorer.scoreBundle(bundle.copy(groundTruthCauseId = null)))

        // Same, through JSON: flip the field in the serialised text.
        val json = bundle.toJsonString()
        val flipped = IncidentBundle.fromJson(
            JsonParser.parse(
                json.replace(
                    "\"ground_truth_cause_id\":\"$truth\"",
                    "\"ground_truth_cause_id\":\"$other\"",
                ),
            ) as Json.Obj,
        )
        assertEquals(expected, Scorer.scoreBundle(flipped))
        // And with the field deleted from the JSON entirely.
        val deleted = IncidentBundle.fromJson(
            JsonParser.parse(
                json.replace(",\"ground_truth_cause_id\":\"$truth\"", ""),
            ) as Json.Obj,
        )
        assertEquals(expected, Scorer.scoreBundle(deleted))
    }

    @Test
    fun decoyMarginAcross20Seeds() {
        // The true cause must win on every seed, by a real margin.
        // No threshold is invented here: the test asserts a win and
        // REPORTS the minimum observed margin.
        var minMargin = Double.MAX_VALUE
        var minSeed = -1L
        val rows = ArrayList<String>()
        for (seed in 1L..20L) {
            val bundle = IncidentGenerator.generate(seed)
            val result = Scorer.scoreBundle(bundle)
            val top = result.ranking[0]
            assertEquals(
                "seed $seed: scorer top != ground truth",
                bundle.groundTruthCauseId, top.causeId,
            )
            val m = margin(result)
            rows += "seed $seed template=${IncidentGenerator.templateFor(seed)} " +
                "#1=${top.causeId} ${top.sharePercent}% " +
                "#2=${result.ranking[1].causeId} ${result.ranking[1].sharePercent}% " +
                "margin=${"%.1f".format(m)}pp"
            if (m < minMargin) {
                minMargin = m
                minSeed = seed
            }
        }
        assertTrue("minimum decoy margin must be positive", minMargin > 0.0)
        for (row in rows) println("DECOY-MARGIN $row")
        println("DECOY-MARGIN MINIMUM: ${"%.1f".format(minMargin)}pp (seed $minSeed)")
    }

    @Test
    fun unknownCauseIdDoesNotCrash() {
        // A v1.1 cause with an id the code has never seen scores by its
        // bundle patterns — no error().
        val bundle = IncidentGenerator.generate(7L)
        val mystery = Cause(
            id = "C9",
            title = "Mystery cause",
            linkedService = "auth",
            pinnedEvidence = emptyList(),
            contradictingEvidence = emptyList(),
            supportPatterns = listOf("mystery-token"),
            contradictPatterns = listOf("mystery-cleared"),
        )
        val extended = bundle.copy(causes = bundle.causes + mystery)
        val result = Scorer.scoreBundle(extended) // must not throw
        assertEquals(4, result.ranking.size)
        assertTrue(result.ranking.any { it.causeId == "C9" })
        assertEquals(emptyList<LogLine>(), Scorer.supportLines(bundle, "C9"))
        assertEquals(emptyList<LogLine>(), Scorer.contradictLines(bundle, "C9"))

        // Same through the parse path: rename C3 to C9 in the
        // frozen bundle text AND strip its patterns. Loop 9 (v1.1):
        // the patterns now travel WITH the cause in the bundle, so
        // renaming alone keeps C3's patterns and it still scores
        // 5.93 — a genuinely unknown cause is one with NO patterns,
        // which must score at the floor instead of crashing.
        val renamed = IncidentBundle.fromJson(
            JsonParser.parse(
                load4815Text()
                    .replace("\"id\": \"C3\"", "\"id\": \"C9\"")
                    .replace(
                        "\"support_patterns\": [\n        \"config drift\",\n        \"first ERROR after deploy\",\n        \"finished;\"\n      ]",
                        "\"support_patterns\": []",
                    )
                    .replace(
                        "\"contradict_patterns\": [\n        \"finished clean\",\n        \"no errors from new code paths\",\n        \"health checks passing\",\n        \"pre-dates deploy\"\n      ]",
                        "\"contradict_patterns\": []",
                    ),
            ) as Json.Obj,
        )
        val renamedResult = Scorer.scoreBundle(renamed) // must not throw
        val c9 = renamedResult.ranking.first { it.causeId == "C9" }
        assertEquals(0.5, c9.score, 0.001)
        assertEquals("C1", renamedResult.ranking[0].causeId)
    }
}
