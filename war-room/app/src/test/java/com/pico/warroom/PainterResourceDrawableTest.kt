package com.pico.warroom

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * Build 10 regression: the app crashed with
 * `IllegalArgumentException: Only VectorDrawables and rasterized asset
 * types are supported` the first time the agent scrubbed back to a
 * moment when a causal service had not yet crossed. The cause was
 * `lamp_dot_pending` — a `<shape>` drawable passed to Compose
 * `painterResource` in ChainRow (WarRoomPanel.kt:646). `painterResource`
 * only accepts VectorDrawables and rasterized assets (PNG/JPG/WEBP);
 * a `<shape>` (or `<selector>`, `<layer-list>`, ...) throws at
 * composition time. At rest (03:21:30) every causal service has
 * crossed, so the pending-dot branch never ran and the crash hid until
 * the agent's first scrub (step 3, TestRival).
 *
 * This test guards the contract at the source level (no Compose
 * runtime needed, same file-reading pattern as the AgentInvestigator
 * grep test): every drawable that can reach a `painterResource` call
 * must be a `<vector>` (or a rasterized asset). It resolves the
 * drawable names from the Kotlin sources themselves — direct
 * `painterResource(R.drawable.X)` calls, the `stateIconRes` mapping,
 * the icon-pair lists, and the WarButton `iconRes` arguments — so a
 * future shape drawable wired into any of those paths fails the test
 * before it can crash the app.
 */
class PainterResourceDrawableTest {

    private fun moduleDir(): File {
        val candidates = listOf(
            File("src"),
            File((System.getProperty("user.dir") ?: ".") + "/src"),
        )
        return candidates.firstOrNull { it.exists() }
            ?: error("src/ not found under: ${candidates.joinToString()}")
    }

    /** Root element of an XML file, ignoring the declaration and comments. */
    private fun rootElement(xml: String): String? {
        val stripped = xml
            .replace(Regex("<\\?xml.*?\\?>", RegexOption.DOT_MATCHES_ALL), "")
            .replace(Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL), "")
        val match = Regex("<([A-Za-z][\\w-]*)").find(stripped) ?: return null
        return match.groupValues.getOrNull(1)
    }

    @Test
    fun everyDrawableReachingPainterResourceIsAVectorOrRaster() {
        val src = moduleDir()
        val kotlinDir = File(src, "main/java")
        val drawableDir = File(src, "main/res/drawable")
        assertTrue("Kotlin sources missing: $kotlinDir", kotlinDir.exists())
        assertTrue("Drawable dir missing: $drawableDir", drawableDir.exists())

        val kotlinFiles = kotlinDir.walkTopDown()
            .filter { it.isFile && it.name.endsWith(".kt") }
            .toList()
        assertTrue("no Kotlin sources found under $kotlinDir", kotlinFiles.isNotEmpty())
        val sources = kotlinFiles.associateWith { it.readText() }

        // 1. Direct: painterResource(R.drawable.NAME).
        val names = LinkedHashSet<String>()
        val direct = Regex("""painterResource\(\s*R\.drawable\.(\w+)""")
        for ((_, text) in sources) {
            direct.findAll(text).forEach { names += it.groupValues[1] }
        }

        // 2. stateIconRes mapping (WarColors.kt): ServiceState.X -> R.drawable.NAME.
        val mapping = Regex("""ServiceState\.\w+\s*->\s*R\.drawable\.(\w+)""")
        for ((_, text) in sources) {
            mapping.findAll(text).forEach { names += it.groupValues[1] }
        }

        // 3. Icon-pair lists: R.drawable.NAME to <tint>.
        val pairs = Regex("""R\.drawable\.(\w+)\s+to\s+""")
        for ((_, text) in sources) {
            pairs.findAll(text).forEach { names += it.groupValues[1] }
        }

        // 4. WarButton icon arguments: iconRes = R.drawable.NAME.
        val iconArgs = Regex("""iconRes\s*=\s*R\.drawable\.(\w+)""")
        for ((_, text) in sources) {
            iconArgs.findAll(text).forEach { names += it.groupValues[1] }
        }

        // The regression itself must be in the collected set (otherwise
        // this test is not covering the branch that crashed).
        // Loop 16 — the branch is GONE, not uncovered: ChainRow
        // renders neutral-glass pills (Emerald ✓ + name) with NO
        // icons anymore, so lamp_dot_pending no longer reaches
        // painterResource anywhere. The <shape> crash it guarded
        // cannot recur through ChainRow; the remaining drawables
        // below are still guarded. (The drawable file itself stays
        // in res/drawable — unused, harmless.)
        assertTrue("expected several drawables reaching painterResource, found $names", names.size >= 5)

        val raster = setOf("png", "jpg", "jpeg", "webp")
        val bad = ArrayList<String>()
        for (name in names.sorted()) {
            val xml = File(drawableDir, "$name.xml")
            if (xml.exists()) {
                val root = rootElement(xml.readText())
                if (root != "vector") {
                    bad += "$name.xml (root <$root>, not <vector>)"
                }
                continue
            }
            val rasterFile = raster
                .map { ext -> File(drawableDir, "$name.$ext") }
                .firstOrNull { it.exists() }
            if (rasterFile == null) {
                fail("drawable $name referenced by painterResource has no file in $drawableDir")
            }
            // Rasterized asset: accepted by painterResource.
        }
        assertEquals(
            "these drawables reach painterResource but are not VectorDrawables: $bad",
            emptyList<String>(),
            bad,
        )
    }
}
