package app.shilex.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import app.shilex.android.Branding
import app.shilex.android.local.LocalTurn

/**
 * Home's "Type to JARVIS": typed words take the same path as speech: phone commands run on the
 * phone (offline too, several in one line), everything else goes to Gemini. The reply is spoken.
 */
@Composable
fun TypeField(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    var text by rememberSaveable { mutableStateOf("") }
    val send = {
        val typed = text.trim()
        if (typed.isNotEmpty()) {
            LocalTurn.get(context).typed(typed)
            text = ""
            focus.clearFocus()
        }
    }
    OutlinedTextField(
        value = text,
        onValueChange = { text = it },
        placeholder = {
            Text(
                "Message ${Branding.ASSISTANT_NAME}…",
                style = MaterialTheme.typography.bodyMedium,
                color = JarvisColors.TextSecondary,
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(26.dp),
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = JarvisColors.TextPrimary),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = JarvisColors.CardSurface.copy(alpha = 0.92f),
            unfocusedContainerColor = JarvisColors.CardSurface.copy(alpha = 0.78f),
            focusedBorderColor = JarvisColors.Cyan.copy(alpha = 0.75f),
            unfocusedBorderColor = JarvisColors.BorderSubtle,
            cursorColor = JarvisColors.Cyan,
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
        keyboardActions = KeyboardActions(onSend = { send() }),
        trailingIcon = {
            if (text.isNotBlank()) {
                IconButton(
                    onClick = send,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(JarvisColors.Cyan.copy(alpha = 0.16f)),
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = JarvisColors.Cyan,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        },
        modifier = modifier,
    )
}
