package com.pico.warroom

import android.app.Activity
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.SpannableString
import android.text.Spanned
import android.text.TextUtils
import android.text.style.ForegroundColorSpan
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import java.time.Duration

/**
 * W3 — the triage collapse (W2) plus the grab + room re-arrange.
 *
 * On launch the screen stages the collapse (BUILD-CONSTRAINTS.md: no
 * frozen screen — something keeps moving): the counter ticks from the
 * 200-line wall to the 3-cause result, then the three cause cards land
 * one by one. Each card shows its share, support / contradict counts
 * and pinned evidence. Tapping REJECT visibly re-ranks the survivors
 * (shares renormalised, rejected card drops to the bottom dimmed).
 *
 * W3: each surviving card has a GRAB button — the operator's deliberate
 * choice of the fix. The grab is never auto-fired: only the button tap
 * calls [RoomState.grab]. On grab the room re-arranges around the
 * chosen cause — its card moves to the top, grows, and (when the
 * grabbed cause is the one the bundle's fix addresses) the fix panel
 * appears inside it; the other surviving cards recede (smaller, dimmed,
 * indented). The grabbed cause cannot be rejected; RELEASE returns to
 * the triage layout. This is the click fallback for the spatial grab
 * (refined design §"What still needs proving" #3).
 *
 * W3 scope only: no time axis (W4), no "fix verified" ending — the fix
 * panel shows the prepared fix, not its outcome.
 *
 * W4 — the floor timeline: a scrubber above the cards (always in view,
 * BUILD-CONSTRAINTS.md #4) plus a chain row of service state icons
 * coloured by the room's state at the scrub moment (green ahead of the
 * wavefront, red behind it, teal as the fix takes effect) and a clock
 * row carrying the scrub time and the crossed count. Scrubbing is a
 * genuine state change: the chain re-colours, each card's evidence is
 * filtered to what has happened by the scrub time, and the clock
 * follows the fault across the room. The scrubber starts at the end
 * of the axis (the full incident), so the initial screen is the W2/W3
 * view. The narration strip is dropped (visibility GONE, DESIGN-SPEC
 * v2.0 §3) — its string is still computed and set, so one visibility
 * toggle restores it for a silent cut.
 *
 * UI redesign (29 Nov 2026, DESIGN-SPEC "Mission-control / Flight
 * Strip" v2.0, de-texted): warm paper panel, ink type, rank encoded
 * in three channels at once — card size, left edge-bar colour, GRAB
 * treatment (solid red only on #1, outlined amber on #2, outlined ink
 * on #3). Headline restored with `3 causes` in signal red; collapse
 * accounting is a stacked bar + icon/number pairs (zero words); each
 * card shows one curated evidence line, a for/against bar + tally, and
 * an evidence count from live pinned lines. Behaviour and state calls
 * are identical to the pre-redesign UI; only the visual language
 * changed.
 */
class MainActivity : Activity() {

    private lateinit var room: RoomState
    private lateinit var collapseLabel: TextView
    private lateinit var accountingView: LinearLayout
    private lateinit var collapseNumbers: List<TextView>
    private lateinit var statusLine: TextView
    private lateinit var clockLabel: TextView
    private lateinit var crossedLabel: TextView
    private lateinit var chainRow: LinearLayout
    private lateinit var narrationLabel: TextView
    private lateinit var seekBar: SeekBar
    private lateinit var cardsContainer: LinearLayout
    private lateinit var resetButton: Button
    private val handler = Handler(Looper.getMainLooper())

    /**
     * Curated per-card evidence (DESIGN-SPEC v2.0 §5): exactly one line
     * per card. The picks are editorial curation, keyed by cause id —
     * C1 and C3 share L055 deliberately (C3 has no independent
     * evidence; it is C1's shadow). Each string is the bundle line with
     * the service-name prefix dropped; diffed against
     * incident-4815.json before building (C2 L133 matches exactly;
     * C1/C3 L055 matches on every word and number, with the spec's
     * punctuation: "deploy v2.14.3: config drift — …; upstream …").
     * A line is shown only once its log line has happened by the scrub
     * time; before that the card shows the "No evidence yet" line.
     */
    private val curatedEvidence: Map<String, String> = mapOf(
        "C1" to "L055 03:13:58 deploy v2.14.3: config drift — connect_timeout=30s (expected 5s); upstream closes idle connections at 5s",
        "C2" to "L133 03:15:40 connection wait 850ms (pool nearly full)",
        "C3" to "L055 03:13:58 deploy v2.14.3: config drift — connect_timeout=30s (expected 5s); upstream closes idle connections at 5s",
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        room = try {
            val json = assets.open("incident-4815.json").readBytes().decodeToString()
            val bundle = IncidentBundle.fromJson(JsonParser.parse(json) as Json.Obj)
            RoomState(bundle)
        } catch (e: Exception) {
            val view = TextView(this)
            view.text = "Failed to load incident bundle: ${e.message}"
            view.setTextColor(Color.RED)
            setContentView(view)
            return
        }
        buildLayout()
        stageCollapse()
    }

    private fun sp(value: Float): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics).toInt()

    private fun dp(value: Float): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics).toInt()

    private fun textView(
        text: String,
        sizeSp: Float,
        color: Int,
        bold: Boolean = false,
        mono: Boolean = false,
    ): TextView {
        return TextView(this).apply {
            this.text = text
            setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
            setTextColor(color)
            typeface = when {
                mono && bold -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                mono -> Typeface.MONOSPACE
                bold -> Typeface.DEFAULT_BOLD
                else -> Typeface.DEFAULT
            }
        }
    }

    /** The collapse label with the spec's → glyph (DESIGN-SPEC §3). */
    private fun collapseLabelText(): String = room.collapseLabel.replace("->", "→")

    /**
     * Final headline: `200 lines → 3 causes` with `3 causes` in signal
     * red (DESIGN-SPEC §3). Built once and used both at creation (so
     * the headline is correct from the first frame) and by
     * setCollapseLabelFinal() (600ms staged call + renderCards(), so a
     * reject updates the count, e.g. `200 lines → 2 causes`).
     */
    private fun collapseLabelSpanned(): SpannableString {
        val text = collapseLabelText()
        val spanned = SpannableString(text)
        val start = text.indexOf("3 causes")
        if (start >= 0) {
            spanned.setSpan(
                ForegroundColorSpan(getColor(R.color.signal_red)),
                start, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
            )
        }
        return spanned
    }

    private fun setCollapseLabelFinal() {
        collapseLabel.text = collapseLabelSpanned()
    }

    /** 16sp bold ALL CAPS button in one of the spec's four styles (DESIGN-SPEC §4). */
    private fun styledButton(text: String, bgRes: Int, textColor: Int): Button {
        return Button(this).apply {
            this.text = text
            isAllCaps = false // the strings are already in their exact case
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(textColor)
            setBackgroundResource(bgRes)
            // Let the spec padding (12dp vertical / 20dp horizontal) set
            // the height, not the default 48dp button minimum.
            minimumHeight = 0
            setPadding(dp(20f), dp(12f), dp(20f), dp(12f))
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            )
            params.setMargins(0, dp(8f), 0, 0)
            layoutParams = params
        }
    }

    /** 20dp start icon on a button, tinted to the button's text colour (DESIGN-SPEC §4). */
    private fun Button.setStartIcon(resId: Int, tintColor: Int) {
        val icon = ContextCompat.getDrawable(context, resId)?.let {
            DrawableCompat.wrap(it.mutate())
        } ?: return
        DrawableCompat.setTint(icon, tintColor)
        val size = dp(20f)
        icon.setBounds(0, 0, size, size)
        setCompoundDrawables(icon, null, null, null)
        compoundDrawablePadding = dp(8f)
    }

    /** Rank colour: #1 signal red, #2 amber, #3 ink (DESIGN-SPEC §1/§3). */
    private fun rankColor(rank: Int): Int = when (rank) {
        1 -> getColor(R.color.signal_red)
        2 -> getColor(R.color.amber)
        else -> getColor(R.color.ink)
    }

    /** Rank type sizes: title 24/20/18sp, share 28/22/18sp (DESIGN-SPEC §2). */
    private fun titleSize(rank: Int): Float = when (rank) {
        1 -> 24f
        2 -> 20f
        else -> 18f
    }

    private fun shareSize(rank: Int): Float = when (rank) {
        1 -> 28f
        2 -> 22f
        else -> 18f
    }

    /** Left edge-bar width by rank: 16/10/6dp (DESIGN-SPEC §3). */
    private fun edgeBarWidth(rank: Int): Int = when (rank) {
        1 -> 16
        2 -> 10
        else -> 6
    }

    /** Share-bar thickness by rank: 12/8/6dp (DESIGN-SPEC §3). */
    private fun barHeight(rank: Int): Int = when (rank) {
        1 -> 12
        2 -> 8
        else -> 6
    }

    /** Card inner padding by rank: 16dp (#1) / 12dp (#2/#3) (DESIGN-SPEC §3). */
    private fun cardPadding(rank: Int): Float = if (rank == 1) 16f else 12f

    /** State icon for a crossed chain node (DESIGN-SPEC §6). */
    private fun stateIconRes(state: ServiceState): Int = when (state) {
        ServiceState.OK -> R.drawable.ic_check_circle
        ServiceState.DEGRADED -> R.drawable.ic_warning
        ServiceState.DOWN -> R.drawable.ic_cross_circle
        ServiceState.RECOVERING -> R.drawable.ic_clock
    }

    /** Decorative 16dp collapse icon, tinted in code (DESIGN-SPEC §3/§6). */
    private fun collapseIcon(resId: Int, tintColor: Int): ImageView =
        ImageView(this).apply {
            setImageResource(resId)
            imageTintList = ColorStateList.valueOf(tintColor)
            contentDescription = null
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            layoutParams = LinearLayout.LayoutParams(dp(16f), dp(16f))
        }

    /** Decorative 14dp evidence-count icon, muted ink (DESIGN-SPEC §3/§6). */
    private fun countIcon(resId: Int): ImageView =
        ImageView(this).apply {
            setImageResource(resId)
            imageTintList = ColorStateList.valueOf(getColor(R.color.muted_ink))
            contentDescription = null
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            val params = LinearLayout.LayoutParams(dp(14f), dp(14f))
            params.setMargins(0, 0, dp(4f), 0)
            layoutParams = params
        }

    private fun buildLayout() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(R.drawable.root_bg)
            elevation = dp(4f).toFloat()
            // Top padding 80dp: the system ActionBar (Theme.Material,
            // "WarRoom", 128px tall at density 2.0) draws ON TOP of the
            // app content — the ScrollView starts at y=0 under it. With
            // the old 20dp top padding the headline started at y=40 and
            // was hidden behind the bar. 80dp = 160px puts the headline
            // top at y=160, safely below the 128px bar. Do not reduce.
            setPadding(dp(20f), dp(80f), dp(20f), dp(20f))
        }
        val scroll = ScrollView(this).apply { addView(root) }

        // Headline (first element, directly under the WarRoom action
        // bar, above the INC-4815 meta line): the final `200 lines →
        // 3 causes` from the first frame — 40sp bold ink, `3 causes`
        // in signal red, single line (maxLines = 1). The text is set
        // at creation, not only by the 600ms staged callback, so the
        // headline renders even if that callback is missed. No incident
        // name.
        collapseLabel = textView("", 40f, getColor(R.color.ink), bold = true).apply {
            text = collapseLabelSpanned()
            maxLines = 1
        }
        root.addView(collapseLabel)
        root.addView(textView(
            "INC-4815 · 03:14–03:16 UTC",
            14f, getColor(R.color.muted_ink),
        ))
        root.addView(View(this).apply {
            setBackgroundColor(getColor(R.color.ink))
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(2f),
            )
            params.setMargins(0, dp(12f), 0, dp(12f))
            layoutParams = params
        })

        // Collapse accounting (DESIGN-SPEC §3): a 10dp stacked bar
        // (weights 64/119/9/8, ink / #D8D2C4 / amber / muted) + one row
        // of four icon+number pairs below it. Zero words, four numbers.
        // Hidden until the counter lands (staged reveal).
        val collapse = room.collapse
        accountingView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
        }
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(10f),
            )
        }
        val segmentColors = listOf(
            getColor(R.color.ink),
            getColor(R.color.card_border),
            getColor(R.color.amber),
            getColor(R.color.muted_ink),
        )
        val segmentWeights = listOf(
            collapse.keptLines.toFloat(),
            collapse.discardedDuplicate.toFloat(),
            collapse.discardedStale.toFloat(),
            collapse.discardedUnrelated.toFloat(),
        )
        segmentColors.forEachIndexed { index, color ->
            bar.addView(View(this).apply {
                setBackgroundColor(color)
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, segmentWeights[index],
                )
            })
        }
        accountingView.addView(bar)
        val iconRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            )
            params.setMargins(0, dp(8f), 0, 0)
            layoutParams = params
        }
        val numbers = mutableListOf<TextView>()
        val collapseIcons = listOf(
            R.drawable.ic_check_circle to getColor(R.color.ink),
            R.drawable.ic_copy to getColor(R.color.ink),
            R.drawable.ic_clock to getColor(R.color.amber),
            R.drawable.ic_slash_circle to getColor(R.color.ink),
        )
        collapseIcons.forEachIndexed { index, (resId, tint) ->
            val pair = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                )
                params.setMargins(0, 0, if (index == collapseIcons.lastIndex) 0 else dp(8f), 0)
                layoutParams = params
            }
            pair.addView(collapseIcon(resId, tint).apply {
                (layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(4f), 0)
            })
            val number = textView("", 14f, getColor(R.color.ink), bold = true, mono = true)
            pair.addView(number)
            numbers.add(number)
            iconRow.addView(pair)
        }
        collapseNumbers = numbers
        accountingView.addView(iconRow)
        root.addView(accountingView)

        // Status line: reports re-rank results after a reject/restore.
        statusLine = textView("", 14f, getColor(R.color.status_amber)).apply {
            setPadding(0, dp(8f), 0, 0)
        }
        root.addView(statusLine)

        // Clock row (DESIGN-SPEC §3): scrub time left, crossed count
        // right — the fault-spread fact on the end frame.
        val clockRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(12f), 0, 0)
        }
        clockLabel = textView("", 20f, getColor(R.color.ink), bold = true)
        clockRow.addView(clockLabel)
        clockRow.addView(View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f,
            )
        })
        crossedLabel = textView("", 13f, getColor(R.color.muted_ink))
        clockRow.addView(crossedLabel)
        root.addView(clockRow)

        // Chain row (DESIGN-SPEC §3): the three causal-chain services
        // as state icons + labels, then three small muted dots for the
        // services the fault never reached (auth / db / shipping).
        // Rebuilt on every scrub in updateTimeline().
        chainRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(6f), 0, 0)
        }
        root.addView(chainRow)

        // Narration strip: DROPPED (visibility GONE, DESIGN-SPEC §3).
        // The string is still computed and set in updateTimeline(), so
        // a silent cut restores it with one visibility toggle.
        narrationLabel = textView("", 14f, getColor(R.color.muted_ink)).apply {
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            visibility = View.GONE
        }
        root.addView(narrationLabel)

        // W4 — the floor timeline scrubber, directly under the chain row
        // so the two read as one track (DESIGN-SPEC §3). Unchanged.
        seekBar = SeekBar(this).apply {
            max = 1000
            progress = 1000 // start at the end of the axis: the full incident
            thumb = ContextCompat.getDrawable(context, R.drawable.seek_thumb)
            progressTintList = ColorStateList.valueOf(getColor(R.color.signal_red))
            progressBackgroundTintList = ColorStateList.valueOf(getColor(R.color.ink))
            setPadding(dp(4f), dp(4f), dp(4f), dp(4f))
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seek: SeekBar, progress: Int, fromUser: Boolean) {
                    if (!fromUser) return
                    val axis = room.timeAxis
                    val durationMs = Duration.between(axis.axisStart, axis.axisEnd).toMillis()
                    val target = axis.axisStart.plusMillis(
                        (progress / 1000.0 * durationMs).toLong(),
                    )
                    if (room.scrubTo(target)) {
                        updateTimeline()
                        renderCards()
                    }
                }

                override fun onStartTrackingTouch(seek: SeekBar) {}
                override fun onStopTrackingTouch(seek: SeekBar) {}
            })
        }
        root.addView(seekBar)

        // Reset button (hidden until a cause is rejected or grabbed).
        val resetButton = styledButton(
            "RESET",
            R.drawable.btn_outline_muted,
            getColor(R.color.muted_ink),
        ).apply {
            visibility = View.GONE
            setOnClickListener {
                val hadGrab = room.grabbedCauseId != null
                room.reset()
                statusLine.text = if (hadGrab) {
                    "All causes restored, grab released."
                } else {
                    "All causes restored."
                }
                visibility = View.GONE
                renderCards()
            }
        }
        root.addView(resetButton)
        this.resetButton = resetButton

        cardsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(12f), 0, 0)
        }
        root.addView(cardsContainer)

        // Footer: method note — deterministic-first, zero cloud calls.
        root.addView(textView(
            "Deterministic triage — no cloud calls, no LLM.",
            12f, getColor(R.color.muted_ink),
        ).apply { setPadding(0, dp(16f), 0, 0) })

        setContentView(scroll)
        updateTimeline()
    }

    /**
     * W4: refresh the clock row, chain row, scrubber position and the
     * (hidden) narration string for the scrub moment.
     */
    private fun updateTimeline() {
        narrationLabel.text = room.narration
        val axis = room.timeAxis
        val durationMs = Duration.between(axis.axisStart, axis.axisEnd).toMillis()
        val elapsedMs = Duration.between(axis.axisStart, room.scrubTime).toMillis()
        seekBar.progress = ((elapsedMs.toDouble() / durationMs) * 1000).toInt()
        clockLabel.text = room.scrubTime.toString().substring(11, 19)
        crossedLabel.text =
            "crossed ${room.wavefront.crossed.size} of ${room.serviceStatesAtScrub.size}"
        rebuildChain()
    }

    /**
     * Chain row: one node per causal-chain service (pay-gw, checkout,
     * inventory, in flip order) — a 20dp state icon over a 12sp label,
     * joined by 2dp ink connectors — then three small muted dots for
     * the services the fault never reached (auth, db, shipping).
     * A node not yet crossed shows the pending dot; once crossed it
     * shows its state icon tinted to the state colour at scrub time.
     */
    private fun rebuildChain() {
        chainRow.removeAllViews()
        val states = room.serviceStatesAtScrub
        val crossed = room.wavefront.crossed.toSet()
        val causalOrder = room.timeAxis.causalOrder
        causalOrder.forEachIndexed { index, service ->
            if (index > 0) {
                chainRow.addView(View(this).apply {
                    setBackgroundColor(getColor(R.color.ink))
                    val params = LinearLayout.LayoutParams(
                        0, dp(2f), 1f,
                    )
                    params.setMargins(dp(4f), dp(9f), dp(4f), 0)
                    layoutParams = params
                })
            }
            val state = states[service]!!
            val node = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
            }
            val icon = ImageView(this).apply {
                if (service in crossed) {
                    setImageResource(stateIconRes(state))
                    imageTintList = ColorStateList.valueOf(Color.parseColor(state.colorHex))
                    contentDescription = "$service ${state.displayName}"
                } else {
                    setImageResource(R.drawable.lamp_dot_pending)
                    contentDescription = "$service pending"
                }
                layoutParams = LinearLayout.LayoutParams(dp(20f), dp(20f))
            }
            node.addView(icon)
            node.addView(textView(service, 12f, getColor(R.color.ink)).apply {
                gravity = Gravity.CENTER
            })
            chainRow.addView(node)
        }
        // The world is six services, not three: three small muted dots,
        // no labels, for the services that never flip in this bundle.
        val unreached = (states.keys - causalOrder.toSet()).sorted()
        if (unreached.isNotEmpty()) {
            val dots = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                )
                params.setMargins(dp(12f), dp(6f), 0, 0)
                layoutParams = params
            }
            unreached.forEachIndexed { dotIndex, _ ->
                dots.addView(View(this).apply {
                    background = ContextCompat.getDrawable(context, R.drawable.lamp_dot)
                    backgroundTintList =
                        ColorStateList.valueOf(getColor(R.color.card_border))
                    val params = LinearLayout.LayoutParams(dp(8f), dp(8f))
                    params.setMargins(0, 0, if (dotIndex == unreached.lastIndex) 0 else dp(4f), 0)
                    layoutParams = params
                })
            }
            chainRow.addView(dots)
        }
    }

    /** Fill the collapse numbers from the collapse accounting and show the row. */
    private fun setAccounting(c: CollapseAccounting) {
        val values = listOf(c.keptLines, c.discardedDuplicate, c.discardedStale, c.discardedUnrelated)
        collapseNumbers.forEachIndexed { index, number -> number.text = values[index].toString() }
        accountingView.visibility = View.VISIBLE
    }

    /** Staged reveal: counter lands, accounting appears, cards land one by one. */
    private fun stageCollapse() {
        handler.postDelayed({
            setCollapseLabelFinal()
            setAccounting(room.collapse)
        }, 600)
        room.ranking.forEachIndexed { index, ranked ->
            handler.postDelayed({ addCard(ranked) }, 900L + index * 400L)
        }
    }

    private fun renderCards() {
        cardsContainer.removeAllViews()
        setCollapseLabelFinal()
        setAccounting(room.collapse)
        resetButton.visibility =
            if (room.rejectedIds.isEmpty() && room.grabbedCauseId == null) View.GONE else View.VISIBLE
        updateTimeline()
        // Render in room-arrangement order: grabbed cause first (centre),
        // other survivors in rank order (receded), rejected last (dimmed).
        val byRank = room.ranking.associateBy { it.causeId }
        for (placed in room.arrangement) {
            val ranked = byRank[placed.causeId]
            if (ranked != null) {
                addCard(ranked)
            } else {
                val cause = room.bundle.causes.first { it.id == placed.causeId }
                addRejectedCard(cause)
            }
        }
    }

    /**
     * A cause card: white bg with a rank-width coloured left edge-bar
     * (rank colour; fix green when grabbed) and rank inner padding.
     */
    private fun cardShell(edgeBarColor: Int, rank: Int): Pair<LinearLayout, LinearLayout> {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundResource(R.drawable.card_bg)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            )
            params.setMargins(0, 0, 0, dp(12f))
            layoutParams = params
        }
        outer.addView(View(this).apply {
            setBackgroundColor(edgeBarColor)
            layoutParams = LinearLayout.LayoutParams(
                dp(edgeBarWidth(rank).toFloat()),
                LinearLayout.LayoutParams.MATCH_PARENT,
            )
        })
        val inner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = dp(cardPadding(rank))
            setPadding(pad, pad, pad, pad)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        outer.addView(inner)
        return outer to inner
    }

    /** Evidence count row: layers-icon `+N` · pin-icon `M` (DESIGN-SPEC §3). */
    private fun evidenceCountRow(livePinnedSize: Int): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(4f), 0, 0)
        }
        row.addView(countIcon(R.drawable.ic_layers))
        row.addView(textView(
            "+${livePinnedSize - 1}", 13f, getColor(R.color.muted_ink),
        ))
        row.addView(textView(" · ", 13f, getColor(R.color.muted_ink)))
        row.addView(countIcon(R.drawable.ic_pin))
        row.addView(textView(
            "$livePinnedSize", 13f, getColor(R.color.muted_ink),
        ))
        return row
    }

    private fun addCard(ranked: RankedCause) {
        val grabbed = room.grabbedCauseId == ranked.causeId
        val receded = room.grabbedCauseId != null && !grabbed
        val edgeBarColor = if (grabbed) getColor(R.color.fix_green) else rankColor(ranked.rank)
        val (card, inner) = cardShell(edgeBarColor, ranked.rank)
        if (receded) {
            // Receded: smaller, dimmed, indented — the room moved on.
            card.alpha = 0.75f
            (card.layoutParams as LinearLayout.LayoutParams).leftMargin = dp(24f)
        }
        if (grabbed) {
            inner.addView(textView(
                "GRABBED — FIX SELECTED", 16f, getColor(R.color.signal_red), bold = true,
            ).apply { setPadding(0, 0, 0, dp(4f)) })
        }
        inner.addView(textView(
            "#${ranked.rank}  ${ranked.title}",
            titleSize(ranked.rank),
            getColor(R.color.ink), bold = true,
        ))
        // Share % only — the raw scorer value never reaches the screen
        // (DESIGN-SPEC §3). The share bar sits directly under the title.
        inner.addView(textView(
            "${ranked.sharePercent}%",
            shareSize(ranked.rank), rankColor(ranked.rank), bold = true,
        ).apply { setPadding(0, dp(2f), 0, dp(6f)) })

        val bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = ranked.sharePercent.toInt()
            progressTintList = ColorStateList.valueOf(rankColor(ranked.rank))
            progressBackgroundTintList = ColorStateList.valueOf(getColor(R.color.track_bg))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(barHeight(ranked.rank).toFloat()),
            )
        }
        inner.addView(bar)

        // W4: live for/against at the scrub moment — what has happened
        // by then. For-segment = rank colour, against-segment = muted
        // ink, never red (DESIGN-SPEC §3). Empty state (live total 0):
        // full-width track only.
        val clock = room.scrubTime.toString().substring(11, 19)
        val liveSupport = room.liveSupport(ranked.causeId)
        val liveContradict = room.liveContradict(ranked.causeId)
        val liveTotal = liveSupport + liveContradict
        val forAgainstBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(8f),
            )
            params.setMargins(0, dp(4f), 0, 0)
            layoutParams = params
        }
        if (liveTotal == 0) {
            forAgainstBar.addView(View(this).apply {
                setBackgroundColor(getColor(R.color.track_bg))
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 1f,
                )
            })
        } else {
            forAgainstBar.addView(View(this).apply {
                setBackgroundColor(rankColor(ranked.rank))
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, liveSupport.toFloat(),
                )
            })
            forAgainstBar.addView(View(this).apply {
                setBackgroundColor(getColor(R.color.muted_ink))
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, liveContradict.toFloat(),
                )
            })
        }
        inner.addView(forAgainstBar)
        // Tally: ✓ in rank colour, ✕ in muted ink (glyphs U+2713/U+2715;
        // vector fallbacks ic_check/ic_cross if the emulator shows tofu).
        val tallyRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(4f), 0, 0)
        }
        tallyRow.addView(textView(
            "✓ $liveSupport", 18f, rankColor(ranked.rank), bold = true,
        ))
        tallyRow.addView(textView(
            " · ✕ $liveContradict", 18f, getColor(R.color.muted_ink), bold = true,
        ))
        inner.addView(tallyRow)

        // Evidence: exactly one curated line per card (DESIGN-SPEC §5),
        // shown once its log line has happened by the scrub time, plus
        // its live evidence count. Before that, the "No evidence yet"
        // line — never a bare count, never a second line.
        val livePinned = room.livePinned(ranked.causeId)
        val curated = curatedEvidence[ranked.causeId]
        val curatedId = curated?.substringBefore(" ")
        if (curated != null && curatedId != null && livePinned.contains(curatedId)) {
            inner.addView(textView(
                curated,
                14f, getColor(R.color.ink), mono = true,
            ).apply {
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
                setPadding(0, dp(2f), 0, dp(2f))
            })
            inner.addView(evidenceCountRow(livePinned.size))
        } else {
            inner.addView(textView(
                "No evidence yet at $clock — the fault hasn't reached this cause.",
                14f, getColor(R.color.muted_ink),
            ))
        }

        // Fix panel: the bundle's prepared fix, inside the grabbed card.
        // Shown only when the grabbed cause is the one the fix addresses.
        val fix = if (grabbed) room.fixPanel else null
        if (fix != null) {
            val fixPanel = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(getColor(R.color.fix_tint))
                setPadding(dp(12f), dp(12f), dp(12f), dp(12f))
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                )
                params.setMargins(0, dp(12f), 0, 0)
                layoutParams = params
            }
            fixPanel.addView(textView(
                "FIX — READY TO APPLY", 16f, getColor(R.color.fix_green), bold = true,
            ).apply { setPadding(0, 0, 0, dp(2f)) })
            fixPanel.addView(textView(fix.title, 16f, getColor(R.color.ink), bold = true))
            for (step in fix.steps) {
                fixPanel.addView(textView(
                    "–  $step", 16f, getColor(R.color.ink),
                ).apply { setPadding(0, dp(2f), 0, dp(2f)) })
            }
            fixPanel.addView(textView(
                "Expected effect: ${fix.expectedEffect}",
                16f, getColor(R.color.fix_green), bold = true,
            ).apply { setPadding(0, dp(6f), 0, 0) })
            inner.addView(fixPanel)
        } else if (grabbed) {
            inner.addView(textView(
                "No prepared fix for this cause — the prepared fix " +
                    "addresses the top-ranked cause.",
                14f, getColor(R.color.muted_ink),
            ).apply { setPadding(0, dp(12f), 0, 0) })
        }

        if (grabbed) {
            // The grabbed cause cannot be rejected; release instead.
            val releaseButton = styledButton(
                "RELEASE GRAB", R.drawable.btn_outline_ink, getColor(R.color.ink),
            ).apply {
                setOnClickListener {
                    if (room.release()) {
                        statusLine.text = "Grab released — back to the triage layout."
                        renderCards()
                    }
                }
            }
            inner.addView(releaseButton)
        } else {
            // GRAB: the operator's deliberate choice. Never auto-fired —
            // only this button calls room.grab(). Ranked treatment
            // (DESIGN-SPEC §4): #1 solid red, #2 outlined amber,
            // #3 outlined ink; download-arrow icon + the word GRAB.
            val (grabBg, grabColor) = when (ranked.rank) {
                1 -> R.drawable.btn_solid_red to Color.WHITE
                2 -> R.drawable.btn_outline_amber to getColor(R.color.amber)
                else -> R.drawable.btn_outline_ink to getColor(R.color.ink)
            }
            val grabButton = styledButton("GRAB", grabBg, grabColor).apply {
                setStartIcon(R.drawable.ic_download_tray, grabColor)
                setOnClickListener {
                    if (room.grab(ranked.causeId)) {
                        val fixText = room.fixPanel?.let {
                            " Fix ready: ${it.title}."
                        } ?: " No prepared fix for this cause."
                        statusLine.text =
                            "${ranked.causeId} grabbed — room arranged around " +
                                "${ranked.title}.$fixText"
                        renderCards()
                    }
                }
            }
            inner.addView(grabButton)
            val rejectButton = styledButton(
                "REJECT",
                R.drawable.btn_outline_muted,
                getColor(R.color.muted_ink),
            ).apply {
                contentDescription = "Reject this cause"
                setStartIcon(R.drawable.ic_cross, getColor(R.color.muted_ink))
                setOnClickListener {
                    if (room.reject(ranked.causeId)) {
                        val shares = room.ranking.joinToString(", ") {
                            "${it.causeId} ${it.sharePercent}%"
                        }
                        statusLine.text =
                            "${ranked.causeId} rejected — re-ranked ${room.survivingCauseCount} " +
                                "causes ($shares)"
                        renderCards()
                    }
                }
            }
            inner.addView(rejectButton)
        }
        cardsContainer.addView(card)
    }

    private fun addRejectedCard(cause: Cause) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(getColor(R.color.rejected_bg))
            alpha = 0.55f
            setPadding(dp(16f), dp(16f), dp(16f), dp(16f))
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            )
            params.setMargins(0, 0, 0, dp(12f))
            layoutParams = params
        }
        card.addView(textView(
            "REJECTED  ${cause.title}", 18f, getColor(R.color.muted_ink), bold = true,
        ))
        val restoreButton = styledButton(
            "RESTORE", R.drawable.btn_outline_muted, getColor(R.color.muted_ink),
        ).apply {
            setOnClickListener {
                if (room.restore(cause.id)) {
                    statusLine.text = "${cause.id} restored — re-ranked ${room.survivingCauseCount} causes."
                    renderCards()
                }
            }
        }
        card.addView(restoreButton)
        cardsContainer.addView(card)
    }
}
