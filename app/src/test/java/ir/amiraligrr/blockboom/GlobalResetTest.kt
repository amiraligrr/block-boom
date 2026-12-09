package ir.amiraligrr.blockboom

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import ir.amiraligrr.blockboom.data.SaveManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = QaTestApp::class)
class GlobalResetTest {

    private fun context(): Context = ApplicationProvider.getApplicationContext()

    @Test
    fun resetWipesProgressButKeepsIdentityAndSkins() {
        val ctx = context()
        val prefs = ctx.getSharedPreferences("blockboom_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear()
            .putInt("current_level", 10)
            .putLong("coins", 999L)
            .putLong("total_score", 12345L)
            .putLong("account_xp", 900L)
            .putInt("upgrade_damage", 5)
            .putInt("upgrade_fire_rate", 7)
            .putString("player_name", "Ali")
            .putString("owned_ball_skins", "default,fire_ball")
            .putInt("global_reset_epoch", 0)
            .commit()

        val save = SaveManager(ctx)

        assertEquals(1, save.currentLevel)
        assertEquals(0L, save.coins)
        assertEquals(0L, save.totalScore)
        assertEquals(0L, save.xp)
        assertEquals(1, save.upgradeDamage)
        assertEquals(2, save.upgradeFireRate)
        assertEquals("Ali", save.playerName)
        assertTrue(save.ownedBallSkins.contains("fire_ball"))
        assertTrue(save.ownedBallSkins.contains("default"))
        assertEquals(SaveManager.GLOBAL_RESET_EPOCH, prefs.getInt("global_reset_epoch", 0))
    }

    @Test
    fun resetRunsOnlyOncePerEpoch() {
        val ctx = context()
        val prefs = ctx.getSharedPreferences("blockboom_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear()
            .putInt("global_reset_epoch", SaveManager.GLOBAL_RESET_EPOCH)
            .putInt("current_level", 7)
            .commit()

        val save = SaveManager(ctx)

        assertEquals("an already-migrated save must not be wiped again", 7, save.currentLevel)
    }
}
