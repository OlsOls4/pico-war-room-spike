package com.pico.warroom

/**
 * Minimal JSON parser, stdlib only.
 *
 * War-Room is deterministic-first and keyless: the app parses the frozen
 * incident bundle (format 1.1.0) with no extra dependency. `org.json`
 * cannot be used here — it is stubbed on the JVM, so unit tests would
 * throw, and this parser is what the tests exercise.
 */
sealed interface Json {
    data class Obj(val map: Map<String, Json>) : Json {
        fun obj(key: String): Obj = (map[key] as? Obj)
            ?: error("missing object field '$key'")
        fun arr(key: String): Arr = (map[key] as? Arr)
            ?: error("missing array field '$key'")
        fun str(key: String): String = (map[key] as? Str)?.value
            ?: error("missing string field '$key'")
        fun num(key: String): Double = (map[key] as? Num)?.value
            ?: error("missing number field '$key'")
        fun strOrNull(key: String): String? = (map[key] as? Str)?.value
        fun arrOrNull(key: String): Arr? = map[key] as? Arr
        fun strListOrNull(key: String): List<String>? =
            (map[key] as? Arr)?.items?.map { (it as Str).value }
    }
    data class Arr(val items: List<Json>) : Json
    data class Str(val value: String) : Json
    data class Num(val value: Double) : Json
    data class Bool(val value: Boolean) : Json
    object Null : Json
}

object JsonParser {
    fun parse(text: String): Json {
        val p = Parser(text)
        val value = p.value()
        p.skipWs()
        require(p.atEnd()) { "trailing characters after JSON value" }
        return value
    }

    /**
     * Serialise a [Json] value back to text (compact, no extra
     * whitespace). Inverse of [parse] for values the app builds itself
     * — the generator writes bundles with this, so a generated bundle
     * round-trips through parse/fromJson unchanged.
     */
    fun render(value: Json): String {
        val out = StringBuilder()
        renderInto(value, out)
        return out.toString()
    }

    private fun renderInto(value: Json, out: StringBuilder) {
        when (value) {
            is Json.Obj -> {
                out.append('{')
                value.map.entries.forEachIndexed { i, (k, v) ->
                    if (i > 0) out.append(',')
                    renderString(k, out)
                    out.append(':')
                    renderInto(v, out)
                }
                out.append('}')
            }
            is Json.Arr -> {
                out.append('[')
                value.items.forEachIndexed { i, item ->
                    if (i > 0) out.append(',')
                    renderInto(item, out)
                }
                out.append(']')
            }
            is Json.Str -> renderString(value.value, out)
            is Json.Num -> {
                // Whole numbers render without a decimal point so a
                // seed round-trips as an integer.
                val d = value.value
                if (d == kotlin.math.floor(d) && d.isFinite()) out.append(d.toLong().toString())
                else out.append(d.toString())
            }
            is Json.Bool -> out.append(value.value.toString())
            Json.Null -> out.append("null")
        }
    }

    private fun renderString(s: String, out: StringBuilder) {
        out.append('"')
        for (c in s) {
            when (c) {
                '"' -> out.append("\\\"")
                '\\' -> out.append("\\\\")
                '\b' -> out.append("\\b")
                '\u000C' -> out.append("\\f")
                '\n' -> out.append("\\n")
                '\r' -> out.append("\\r")
                '\t' -> out.append("\\t")
                else -> if (c.code < 0x20) out.append("\\u%04x".format(c.code))
                else out.append(c)
            }
        }
        out.append('"')
    }

    private class Parser(private val text: String) {
        private var i = 0

        fun atEnd(): Boolean {
            skipWs()
            return i >= text.length
        }

        fun skipWs() {
            while (i < text.length && text[i].isWhitespace()) i++
        }

        fun value(): Json {
            skipWs()
            require(i < text.length) { "unexpected end of JSON" }
            return when (val c = text[i]) {
                '{' -> obj()
                '[' -> arr()
                '"' -> Json.Str(string())
                't' -> literal("true", Json.Bool(true))
                'f' -> literal("false", Json.Bool(false))
                'n' -> literal("null", Json.Null)
                else -> {
                    require(c == '-' || c.isDigit()) { "unexpected char '$c' at $i" }
                    number()
                }
            }
        }

        private fun literal(word: String, value: Json): Json {
            require(text.startsWith(word, i)) { "bad literal at $i" }
            i += word.length
            return value
        }

        private fun obj(): Json.Obj {
            i++ // {
            val map = LinkedHashMap<String, Json>()
            skipWs()
            if (i < text.length && text[i] == '}') {
                i++
                return Json.Obj(map)
            }
            while (true) {
                skipWs()
                val key = string()
                skipWs()
                require(i < text.length && text[i] == ':') { "expected ':' at $i" }
                i++
                map[key] = value()
                skipWs()
                require(i < text.length) { "unterminated object" }
                when (text[i]) {
                    ',' -> i++
                    '}' -> {
                        i++
                        return Json.Obj(map)
                    }
                    else -> error("expected ',' or '}' at $i")
                }
            }
        }

        private fun arr(): Json.Arr {
            i++ // [
            val items = ArrayList<Json>()
            skipWs()
            if (i < text.length && text[i] == ']') {
                i++
                return Json.Arr(items)
            }
            while (true) {
                items += value()
                skipWs()
                require(i < text.length) { "unterminated array" }
                when (text[i]) {
                    ',' -> i++
                    ']' -> {
                        i++
                        return Json.Arr(items)
                    }
                    else -> error("expected ',' or ']' at $i")
                }
            }
        }

        private fun string(): String {
            require(i < text.length && text[i] == '"') { "expected '\"' at $i" }
            i++
            val out = StringBuilder()
            while (i < text.length) {
                val c = text[i++]
                when (c) {
                    '"' -> return out.toString()
                    '\\' -> {
                        require(i < text.length) { "unterminated escape" }
                        when (val e = text[i++]) {
                            '"' -> out.append('"')
                            '\\' -> out.append('\\')
                            '/' -> out.append('/')
                            'b' -> out.append('\b')
                            'f' -> out.append('\u000C')
                            'n' -> out.append('\n')
                            'r' -> out.append('\r')
                            't' -> out.append('\t')
                            'u' -> {
                                require(i + 4 <= text.length) { "bad \\u escape" }
                                out.append(text.substring(i, i + 4).toInt(16).toChar())
                                i += 4
                            }
                            else -> error("bad escape '\\$e'")
                        }
                    }
                    else -> out.append(c)
                }
            }
            error("unterminated string")
        }

        private fun number(): Json.Num {
            val start = i
            if (i < text.length && text[i] == '-') i++
            while (i < text.length && (text[i].isDigit() || text[i] in ".eE+-")) i++
            return Json.Num(text.substring(start, i).toDouble())
        }
    }
}
