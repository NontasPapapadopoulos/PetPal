package nondas.pap.petpal.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import nondas.pap.petpal.R
import nondas.pap.petpal.domain.model.Pet
import nondas.pap.petpal.domain.model.User
import nondas.pap.petpal.domain.model.enums.Sex
import nondas.pap.petpal.domain.model.enums.Specie
import nondas.pap.petpal.presentation.HomeState
import nondas.pap.petpal.presentation.HomeViewModel
import nondas.pap.petpal.ui.Screen
import nondas.pap.petpal.ui.composable.Badge
import nondas.pap.petpal.ui.composable.BottomAppBar
import nondas.pap.petpal.ui.composable.ForwardArrowIcon
import nondas.pap.petpal.ui.getAge
import nondas.pap.petpal.ui.screen.HomeScreenConstants.Companion.ADD_PET_BUTTON
import nondas.pap.petpal.ui.screen.HomeScreenConstants.Companion.NOTIFICATIONS_BUTTON
import nondas.pap.petpal.ui.screen.HomeScreenConstants.Companion.PET_ITEM
import nondas.pap.petpal.ui.theme.PetPalShapes
import nondas.pap.petpal.ui.theme.PetPalTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun HomeScreen(
    navigateToSettings: () -> Unit,
    navigateToAddPet: () -> Unit,
    navigateToPet: (String) -> Unit,
    navigateToNotifications: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {


    val state = viewModel.state.collectAsStateWithLifecycle()

    RequestNotificationPermission()

    HomeContent(
        content = state.value ,
        onSettingsClicked = navigateToSettings,
        onAddPetClicked = navigateToAddPet,
        onPetClicked = navigateToPet,
        onNotificationsClicked = navigateToNotifications
    ) 

}


@Composable
private fun HomeContent(
    content: HomeState,
    onSettingsClicked: () -> Unit,
    onAddPetClicked: () -> Unit,
    onPetClicked: (String) -> Unit,
    onNotificationsClicked: () -> Unit
) {

    Scaffold(
        bottomBar = {
            BottomAppBar(
                screen = Screen.Home,
                onSettingsClicked = onSettingsClicked
            )
        }
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
                .padding(it)
                .padding(24.dp)
//                .verticalScroll(rememberScrollState())
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Column {
                    Text(
                        text = "${SimpleDateFormat("EEEE, dd MMMM", Locale.ENGLISH).format(Date())}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "Hi, ${
                            content.user.fullName.split(" ")[0].replaceFirstChar {
                                if (it.isLowerCase()) 
                                    it.titlecase(Locale.ROOT) 
                                else it.toString()
                            }
                        }",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }

                OutlinedButton(
                    onClick = onNotificationsClicked,
                    modifier = Modifier.testTag(NOTIFICATIONS_BUTTON),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(16.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    )

                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))


            LazyColumn {
                items(content.pets) { pet ->
                    PetItem(
                        name = pet.name,
                        specie = pet.specie,
                        breed = pet.breed,
                        birthdate = pet.birthday,
                        onClick = {
                            onPetClicked(pet.id)
                        },
                        modifier = Modifier.testTag(PET_ITEM + pet.id)
                    ) 
                }
            }


            Spacer(modifier = Modifier.height(16.dp))


            OutlinedButton(
                onClick = onAddPetClicked,
                modifier = Modifier.fillMaxWidth()
                    .testTag(ADD_PET_BUTTON)
                    .height(56.dp),
                shape = PetPalShapes.large,
            ) {

                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = stringResource(R.string.add_pet),
                    color = MaterialTheme.colorScheme.primary
                )
            }

        }

    }




}


@Composable
private fun PetItem(
    name: String,
    specie: Specie,
    breed: String,
    birthdate: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth()
            .padding(vertical = 8.dp),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
        ),
        colors = CardDefaults.cardColors().copy(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        )
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 24.dp, horizontal = 16.dp)
        ) {

            Badge(name)

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "$specie · $breed · ${birthdate.getAge()} y",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            ForwardArrowIcon()
        }

    }
}

fun Color.darken(factor: Float = 0.6f): Color = copy(
    red = red * factor,
    green = green * factor,
    blue = blue * factor
)


@Preview
@Composable
private fun HomeContentPreview() {
    PetPalTheme {
        HomeContent(
            content = HomeState(
                user = User(fullName = "Nondas Papadopoulos", email = ""),
                pets = generatePets(),
            ),
            onSettingsClicked = {},
            onPetClicked = {},
            onAddPetClicked = {},
            onNotificationsClicked = {},
        )
    }
}


@Composable
private fun RequestNotificationPermission() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}



private fun generatePets(): List<Pet> {
    return (1..3).map {
        Pet(
            id = it.toString(),
            ownerId = ((1..100).random()).toString(),
            name = "Happy Pet $it",
            birthday = ((1..12).random()).toString(),
            sex = Sex.Male,
            specie = Specie.Dog,
            breed = "whatever",
            weight = "10",
            microchipNumber = ((1..10000).random()).toString()
        )
    }
}


class HomeScreenConstants private constructor() {
    companion object {
        const val NOTIFICATIONS_BUTTON = "notifications_button"
        const val ADD_PET_BUTTON = "add_pet_button"
        const val PET_ITEM = "pet_item"
    }
}
