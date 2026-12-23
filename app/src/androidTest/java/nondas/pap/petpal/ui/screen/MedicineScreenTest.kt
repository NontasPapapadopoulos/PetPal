package nondas.pap.petpal.ui.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import nondas.pap.petpal.domain.model.Medicine
import nondas.pap.petpal.domain.model.enums.MedicineType
import nondas.pap.petpal.domain.model.enums.Repeat
import nondas.pap.petpal.presentation.MedicineState
import nondas.pap.petpal.presentation.MedicineViewModel
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.BACK_BUTTON
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.CHOICE_ITEM
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.DATE_PICKER
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.DELETE_BUTTON
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.DELETE_DIALOG
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.DIALOG_CANCEL_BUTTON
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.DIALOG_CONFIRM_BUTTON
import nondas.pap.petpal.ui.screen.MedicineScreenConstants.Companion.DOSE_TEXT_FIELD
import nondas.pap.petpal.ui.screen.MedicineScreenConstants.Companion.MEDICINE_TYPE_ITEM
import nondas.pap.petpal.ui.screen.MedicineScreenConstants.Companion.NAME_TEXT_FIELD
import nondas.pap.petpal.ui.screen.MedicineScreenConstants.Companion.NOTES_TEXT_FIELD
import nondas.pap.petpal.ui.screen.MedicineScreenConstants.Companion.SAVE_BUTTON
import nondas.pap.petpal.ui.screen.MedicineScreenConstants.Companion.START_DATE_FIELD
import nondas.pap.petpal.ui.theme.PetPalTheme
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnit
import org.mockito.junit.MockitoRule
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@RunWith(AndroidJUnit4::class)
class MedicineScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val mockitoRule: MockitoRule = MockitoJUnit.rule()

    @Mock
    private lateinit var viewModel: MedicineViewModel

    private val navigationFlow = eventFlow<Unit>()

    private val messageFlow = eventFlow<String>()

    private var navigatedBack = false

    private val medicine = Medicine(
        id = "medicineId",
        petId = "petId",
        name = "Rabies",
        type = MedicineType.Vaccine,
        date = "10/01/2099",
        notes = "Annual",
        dose = "1"
    )

    @Before
    fun setUp() {
        whenever(viewModel.navigationFlow).thenReturn(navigationFlow)
        whenever(viewModel.messageFlow).thenReturn(messageFlow)
    }

    @Test
    fun whenSaveButton_isClicked_onAddMedicineIsExecuted() {
        setScreen()

        composeTestRule.onNodeWithTag(MEDICINE_TYPE_ITEM + MedicineType.Pill.name).performClick()
        composeTestRule.onNodeWithTag(NAME_TEXT_FIELD).performTextInput("Antibiotic")
        composeTestRule.onNodeWithTag(DOSE_TEXT_FIELD).performScrollTo().performTextInput("2")
        composeTestRule.onNodeWithTag(CHOICE_ITEM + Repeat.Daily.name).performScrollTo().performClick()
        composeTestRule.onNodeWithTag(NOTES_TEXT_FIELD).performScrollTo().performTextInput("After food")
        composeTestRule.onNodeWithTag(SAVE_BUTTON).performScrollTo().performClick()

        verify(viewModel).onAddMedicine(
            Medicine(
                name = "Antibiotic",
                type = MedicineType.Pill,
                dose = "2",
                repeat = Repeat.Daily,
                notes = "After food"
            )
        )
    }

    @Test
    fun whenSaveButton_isClicked_onExistingMedicine_onUpdateMedicineIsExecuted() {
        setScreen(medicine)

        composeTestRule.onNodeWithTag(NAME_TEXT_FIELD).performTextReplacement("Booster")
        composeTestRule.onNodeWithTag(SAVE_BUTTON).performScrollTo().performClick()

        verify(viewModel).onUpdateMedicine(medicine.copy(name = "Booster"))
    }

    @Test
    fun whenStartDate_isClicked_datePickerIsShown() {
        setScreen()
        composeTestRule.onNodeWithTag(DATE_PICKER).assertDoesNotExist()

        composeTestRule.onNodeWithTag(START_DATE_FIELD).performScrollTo().performClick()

        composeTestRule.onNodeWithTag(DATE_PICKER).assertIsDisplayed()
    }

    @Test
    fun whenMedicineIsNew_deleteButtonIsNotShown() {
        setScreen()

        composeTestRule.onNodeWithTag(DELETE_BUTTON).assertDoesNotExist()
    }

    @Test
    fun whenDeleteButton_isClicked_deleteDialogIsShown() {
        setScreen(medicine)
        composeTestRule.onNodeWithTag(DELETE_DIALOG).assertDoesNotExist()

        composeTestRule.onNodeWithTag(DELETE_BUTTON).performClick()

        composeTestRule.onNodeWithTag(DELETE_DIALOG).assertIsDisplayed()
        verify(viewModel, never()).onDeleteMedicine()
    }

    @Test
    fun whenDeleteDialog_isConfirmed_onDeleteMedicineIsExecuted() {
        setScreen(medicine)

        composeTestRule.onNodeWithTag(DELETE_BUTTON).performClick()
        composeTestRule.onNodeWithTag(DIALOG_CONFIRM_BUTTON).performClick()

        verify(viewModel).onDeleteMedicine()
        composeTestRule.onNodeWithTag(DELETE_DIALOG).assertDoesNotExist()
    }

    @Test
    fun whenDeleteDialog_isCancelled_medicineIsNotDeleted() {
        setScreen(medicine)

        composeTestRule.onNodeWithTag(DELETE_BUTTON).performClick()
        composeTestRule.onNodeWithTag(DIALOG_CANCEL_BUTTON).performClick()

        composeTestRule.onNodeWithTag(DELETE_DIALOG).assertDoesNotExist()
        verify(viewModel, never()).onDeleteMedicine()
    }

    @Test
    fun whenBackButton_isClicked_navigatesBack() {
        setScreen()

        composeTestRule.onNodeWithTag(BACK_BUTTON).performClick()

        assertTrue(navigatedBack)
    }

    @Test
    fun whenMedicineIsSaved_navigatesBack() {
        setScreen()

        navigationFlow.tryEmit(Unit)
        composeTestRule.waitForIdle()

        assertTrue(navigatedBack)
    }

    @Test
    fun whenMessageIsReceived_snackbarIsShown() {
        setScreen()

        messageFlow.tryEmit("Message")

        composeTestRule.onNodeWithText("Message").assertIsDisplayed()
    }

    private fun setScreen(medicine: Medicine = Medicine()) {
        whenever(viewModel.state).thenReturn(MutableStateFlow(MedicineState(medicine = medicine)))

        composeTestRule.setContent {
            PetPalTheme {
                MedicineScreen(
                    navigateBack = { navigatedBack = true },
                    medicineId = "medicineId",
                    petId = "petId",
                    viewModel = viewModel
                )
            }
        }
    }
}
