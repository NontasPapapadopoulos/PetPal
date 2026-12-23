package nondas.pap.petpal.ui.screen

import androidx.annotation.StringRes
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.MutableSharedFlow

fun getString(@StringRes id: Int, vararg args: Any): String =
    InstrumentationRegistry.getInstrumentation().targetContext.getString(id, *args)

fun <T> eventFlow() = MutableSharedFlow<T>(extraBufferCapacity = 1)
