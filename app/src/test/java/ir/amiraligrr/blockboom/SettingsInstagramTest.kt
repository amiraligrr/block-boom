package ir.amiraligrr.blockboom

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import ir.amiraligrr.blockboom.ui.screens.SettingsScreen
import ir.amiraligrr.blockboom.ui.theme.BlockBoomTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi", application = QaTestApp::class)
class SettingsInstagramTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun instagramLinkIsVisibleAndNamesItsDestination() {
        compose.setContent {
            BlockBoomTheme(darkMode = true) {
                SettingsScreen(onBack = {}, onSupport = {})
            }
        }

        compose.onNodeWithText("اینستاگرام").assertExists()
        compose.onNodeWithText("@amiraligrr", substring = true).assertExists()
    }
}
