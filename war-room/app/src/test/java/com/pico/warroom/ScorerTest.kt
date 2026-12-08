package com.pico.warroom

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The Kotlin scorer must reproduce the Python scorer (w1/scorer.py)
 * exactly on the frozen bundle incident-4815.json. Expected values are
 * taken from `python3 scorer.py incident-4815.json` and W1's README —
 * not invented here.
 */
class ScorerTest {

    private fun loadBundle(): IncidentBundle {
        val text = javaClass.classLoader!!
            .getResourceAsStream("incident-4815.json")!!
            .readBytes().decodeToString()
        return IncidentBundle.fromJson(JsonParser.parse(text) as Json.Obj)
    }

    private fun loadBundleText(): String =
        javaClass.classLoader!!
            .getResourceAsStream("incident-4815.json")!!
            .readBytes().decodeToString()

    @Test
    fun bundleParsesWith200LinesAnd3Causes() {
        val bundle = loadBundle()
        assertEquals("INC-4815", bundle.incidentId)
        assertEquals(4815L, bundle.seed)
        assertEquals(200, bundle.logLines.size)
        assertEquals(3, bundle.causes.size)
        assertEquals("1.1.0", bundle.formatVersion) // Loop 9: bundle migrated to 1.1.0
        assertEquals("Payment gateway timeout", bundle.causes[0].title)
        assertEquals("Database connection pool exhausted", bundle.causes[1].title)
        assertEquals("Bad deploy v2.14.3", bundle.causes[2].title)
    }

    @Test
    fun rankingMatchesPythonScorerExactly() {
        val result = Scorer.scoreBundle(loadBundle())
        assertEquals(3, result.ranking.size)

        val c1 = result.ranking[0]
        assertEquals("C1", c1.causeId)
        assertEquals(1, c1.rank)
        assertEquals(79.78, c1.score, 0.001)
        assertEquals(82.9, c1.sharePercent, 0.001)
        assertEquals(48, c1.support)
        assertEquals(48, c1.supportInWindow)
        assertEquals(2, c1.contradict)
        assertEquals(48, c1.pinnedMatched)

        val c2 = result.ranking[1]
        assertEquals("C2", c2.causeId)
        assertEquals(2, c2.rank)
        assertEquals(10.5, c2.score, 0.001)
        assertEquals(10.9, c2.sharePercent, 0.001)
        assertEquals(4, c2.support)
        assertEquals(5, c2.contradict)
        assertEquals(4, c2.pinnedMatched)

        val c3 = result.ranking[2]
        assertEquals("C3", c3.causeId)
        assertEquals(3, c3.rank)
        assertEquals(5.93, c3.score, 0.001)
        assertEquals(6.2, c3.sharePercent, 0.001)
        assertEquals(2, c3.support)
        assertEquals(1, c3.supportInWindow)
        assertEquals(6, c3.contradict)
        assertEquals(2, c3.pinnedMatched)
    }

    @Test
    fun collapseAccountingAddsUpTo200() {
        val collapse = Scorer.collapseAccounting(loadBundle())
        assertEquals(200, collapse.totalLines)
        assertEquals(64, collapse.keptLines)
        assertEquals(119, collapse.discardedDuplicate)
        assertEquals(9, collapse.discardedStale)
        assertEquals(8, collapse.discardedUnrelated)
        assertEquals(3, collapse.causes)
        assertEquals("200 lines -> 3 causes", collapse.label)
        assertEquals(
            200,
            collapse.keptLines + collapse.discardedDuplicate +
                collapse.discardedStale + collapse.discardedUnrelated,
        )
    }

    @Test
    fun collapseLabelNeverReadsZeroLogLines() {
        val collapse = Scorer.collapseAccounting(loadBundle())
        assertFalse(collapse.label.contains("0 log lines"))
    }

    @Test
    fun scorerIsDeterministic() {
        val bundle = loadBundle()
        assertEquals(Scorer.scoreBundle(bundle), Scorer.scoreBundle(bundle))
        assertEquals(
            Scorer.collapseAccounting(bundle),
            Scorer.collapseAccounting(bundle),
        )
    }

    @Test
    fun scorerNeverReadsGroundTruth() {
        val bundle = loadBundle()
        val expected = Scorer.scoreBundle(bundle)

        // Change the ground-truth field: ranking must not move.
        val changed = IncidentBundle.fromJson(
            JsonParser.parse(
                loadBundleText().replace(
                    "\"ground_truth_cause_id\": \"C1\"",
                    "\"ground_truth_cause_id\": \"C3\"",
                ),
            ) as Json.Obj,
        )
        assertEquals(expected, Scorer.scoreBundle(changed))

        // Delete the ground-truth field entirely: the parser does not
        // require it and the ranking is identical.
        val deleted = IncidentBundle.fromJson(
            JsonParser.parse(
                loadBundleText().replace(
                    ",\n  \"ground_truth_cause_id\": \"C1\"",
                    "",
                ),
            ) as Json.Obj,
        )
        assertEquals(expected, Scorer.scoreBundle(deleted))
    }

    @Test
    fun neutralisingTimeoutLinesFlipsRanking() {
        // Perturbation A from W1 (test_scorer.py, exact port): the 41
        // "connect timeout after 30s" lines become healthy INFO lines.
        // The scorer must notice — C2 takes the top spot.
        val bundle = loadBundle()
        var neutralisedCount = 0
        val neutralised = bundle.copy(
            logLines = bundle.logLines.map { ln ->
                if ("connect timeout after 30s" in ln.message) {
                    neutralisedCount++
                    ln.copy(message = "pay-gw ok 200 36ms", level = "INFO")
                } else ln
            },
        )
        assertEquals(41, neutralisedCount)
        val result = Scorer.scoreBundle(neutralised)
        assertEquals("C2", result.ranking[0].causeId)
        assertEquals(91.3, result.ranking[0].sharePercent, 0.001)
        assertEquals(4.3, result.ranking[1].sharePercent, 0.001)
        assertEquals(4.3, result.ranking[2].sharePercent, 0.001)
    }

    @Test
    fun removingDbPoolEvidenceKeepsTopCause() {
        // Perturbation B from W1 (exact port): the 4 db-pool evidence
        // lines become healthy INFO lines. C1 must stay top; C2 collapses.
        val bundle = loadBundle()
        var removedCount = 0
        val perturbed = bundle.copy(
            logLines = bundle.logLines.map { ln ->
                if (ln.service == "db" &&
                    ("pool" in ln.message || "connection wait" in ln.message)
                ) {
                    removedCount++
                    ln.copy(message = "db query ok 11ms", level = "INFO")
                } else ln
            },
        )
        assertEquals(4, removedCount)
        val result = Scorer.scoreBundle(perturbed)
        assertEquals("C1", result.ranking[0].causeId)
        assertEquals(92.5, result.ranking[0].sharePercent, 0.001)
        assertEquals("C3", result.ranking[1].causeId)
        assertEquals(6.9, result.ranking[1].sharePercent, 0.001)
        assertEquals("C2", result.ranking[2].causeId)
        assertEquals(0.6, result.ranking[2].sharePercent, 0.001)
        val c2Before = Scorer.scoreBundle(bundle).ranking.first { it.causeId == "C2" }
        val c2After = result.ranking.first { it.causeId == "C2" }
        assertTrue(c2After.score < c2Before.score)
    }

    @Test
    fun rejectReranksSurvivorsWithRenormalisedShares() {
        // W1 contract: dropping C3 gives C1 88.4%, C2 11.6%.
        val result = Scorer.scoreBundle(loadBundle(), rejectedIds = setOf("C3"))
        assertEquals(2, result.ranking.size)
        assertEquals("C1", result.ranking[0].causeId)
        assertEquals(88.4, result.ranking[0].sharePercent, 0.001)
        assertEquals("C2", result.ranking[1].causeId)
        assertEquals(11.6, result.ranking[1].sharePercent, 0.001)
    }
}
