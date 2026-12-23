package nondas.pap.petpal.ui.screen

import android.Manifest
import android.os.Build
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.MutableStateFlow
import nondas.pap.petpal.domain.model.Pet
import nondas.pap.petpal.domain.model.User
import nondas.pap.petpal.presentation.HomeState
import nondas.pap.petpal.presentation.HomeViewModel
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.SETTINGS_TAB
import nondas.pap.petpal.ui.screen.HomeScreenConstants.Companion.ADD_PET_BUTTON
import nondas.pap.petpal.ui.screen.HomeScreenConstants.Companion.NOTIFICATIONS_BUTTON
import nondas.pap.petpal.ui.screen.HomeScreenConstants.Companion.PET_ITEM
import nondas.pap.petpal.ui.theme.PetPalTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnit
import org.mockito.junit.MockitoRule
import org.mockito.kotlin.whenever

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val mockitoRule: MockitoRule = MockitoJUnit.rule()

    @Mock
    private lateinit var viewModel: HomeViewModel

    private var navigatedToSettings = false

    private var navigatedToAddPet = false

    private var navigatedToNotifications = false

    private var selectedPetId = ""

    @Before
    fun setUp() {
        grantNotificationPermission()
        whenever(viewModel.state).thenReturn(
            MutableStateFlow(
                HomeState(
                    user = User(fullName = "john Doe"),
                    pets = listOf(Pet(id = "rexId", name = "Rex"), Pet(id = "lunaId", name = "Luna"))
                )
            )
        )
    }

    @Test
    fun whenStateIsLoaded_userAndPetsAreShown() {
        setScreen()

        composeTestRule.onNodeWithText("Hi, John").assertIsDisplayed()
        composeTestRule.onNodeWithText("Rex").assertIsDisplayed()
        composeTestRule.onNodeWithText("Luna").assertIsDisplayed()
    }

    @Test
    fun whenPet_isClicked_navigatesToPet() {
        setScreen()

        composeTestRule.onNodeWithTag(PET_ITEM + "lunaId").performClick()

        assertEquals("lunaId", selectedPetId)
    }

    @Test
    fun whenAddPetButton_isClicked_navigatesToAddPet() {
        setScreen()

        composeTestRule.onNodeWithTag(ADD_PET_BUTTON).performClick()

        assertTrue(navigatedToAddPet)
    }

    @Test
    fun whenNotificationsButton_isClicked_navigatesToNotifications() {
        setScreen()

        composeTestRule.onNodeWithTag(NOTIFICATIONS_BUTTON).performClick()

        assertTrue(navigatedToNotifications)
    }

    @Test
    fun whenSettings_isClicked_navigatesToSettings() {
        setScreen()

        composeTestRule.onNodeWithTag(SETTINGS_TAB).performClick()

        assertTrue(navigatedToSettings)
    }

    private fun setScreen() {
        composeTestRule.setContent {
            PetPalTheme {
                HomeScreen(
                    navigateToSettings = { navigatedToSettings = true },
                    navigateToAddPet = { navigatedToAddPet = true },
                    navigateToPet = { selectedPetId = it },
                    navigateToNotifications = { navigatedToNotifications = true },
                    viewModel = viewModel
                )
            }
        }
    }

    private fun grantNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.uiAutomation.grantRuntimePermission(
            instrumentation.targetContext.packageName,
            Manifest.permission.POST_NOTIFICATIONS
        )
    }
}
