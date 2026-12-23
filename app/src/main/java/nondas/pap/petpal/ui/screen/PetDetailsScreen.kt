package nondas.pap.petpal.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.collectLatest
import nondas.pap.petpal.ui.composable.BackButton
import nondas.pap.petpal.R
import nondas.pap.petpal.domain.model.Medicine
import nondas.pap.petpal.domain.model.Pet
import nondas.pap.petpal.domain.model.enums.MedicineType
import nondas.pap.petpal.domain.model.enums.Repeat
import nondas.pap.petpal.domain.model.enums.Sex
import nondas.pap.petpal.domain.model.enums.Specie
import nondas.pap.petpal.presentation.PetState
import nondas.pap.petpal.presentation.PetDetailsViewModel
import nondas.pap.petpal.ui.composable.ChoiceItem
import nondas.pap.petpal.ui.composable.DeleteButton
import nondas.pap.petpal.ui.composable.DeleteDialog
import nondas.pap.petpal.ui.composable.SelectionRow
import nondas.pap.petpal.ui.daysLeft
import nondas.pap.petpal.ui.getAge
import nondas.pap.petpal.ui.getImage
import nondas.pap.petpal.ui.isOverdue
import nondas.pap.petpal.ui.screen.PetDetailsScreenConstants.Companion.ADD_MEDICINE_BUTTON
import nondas.pap.petpal.ui.screen.PetDetailsScreenConstants.Companion.EDIT_PET_BUTTON
import nondas.pap.petpal.ui.screen.PetDetailsScreenConstants.Companion.MEDICINE_CHECKBOX
import nondas.pap.petpal.ui.screen.PetDetailsScreenConstants.Companion.MEDICINE_ITEM
import nondas.pap.petpal.ui.theme.PetPalShapes
import nondas.pap.petpal.ui.theme.PetPalTheme


@Composable
fun PetDetailsScreen(
    navigateBack: () -> Unit,
    navigateToMedicine: (String, String) -> Unit,
    navigateToEditPet: (String) -> Unit,
    petId: String,
    viewModel: PetDetailsViewModel = hiltViewModel<PetDetailsViewModel, PetDetailsViewModel.Factory> (
        key = petId,
        creationCallback = { factory -> factory.create(petId = petId) }
    )
) {

    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.navigationFlow.collectLatest {
            navigateBack()
        }
    }

    val snackBarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messageFlow.collectLatest { message ->
            snackBarHostState.showSnackbar(message)
        }
    }

    PetContent(
        content = state,
        onBackClicked = navigateBack,
        onEditClicked = navigateToEditPet,
        onAddMedicineClicked = {
            petId -> navigateToMedicine(petId, "")
        },
        onMedicineClicked = { petId, medicineId -> navigateToMedicine(petId, medicineId) },
        onDeleteClicked = { viewModel.deletePet() },
        onCheckedChange = { viewModel.updateMedicine(it) },
        snackBarHost = { SnackbarHost(snackBarHostState) },
    )

}


@Composable
private fun PetContent(
    content: PetState,
    onBackClicked: () -> Unit,
    onEditClicked: (String) -> Unit,
    onAddMedicineClicked: (String) -> Unit,
    onMedicineClicked: (String, String) -> Unit,
    onDeleteClicked: () -> Unit,
    onCheckedChange: (Medicine) -> Unit,
    snackBarHost: @Composable () -> Unit
) {
    Scaffold(
        snackbarHost = {
            snackBarHost()
        },
        floatingActionButton = {
            Button(
                onClick = { onAddMedicineClicked(content.pet.id) },
                colors = ButtonDefaults.buttonColors().copy(
                    containerColor = MaterialTheme.colorScheme.secondary
                ),
                modifier = Modifier
                    .testTag(ADD_MEDICINE_BUTTON)
                    .height(height = 56.dp),
                shape = PetPalShapes.large
            ) {

                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondary

                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = stringResource(R.string.add_medicine),
                    color = MaterialTheme.colorScheme.onSecondary
                )
            }
        },
    ) {

        var selectedTab by remember { mutableStateOf(MedicineTab.Upcoming) }
        var selectedMedicine by remember { mutableStateOf(MedicineChoice.All) }
        var showDeleteMedicineDialog by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier.padding(it)
                .padding(top = 24.dp)

        ) {

            Column(
                modifier = Modifier.padding(
                    horizontal = 24.dp
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BackButton { onBackClicked() }

                    Row {
                        Button(
                            onClick = { onEditClicked(content.pet.id) },
                            colors = ButtonDefaults.buttonColors().copy(
                                containerColor = MaterialTheme.colorScheme.outlineVariant
                            ),
                            shape = PetPalShapes.medium,
                            modifier = Modifier
                                .testTag(EDIT_PET_BUTTON)
                                .height(48.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.edit_pet),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        DeleteButton(
                            onClick = { showDeleteMedicineDialog = true }
                        )
                    }

                }

                PetDetails(
                    name = content.pet.name,
                    sex = content.pet.sex.name,
                    breed = content.pet.breed,
                    birthdate = content.pet.birthday,
                    weight = content.pet.weight,
                    chipNumber = content.pet.microchipNumber
                )
            }


            SelectionRow(
                firstOption = MedicineTab.Upcoming,
                secondOption = MedicineTab.History,
                modifier = Modifier.padding(horizontal = 24.dp),
                selected = selectedTab,
                onFirstSelected = { selectedTab = MedicineTab.Upcoming},
                onSecondSelected = { selectedTab = MedicineTab.History }
            )

            Spacer(modifier = Modifier.height(24.dp))

            HorizontalDivider(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.22f),
                thickness = 2.dp
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = MaterialTheme.colorScheme.surfaceVariant)
                    .padding(start = 24.dp, end = 24.dp, top = 24.dp )
            ) {

                FlowRow {
                    MedicineChoice.entries.forEach {
                        ChoiceItem(
                            choice = it,
                            selectedChoice = selectedMedicine,
                            onClick = { selectedMedicine = it }

                        )
                    }
                }

                content.medicines
                    .filter {
                        if (selectedTab == MedicineTab.Upcoming) !it.done
                        else it.done
                    }
                    .forEach {
                    if (selectedMedicine.name == it.type.name ||
                        selectedMedicine == MedicineChoice.All) {
                        MedicineItem(
                            id = it.id,
                            imageVector = it.type.getImage(),
                            description = it.name,
                            type = it.type.name,
                            date = it.date,
                            frequency = it.repeat.name,
                            isDone = it.done,
                            onClick = { onMedicineClicked(content.pet.id, it.id) },
                            onCheckedChange = { onCheckedChange(it) }
                        )
                    }
                }

            }

            if (showDeleteMedicineDialog) {
                DeleteDialog(
                    title = stringResource(R.string.delete_pet),
                    text = stringResource(R.string.delete_pet_approval, content.pet.name),
                    onDismiss = { showDeleteMedicineDialog = false },
                    onConfirm = {
                        showDeleteMedicineDialog = false
                        onDeleteClicked()
                    }
                )
            }

        }
    }
}


@Composable
private fun PetDetails(
    name: String,
    sex: String,
    breed: String,
    birthdate: String,
    weight: String,
    chipNumber: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 24.dp, horizontal = 8.dp)
    ) {

        if (name.isNotEmpty())
            Text(
                text = name[0].toString()
            )

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = name
            )

            Text(
                text = "$breed · $sex · ${birthdate.getAge()} y"
            )

            val text = if (chipNumber.isNotEmpty()) "$weight kg · Chip [$chipNumber]"
            else "$weight kg"

            Text(
                text = text
            )
        }


    }
}

enum class MedicineChoice {
    All,
    Vaccine,
    Pill,
    Treatment,
    Other
}


@Composable
private fun MedicineItem(
    id: String,
    imageVector: ImageVector? = null,
    painter: Painter? = null,
    description: String,
    type: String,
    date: String,
    frequency: String,
    isDone: Boolean,
    onClick: () -> Unit,
    onCheckedChange: () -> Unit,

) {

    val colors = listOf(
        MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer,
        MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    )

    val color = remember { colors.random() }

    Card(
        modifier = Modifier.fillMaxWidth()
            .testTag(MEDICINE_ITEM + id)
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        shape = PetPalShapes.large,
        colors = CardDefaults.cardColors().copy(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
        )
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 16.dp, start = 16.dp, end = 16.dp)
        ) {
            Box(
                modifier = Modifier.size(50.dp)
                    .background(
                        color = color.first,
                        shape = PetPalShapes.large
                    ),
                contentAlignment = Alignment.Center,
            ) {

                imageVector?.let {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        tint = color.second,
                    )
                }

                painter?.let {
                    Icon(
                        painter = it,
                        contentDescription = null,
                        tint = color.second,
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                if (description.isNotEmpty()) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Text(
                    text ="$type\n$date\n$frequency",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            val backgroundColor = if (date.isOverdue()) MaterialTheme.colorScheme.errorContainer
            else MaterialTheme.colorScheme.primaryContainer
            val textColor = if (date.isOverdue()) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.primary

            if (!isDone) {
                Text(
                    text = date.daysLeft(),
                    color = textColor,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier
                        .background(
                            color = backgroundColor,
                            shape = PetPalShapes.extraSmall
                        )
                        .padding(vertical = 8.dp, horizontal = 12.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = stringResource(R.string.is_done, type),
                style = MaterialTheme.typography.labelSmall,
            )

            Spacer(modifier = Modifier.width(2.dp))

            Checkbox(
                checked = isDone,
                onCheckedChange = { onCheckedChange() },
                modifier = Modifier.testTag(MEDICINE_CHECKBOX + id)
            )
        }

    }
}

enum class MedicineTab {
    Upcoming,
    History
}


@Preview
@Composable
private fun PetContentContent() {
    PetPalTheme {
        PetContent(
            content = PetState(
                pet = Pet(
                    name = "Luna",
                    breed = "Golden Retriever",
                    birthday = "14/05/2020",
                    sex = Sex.Male,
                    specie = Specie.Dog,
                    weight = "28.5"
                ),
                medicines = listOf(
                    Medicine(
                        id = "med_1",
                        ownerId = "owner_1",
                        petId = "pet_1",
                        name = "Rabies Vaccine",
                        type = MedicineType.Vaccine,
                        date = "13/03/2023",
                        notes = "Annual booster",
                        repeat = Repeat.Once,
                        dose = "1 ml",
                        done = false
                    ),
                    Medicine(
                        id = "med_2",
                        ownerId = "owner_1",
                        petId = "pet_1",
                        name = "Flea Treatment",
                        type = MedicineType.Vaccine,
                        date = "15/12/2026",
                        notes = "Apply on the back of the neck",
                        repeat = Repeat.Once,
                        dose = "0.5 ml",
                        done = true
                    )
                ),
            ),
            onBackClicked = {},
            onEditClicked = {},
            onMedicineClicked = { _, _ -> },
            onAddMedicineClicked = {},
            onDeleteClicked = {},
            snackBarHost = {},
            onCheckedChange = {}
        )
    }
}


class PetDetailsScreenConstants private constructor() {
    companion object {
        const val ADD_MEDICINE_BUTTON = "add_medicine_button"
        const val EDIT_PET_BUTTON = "edit_pet_button"
        const val MEDICINE_ITEM = "medicine_item"
        const val MEDICINE_CHECKBOX = "medicine_checkbox"
    }
}
