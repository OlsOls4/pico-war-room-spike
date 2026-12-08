package com.pico.warroom

import java.time.Instant

/**
 * Data model for a frozen incident bundle (format 1.1.0) and the
 * deterministic scoring output. Mirrors w1/scorer.py's structures; the
 * Kotlin scorer must reproduce the Python scorer's numbers exactly —
 * ScorerTest asserts that against the real bundle.
 *
 * Bundle format 1.1.0 (Loop 1): each cause carries its own scoring
 * patterns ([supportPatterns]/[contradictPatterns]) in the bundle.
 * The scorer derives the ranking from those patterns only — it holds
 * no per-cause-id rule table and never reads ground truth.
 *
 * Format 1.1.0 (Loop 9): every cause carries its own scoring
 * patterns in the bundle itself. The frozen incident-4815.json was
 * migrated to 1.1.0 with the patterns embedded (identical values to
 * the deleted LEGACY_V1_PATTERNS shim), so it scores exactly as
 * before. A cause with an id the scorer has never seen, or with no
 * patterns, gets empty patterns (scores at the floor, never a crash).
 * There is no cause-id-keyed table anywhere in the app.
 *
 * The bundle's `ground_truth_cause_id` IS modelled
 * ([IncidentBundle.groundTruthCauseId]) so the generator can store it
 * and tests can prove the ranking does not move when it changes — but
 * the scorer never reads it (W1 contract).
 */
data class LogLine(
    val id: String,
    val timestamp: Instant,
    val service: String,
    val level: String,
    val message: String,
)

data class Cause(
    val id: String,
    val title: String,
    val linkedService: String,
    val pinnedEvidence: List<String>,
    val contradictingEvidence: List<String>,
    /** Case-insensitive substrings a log line must contain to support this cause (v1.1). */
    val supportPatterns: List<String> = emptyList(),
    /** Case-insensitive substrings a log line must contain to contradict this cause (v1.1). */
    val contradictPatterns: List<String> = emptyList(),
)

data class Fix(
    val title: String,
    val steps: List<String>,
    val expectedEffect: String,
)

/**
 * Health of one service at one moment, from the bundle's
 * `service_states` (one snapshot per minute per service, 03:14–03:21).
 * This is W4's wavefront input: the colour a service shows at a scrub
 * time is a physical property of its position on the time axis.
 */
enum class ServiceState(val displayName: String, val colorHex: String) {
    OK("ok", "#4CC38A"), // green — ahead of the wavefront
    DEGRADED("degraded", "#E8B93E"), // amber — the fault is reaching it
    DOWN("down", "#E5484D"), // red — behind the wavefront
    RECOVERING("recovering", "#3EC6E8"), // teal — the fix is taking effect
    ;

    companion object {
        fun fromString(raw: String): ServiceState = when (raw) {
            "ok" -> OK
            "degraded" -> DEGRADED
            "down" -> DOWN
            "recovering" -> RECOVERING
            else -> error("unknown service state '$raw' in bundle")
        }
    }
}

data class ServiceSnapshot(
    val timestamp: Instant,
    val state: ServiceState,
)

data class IncidentBundle(
    val formatVersion: String,
    val incidentId: String,
    val seed: Long,
    val title: String,
    val windowStart: Instant,
    val windowEnd: Instant,
    val logLines: List<LogLine>,
    val causes: List<Cause>,
    val fix: Fix,
    /** Per-service health snapshots, timestamp-sorted per service. */
    val serviceStates: Map<String, List<ServiceSnapshot>>,
    /**
     * Which cause really caused the incident. Stored in the bundle
     * (v1.1) for the generator/tests; the scorer NEVER reads this.
     * Null for bundles that do not record it.
     */
    val groundTruthCauseId: String? = null,
) {
    companion object {

        fun fromJson(root: Json.Obj): IncidentBundle {
            val formatVersion = root.str("format_version")
            val window = root.obj("incident_window")
            val lines = root.arr("log_lines").items.map { item ->
                val o = item as Json.Obj
                LogLine(
                    id = o.str("id"),
                    timestamp = Instant.parse(o.str("timestamp")),
                    service = o.str("service"),
                    level = o.str("level"),
                    message = o.str("message"),
                )
            }
            val causes = root.arr("causes").items.map { item ->
                val o = item as Json.Obj
                val id = o.str("id")
                // v1.1: patterns live in the bundle; unknown
                // ids and pattern-less causes: empty.
                // Patterns live in the bundle (format 1.1). A
                // cause without patterns scores at the floor, never
                // a crash. Loop 9: the LEGACY_V1_PATTERNS shim is
                // deleted — the frozen bundle now carries the
                // patterns itself (identical values), so scores are
                // byte-identical without a cause-id-keyed table.
                val support = o.strListOrNull("support_patterns") ?: emptyList()
                val contradict = o.strListOrNull("contradict_patterns") ?: emptyList()
                Cause(
                    id = id,
                    title = o.str("title"),
                    linkedService = o.str("linked_service"),
                    pinnedEvidence = o.arr("pinned_evidence").items
                        .map { (it as Json.Str).value },
                    contradictingEvidence = o.arr("contradicting_evidence").items
                        .map { (it as Json.Str).value },
                    supportPatterns = support,
                    contradictPatterns = contradict,
                )
            }
            val fixObj = root.obj("fix")
            val serviceStates = root.obj("service_states").map.entries.associate { (service, value) ->
                val snapshots = (value as Json.Arr).items.map { item ->
                    val o = item as Json.Obj
                    ServiceSnapshot(
                        timestamp = Instant.parse(o.str("timestamp")),
                        state = ServiceState.fromString(o.str("state")),
                    )
                }.sortedBy { it.timestamp }
                service to snapshots
            }
            return IncidentBundle(
                formatVersion = formatVersion,
                incidentId = root.str("incident_id"),
                seed = root.num("seed").toLong(),
                title = root.str("title"),
                windowStart = Instant.parse(window.str("start")),
                windowEnd = Instant.parse(window.str("end")),
                logLines = lines,
                causes = causes,
                fix = Fix(
                    title = fixObj.str("title"),
                    steps = fixObj.arr("steps").items.map { (it as Json.Str).value },
                    expectedEffect = fixObj.str("expected_effect"),
                ),
                serviceStates = serviceStates,
                groundTruthCauseId = root.strOrNull("ground_truth_cause_id"),
            )
        }
    }

    /** Serialise this bundle to JSON (v1.1 shape: patterns per cause). Inverse of [fromJson]. */
    fun toJson(): Json.Obj {
        fun strList(values: List<String>) =
            Json.Arr(values.map { Json.Str(it) })
        val causesJson = Json.Arr(causes.map { cause ->
            val fields = LinkedHashMap<String, Json>()
            fields["id"] = Json.Str(cause.id)
            fields["title"] = Json.Str(cause.title)
            fields["linked_service"] = Json.Str(cause.linkedService)
            fields["support_count"] = Json.Num(cause.pinnedEvidence.size.toDouble())
            fields["contradict_count"] = Json.Num(cause.contradictingEvidence.size.toDouble())
            fields["support_patterns"] = strList(cause.supportPatterns)
            fields["contradict_patterns"] = strList(cause.contradictPatterns)
            fields["pinned_evidence"] = strList(cause.pinnedEvidence)
            fields["contradicting_evidence"] = strList(cause.contradictingEvidence)
            Json.Obj(fields)
        })
        val fields = LinkedHashMap<String, Json>()
        fields["format_version"] = Json.Str(formatVersion)
        fields["incident_id"] = Json.Str(incidentId)
        fields["seed"] = Json.Num(seed.toDouble())
        fields["title"] = Json.Str(title)
        fields["incident_window"] = Json.Obj(
            mapOf(
                "start" to Json.Str(windowStart.toString()),
                "end" to Json.Str(windowEnd.toString()),
            ),
        )
        fields["log_lines"] = Json.Arr(logLines.map { ln ->
            Json.Obj(
                mapOf(
                    "id" to Json.Str(ln.id),
                    "timestamp" to Json.Str(ln.timestamp.toString()),
                    "service" to Json.Str(ln.service),
                    "level" to Json.Str(ln.level),
                    "message" to Json.Str(ln.message),
                ),
            )
        })
        fields["causes"] = causesJson
        fields["service_states"] = Json.Obj(
            serviceStates.mapValues { (_, snapshots) ->
                Json.Arr(snapshots.map { s ->
                    Json.Obj(
                        mapOf(
                            "timestamp" to Json.Str(s.timestamp.toString()),
                            "state" to Json.Str(s.state.displayName),
                        ),
                    )
                })
            },
        )
        fields["fix"] = Json.Obj(
            mapOf(
                "title" to Json.Str(fix.title),
                "steps" to strList(fix.steps),
                "expected_effect" to Json.Str(fix.expectedEffect),
            ),
        )
        groundTruthCauseId?.let { fields["ground_truth_cause_id"] = Json.Str(it) }
        return Json.Obj(fields)
    }

    /** Serialise this bundle to a JSON string. */
    fun toJsonString(): String = JsonParser.render(toJson())
}

data class ScoreBreakdown(
    val support: Double,
    val pinned: Double,
    val spike: Double,
    val contradict: Double, // negative
)

data class RankedCause(
    val causeId: String,
    val title: String,
    val rank: Int,
    val score: Double,
    val sharePercent: Double,
    val support: Int,
    val supportInWindow: Int,
    val contradict: Int,
    val contradictInWindow: Int,
    val pinnedEvidence: List<String>,
    val pinnedMatched: Int,
    val breakdown: ScoreBreakdown,
)

data class CollapseAccounting(
    val totalLines: Int,
    val keptLines: Int,
    val discardedDuplicate: Int,
    val discardedStale: Int,
    val discardedUnrelated: Int,
    val causes: Int,
    val label: String, // e.g. "200 lines -> 3 causes"
) {
    init {
        // Binding constraint (BUILD-CONSTRAINTS.md #2): counters read as
        // remaining/discarded accounting — never a bare "0 log lines".
        require(!label.contains("0 log lines")) { "collapse label must never read '0 log lines'" }
        require(keptLines + discardedDuplicate + discardedStale + discardedUnrelated == totalLines) {
            "collapse accounting must sum to total lines"
        }
    }
}

data class ScoreResult(
    val incidentId: String,
    val ranking: List<RankedCause>,
    val collapse: CollapseAccounting,
)
