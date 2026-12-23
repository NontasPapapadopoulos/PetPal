package nondas.pap.petpal.ui.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import nondas.pap.petpal.R
import nondas.pap.petpal.domain.model.Medicine
import nondas.pap.petpal.domain.model.Pet
import nondas.pap.petpal.domain.model.enums.MedicineType
import nondas.pap.petpal.presentation.PetDetailsViewModel
import nondas.pap.petpal.presentation.PetState
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.BACK_BUTTON
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.CHOICE_ITEM
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.DELETE_BUTTON
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.DELETE_DIALOG
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.DIALOG_CANCEL_BUTTON
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.DIALOG_CONFIRM_BUTTON
import nondas.pap.petpal.ui.composable.ComposableConstants.Companion.SELECTION_ITEM
import nondas.pap.petpal.ui.screen.PetDetailsScreenConstants.Companion.ADD_MEDICINE_BUTTON
import nondas.pap.petpal.ui.screen.PetDetailsScreenConstants.Companion.EDIT_PET_BUTTON
import nondas.pap.petpal.ui.screen.PetDetailsScreenConstants.Companion.MEDICINE_CHECKBOX
import nondas.pap.petpal.ui.screen.PetDetailsScreenConstants.Companion.MEDICINE_ITEM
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
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@RunWith(AndroidJUnit4::class)
class PetDetailsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val mockitoRule: MockitoRule = MockitoJUnit.rule()

    @Mock
    private lateinit var viewModel: PetDetailsViewModel

    private val navigationFlow = eventFlow<Unit>()

    private val messageFlow = eventFlow<String>()

    private var navigatedBack = false

    private var editedPetId = ""

    private var selectedMedicine: Pair<String, String>? = null

    private val vaccine = Medicine(
        id = "vaccineId",
        petId = "petId",
        name = "Rabies",
        type = MedicineType.Vaccine,
        date = "10/01/2099"
    )

    private val pill = Medicine(
        id = "pillId",
        petId = "petId",
        name = "Antibiotic",
        type = MedicineType.Pill,
        date = "10/01/2099"
    )

    @Before
    fun setUp() {
        whenever(viewModel.navigationFlow).thenReturn(navigationFlow)
        whenever(viewModel.messageFlow).thenReturn(messageFlow)
    }

    @Test
    fun whenStateIsLoaded_petIsShown() {
        setScreen()

        composeTestRule.onNodeWithText("Rex").assertIsDisplayed()
    }

    @Test
    fun whenTabIsChanged_doneMedicinesAreShown() {
        setScreen(vaccine, pill.copy(done = true))
        composeTestRule.onNodeWithTag(MEDICINE_ITEM + vaccine.id).assertIsDisplayed()
        composeTestRule.onNodeWithTag(MEDICINE_ITEM + pill.id).assertDoesNotExist()

        composeTestRule.onNodeWithTag(SELECTION_ITEM + MedicineTab.History.name).performClick()

        composeTestRule.onNodeWithTag(MEDICINE_ITEM + pill.id).assertIsDisplayed()
        composeTestRule.onNodeWithTag(MEDICINE_ITEM + vaccine.id).assertDoesNotExist()
    }

    @Test
    fun whenMedicineTypeIsSelected_otherTypesAreHidden() {
        setScreen(vaccine, pill)

        composeTestRule.onNodeWithTag(CHOICE_ITEM + MedicineChoice.Pill.name).performClick()

        composeTestRule.onNodeWithTag(MEDICINE_ITEM + pill.id).assertIsDisplayed()
        composeTestRule.onNodeWithTag(MEDICINE_ITEM + vaccine.id).assertDoesNotExist()
    }

    @Test
    fun whenMedicine_isClicked_navigatesToMedicine() {
        setScreen(vaccine)

        composeTestRule.onNodeWithTag(MEDICINE_ITEM + vaccine.id).performClick()

        assertEquals("petId" to "vaccineId", selectedMedicine)
    }

    @Test
    fun whenAddMedicineButton_isClicked_navigatesToNewMedicine() {
        setScreen()

        composeTestRule.onNodeWithTag(ADD_MEDICINE_BUTTON).performClick()

        assertEquals("petId" to "", selectedMedicine)
    }

    @Test
    fun whenMedicineCheckbox_isClicked_updateMedicineIsExecuted() {
        setScreen(vaccine)

        composeTestRule.onNodeWithTag(MEDICINE_CHECKBOX + vaccine.id).performClick()

        verify(viewModel).updateMedicine(vaccine)
    }

    @Test
    fun whenEditButton_isClicked_navigatesToEditPet() {
        setScreen()

        composeTestRule.onNodeWithTag(EDIT_PET_BUTTON).performClick()

        assertEquals("petId", editedPetId)
    }

    @Test
    fun whenDeleteButton_isClicked_deleteDialogIsShown() {
        setScreen()
        composeTestRule.onNodeWithTag(DELETE_DIALOG).assertDoesNotExist()

        composeTestRule.onNodeWithTag(DELETE_BUTTON).performClick()

        composeTestRule.onNodeWithTag(DELETE_DIALOG).assertIsDisplayed()
        composeTestRule.onNodeWithText(getString(R.string.delete_pet_approval, "Rex")).assertIsDisplayed()
        verify(viewModel, never()).deletePet()
    }

    @Test
    fun whenDeleteDialog_isConfirmed_deletePetIsExecuted() {
        setScreen()

        composeTestRule.onNodeWithTag(DELETE_BUTTON).performClick()
        composeTestRule.onNodeWithTag(DIALOG_CONFIRM_BUTTON).performClick()

        verify(viewModel).deletePet()
        composeTestRule.onNodeWithTag(DELETE_DIALOG).assertDoesNotExist()
    }

    @Test
    fun whenDeleteDialog_isCancelled_petIsNotDeleted() {
        setScreen()

        composeTestRule.onNodeWithTag(DELETE_BUTTON).performClick()
        composeTestRule.onNodeWithTag(DIALOG_CANCEL_BUTTON).performClick()

        composeTestRule.onNodeWithTag(DELETE_DIALOG).assertDoesNotExist()
        verify(viewModel, never()).deletePet()
    }

    @Test
    fun whenBackButton_isClicked_navigatesBack() {
        setScreen()

        composeTestRule.onNodeWithTag(BACK_BUTTON).performClick()

        assertTrue(navigatedBack)
    }

    @Test
    fun whenPetIsDeleted_navigatesBack() {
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

    private fun setScreen(vararg medicines: Medicine) {
        whenever(viewModel.state).thenReturn(
            MutableStateFlow(PetState(Pet(id = "petId", name = "Rex"), medicines.toList()))
        )

        composeTestRule.setContent {
            PetPalTheme {
                PetDetailsScreen(
                    navigateBack = { navigatedBack = true },
                    navigateToMedicine = { petId, medicineId -> selectedMedicine = petId to medicineId },
                    navigateToEditPet = { editedPetId = it },
                    petId = "petId",
                    viewModel = viewModel
                )
            }
        }
    }
}
