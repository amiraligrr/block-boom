package ir.amiraligrr.blockboom

import androidx.test.core.app.ApplicationProvider
import ir.amiraligrr.blockboom.data.GameMode
import ir.amiraligrr.blockboom.domain.Block
import ir.amiraligrr.blockboom.domain.GameEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = QaTestApp::class)
class ShockwaveTest {

    private fun engine(): GameEngine {
        val app = ApplicationProvider.getApplicationContext<BlockBoomApp>()
        return GameEngine(app.saveManager).apply {
            beginRun(GameMode.STAGE)
            setFieldSize(1080f, 1800f, 2.75f)
            startLevel(1)
            update(1f / 60f)
            blocks.clear()
        }
    }

    private fun nearBlock(engine: GameEngine, hp: Int = 6): Block = Block().apply {
        w = 80f
        h = 80f
        x = engine.cannon.x - w / 2f
        y = engine.cannon.baseY - 180f
        this.hp = hp
        maxHp = hp
        scoreValue = 10
    }

    @Test
    fun shockwaveDamagesAndLiftsCloseBlocks() {
        val engine = engine()
        val block = nearBlock(engine)
        engine.blocks += block

        assertTrue(engine.triggerShockwave())

        assertTrue("the close block must take damage", block.hp < 6)
        assertTrue("the close block must be lifted away", block.vy < 0f)
        assertTrue("the ability must go on cooldown", engine.shockwaveCooldown > 0f)
        assertFalse("a second tap during cooldown must do nothing", engine.triggerShockwave())
    }

    @Test
    fun shockwaveWithoutTargetsDoesNotBurnCooldown() {
        val engine = engine()

        assertFalse(engine.triggerShockwave())
        assertEquals(0f, engine.shockwaveCooldown, 0f)
    }

    @Test
    fun shockwaveDoesNothingWhilePaused() {
        val engine = engine()
        engine.blocks += nearBlock(engine)
        engine.togglePause()

        assertFalse(engine.triggerShockwave())
        assertEquals(0f, engine.shockwaveCooldown, 0f)
    }
}
