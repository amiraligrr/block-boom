package ir.amiraligrr.blockboom

import androidx.test.core.app.ApplicationProvider
import ir.amiraligrr.blockboom.data.GameMode
import ir.amiraligrr.blockboom.domain.GameEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Level 10 is the first boss level. It has no ordinary spawn queue, so if the
 * one MOTHER it owns is not spawned the board stays empty forever: nothing to
 * shoot, no completion, no explanation. This happened because
 * `motherPendingSpawn` was set but never read.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = QaTestApp::class)
class BossLevelSpawnTest {

    private fun engine(): GameEngine {
        val app = ApplicationProvider.getApplicationContext<BlockBoomApp>()
        return GameEngine(app.saveManager).apply {
            beginRun(GameMode.STAGE)
            setFieldSize(1080f, 1800f, 2.75f)
        }
    }

    @Test
    fun levelTenSpawnsExactlyOneMother() {
        val engine = engine()
        engine.startLevel(10)
        assertTrue("the queue must be empty before the field is ready", engine.blocks.isEmpty())

        engine.update(0.016f)

        assertEquals("level 10 must open with one target", 1, engine.blocks.size)
        assertTrue("the target must be the MOTHER", engine.blocks.single().isMother)

        engine.update(0.016f)
        assertEquals("the mother must not be spawned twice", 1, engine.blocks.size)
    }

    @Test
    fun bossHudTracksHealthAndEntersEnrageAtHalf() {
        val engine = engine()
        engine.startLevel(10)
        engine.update(1f / 60f)

        assertTrue(engine.isBossLevel)
        assertEquals(1f, engine.bossHpFraction, 0.01f)
        assertTrue("the first boss must not start enraged", !engine.bossEnraged)

        val mother = engine.blocks.single { it.isMother }
        mother.hp = mother.maxHp / 2
        engine.update(1f / 60f)

        assertEquals(0.5f, engine.bossHpFraction, 0.02f)
        assertTrue("half health must start the enrage phase", engine.bossEnraged)
    }

    @Test
    fun bossClearRewardGrowsWithDepth() {
        assertEquals(300, GameEngine.bossClearReward(10))
        assertTrue(GameEngine.bossClearReward(50) > GameEngine.bossClearReward(10))
    }

    @Test
    fun ordinaryLevelKeepsItsNormalSpawnPath() {
        val engine = engine()
        engine.startLevel(9)
        engine.update(0.016f)
        assertTrue("level 9 is not a boss and may still be filling", engine.blocks.none { it.isMother })
    }
}
