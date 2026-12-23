package nondas.pap.petpal.ui.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import nondas.pap.petpal.domain.model.Notification
import nondas.pap.petpal.domain.model.enums.MedicineType
import nondas.pap.petpal.presentation.NotificationsViewModel
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.BACK_BUTTON
import nondas.pap.petpal.ui.theme.PetPalTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnit
import org.mockito.junit.MockitoRule
import org.mockito.kotlin.whenever

@RunWith(AndroidJUnit4::class)
class NotificationsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val mockitoRule: MockitoRule = MockitoJUnit.rule()

    @Mock
    private lateinit var viewModel: NotificationsViewModel

    private var navigatedBack = false

    @Test
    fun whenStateIsLoaded_notificationsAreGroupedByPet() {
        setScreen(
            listOf(
                Notification(MedicineType.Vaccine, "Rex", "10/01/2099"),
                Notification(MedicineType.Treatment, "Luna", "11/01/2099"),
                Notification(MedicineType.Pill, "Rex", "12/01/2099")
            )
        )

        composeTestRule.onNodeWithText("Rex").assertIsDisplayed()
        composeTestRule.onNodeWithText("Luna").assertIsDisplayed()
        composeTestRule.onNodeWithText("Vaccine\n10/01/2099").assertIsDisplayed()
        composeTestRule.onNodeWithText("Treatment\n11/01/2099").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pill\n12/01/2099").assertIsDisplayed()
    }

    @Test
    fun whenBackButton_isClicked_navigatesBack() {
        setScreen()

        composeTestRule.onNodeWithTag(BACK_BUTTON).performClick()

        assertTrue(navigatedBack)
    }

    private fun setScreen(notifications: List<Notification> = emptyList()) {
        whenever(viewModel.state).thenReturn(MutableStateFlow(notifications))

        composeTestRule.setContent {
            PetPalTheme {
                NotificationsScreen(
                    navigateBack = { navigatedBack = true },
                    viewModel = viewModel
                )
            }
        }
    }
}
