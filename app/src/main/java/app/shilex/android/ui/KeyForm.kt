package app.shilex.android.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/** The user's own Gemini key, checked with Google before it's saved. */
@Composable
fun KeyForm(onSave: suspend (String) -> String?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var key by remember { mutableStateOf("") }
    var checking by remember { mutableStateOf(false) }
    var problem by remember { mutableStateOf<String?>(null) }

    HolographicCard(accentColor = JarvisColors.Cyan, borderAlpha = 0.34f) {
        StatusIndicator("Android Keystore Encrypted", JarvisColors.Mint)
        Spacer(Modifier.height(10.dp))
        Text(
            "Keys are made in Google AI Studio. The free tier has usage limits; paid use is billed to your Google account. " +
                "The key is checked with Google, then kept encrypted on this phone.",
            style = MaterialTheme.typography.bodyMedium,
            color = Muted,
        )
        TextButton(onClick = {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(KEY_PAGE)))
        }) { Text("Get a key at Google AI Studio", color = JarvisColors.Cyan) }
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = key,
            onValueChange = { key = it; problem = null },
            label = { Text("Gemini API key") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = JarvisColors.BackgroundSecondary.copy(alpha = 0.85f),
                unfocusedContainerColor = JarvisColors.BackgroundSecondary.copy(alpha = 0.65f),
                focusedBorderColor = JarvisColors.Cyan,
                unfocusedBorderColor = JarvisColors.BorderSubtle,
                focusedLabelColor = JarvisColors.Cyan,
                unfocusedLabelColor = JarvisColors.TextSecondary,
                cursorColor = JarvisColors.Cyan,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        problem?.let {
            Spacer(Modifier.height(10.dp))
            Text(it, color = JarvisColors.Coral, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(16.dp))
        NeonButton(
            text = if (checking) "Checking with Google…" else "Check and save",
            enabled = !checking && key.isNotBlank(),
            onClick = {
                checking = true
                scope.launch {
                    problem = onSave(key)
                    checking = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private const val KEY_PAGE = "https://aistudio.google.com/apikey"
