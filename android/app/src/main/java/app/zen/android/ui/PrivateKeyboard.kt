package app.zen.android.ui

import android.view.inputmethod.EditorInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.PlatformTextInputInterceptor
import androidx.compose.ui.platform.PlatformTextInputMethodRequest

/**
 * Asks the keyboard for its own private mode (Gboard's incognito) in the app's fields while [on].
 * Gecko already does the same for the fields of a private page.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun PrivateKeyboard(on: Boolean, content: @Composable () -> Unit) {
    val interceptor = remember(on) {
        PlatformTextInputInterceptor { request, next ->
            val asked = if (!on) {
                request
            } else {
                PlatformTextInputMethodRequest { info ->
                    request.createInputConnection(info).also { info.imeOptions = info.imeOptions or EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING }
                }
            }
            next.startInputMethod(asked)
        }
    }
    InterceptPlatformTextInput(interceptor, content)
}
