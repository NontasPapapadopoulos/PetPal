package nondas.pap.petpal.ui.composable

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag


@Composable
fun LoadingBox() {
    Box (
        modifier = Modifier.fillMaxSize().testTag(ComposableConstants.LOADING_BOX),
        contentAlignment = Alignment.Center
    ) {

        CircularProgressIndicator()
    }
}