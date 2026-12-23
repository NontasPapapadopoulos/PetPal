package nondas.pap.petpal.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.collectLatest
import nondas.pap.petpal.ui.composable.BackButton
import nondas.pap.petpal.R
import nondas.pap.petpal.domain.model.Pet
import nondas.pap.petpal.domain.model.enums.Sex
import nondas.pap.petpal.domain.model.enums.Specie
import nondas.pap.petpal.presentation.PetViewModel
import nondas.pap.petpal.ui.composable.DatePicker
import nondas.pap.petpal.ui.composable.Field
import nondas.pap.petpal.ui.composable.FieldLabel
import nondas.pap.petpal.ui.composable.PrimaryButton
import nondas.pap.petpal.ui.composable.SelectionRow
import nondas.pap.petpal.ui.isValidDecimalInput
import nondas.pap.petpal.ui.screen.PetScreenConstants.Companion.BIRTH_DATE_FIELD
import nondas.pap.petpal.ui.screen.PetScreenConstants.Companion.BREED_TEXT_FIELD
import nondas.pap.petpal.ui.screen.PetScreenConstants.Companion.MICROCHIP_TEXT_FIELD
import nondas.pap.petpal.ui.screen.PetScreenConstants.Companion.NAME_TEXT_FIELD
import nondas.pap.petpal.ui.screen.PetScreenConstants.Companion.SAVE_BUTTON
import nondas.pap.petpal.ui.screen.PetScreenConstants.Companion.SPECIE_ITEM
import nondas.pap.petpal.ui.screen.PetScreenConstants.Companion.WEIGHT_TEXT_FIELD
import nondas.pap.petpal.ui.theme.PetPalShapes
import nondas.pap.petpal.ui.theme.PetPalTheme

@Composable
fun PetScreen(
    navigateBack: () -> Unit,
    petId: String,
    viewModel: PetViewModel = hiltViewModel<PetViewModel, PetViewModel.Factory>(
        key = petId,
        creationCallback = { factory -> factory.create(id = petId) }
    )
) {

    LaunchedEffect(Unit) {
        viewModel.navigationFlow.collectLatest {
            navigateBack()
        }
    }

    val state by viewModel.state.collectAsStateWithLifecycle()

    PetContent(
        content = state,
        onBackClicked = navigateBack,
        onSavePetClicked = { viewModel.onAddPet(it) },
        onUpdatePetClicked = { viewModel.onUpdate(it) }
    )

}


@Composable
private fun PetContent(
    content: Pet,
    onBackClicked: () -> Unit,
    onSavePetClicked: (Pet) -> Unit,
    onUpdatePetClicked: (Pet) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }


    var name by remember(content.name) { mutableStateOf(content.name) }
    var specie by remember(content.specie) { mutableStateOf(content.specie) }
    var breed by remember(content.breed) { mutableStateOf(content.breed) }
    var birthday by remember(content.birthday) { mutableStateOf(content.birthday) }
    var weight by remember(content.weight) { mutableStateOf(content.weight) }
    var sex by remember(content.sex) { mutableStateOf(content.sex) }
    var microChipNumber by remember(content.microchipNumber) { mutableStateOf(content.microchipNumber) }


    Scaffold {
        Column(
            modifier = Modifier
                .padding(it)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                BackButton(onClick = onBackClicked)

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = stringResource(R.string.add_pet),
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Spacer(modifier = Modifier.height(12.dp))


            IconButton(
                onClick = {},
                modifier = Modifier.size(120.dp)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = PetPalShapes.extraLarge
                    )
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shape = PetPalShapes.extraLarge
                    ),
            ) {
//                AsyncImage(
//                    model = pet.photoUrl,
//                    contentDescription = pet.name
//                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CameraAlt,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = stringResource(R.string.add_photo),
                        color = MaterialTheme.colorScheme.primary,
                    )

                }
            }

            Spacer(modifier = Modifier.height(24.dp))


            FieldLabel(
                text = stringResource(R.string.name)
            )


            Field(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth().testTag(NAME_TEXT_FIELD),
                placeholder = "Roza"
            )

            Spacer(modifier = Modifier.height(12.dp))


            FieldLabel(
                text = stringResource(R.string.species),
            )

            Row {
                SpecieItem(
                    specie = Specie.Dog,
                    selectedSpecie = specie,
                    modifier = Modifier.weight(1f),
                    onClick = { specie = it }
                )

                SpecieItem(
                    specie = Specie.Cat,
                    selectedSpecie = specie,
                    modifier = Modifier.weight(1f),
                    onClick = { specie = it }
                )

                SpecieItem(
                    specie = Specie.Bird,
                    selectedSpecie = specie,
                    modifier = Modifier.weight(1f),
                    onClick = { specie = it }
                )

                SpecieItem(
                    specie = Specie.Other,
                    selectedSpecie = specie,
                    modifier = Modifier.weight(1f),
                    onClick = { specie = it }
                )


            }

            Spacer(modifier = Modifier.height(12.dp))


            FieldLabel(
                text = stringResource(R.string.breed),
            )


            Field(
                value = breed,
                onValueChange = { breed = it },
                modifier = Modifier.fillMaxWidth().testTag(BREED_TEXT_FIELD),
                placeholder = "Frenchton"
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row {

                Column(modifier = Modifier.weight(1f)) {

                    FieldLabel(
                        text = stringResource(R.string.birth_date)
                    )

                    Box(
                        modifier = Modifier
                            .testTag(BIRTH_DATE_FIELD)
                            .clickable(onClick = { showDatePicker = !showDatePicker })
                    ) {
                        Field(
                            value = birthday,
                            onValueChange = {},
                            placeholder = "DD / MM / YYYY",
                            enabled = false,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f)) {
                    FieldLabel(
                        text = stringResource(R.string.weight),
                    )


                    Field(
                        value = weight,
                        modifier = Modifier.testTag(WEIGHT_TEXT_FIELD),
                        onValueChange = {
                            if (it.isValidDecimalInput())
                                weight = it
                        },
                        placeholder = "10",
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                    )
                }

            }

            Spacer(modifier = Modifier.height(12.dp))


            FieldLabel(
                text = "Sex"
            )


            SelectionRow(
                firstOption = Sex.Male,
                secondOption = Sex.Female,
                selected = sex,
                onFirstSelected = { sex = Sex.Male },
                onSecondSelected = { sex = Sex.Female }
            )


            Spacer(modifier = Modifier.height(12.dp))


            FieldLabel(
                text = stringResource(R.string.microchip),
            )


            Field(
                value = microChipNumber,
                modifier = Modifier.testTag(MICROCHIP_TEXT_FIELD),
                onValueChange = { microChipNumber = it },
                placeholder = "15 Digits",
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
            )

            Spacer(modifier = Modifier.height(12.dp))


            Spacer(modifier = Modifier.weight(1f))


            PrimaryButton(
                onClick = {
                    val pet = Pet(
                        id = content.id,
                        ownerId = content.ownerId,
                        name = name,
                        birthday = birthday,
                        sex = sex,
                        specie = specie,
                        breed = breed,
                        microchipNumber = microChipNumber,
                        weight = weight
                    )

                    if (content.id.isEmpty())
                        onSavePetClicked(pet)
                    else
                        onUpdatePetClicked(pet)
                },
                text = if (content.id.isEmpty()) stringResource(R.string.save_pet)
                else stringResource(R.string.update_pet),
                modifier = Modifier.testTag(SAVE_BUTTON)
            )

            if (showDatePicker) {
                DatePicker(
                    onDismissRequest = { showDatePicker = false },
                    onDateChanged = { birthday = it },
                    allowFutureDates = false
                )
            }

        }
    }

}


@Composable
private fun SpecieItem(
    specie: Specie,
    selectedSpecie: Specie,
    modifier: Modifier = Modifier,
    onClick: (Specie) -> Unit
) {

    val isSelected = specie == selectedSpecie

    val textColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
    val backgroundColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest
    Text(
        text = specie.name,
        color = textColor,
        textAlign = TextAlign.Center,
        modifier = modifier
            .testTag(SPECIE_ITEM + specie.name)
            .clickable { onClick(specie) }
            .padding(horizontal = 4.dp)
            .background(
                color = backgroundColor,
                shape = PetPalShapes.medium
            )
            .border(
                width = 1.dp,
                color = borderColor,
                shape = PetPalShapes.medium
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)

    )

}

@Composable
@Preview
private fun PetContentPreview() {
    PetPalTheme(darkTheme = false) {
        PetContent(
        content = Pet(
            id = "",
            ownerId = "",
            name = "",
            birthday = "",
            weight = "",
            sex = Sex.Male,
            specie = Specie.Dog,
            breed = "",
            microchipNumber = "",
            photoUrl = ""
        ),
        onSavePetClicked = {},
        onUpdatePetClicked = {},
        onBackClicked = {}
        )
    }
}


class PetScreenConstants private constructor() {
    companion object {
        const val NAME_TEXT_FIELD = "name_text_field"
        const val BREED_TEXT_FIELD = "breed_text_field"
        const val WEIGHT_TEXT_FIELD = "weight_text_field"
        const val MICROCHIP_TEXT_FIELD = "microchip_text_field"
        const val BIRTH_DATE_FIELD = "birth_date_field"
        const val SAVE_BUTTON = "save_button"
        const val SPECIE_ITEM = "specie_item"
    }
}
