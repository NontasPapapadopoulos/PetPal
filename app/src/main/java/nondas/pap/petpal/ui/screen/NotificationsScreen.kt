package nondas.pap.petpal.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import nondas.pap.petpal.R
import nondas.pap.petpal.domain.model.Notification
import nondas.pap.petpal.domain.model.enums.MedicineType
import nondas.pap.petpal.presentation.NotificationsViewModel
import nondas.pap.petpal.ui.composable.BackButton
import nondas.pap.petpal.ui.getImage
import nondas.pap.petpal.ui.theme.PetPalShapes
import nondas.pap.petpal.ui.theme.PetPalTheme


@Composable
fun NotificationsScreen(
    navigateBack: () -> Unit,
    viewModel: NotificationsViewModel = hiltViewModel()
) {


    val state by viewModel.state.collectAsStateWithLifecycle()

    NotificationsContent(
        content = state,
        onBackClicked = navigateBack
    )


}



@Composable
private fun NotificationsContent(
    content: List<Notification>,
    onBackClicked: () -> Unit
) {

    Scaffold {
        Column(
            modifier = Modifier.padding(it)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BackButton { onBackClicked() }

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = stringResource(R.string.notification),
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            val groupedNotifications = remember(content) { content.groupBy { it.pet } }

            LazyColumn {
                groupedNotifications.forEach { (pet, notifications) ->
                    item(key = "header_$pet") {
                        Text(
                            text = pet,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                    items(notifications.sortedBy { it.date }) { notification ->
                        NotificationItem(notification)
                    }
                }
            }

        }
    }


}


@Composable
private fun NotificationItem(
    notification: Notification
) {

    val colors = listOf(
        MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer,
        MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    )

    val color = remember { colors.random() }

    Card(
        modifier = Modifier.fillMaxWidth()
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
            modifier = Modifier.padding(16.dp)
        ) {
            Box(
                modifier = Modifier.size(50.dp)
                    .background(
                        color = color.first,
                        shape = PetPalShapes.large
                    ),
                contentAlignment = Alignment.Center,
            ) {

                Icon(
                    imageVector = notification.medicineType.getImage(),
                    contentDescription = null,
                    tint = color.second,
                )

            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text ="${notification.medicineType}\n${notification.date}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

        }

    }

}



@Composable
@Preview
private fun NotificationsContentPreview() {
    PetPalTheme {
        NotificationsContent(
            onBackClicked = {},
            content = listOf(
                Notification(
                    medicineType = MedicineType.Vaccine,
                    pet = "Luna",
                    date = "28/12/2026"
                ),
                Notification(
                    medicineType = MedicineType.Pill,
                    pet = "Luna",
                    date = "22/12/2026"
                ),
                Notification(
                    medicineType = MedicineType.Treatment,
                    pet = "Max",
                    date = "24/12/2026"
                ),
                Notification(
                    medicineType = MedicineType.Other,
                    pet = "Max",
                    date = "30/12/2026"
                ),
                Notification(
                    medicineType = MedicineType.Vaccine,
                    pet = "Bella",
                    date = "05/01/2027"
                ),
                Notification(
                    medicineType = MedicineType.Pill,
                    pet = "Bella",
                    date = "10/01/2027"
                )
            )
        )
    }
}