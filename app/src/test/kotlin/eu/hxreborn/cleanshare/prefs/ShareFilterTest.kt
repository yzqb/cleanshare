package eu.hxreborn.cleanshare.prefs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShareFilterTest {
    private val pkg = "com.tencent.mm"
    private val actFriend = "com.tencent.mm.ui.tools.ShareImgUI"
    private val actMoments = "com.tencent.mm.ui.tools.ShareToTimeLineUI"
    private val actFav = "com.tencent.mm.ui.tools.AddFavoriteUI"
    private val allActs = listOf(actFriend, actMoments, actFav)

    @Test
    fun `empty filter never filters any target`() {
        assertFalse(isTargetFiltered(pkg, actFriend, emptySet(), AppFilterMode.BLOCK))
        assertFalse(isTargetFiltered(pkg, actFriend, emptySet(), AppFilterMode.ALLOW))
    }

    @Test
    fun `null package name is never filtered`() {
        assertFalse(isTargetFiltered(null, actFriend, setOf(pkg), AppFilterMode.BLOCK))
        assertFalse(isTargetFiltered(null, actFriend, setOf(pkg), AppFilterMode.ALLOW))
    }

    @Test
    fun `block mode matches whole package and specific activity`() {
        val targets = setOf("com.other.app", componentKey(pkg, actMoments))
        assertTrue(isTargetFiltered("com.other.app", "com.other.app.Any", targets, AppFilterMode.BLOCK))
        assertTrue(isTargetFiltered(pkg, actMoments, targets, AppFilterMode.BLOCK))
        assertFalse(isTargetFiltered(pkg, actFriend, targets, AppFilterMode.BLOCK))
        assertFalse(isTargetFiltered(pkg, null, targets, AppFilterMode.BLOCK))
    }

    @Test
    fun `allow mode keeps only matching package or specific activity`() {
        val targets = setOf("com.other.app", componentKey(pkg, actFriend))
        assertFalse(isTargetFiltered("com.other.app", "com.other.app.Any", targets, AppFilterMode.ALLOW))
        assertFalse(isTargetFiltered(pkg, actFriend, targets, AppFilterMode.ALLOW))
        assertTrue(isTargetFiltered(pkg, actMoments, targets, AppFilterMode.ALLOW))
        assertTrue(isTargetFiltered("com.unlisted.app", "com.unlisted.app.A", targets, AppFilterMode.ALLOW))
    }

    @Test
    fun `toggling whole package replaces any component entries`() {
        val initial = setOf("com.keep.app", componentKey(pkg, actMoments))
        assertEquals(
            setOf("com.keep.app", pkg),
            togglePackageSelection(pkg, initial, selectWholeApp = true),
        )
        assertEquals(
            setOf("com.keep.app"),
            togglePackageSelection(pkg, setOf("com.keep.app", pkg), selectWholeApp = false),
        )
    }

    @Test
    fun `unchecking one activity from whole package expands remaining activities`() {
        val result =
            toggleActivitySelection(
                packageName = pkg,
                activityName = actFriend,
                allActivityNames = allActs,
                filteredTargets = setOf(pkg),
                checked = false,
            )
        assertEquals(
            setOf(componentKey(pkg, actMoments), componentKey(pkg, actFav)),
            result,
        )
    }

    @Test
    fun `checking final activity collapses back to whole package`() {
        val partial = setOf(componentKey(pkg, actMoments), componentKey(pkg, actFav))
        val result =
            toggleActivitySelection(
                packageName = pkg,
                activityName = actFriend,
                allActivityNames = allActs,
                filteredTargets = partial,
                checked = true,
            )
        assertEquals(setOf(pkg), result)
    }

    @Test
    fun `unchecking last remaining activity removes package completely`() {
        val single = setOf(componentKey(pkg, actMoments))
        val result =
            toggleActivitySelection(
                packageName = pkg,
                activityName = actMoments,
                allActivityNames = allActs,
                filteredTargets = single,
                checked = false,
            )
        assertEquals(emptySet<String>(), result)
    }
}
