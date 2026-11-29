package com.pico.warroom

import java.time.Duration
import java.time.Instant
import kotlin.random.Random

/**
 * Seeded incident generator (Loop 1, Rank 1) — bundle format 1.1.0.
 *
 * A seed (integer, shown on screen in Wave 2 as e.g. "Incident #4815")
 * drives a seeded [Random] that fills one of three fault templates:
 *
 * - [FaultTemplate.UPSTREAM_TIMEOUT] — pay-gw connect timeouts +
 *   checkout upstream 504s (the incident-4815 shape).
 * - [FaultTemplate.DB_POOL_EXHAUSTION] — db connection-wait timeouts
 *   with the pool pinned at 39/40.
 * - [FaultTemplate.BAD_DEPLOY] — new-code-path errors from deploy
 *   v2.14.3 with config drift.
 *
 * Every incident has one true cause and two plausible decoys that
 * share surface symptoms — checkout 502/504 errors appear in all
 * three templates, a deploy went out at 03:13:58 in all three, and
 * the db pool runs hot in all three — so the triage cannot be guessed
 * from the symptom alone. Only the pinned evidence discriminates:
 * the true cause gets ~36–42 signature lines in the window, each
 * decoy gets 2–11 weak support lines plus real contradicting lines.
 *
 * Shape mirrors incident-4815.json exactly: 200 log lines, same
 * services, same 03:14–03:16 incident window, same baseline /
 * recovery structure, per-minute service_states 03:14–03:21, one fix
 * for the true cause. The bundle carries per-cause scoring patterns
 * (v1.1) and ground truth — which the scorer never reads (proved by
 * GeneratorTest: flipping/deleting it does not move the ranking).
 *
 * Deterministic: the same seed always produces the same bundle.
 * Stdlib only, no network, no LLM.
 */
enum class FaultTemplate {
    UPSTREAM_TIMEOUT,
    DB_POOL_EXHAUSTION,
    BAD_DEPLOY,
}

object IncidentGenerator {

    private val DAY: Instant = Instant.parse("2026-11-26T03:00:00Z")
    private val TEMPLATES = FaultTemplate.values()

    /** The three cause definitions, fixed across seeds — only which one is true varies. */
    private data class CauseSpec(
        val id: String,
        val title: String,
        val linkedService: String,
        val supportPatterns: List<String>,
        val contradictPatterns: List<String>,
    )

    private val CAUSE_SPECS = listOf(
        CauseSpec(
            id = "C1",
            title = "Payment gateway timeout",
            linkedService = "pay-gw",
            supportPatterns = listOf("connect timeout", "upstream 504"),
            contradictPatterns = listOf("(intermittent success)"),
        ),
        CauseSpec(
            id = "C2",
            title = "Database connection pool exhausted",
            linkedService = "db",
            supportPatterns = listOf("pool", "connection wait"),
            contradictPatterns = listOf("within SLO"),
        ),
        CauseSpec(
            id = "C3",
            title = "Bad deploy v2.14.3",
            linkedService = "pay-gw",
            // "new code path " (trailing space) so the clean-deploy line
            // "...no errors from new code paths" does NOT match support.
            supportPatterns = listOf(
                "config drift", "first ERROR after deploy", "finished;", "new code path ",
            ),
            contradictPatterns = listOf(
                "finished clean", "no errors from new code paths",
                "health checks passing", "pre-dates deploy",
            ),
        ),
    )

    private val TRUE_CAUSE_FOR_TEMPLATE = mapOf(
        FaultTemplate.UPSTREAM_TIMEOUT to "C1",
        FaultTemplate.DB_POOL_EXHAUSTION to "C2",
        FaultTemplate.BAD_DEPLOY to "C3",
    )

    private data class RawLine(
        val minute: Int, // minutes after 03:00 UTC
        val second: Int,
        val service: String,
        val level: String,
        val message: String,
    ) {
        val totalSeconds: Int get() = minute * 60 + second
        fun toLogLine(id: String): LogLine = LogLine(
            id = id,
            timestamp = DAY.plus(Duration.ofSeconds(totalSeconds.toLong())),
            service = service,
            level = level,
            message = message,
        )
    }

    /** Which template a seed produces (the generator's first RNG draw). */
    fun templateFor(seed: Long): FaultTemplate =
        TEMPLATES[Random(seed).nextInt(TEMPLATES.size)]

    /** Generate the incident bundle for [seed]. Deterministic. */
    fun generate(seed: Long): IncidentBundle {
        val rng = Random(seed)
        val template = TEMPLATES[rng.nextInt(TEMPLATES.size)]
        val trueCauseId = TRUE_CAUSE_FOR_TEMPLATE.getValue(template)
        val signatureCount = 36 + rng.nextInt(7) // 36..42 true-cause signature lines
        val upstreamCount = 38 + rng.nextInt(6) // 38..43 timeout lines (upstream template)
        val poolDecoyCount = 3 + rng.nextInt(3) // 3..5 weak db-pool decoy lines
        val decoyTimeoutCount = 3 + rng.nextInt(3) // 3..5 weak upstream-decoy timeout lines
        val fillerOffset = rng.nextInt(6)

        val explicit = ArrayList<RawLine>()
        explicit += baselineLines()
        explicit += deployLines()
        explicit += checkoutSymptomLines()
        explicit += healthyInWindowLines()
        explicit += recoveryLines(template)
        explicit += intermittentSuccessLines()
        if (template != FaultTemplate.UPSTREAM_TIMEOUT) {
            explicit += extraPayGwOkLines()
        }
        when (template) {
            FaultTemplate.UPSTREAM_TIMEOUT -> {
                explicit += upstreamSignatureLines(upstreamCount, rng)
                explicit += dbDecoyLines(poolDecoyCount, rng)
            }
            FaultTemplate.DB_POOL_EXHAUSTION -> {
                explicit += dbSignatureLines(signatureCount, rng)
                explicit += upstreamDecoyLines(decoyTimeoutCount, rng)
            }
            FaultTemplate.BAD_DEPLOY -> {
                explicit += deploySignatureLines(signatureCount, rng)
                explicit += dbDecoyLines(poolDecoyCount, rng)
                explicit += upstreamDecoyLines(decoyTimeoutCount, rng)
            }
        }

        val filler = fillerLines(200 - explicit.size, fillerOffset)
        val all = (explicit + filler)
            .sortedWith(compareBy<RawLine> { it.totalSeconds }) // stable: explicit before filler on ties
        val logLines = all.mapIndexed { i, raw -> raw.toLogLine("L%03d".format(i + 1)) }

        val windowStart = DAY.plus(Duration.ofMinutes(14))
        val windowEnd = DAY.plus(Duration.ofMinutes(16))
        val causes = CAUSE_SPECS.map { spec ->
            Cause(
                id = spec.id,
                title = spec.title,
                linkedService = spec.linkedService,
                pinnedEvidence = pinnedIds(logLines, spec.supportPatterns),
                contradictingEvidence = contradictingIds(
                    logLines, spec, windowStart, windowEnd,
                ),
                supportPatterns = spec.supportPatterns,
                contradictPatterns = spec.contradictPatterns,
            )
        }

        val fix = fixFor(template, logLines)
        return IncidentBundle(
            formatVersion = "1.1.0",
            incidentId = "INC-$seed",
            seed = seed,
            title = "Checkout failing — 03:14",
            windowStart = windowStart,
            windowEnd = windowEnd,
            logLines = logLines,
            causes = causes,
            fix = fix,
            serviceStates = serviceStates(TRUE_CAUSE_FOR_TEMPLATE.getValue(template)),
            groundTruthCauseId = trueCauseId,
        )
    }

    /** Generate the incident bundle for [seed], serialised as JSON text. */
    fun generateJson(seed: Long): String = generate(seed).toJsonString()

    // --- Line builders (times are minutes after 03:00) ----------------------

    private fun baselineLines(): List<RawLine> {
        val out = ArrayList<RawLine>()
        val msgs = listOf(
            "checkout" to "GET /checkout 200 42ms",
            "pay-gw" to "pay-gw ok 200 38ms",
            "db" to "db query ok 12ms",
            "auth" to "auth token verify ok",
            "inventory" to "inventory stock check ok",
            "shipping" to "shipping rates ok 200",
        )
        for (i in 0 until 28) {
            val (svc, msg) = msgs[i % msgs.size]
            val totalS = 12 * 60 + (i * 4) + (i % 3)
            out += RawLine(totalS / 60, totalS % 60, svc, "INFO", msg)
        }
        // Two auth errors that PRE-DATE the deploy (contradict the bad-deploy cause).
        out += RawLine(13, 10, "auth", "ERROR", "auth ERROR token refresh failed (transient) — pre-dates deploy")
        out += RawLine(13, 22, "auth", "ERROR", "auth ERROR token refresh failed (transient) — pre-dates deploy")
        return out
    }

    private fun deployLines(): List<RawLine> = listOf(
        RawLine(
            13, 58, "pay-gw", "WARN",
            "pay-gw deploy v2.14.3 finished; config drift detected: " +
                "connect_timeout=30s (expected 5s) — upstream closes idle connections at 5s",
        ),
        RawLine(13, 59, "pay-gw", "INFO", "pay-gw deploy v2.14.3 finished clean; no errors from new code paths"),
        RawLine(13, 59, "pay-gw", "INFO", "pay-gw deploy v2.14.3 health checks passing (3/3)"),
    )

    /** Shared surface symptom: checkout 502/504s + in-window checkout ok lines, in every template. */
    private fun checkoutSymptomLines(): List<RawLine> {
        val out = ArrayList<RawLine>()
        for (s in listOf(11, 16, 21, 27, 33, 40, 65)) {
            val m = if (s < 60) 14 else 15
            out += RawLine(m, s % 60, "checkout", "ERROR", "checkout upstream 504 from pay-gw (gateway timeout)")
        }
        for (s in listOf(15, 25, 38, 52)) {
            out += RawLine(14, s, "checkout", "ERROR", "checkout POST /pay 502 bad gateway")
        }
        for (s in listOf(12, 19, 30, 44, 55, 68, 80)) {
            val m = if (s < 60) 14 else 15
            out += RawLine(m, s % 60, "checkout", "INFO", "GET /checkout 200 44ms")
        }
        return out
    }

    /** Other services stay healthy through the incident (14 lines, as in 4815). */
    private fun healthyInWindowLines(): List<RawLine> = listOf(
        RawLine(14, 18, "inventory", "INFO", "inventory stock check ok"),
        RawLine(14, 33, "shipping", "INFO", "shipping rates ok 200"),
        RawLine(14, 47, "auth", "INFO", "auth token verify ok"),
        RawLine(14, 58, "inventory", "INFO", "inventory stock check ok"),
        RawLine(15, 5, "shipping", "INFO", "shipping rates ok 200"),
        RawLine(15, 18, "auth", "INFO", "auth token verify ok"),
        RawLine(15, 32, "inventory", "INFO", "inventory stock check ok"),
        RawLine(15, 48, "shipping", "INFO", "shipping rates ok 200"),
        RawLine(15, 55, "auth", "INFO", "auth token verify ok"),
        RawLine(16, 2, "inventory", "INFO", "inventory stock check ok"),
        RawLine(16, 12, "shipping", "INFO", "shipping rates ok 200"),
        RawLine(16, 20, "auth", "INFO", "auth token verify ok"),
        RawLine(16, 35, "inventory", "INFO", "inventory stock check ok"),
        RawLine(16, 50, "shipping", "INFO", "shipping rates ok 200"),
    )

    private fun recoveryLines(template: FaultTemplate): List<RawLine> {
        val (fixService, fixMessage, healthyMessage) = when (template) {
            FaultTemplate.UPSTREAM_TIMEOUT -> Triple(
                "pay-gw", "pay-gw failover to pay-gw-2 initiated (fix applied)",
                "pay-gw-2 ok 200 39ms (failover healthy)",
            )
            FaultTemplate.DB_POOL_EXHAUSTION -> Triple(
                "db", "db pool resized to 80 connections; wait queue drained (fix applied)",
                "db query ok 12ms (pool healthy)",
            )
            FaultTemplate.BAD_DEPLOY -> Triple(
                "pay-gw", "pay-gw config rolled back to v2.14.2 (fix applied)",
                "pay-gw ok 200 38ms (rollback healthy)",
            )
        }
        val out = ArrayList<RawLine>()
        out += RawLine(19, 30, fixService, "INFO", fixMessage)
        out += RawLine(19, 45, "checkout", "INFO", "checkout error rate falling: 61% -> 34%")
        out += RawLine(20, 15, "checkout", "INFO", "checkout error rate 61% -> 18%")
        out += RawLine(20, 45, fixService, "INFO", healthyMessage)
        out += RawLine(21, 0, "checkout", "INFO", "checkout error rate 61% -> 9% in 90s — recovering")
        out += RawLine(21, 30, "checkout", "INFO", "checkout recovering — 03:21")
        out += RawLine(20, 10, "checkout", "ERROR", "checkout POST /pay 502 (stale retry, pre-failover request)")
        for ((m, s) in listOf(19 to 35, 19 to 55, 20 to 5, 20 to 25, 20 to 35, 20 to 50, 21 to 10, 21 to 20)) {
            out += RawLine(m, s, "checkout", "INFO", "GET /checkout 200 44ms")
        }
        return out
    }

    private fun intermittentSuccessLines(): List<RawLine> = listOf(
        RawLine(14, 30, "pay-gw", "INFO", "pay-gw ok 200 41ms (intermittent success)"),
        RawLine(14, 55, "pay-gw", "INFO", "pay-gw ok 200 39ms (intermittent success)"),
    )

    /**
     * Extra in-window pay-gw ok lines when the gateway is NOT the true
     * cause: they damp the upstream decoy's error-rate spike (few
     * pay-gw window lines, all errors, would otherwise spike it) and
     * count as contradicting evidence against both pay-gw causes.
     */
    private fun extraPayGwOkLines(): List<RawLine> = listOf(
        RawLine(14, 22, "pay-gw", "INFO", "pay-gw ok 200 40ms"),
        RawLine(14, 48, "pay-gw", "INFO", "pay-gw ok 200 40ms"),
        RawLine(15, 12, "pay-gw", "INFO", "pay-gw ok 200 40ms"),
        RawLine(15, 50, "pay-gw", "INFO", "pay-gw ok 200 40ms"),
    )

    /** True-cause signature: [count] pay-gw connect timeouts, 03:14:07–03:14:59 (the 4815 shape). */
    private fun upstreamSignatureLines(count: Int, rng: Random): List<RawLine> {
        val out = ArrayList<RawLine>()
        for (i in 0 until count) {
            val totalS = 14 * 60 + 7 + (i * 52 / count) + rng.nextInt(2)
            val msg = if (i == 0) {
                "pay-gw connect timeout after 30s — first ERROR after deploy v2.14.3 (attempt 1/3)"
            } else {
                "pay-gw connect timeout after 30s (attempt ${(i % 3) + 1}/3)"
            }
            out += RawLine(totalS / 60, totalS % 60, "pay-gw", "ERROR", msg)
        }
        return out
    }

    /** True-cause signature: N db connection-wait timeouts spread across the window. */
    private fun dbSignatureLines(count: Int, rng: Random): List<RawLine> {
        val out = ArrayList<RawLine>()
        for (i in 0 until count) {
            val totalS = 14 * 60 + 5 + (i * 110 / count) + rng.nextInt(2)
            val msg = if (i == 0) {
                "db connection wait timeout after 30s — pool 39/40 connections in use — " +
                    "first ERROR after deploy v2.14.3 (attempt 1/3)"
            } else {
                "db connection wait timeout after 30s — pool 39/40 connections in use " +
                    "(attempt ${(i % 3) + 1}/3)"
            }
            out += RawLine(totalS / 60, totalS % 60, "db", "ERROR", msg)
        }
        return out
    }

    /** True-cause signature: N new-code-path errors with config drift, spread across the window. */
    private fun deploySignatureLines(count: Int, rng: Random): List<RawLine> {
        val out = ArrayList<RawLine>()
        for (i in 0 until count) {
            val totalS = 14 * 60 + 5 + (i * 110 / count) + rng.nextInt(2)
            val msg = if (i == 0) {
                "pay-gw ERROR new code path auth-check failed — first ERROR after deploy " +
                    "v2.14.3; config drift timeout=30s (attempt 1/3)"
            } else {
                "pay-gw ERROR new code path auth-check failed — config drift: " +
                    "timeout=30s (expected 5s) (attempt ${(i % 3) + 1}/3)"
            }
            out += RawLine(totalS / 60, totalS % 60, "pay-gw", "ERROR", msg)
        }
        return out
    }

    /** Weak upstream decoy: a few pay-gw timeouts (the checkout 504s are the shared symptom). */
    private fun upstreamDecoyLines(count: Int, rng: Random): List<RawLine> {
        val out = ArrayList<RawLine>()
        for (i in 0 until count) {
            val totalS = 14 * 60 + 10 + (i * 100 / count) + rng.nextInt(2)
            out += RawLine(
                totalS / 60, totalS % 60, "pay-gw", "ERROR",
                "pay-gw connect timeout after 30s (attempt ${(i % 3) + 1}/3)",
            )
        }
        return out
    }

    /** DB pool decoy ([poolCount] support lines) + its contradicting evidence (p95 within SLO, db ok). */
    private fun dbDecoyLines(poolCount: Int, rng: Random): List<RawLine> {
        val out = ArrayList<RawLine>()
        for (i in 0 until poolCount) {
            val totalS = 14 * 60 + 20 + (i * 80 / poolCount) + rng.nextInt(2)
            val msg = if (i == poolCount - 1) {
                "db connection wait 850ms (pool nearly full)"
            } else {
                "db pool ${38 - (i % 2)}/40 connections in use"
            }
            out += RawLine(totalS / 60, totalS % 60, "db", "WARN", msg)
        }
        out += RawLine(14, 45, "db", "INFO", "db p95 query 210ms (SLO 250ms) — within SLO")
        out += RawLine(15, 25, "db", "INFO", "db p95 query 198ms (SLO 250ms) — within SLO")
        out += RawLine(14, 30, "db", "INFO", "db query ok 14ms")
        out += RawLine(15, 5, "db", "INFO", "db query ok 14ms")
        out += RawLine(15, 50, "db", "INFO", "db query ok 14ms")
        return out
    }

    /**
     * Filler ok lines, outside the incident window only (as in 4815):
     * they must never match a scorer pattern and must never land
     * in-window for a linked service, where an "ok" line would count
     * as contradicting evidence.
     */
    private fun fillerLines(count: Int, serviceOffset: Int): List<RawLine> {
        val fillerMsgs = mapOf(
            "checkout" to "GET /checkout 200 44ms",
            "pay-gw" to "pay-gw ok 200 36ms",
            "db" to "db query ok 11ms",
            "auth" to "auth token verify ok",
            "inventory" to "inventory stock check ok",
            "shipping" to "shipping rates ok 200",
        )
        val services = listOf("checkout", "pay-gw", "db", "auth", "inventory", "shipping")
        val candidates = ArrayList<Int>()
        var t = 12 * 60 + 2
        while (t < 13 * 60 + 58) {
            candidates += t
            t += 2
        }
        t = 16 * 60 + 5
        while (t <= 21 * 60 + 30) {
            candidates += t
            t += 3
        }
        require(candidates.size >= count) { "not enough filler slots: ${candidates.size} < $count" }
        val step = candidates.size.toDouble() / count
        return (0 until count).map { i ->
            val totalS = candidates[(i * step).toInt()]
            val svc = services[(i + serviceOffset) % services.size]
            RawLine(totalS / 60, totalS % 60, svc, "INFO", fillerMsgs.getValue(svc))
        }
    }

    // --- Evidence / states / fix --------------------------------------------

    private fun matches(message: String, patterns: List<String>): Boolean {
        val lowered = message.lowercase()
        return patterns.any { it.lowercase() in lowered }
    }

    /** Pinned evidence: every line matching the cause's support patterns — so pinnedMatched == pinned size. */
    private fun pinnedIds(lines: List<LogLine>, supportPatterns: List<String>): List<String> =
        lines.filter { matches(it.message, supportPatterns) }.map { it.id }

    /**
     * Contradicting evidence: lines matching the contradict patterns,
     * plus in-window healthy "ok" lines from the linked service —
     * exactly the scorer's contradict definition.
     */
    private fun contradictingIds(
        lines: List<LogLine>,
        spec: CauseSpec,
        windowStart: Instant,
        windowEnd: Instant,
    ): List<String> {
        val ids = LinkedHashSet<String>()
        for (ln in lines) {
            if (ln.service == spec.linkedService && ln.level == "INFO" &&
                "ok" in ln.message.lowercase() &&
                ln.timestamp >= windowStart && ln.timestamp < windowEnd
            ) ids += ln.id
            if (matches(ln.message, spec.contradictPatterns)) ids += ln.id
        }
        return ids.toList()
    }

    /** Per-minute service states 03:14–03:21; the linked service flips first, then checkout. */
    private fun serviceStates(trueCauseId: String): Map<String, List<ServiceSnapshot>> {
        val linked = CAUSE_SPECS.first { it.id == trueCauseId }.linkedService
        fun row(vararg states: String): List<ServiceSnapshot> =
            states.mapIndexed { i, s ->
                ServiceSnapshot(
                    DAY.plus(Duration.ofMinutes((14 + i).toLong())),
                    ServiceState.fromString(s),
                )
            }
        val states = LinkedHashMap<String, List<ServiceSnapshot>>()
        states["pay-gw"] = if (linked == "pay-gw") {
            row("down", "down", "down", "degraded", "degraded", "degraded", "recovering", "ok")
        } else {
            row("ok", "ok", "ok", "ok", "ok", "ok", "ok", "ok")
        }
        states["checkout"] = row("degraded", "down", "down", "degraded", "degraded", "degraded", "recovering", "ok")
        states["inventory"] = row("ok", "ok", "degraded", "ok", "ok", "ok", "ok", "ok")
        states["shipping"] = row("ok", "ok", "ok", "ok", "ok", "ok", "ok", "ok")
        states["db"] = if (linked == "db") {
            row("down", "down", "down", "degraded", "degraded", "degraded", "recovering", "ok")
        } else {
            row("ok", "ok", "ok", "ok", "ok", "ok", "ok", "ok")
        }
        states["auth"] = row("ok", "ok", "ok", "ok", "ok", "ok", "ok", "ok")
        return states
    }

    private fun fixFor(template: FaultTemplate, lines: List<LogLine>): Fix {
        // expectedEffect is COMPUTED from the generated lines (checkout
        // error rate in-window vs 90s after the fix), never asserted.
        val windowStart = DAY.plus(Duration.ofMinutes(14))
        val windowEnd = DAY.plus(Duration.ofMinutes(16))
        val fixStart = DAY.plus(Duration.ofMinutes(19)).plusSeconds(30)
        val fixEnd = DAY.plus(Duration.ofMinutes(21))
        fun errorRate(from: Instant, to: Instant): Int {
            val inRange = lines.filter {
                it.service == "checkout" && it.timestamp >= from && it.timestamp < to
            }
            if (inRange.isEmpty()) return 0
            return Math.round(100.0 * inRange.count { it.level == "ERROR" } / inRange.size).toInt()
        }
        val effect = "error rate ${errorRate(windowStart, windowEnd)}% → " +
            "${errorRate(fixStart, fixEnd)}% in 90s"
        return when (template) {
            FaultTemplate.UPSTREAM_TIMEOUT -> Fix(
                title = "Roll back gateway config to v2.14.2 and fail over to standby gateway (pay-gw-2)",
                steps = listOf(
                    "Roll back pay-gw config to v2.14.2 (connect timeout back to 5s, matching the upstream idle-close).",
                    "Route checkout payment traffic from pay-gw to standby gateway pay-gw-2.",
                    "Drain in-flight pay-gw connections and confirm pay-gw-2 health checks pass.",
                    "Watch checkout error rate for 90s before declaring recovery.",
                ),
                expectedEffect = effect,
            )
            FaultTemplate.DB_POOL_EXHAUSTION -> Fix(
                title = "Raise the DB connection pool limit and drain the wait queue",
                steps = listOf(
                    "Raise the db connection pool from 40 to 80 connections.",
                    "Drain the connection wait queue and confirm wait time back under 100ms.",
                    "Restart the db connection pooler and confirm p95 query time back within SLO.",
                    "Watch checkout error rate for 90s before declaring recovery.",
                ),
                expectedEffect = effect,
            )
            FaultTemplate.BAD_DEPLOY -> Fix(
                title = "Roll back deploy v2.14.3 to v2.14.2",
                steps = listOf(
                    "Roll back pay-gw to v2.14.2.",
                    "Restore connect_timeout to 5s, matching the upstream idle-close.",
                    "Confirm health checks pass (3/3) on the rolled-back build.",
                    "Watch checkout error rate for 90s before declaring recovery.",
                ),
                expectedEffect = effect,
            )
        }
    }
}
