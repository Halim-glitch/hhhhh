package app.shilex.android.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import app.shilex.android.Branding
import app.shilex.android.assistant.AssistantViewModel
import app.shilex.android.assistant.Phase
import app.shilex.android.wake.WakePhrase

private enum class Step { Welcome, Key, LocalCloud, Permissions, Wake, Control, Done }

/**
 * First run matching Blueprint Screens ① (Welcome) and ② (App Permissions), while preserving
 * every existing onboarding step and callback (Gemini key, local vs. cloud, permissions,
 * wake word + voice samples, optional phone control disclosure, and finish).
 */
@Composable
fun Onboarding(assistant: AssistantViewModel, hasKey: Boolean, onFinished: () -> Unit) {
    // Coming back for a new key only: skip the introduction.
    var index by rememberSaveable { mutableIntStateOf(if (assistant.onboarded) Step.Key.ordinal else 0) }
    val step = Step.entries[index]
    val next: () -> Unit = { if (index < Step.entries.lastIndex) index++ else onFinished() }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Progress(index, Modifier.padding(top = 16.dp, bottom = 8.dp))
        AnimatedContent(step, label = "step", modifier = Modifier.weight(1f)) { shown ->
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 14.dp, bottom = 24.dp),
            ) {
                when (shown) {
                    Step.Welcome -> WelcomeStep(next)
                    Step.Key -> Page(
                        "Your Gemini key",
                        "${Branding.ASSISTANT_NAME} uses Google Gemini, with your own key, for anything the phone can't do by itself.",
                    ) {
                        if (hasKey) {
                            HolographicCard(accentColor = JarvisColors.Mint, borderAlpha = 0.45f) {
                                StatusIndicator("Verified", JarvisColors.Mint)
                                Spacer(Modifier.height(8.dp))
                                Text("Your key is saved and checked.", color = JarvisColors.TextPrimary, style = MaterialTheme.typography.titleMedium)
                            }
                            Spacer(Modifier.height(20.dp))
                            Primary("Continue", next)
                        } else {
                            KeyForm(onSave = { key -> assistant.saveKey(key).also { if (it == null) next() } })
                            Spacer(Modifier.height(6.dp))
                            TextButton(
                                onClick = {
                                    if (assistant.addingKey) {
                                        assistant.addingKey = false
                                    } else {
                                        next()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Continue without a key (phone commands and hands-free only)", color = Muted)
                            }
                        }
                    }
                    Step.LocalCloud -> Page(
                        "What runs where",
                        "Simple commands never leave the phone. The rest goes to Gemini.",
                    ) {
                        IconSection(
                            title = "Privacy-First Architecture",
                            subtitle = "On-device speed with optional Gemini AI",
                            icon = ShieldIcon,
                            accentColor = JarvisColors.Cyan,
                        ) {
                            InfoRow("On this phone", "Volume, music, flashlight, opening apps, time, battery, timers and alarms. No internet, no Gemini.") {
                                StatusIndicator("Local", JarvisColors.Cyan)
                            }
                            GlassDivider()
                            InfoRow("With Gemini", "Questions, calls and messages, songs by name, your screen. Needs internet and uses your key.") {
                                StatusIndicator("Gemini", JarvisColors.PurpleBright)
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                        Primary("Continue", next)
                    }
                    Step.Permissions -> Page(
                        "App Permissions",
                        "Grant the permissions you want for voice commands, briefings, calls, floating orb, and reliable background listening.",
                    ) {
                        PermissionsHub(includeAccessibilityDisclosure = false)
                        Spacer(Modifier.height(18.dp))
                        Primary("Continue", next)
                        TextButton(onClick = next, modifier = Modifier.fillMaxWidth()) {
                            Text("Skip optional permissions for now", color = Muted)
                        }
                    }
                    Step.Wake -> Page(
                        "Hands-free",
                        "Say \"${WakePhrase.PHRASE}\" instead of touching the phone. It listens on the phone only; nothing is sent until you say it.",
                    ) {
                        if (assistant.wakeWordAvailable && micAllowed()) {
                            var on by remember { mutableStateOf(assistant.wakeWordOn) }
                            IconSection(
                                title = "Wake Word",
                                subtitle = "Always-ready offline detection",
                                icon = MicIcon,
                                accentColor = JarvisColors.Violet,
                            ) {
                                SwitchRow("Wake word", "Uses a little battery while it waits.", on) {
                                    on = it
                                    assistant.setWakeWord(it)
                                }
                                if (assistant.voiceSamplesAvailable) {
                                    GlassDivider()
                                    VoiceSetupRow(assistant.voiceSaved, assistant::recordVoiceSample, assistant::saveVoice, assistant::forgetVoice)
                                }
                            }
                        } else {
                            HolographicCard(accentColor = JarvisColors.Amber) {
                                Text(
                                    if (assistant.wakeWordAvailable) "Allow the microphone first (previous step or Settings → Permissions)." else "Not in this build yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Muted,
                                )
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                        Primary("Continue", next)
                    }
                    Step.Control -> Page(
                        "Phone control (optional)",
                        "Lets ${Branding.ASSISTANT_NAME} read the screen and tap for you, e.g. press Play or fill in a message. You can turn it on later in Settings.",
                    ) {
                        ControlCard(showWhenOn = true)
                        Spacer(Modifier.height(24.dp))
                        Primary("Continue", next)
                        TextButton(onClick = next, modifier = Modifier.fillMaxWidth()) { Text("Skip for now", color = Muted) }
                    }
                    Step.Done -> Column(
                        Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(Modifier.height(10.dp))
                        Box(
                            Modifier.fillMaxWidth().padding(vertical = 18.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            JarvisOrb(Phase.Speaking, Modifier.size(196.dp), level = 0.25f, animateIdle = true, showSpectrum = true)
                        }
                        Text(
                            "You're All Set",
                            style = MaterialTheme.typography.displaySmall,
                            color = JarvisColors.TextPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            "Say \"${WakePhrase.PHRASE}\" or tap the mic anytime. Settings has everything you chose here.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Muted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp, bottom = 26.dp),
                        )
                        NeonButton(
                            text = "Launch ${Branding.ASSISTANT_NAME} →",
                            onClick = onFinished,
                            accentStart = JarvisColors.Cyan,
                            accentEnd = JarvisColors.PurpleBright,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeStep(onStart: () -> Unit) {
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier.fillMaxWidth().height(196.dp),
            contentAlignment = Alignment.Center,
        ) {
            JarvisOrb(
                phase = Phase.Listening,
                modifier = Modifier.fillMaxSize(),
                level = 0.28f,
                animateIdle = true,
                showSpectrum = true,
            )
        }
        JarvisLogoText(fontSize = 30.sp)
        Text(
            text = "AI ASSISTANT",
            style = MaterialTheme.typography.titleSmall.copy(letterSpacing = 3.sp),
            color = JarvisColors.TextSecondary,
            modifier = Modifier.padding(top = 2.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Your Personal\nAI Voice Assistant",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = JarvisColors.TextPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))
        HolographicCard(
            accentColor = JarvisColors.Cyan,
            secondaryColor = JarvisColors.PurpleBright,
            borderAlpha = 0.36f,
        ) {
            WelcomeCheckRow("Chat with Gemini AI", JarvisColors.Cyan)
            GlassDivider(Modifier.padding(vertical = 8.dp))
            WelcomeCheckRow("Control your Phone safely", JarvisColors.Mint)
            GlassDivider(Modifier.padding(vertical = 8.dp))
            WelcomeCheckRow("Automate Daily Tasks & Routines", JarvisColors.PurpleBright)
            GlassDivider(Modifier.padding(vertical = 8.dp))
            WelcomeCheckRow("Hindi · English · Hinglish", JarvisColors.ElectricBlue)
        }
        Spacer(Modifier.height(22.dp))
        NeonButton(
            text = "Get Started →",
            onClick = onStart,
            accentStart = JarvisColors.Cyan,
            accentEnd = JarvisColors.PurpleBright,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun WelcomeCheckRow(label: String, accent: androidx.compose.ui.graphics.Color) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.18f))
                .border(1.dp, accent.copy(alpha = 0.7f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
        }
        Text(label, style = MaterialTheme.typography.bodyMedium, color = JarvisColors.TextPrimary)
    }
}

@Composable
private fun micAllowed(): Boolean =
    ContextCompat.checkSelfPermission(LocalContext.current, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

@Composable
private fun Page(title: String, detail: String, content: @Composable ColumnScope.() -> Unit) {
    Text(title, style = MaterialTheme.typography.displaySmall, color = JarvisColors.TextPrimary)
    Text(detail, style = MaterialTheme.typography.bodyMedium, color = Muted, modifier = Modifier.padding(top = 6.dp, bottom = 18.dp))
    Column(content = content)
}

@Composable
private fun Primary(label: String, onClick: () -> Unit) {
    NeonButton(text = label, onClick = onClick, modifier = Modifier.fillMaxWidth())
}

@Composable
private fun Progress(index: Int, modifier: Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Step.entries.forEach {
            val active = it.ordinal <= index
            Box(
                Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        if (active) {
                            Brush.horizontalGradient(listOf(JarvisColors.Cyan, JarvisColors.Violet))
                        } else {
                            Brush.horizontalGradient(listOf(JarvisColors.BorderSubtle, JarvisColors.BorderSubtle))
                        },
                    ),
            )
        }
    }
}
