package nondas.pap.petpal.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.collectLatest
import nondas.pap.petpal.ui.composable.BackButton
import nondas.pap.petpal.R
import nondas.pap.petpal.domain.model.Medicine
import nondas.pap.petpal.domain.model.enums.MedicineType
import nondas.pap.petpal.domain.model.enums.Repeat
import nondas.pap.petpal.presentation.MedicineState
import nondas.pap.petpal.presentation.MedicineViewModel
import nondas.pap.petpal.ui.composable.Badge
import nondas.pap.petpal.ui.composable.ChoiceItem
import nondas.pap.petpal.ui.composable.DatePicker
import nondas.pap.petpal.ui.composable.DeleteButton
import nondas.pap.petpal.ui.composable.DeleteDialog
import nondas.pap.petpal.ui.composable.Field
import nondas.pap.petpal.ui.composable.FieldLabel
import nondas.pap.petpal.ui.composable.PrimaryButton
import nondas.pap.petpal.ui.isValidDecimalInput
import nondas.pap.petpal.ui.screen.MedicineScreenConstants.Companion.DOSE_TEXT_FIELD
import nondas.pap.petpal.ui.screen.MedicineScreenConstants.Companion.MEDICINE_TYPE_ITEM
import nondas.pap.petpal.ui.screen.MedicineScreenConstants.Companion.NAME_TEXT_FIELD
import nondas.pap.petpal.ui.screen.MedicineScreenConstants.Companion.NOTES_TEXT_FIELD
import nondas.pap.petpal.ui.screen.MedicineScreenConstants.Companion.SAVE_BUTTON
import nondas.pap.petpal.ui.screen.MedicineScreenConstants.Companion.START_DATE_FIELD
import nondas.pap.petpal.ui.theme.PetPalShapes
import nondas.pap.petpal.ui.theme.PetPalTheme


@Composable
fun MedicineScreen(
    navigateBack: () -> Unit,
    medicineId: String,
    petId: String,
    viewModel: MedicineViewModel = hiltViewModel<MedicineViewModel, MedicineViewModel.Factory>(
        key = medicineId,
        creationCallback = { factory -> factory.create(petId = petId, medicineId = medicineId) }
    )
) {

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

    val state by viewModel.state.collectAsStateWithLifecycle()

    MedicineContent(
        content = state,
        onBackClicked = navigateBack,
        onDeleteClicked = { viewModel.onDeleteMedicine() },
        onSaveMedicine = { viewModel.onAddMedicine(it) },
        onUpdateMedicine = { viewModel.onUpdateMedicine(it) },
        snackBarHost = { SnackbarHost(snackBarHostState) }
    )

}


@Composable
private fun MedicineContent(
    content: MedicineState,
    onBackClicked: () -> Unit,
    onDeleteClicked: () -> Unit,
    onSaveMedicine: (Medicine) -> Unit,
    onUpdateMedicine: (Medicine) -> Unit,
    snackBarHost: @Composable () -> Unit
) {

    Scaffold (
        snackbarHost = {
            snackBarHost()
        }
    ){
        Column(
            modifier = Modifier.padding(it)
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())

        ) {
            var showDatePicker by remember { mutableStateOf(false) }
            var showDeleteMedicineDialog by remember { mutableStateOf(false) }

            var selectedPetId by remember() { mutableStateOf(content.medicine.petId) }
            var selectedRepeat by remember(content.medicine.repeat) { mutableStateOf(content.medicine.repeat) }
            var medicineType by remember(content.medicine.type) { mutableStateOf(content.medicine.type) }
            var name by remember(content.medicine.name) { mutableStateOf(content.medicine.name) }
            var dose by remember(content.medicine.dose) { mutableStateOf(content.medicine.dose) }
            var date: String by remember((content.medicine.date)) { mutableStateOf(content.medicine.date) }
            var notes by remember(content.medicine.notes) { mutableStateOf(content.medicine.notes) }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,

            ) {
                BackButton { onBackClicked() }

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = stringResource(R.string.add_medicine),
                    style = MaterialTheme.typography.titleLarge
                )

                if (content.medicine.id.isNotEmpty()) {
                    Spacer(modifier = Modifier.weight(1f))
                    DeleteButton(
                        onClick = { showDeleteMedicineDialog = true}
                    )
                }

            }


            Spacer(modifier = Modifier.height(16.dp))


            FieldLabel(text = stringResource(R.string.type))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                MedicineType.entries.forEach {
                    MedicineItem(
                        name = it.name,
                        isSelected = it == medicineType,
                        onClick = { medicineType = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))


            FieldLabel(text = stringResource(R.string.medicine_name))

            Field(
                value = name,
                modifier = Modifier.testTag(NAME_TEXT_FIELD),
                onValueChange = { name = it },
                placeholder = "e.g. Rabies booster"
            )

            Spacer(modifier = Modifier.height(16.dp))


            Row {
                Column(modifier = Modifier.weight(1f)) {
                    FieldLabel(
                        text = stringResource(R.string.dose)
                    )

                    Field(
                        value = dose,
                        modifier = Modifier.testTag(DOSE_TEXT_FIELD),
                        onValueChange = {
                            if (it.isValidDecimalInput())
                                dose = it
                        },
                        placeholder = "e.g. 1 tablet",
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        )
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f)) {
                    FieldLabel(
                        text = stringResource(R.string.start_date)
                    )


                    Box(
                        modifier = Modifier
                            .testTag(START_DATE_FIELD)
                            .clickable(onClick = { showDatePicker = !showDatePicker })
                    ) {
                        Field(
                            value = date,
                            onValueChange = {},
                            placeholder = "DD / MM / YYYY",
                            enabled = false
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))


            FieldLabel(
                text = stringResource(R.string.repeats)
            )

            FlowRow {
                Repeat.entries.forEach {
                    ChoiceItem(
                        choice = it,
                        selectedChoice = selectedRepeat,
                        onClick = { selectedRepeat = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            FieldLabel(
                text = stringResource(R.string.notes)
            )

            Field(
                value = notes,
                onValueChange = { notes = it },
                modifier = Modifier.fillMaxWidth()
                    .testTag(NOTES_TEXT_FIELD)
                    .height(88.dp),
                placeholder =  stringResource(R.string.notes_placeholder)
            )


            Spacer(modifier = Modifier.weight(1f))

            PrimaryButton(
                onClick = {
                    val medicine = Medicine(
                        id = "",
                        ownerId = "",
                        petId = selectedPetId,
                        name = name,
                        type = medicineType,
                        date = date,
                        notes = notes,
                        repeat = selectedRepeat,
                        dose = dose
                    )
                    if (content.medicine.id.isEmpty())
                        onSaveMedicine(medicine)
                    else
                        onUpdateMedicine(medicine.copy(id = content.medicine.id))
                },
                text = stringResource(R.string.save_reminder),
                modifier = Modifier
                    .padding(top = 24.dp)
                    .testTag(SAVE_BUTTON)
            )



            if (showDatePicker) {
                DatePicker(
                    onDismissRequest = { showDatePicker = false },
                    onDateChanged = { date = it }
                )
            }


            if (showDeleteMedicineDialog) {
                DeleteDialog(
                    title = stringResource(R.string.delete_medicine),
                    text = stringResource(R.string.delete_medicine_approval, content.medicine.type),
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
private fun PetItem(
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderWidth = if (isSelected) 2.dp else 1.dp
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
    val backgroundColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest
    val textColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground


    Row(
        modifier = Modifier
            .clickable { onClick() }
            .border(width = borderWidth, color = borderColor, shape = PetPalShapes.medium)
            .background(color = backgroundColor, shape = PetPalShapes.medium)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Badge(
            text = name,
            size = 44
        )



        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = name,
            color = textColor,
            style = MaterialTheme.typography.titleMedium
        )


    }

}


@Composable
private fun MedicineItem(
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderWidth = if (isSelected) 2.dp else 1.dp
    val borderColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
    val backgroundColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest
    val textColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onBackground


    Row(
        modifier = Modifier
            .testTag(MEDICINE_TYPE_ITEM + name)
            .clickable { onClick() }
            .border(width = borderWidth, color = borderColor, shape = PetPalShapes.medium)
            .background(color = backgroundColor, shape = PetPalShapes.medium)
            .padding(horizontal = 12.dp, vertical = 16.dp)
    ) {

        Text(
            text = name,
            color = textColor,
            style = MaterialTheme.typography.titleSmall
        )


    }

}




@Composable
private fun NotificationSettingsContainer() {
    Column(
        modifier = Modifier
            .background(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = PetPalShapes.large,
            )
            .border(
                width = 1.dp,
                shape = PetPalShapes.large,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
            )
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = Icons.Outlined.Notifications,
                tint = MaterialTheme.colorScheme.primary,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = stringResource(R.string.remind_me)
                )

                Text(
                    text = "1 day before · 09:00",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.weight(1f))


            Icon(
                imageVector = Icons.Default.ArrowForwardIos,
                contentDescription = null
            )

        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = Icons.Outlined.AccessTime,
                tint = MaterialTheme.colorScheme.primary,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = stringResource(R.string.on_the_day)
                )

                Text(
                    text = stringResource(R.string.also_notify),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.weight(1f))


            Switch(
                checked = true,
                onCheckedChange = {}
            )
        }

    }
}


@Composable
@Preview
private fun MedicineContentPreview() {
    PetPalTheme {
        MedicineContent(
            onSaveMedicine = {},
            onBackClicked = {},
            onUpdateMedicine = {},
            onDeleteClicked = {},
            content = MedicineState().copy(medicine = MedicineState().medicine.copy(id = "asdsa")),
            snackBarHost = {}
        )
    }
}


class MedicineScreenConstants private constructor() {
    companion object {
        const val NAME_TEXT_FIELD = "name_text_field"
        const val DOSE_TEXT_FIELD = "dose_text_field"
        const val NOTES_TEXT_FIELD = "notes_text_field"
        const val START_DATE_FIELD = "start_date_field"
        const val SAVE_BUTTON = "save_button"
        const val MEDICINE_TYPE_ITEM = "medicine_type_item"
    }
}
