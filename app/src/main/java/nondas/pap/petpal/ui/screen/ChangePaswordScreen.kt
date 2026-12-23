package nondas.pap.petpal.ui.screen

import androidx.compose.foundation.border
import nondas.pap.petpal.R
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Circle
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.collectLatest
import nondas.pap.petpal.presentation.ChangePasswordState
import nondas.pap.petpal.presentation.ChangePasswordViewmodel
import nondas.pap.petpal.ui.composable.BackButton
import nondas.pap.petpal.ui.composable.Field
import nondas.pap.petpal.ui.composable.FieldLabel
import nondas.pap.petpal.ui.composable.LoadingBox
import nondas.pap.petpal.ui.composable.PrimaryButton
import nondas.pap.petpal.ui.screen.ChangePasswordScreenConstants.Companion.CONFIRM_PASSWORD_TEXT_FIELD
import nondas.pap.petpal.ui.screen.ChangePasswordScreenConstants.Companion.CURRENT_PASSWORD_TEXT_FIELD
import nondas.pap.petpal.ui.screen.ChangePasswordScreenConstants.Companion.NEW_PASSWORD_TEXT_FIELD
import nondas.pap.petpal.ui.screen.ChangePasswordScreenConstants.Companion.UPDATE_PASSWORD_BUTTON
import nondas.pap.petpal.ui.theme.PetPalShapes
import nondas.pap.petpal.ui.theme.PetPalTheme


@Composable
fun ChangePasswordScreen(
    navigateBack: () -> Unit,
    viewModel: ChangePasswordViewmodel = hiltViewModel()
) {

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val snackBarHostState = remember { SnackbarHostState() }


    LaunchedEffect(Unit) {
        viewModel.messageFlow.collect { message ->
            snackBarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.navigationFlow.collectLatest {
            navigateBack()
        }
    }


    ChangePasswordScreenContent(
        content = state,
        navigateBack = navigateBack,
        onUpdatePasswordClicked = { currentPassword, newPassword, confirmPassword ->
            viewModel.onPasswordChanged(currentPassword, newPassword, confirmPassword )
        },
        snackBarHost = { SnackbarHost(snackBarHostState) }
    )


}



@Composable
private fun ChangePasswordScreenContent(
    content: ChangePasswordState,
    navigateBack: () -> Unit,
    onUpdatePasswordClicked: (String, String, String) -> Unit,
    snackBarHost: @Composable () -> Unit

) {

    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    Scaffold(
        snackbarHost = {
            snackBarHost()
        }
    ) {
        Column(
            modifier = Modifier
                .padding(it)
                .fillMaxSize()
                .padding(24.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                BackButton(onClick = navigateBack)

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = stringResource(R.string.change_password),
                    style = MaterialTheme.typography.headlineMedium
                )

            }

            Spacer(modifier = Modifier.height(24.dp))


            Text(
                text = stringResource(R.string.change_password_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))


            FieldLabel(
                text = stringResource(R.string.current_password),
            )


            Field(
                value = currentPassword,
                onValueChange = { currentPassword = it },
                modifier = Modifier.fillMaxWidth().testTag(CURRENT_PASSWORD_TEXT_FIELD),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                visualTransformation = PasswordVisualTransformation(),
                placeholder = stringResource(R.string.current_password)
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 16.dp)
            )


            FieldLabel(
                text = stringResource(R.string.new_password),
            )


            Field(
                value = newPassword,
                onValueChange = { newPassword = it },
                modifier = Modifier.fillMaxWidth().testTag(NEW_PASSWORD_TEXT_FIELD),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                visualTransformation = PasswordVisualTransformation(),
                placeholder = stringResource(R.string.at_least_eight)
            )

            Spacer(modifier = Modifier.height(16.dp))


            FieldLabel(
                text = stringResource(R.string.confirm_new_password),
            )

            Spacer(modifier = Modifier.height(4.dp))



            Field(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                modifier = Modifier.fillMaxWidth().testTag(CONFIRM_PASSWORD_TEXT_FIELD),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                visualTransformation = PasswordVisualTransformation(),
                placeholder = stringResource(R.string.repeat_password)
            )


            Spacer(modifier = Modifier.height(24.dp))


            var lengthRule by remember(newPassword) {
                mutableStateOf(newPassword.length >= 8)
            }

            var digitRule by remember(newPassword) {
                mutableStateOf(newPassword.any { it.isDigit() })
            }

            var differentRule by remember(newPassword, currentPassword) {
                mutableStateOf(newPassword != currentPassword)
            }


            Column (
                modifier = Modifier.fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.2f),
                        shape = PetPalShapes.large

                    )
            ) {
                Text(
                    text = stringResource(R.string.password_needs),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )


                PasswordRule(
                    text = stringResource(R.string.at_least_eight),
                    isSatisfied = lengthRule
                )

                PasswordRule(
                    text = stringResource(R.string.one_number),
                    isSatisfied = digitRule
                )

                PasswordRule(
                    text = stringResource(R.string.different_from_current),
                    isSatisfied = differentRule
                )

            }


            Spacer(modifier = Modifier.weight(1f))


            PrimaryButton(
                onClick = { onUpdatePasswordClicked(currentPassword, newPassword, confirmPassword) },
                enabled = lengthRule && digitRule && differentRule && confirmPassword.length >= 8,
                text = stringResource(R.string.update_password),
                modifier = Modifier.testTag(UPDATE_PASSWORD_BUTTON)
            )

            if (content.isLoading)
                LoadingBox()

        }

    }

}

@Composable
private fun PasswordRule(
    text: String,
    isSatisfied: Boolean
) {

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        val color = if (isSatisfied) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

        Icon(
            imageVector = if (isSatisfied) Icons.Default.Check else Icons.Outlined.Circle,
            tint = color,
            contentDescription = null
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.bodyMedium
        )
    }


}



@Preview
@Composable
private fun ChangePasswordScreenContentPreview() {
    PetPalTheme() {
        ChangePasswordScreenContent(
            content = ChangePasswordState(),
            navigateBack = {},
            onUpdatePasswordClicked = { _, _, _ -> },
            snackBarHost = {}

        )
    }
}


class ChangePasswordScreenConstants private constructor() {
    companion object {
        const val CURRENT_PASSWORD_TEXT_FIELD = "current_password_text_field"
        const val NEW_PASSWORD_TEXT_FIELD = "new_password_text_field"
        const val CONFIRM_PASSWORD_TEXT_FIELD = "confirm_password_text_field"
        const val UPDATE_PASSWORD_BUTTON = "update_password_button"
    }
}
