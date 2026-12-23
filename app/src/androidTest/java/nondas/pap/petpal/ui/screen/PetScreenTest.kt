package nondas.pap.petpal.ui.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import nondas.pap.petpal.domain.model.Pet
import nondas.pap.petpal.domain.model.enums.Sex
import nondas.pap.petpal.domain.model.enums.Specie
import nondas.pap.petpal.presentation.PetViewModel
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.BACK_BUTTON
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.DATE_PICKER
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.SELECTION_ITEM
import nondas.pap.petpal.ui.screen.PetScreenConstants.Companion.BIRTH_DATE_FIELD
import nondas.pap.petpal.ui.screen.PetScreenConstants.Companion.BREED_TEXT_FIELD
import nondas.pap.petpal.ui.screen.PetScreenConstants.Companion.MICROCHIP_TEXT_FIELD
import nondas.pap.petpal.ui.screen.PetScreenConstants.Companion.NAME_TEXT_FIELD
import nondas.pap.petpal.ui.screen.PetScreenConstants.Companion.SAVE_BUTTON
import nondas.pap.petpal.ui.screen.PetScreenConstants.Companion.SPECIE_ITEM
import nondas.pap.petpal.ui.screen.PetScreenConstants.Companion.WEIGHT_TEXT_FIELD
import nondas.pap.petpal.ui.theme.PetPalTheme
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnit
import org.mockito.junit.MockitoRule
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@RunWith(AndroidJUnit4::class)
class PetScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val mockitoRule: MockitoRule = MockitoJUnit.rule()

    @Mock
    private lateinit var viewModel: PetViewModel

    private val navigationFlow = eventFlow<Unit>()

    private var navigatedBack = false

    private val pet = Pet(
        id = "petId",
        ownerId = "ownerId",
        name = "Rex",
        birthday = "10/01/2020",
        weight = "10",
        breed = "Frenchton",
        microchipNumber = "123"
    )

    @Before
    fun setUp() {
        whenever(viewModel.navigationFlow).thenReturn(navigationFlow)
    }

    @Test
    fun whenSaveButton_isClicked_onAddPetIsExecuted() {
        setScreen()

        composeTestRule.onNodeWithTag(NAME_TEXT_FIELD).performTextInput("Luna")
        composeTestRule.onNodeWithTag(BREED_TEXT_FIELD).performTextInput("Siamese")
        composeTestRule.onNodeWithTag(SPECIE_ITEM + Specie.Cat.name).performScrollTo().performClick()
        composeTestRule.onNodeWithTag(WEIGHT_TEXT_FIELD).performScrollTo().performTextInput("4.5")
        composeTestRule.onNodeWithTag(SELECTION_ITEM + Sex.Female.name).performScrollTo().performClick()
        composeTestRule.onNodeWithTag(MICROCHIP_TEXT_FIELD).performScrollTo().performTextInput("123")
        composeTestRule.onNodeWithTag(SAVE_BUTTON).performScrollTo().performClick()

        verify(viewModel).onAddPet(
            Pet(
                name = "Luna",
                breed = "Siamese",
                specie = Specie.Cat,
                weight = "4.5",
                sex = Sex.Female,
                microchipNumber = "123"
            )
        )
    }

    @Test
    fun whenUpdateButton_isClicked_onUpdateIsExecuted() {
        setScreen(pet)

        composeTestRule.onNodeWithTag(NAME_TEXT_FIELD).performTextReplacement("Max")
        composeTestRule.onNodeWithTag(SAVE_BUTTON).performScrollTo().performClick()

        verify(viewModel).onUpdate(pet.copy(name = "Max"))
    }

    @Test
    fun whenWeightIsNotANumber_inputIsIgnored() {
        setScreen()

        composeTestRule.onNodeWithTag(WEIGHT_TEXT_FIELD).performScrollTo().performTextInput("abc")
        composeTestRule.onNodeWithTag(SAVE_BUTTON).performScrollTo().performClick()

        verify(viewModel).onAddPet(Pet())
    }

    @Test
    fun whenBirthDate_isClicked_datePickerIsShown() {
        setScreen()
        composeTestRule.onNodeWithTag(DATE_PICKER).assertDoesNotExist()

        composeTestRule.onNodeWithTag(BIRTH_DATE_FIELD).performScrollTo().performClick()

        composeTestRule.onNodeWithTag(DATE_PICKER).assertIsDisplayed()
    }

    @Test
    fun whenBackButton_isClicked_navigatesBack() {
        setScreen()

        composeTestRule.onNodeWithTag(BACK_BUTTON).performClick()

        assertTrue(navigatedBack)
    }

    @Test
    fun whenPetIsSaved_navigatesBack() {
        setScreen()

        navigationFlow.tryEmit(Unit)
        composeTestRule.waitForIdle()

        assertTrue(navigatedBack)
    }

    private fun setScreen(state: Pet = Pet()) {
        whenever(viewModel.state).thenReturn(MutableStateFlow(state))

        composeTestRule.setContent {
            PetPalTheme {
                PetScreen(
                    navigateBack = { navigatedBack = true },
                    petId = "petId",
                    viewModel = viewModel
                )
            }
        }
    }
}
