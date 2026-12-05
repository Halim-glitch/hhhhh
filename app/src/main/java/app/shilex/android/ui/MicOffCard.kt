package app.shilex.android.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.shilex.android.assistant.VoiceService
import app.shilex.android.data.Settings
import app.shilex.android.wake.WakeEngine
import app.shilex.android.wake.WakePhrase

/**
 * After "Microphone off" nothing of JARVIS records, and voice can't turn it back on. This large
 * button (also reachable with Android's own Voice Access or Switch Access) is the way back.
 */
@Composable
fun MicOffCard() {
    val context = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) {
        tick++
        onPauseOrDispose { }
    }
    val settings = remember(tick) { Settings(context) }
    if (!WakeEngine.available(context) || settings.handsFree || settings.wakeWord) return
    ActionConfirmationCard(
        title = "Microphone disabled",
        badge = "Listening paused",
        detail = "The microphone is off. ${app.shilex.android.Branding.ASSISTANT_NAME} isn't listening for \"${WakePhrase.PHRASE}\".",
        accentColor = JarvisColors.Coral,
        icon = MicOffIcon,
        modifier = Modifier.padding(top = 8.dp, bottom = 6.dp),
    ) {
        NeonButton(
            text = "Turn listening on",
            onClick = {
                settings.handsFree = true
                VoiceService.start(context)
                tick++
            },
            accentStart = JarvisColors.Cyan,
            accentEnd = JarvisColors.Mint,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        )
    }
}
