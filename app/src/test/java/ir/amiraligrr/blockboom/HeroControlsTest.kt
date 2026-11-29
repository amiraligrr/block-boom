package ir.amiraligrr.blockboom

import androidx.test.core.app.ApplicationProvider
import ir.amiraligrr.blockboom.data.GameMode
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
class HeroControlsTest {

    private fun engine(): GameEngine {
        val app = ApplicationProvider.getApplicationContext<BlockBoomApp>()
        return GameEngine(app.saveManager).apply {
            beginRun(GameMode.STAGE)
            setFieldSize(1080f, 1800f, 2.75f)
            startLevel(1)
            update(1f / 60f)
            balls.clear()
            blocks.clear()
        }
    }

    @Test
    fun wheelsRollWithHorizontalTravel() {
        val engine = engine()
        val before = engine.cannon.wheelSpin
        engine.moveCannonTo(engine.cannon.x + 260f)
        repeat(20) { engine.update(1f / 60f) }

        assertTrue("moving right must roll the wheels", engine.cannon.wheelSpin > before)
    }

    @Test
    fun aimingPausesTheAutoVolley() {
        val engine = engine()
        assertTrue(engine.beginAim())
        engine.update(0.3f)

        assertTrue("auto-fire must wait while aiming", engine.balls.isEmpty())
    }

    @Test
    fun releasingAimFiresOneChargedBall() {
        val engine = engine()
        engine.beginAim()
        engine.updateAim(engine.cannon.centerX + 120f, 200f)

        assertTrue(engine.fireChargedShot())

        assertEquals(1, engine.balls.size)
        val shot = engine.balls.single()
        assertTrue("the power shot must be marked for its aura", shot.isCharged)
        assertTrue("it must aim upward", shot.vy < 0f)
        assertTrue("it must hit harder than an ordinary shot", shot.damage > engine.cannon.damage)
        assertTrue("it must pierce more", shot.pierce > engine.cannon.pierce)
        assertFalse("releasing must clear the aim", engine.aimActive)
    }

    @Test
    fun aDownwardAimDoesNotFire() {
        val engine = engine()
        engine.beginAim()
        engine.updateAim(engine.cannon.centerX, engine.cannon.baseY)

        assertFalse(engine.fireChargedShot())
        assertTrue(engine.balls.isEmpty())
    }

    @Test
    fun pausingCancelsAim() {
        val engine = engine()
        engine.beginAim()
        engine.togglePause()

        assertFalse(engine.aimActive)
        assertFalse(engine.fireChargedShot())
    }
}
