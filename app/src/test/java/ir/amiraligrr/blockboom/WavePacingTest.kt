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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = QaTestApp::class)
class WavePacingTest {

    private fun engine(): GameEngine {
        val app = ApplicationProvider.getApplicationContext<BlockBoomApp>()
        return GameEngine(app.saveManager).apply {
            beginRun(GameMode.STAGE)
            setFieldSize(1080f, 1800f, 2.75f)
        }
    }

    @Test
    fun ordinaryStagesAreSplitIntoAtLeastTwoWaves() {
        val engine = engine()
        engine.startLevel(1)

        assertTrue("a normal stage should have a wave rhythm", engine.wavesTotal >= 2)
        assertEquals("the level starts on wave 1", 1, engine.waveIndex)
    }

    @Test
    fun clearingTheFirstGroupStartsTheNextWave() {
        val engine = engine()
        engine.startLevel(1)
        engine.coachProtection = true
        var frames = 0
        while (engine.waveIndex < 2 && frames < 6000) {
            engine.blocks.clear()
            engine.update(1f / 60f)
            frames++
        }
        assertTrue("the second wave must start after the first group", engine.waveIndex >= 2)
        assertTrue("the level must still be running between waves", engine.status.name == "Playing")
    }

    @Test
    fun bossStagesAreOneWave() {
        val engine = engine()
        engine.startLevel(10)

        assertEquals(1, engine.wavesTotal)
        assertEquals(1, engine.waveIndex)
    }

    @Test
    fun deepStagesHaveThreeWaves() {
        val engine = engine()
        engine.startLevel(31)

        assertEquals(3, engine.wavesTotal)
    }
}
