package app.shilex.android.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.shilex.android.Branding
import app.shilex.android.BuildConfig
import app.shilex.android.assistant.AssistantViewModel
import app.shilex.android.assistant.Phase
import app.shilex.android.data.Settings as AppSettings
import app.shilex.android.memory.MemoryRules
import app.shilex.android.memory.MemoryStore
import app.shilex.android.notify.NotificationWatch
import app.shilex.android.orb.FloatingOrb

private enum class SettingsPage {
    Root,
    AiConfig,
    Voice,
    Permissions,
    PhoneControl,
    Memory,
    Subscription,
    About,
}

/**
 * Settings Hub matching Blueprint Screens ⑥ (Settings), ② (App Permissions),
 * ⑨ (Memory / Profile), ⑩ (Subscription / Pass), ⑪ (About / Support), and ⑫ (Floating Orb Guide),
 * while preserving 100% of existing settings state and callbacks.
 */
@Composable
fun SettingsScreen(assistant: AssistantViewModel) {
    var page by rememberSaveable { mutableStateOf(SettingsPage.Root) }
    BackHandler(enabled = page != SettingsPage.Root) { page = SettingsPage.Root }

    AnimatedContent(targetState = page, label = "settingsPage") { current ->
        when (current) {
            SettingsPage.Root -> SettingsHub(assistant = assistant, onOpen = { page = it })
            SettingsPage.AiConfig -> AiConfigPage(assistant = assistant, onBack = { page = SettingsPage.Root })
            SettingsPage.Voice -> VoiceAndOrbPage(assistant = assistant, onBack = { page = SettingsPage.Root })
            SettingsPage.Permissions -> PermissionsPage(onBack = { page = SettingsPage.Root })
            SettingsPage.PhoneControl -> PhoneControlPage(assistant = assistant, onBack = { page = SettingsPage.Root })
            SettingsPage.Memory -> MemoryProfilePage(assistant = assistant, onBack = { page = SettingsPage.Root })
            SettingsPage.Subscription -> SubscriptionPage(assistant = assistant, onBack = { page = SettingsPage.Root })
            SettingsPage.About -> AboutSupportPage(onBack = { page = SettingsPage.Root })
        }
    }
}

@Composable
private fun SettingsHub(assistant: AssistantViewModel, onOpen: (SettingsPage) -> Unit) {
    val context = LocalContext.current
    val state by assistant.state.collectAsStateWithLifecycle()
    val wakeOn by assistant.wakeWord.collectAsStateWithLifecycle()
    val memory = remember { MemoryStore(context) }
    var noteCount by remember { mutableStateOf(memory.notes().size) }
    LifecycleResumeEffect(Unit) {
        noteCount = memory.notes().size
        onPauseOrDispose { }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlowingIconBadge(
                icon = Icons.Filled.Settings,
                tint = JarvisColors.Cyan,
                size = 44.dp,
                iconSize = 23.dp,
            )
            Column(Modifier.weight(1f)) {
                Text("Settings", style = MaterialTheme.typography.headlineSmall, color = JarvisColors.TextPrimary)
                Text(
                    "Customize your ${Branding.ASSISTANT_NAME}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
            StatusIndicator(
                text = if (state.hasKey) "Gemini" else "Local",
                color = if (state.hasKey) JarvisColors.Mint else JarvisColors.PurpleBright,
            )
        }

        // Blueprint Screen ⑥ Hub Cards
        SettingsHubTile(
            title = "AI Configuration",
            subtitle = "Gemini API key, reply language & default assistant",
            badge = if (state.hasKey) "Key saved" else "Add key",
            icon = SparkleIcon,
            accent = JarvisColors.PurpleBright,
            onClick = { onOpen(SettingsPage.AiConfig) },
        )
        SettingsHubTile(
            title = "Voice, Hands-Free & Floating Orb",
            subtitle = "Talk-over, wake word, voice training & overlay orb",
            badge = if (wakeOn) "Listening" else null,
            icon = MicIcon,
            accent = JarvisColors.Cyan,
            onClick = { onOpen(SettingsPage.Voice) },
        )
        SettingsHubTile(
            title = "App Permissions",
            subtitle = "Microphone, accessibility, notifications, phone & battery",
            badge = "Check",
            icon = ShieldIcon,
            accent = JarvisColors.Amber,
            onClick = { onOpen(SettingsPage.Permissions) },
        )
        SettingsHubTile(
            title = "Phone Control & Briefings",
            subtitle = "Accessibility, notification briefings, lock screen & speech",
            icon = BoltIcon,
            accent = JarvisColors.Mint,
            onClick = { onOpen(SettingsPage.PhoneControl) },
        )
        SettingsHubTile(
            title = "Memory & Profile",
            subtitle = "What ${Branding.ASSISTANT_NAME} remembers, notes & learned habits",
            badge = if (noteCount > 0) "$noteCount notes" else null,
            icon = GlobeIcon,
            accent = JarvisColors.Violet,
            onClick = { onOpen(SettingsPage.Memory) },
        )
        SettingsHubTile(
            title = "Subscription & Usage Pass",
            subtitle = "Ad-free pass & optional anonymous usage statistics",
            icon = Icons.Filled.Star,
            accent = JarvisColors.ElectricBlue,
            onClick = { onOpen(SettingsPage.Subscription) },
        )
        SettingsHubTile(
            title = "About & Support",
            subtitle = "Version ${versionName(context)}, privacy architecture & support",
            icon = Icons.Filled.Settings,
            accent = JarvisColors.Cyan,
            onClick = { onOpen(SettingsPage.About) },
        )
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun SettingsHubTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    badge: String? = null,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        accent.copy(alpha = 0.20f),
                        JarvisColors.CardSurface.copy(alpha = 0.92f),
                        JarvisColors.BackgroundSecondary.copy(alpha = 0.88f),
                    ),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(accent.copy(alpha = 0.48f), JarvisColors.Violet.copy(alpha = 0.28f)),
                ),
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        GlowingIconBadge(icon = icon, tint = accent, size = 42.dp, iconSize = 20.dp, circular = false)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = JarvisColors.TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Muted, modifier = Modifier.padding(top = 2.dp))
        }
        if (badge != null) {
            StatusIndicator(text = badge, color = accent, dot = false)
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Open $title",
            tint = JarvisColors.TextSecondary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun SubPageHeader(title: String, subtitle: String, icon: ImageVector, accent: Color, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(JarvisColors.CardSurfaceSolid)
                .border(1.dp, JarvisColors.BorderSubtle, CircleShape)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = JarvisColors.Cyan, modifier = Modifier.size(19.dp))
        }
        GlowingIconBadge(icon = icon, tint = accent, size = 38.dp, iconSize = 19.dp)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = JarvisColors.TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
    }
}

@Composable
private fun AiConfigPage(assistant: AssistantViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val state by assistant.state.collectAsStateWithLifecycle()
    val open = { action: String -> context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SubPageHeader("AI Configuration", "Gemini API, language & default assistant", SparkleIcon, JarvisColors.PurpleBright, onBack)

        IconSection(
            title = "Gemini API Key",
            subtitle = "Encrypted on-device with Android Keystore",
            icon = SparkleIcon,
            accentColor = JarvisColors.PurpleBright,
        ) {
            if (state.hasKey) {
                InfoRow(
                    "API key",
                    "Your own key, encrypted with Android Keystore on this phone. Used only for requests the phone can't handle. Gemini usage counts against your key's limits.",
                ) {
                    TextButton(onClick = {
                        assistant.forgetKey()
                        assistant.addingKey = true
                    }) { Text("Replace", color = JarvisColors.Cyan) }
                }
            } else {
                InfoRow(
                    "API key",
                    "Not added. Hands-free, voice navigation and phone commands work without it; questions and messages need your own Gemini key.",
                ) {
                    TextButton(onClick = { assistant.addingKey = true }) { Text("Add", color = JarvisColors.Cyan) }
                }
            }
            GlassDivider()
            InfoRow("Default assistant", "Long-press Home or swipe from a corner to talk.") {
                TextButton(onClick = { open(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS) }) { Text("Open", color = JarvisColors.Cyan) }
            }
        }

        IconSection(
            title = "Language",
            subtitle = "App & AI response language",
            icon = GlobeIcon,
            accentColor = JarvisColors.ElectricBlue,
        ) {
            LanguageRow(assistant.replyLanguage) { assistant.replyLanguage = it }
        }
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun VoiceAndOrbPage(assistant: AssistantViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val wakeOn by assistant.wakeWord.collectAsStateWithLifecycle()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SubPageHeader("Voice & Floating Orb", "Live voice, hands-free & overlay orb", MicIcon, JarvisColors.Cyan, onBack)

        IconSection(
            title = "Voice Settings",
            subtitle = "Talk-over & wave-to-interrupt controls",
            icon = MicIcon,
            accentColor = JarvisColors.Cyan,
        ) {
            var talkOn by remember { mutableStateOf(assistant.talkOver) }
            SwitchRow(
                "Talk over ${Branding.ASSISTANT_NAME}",
                "Speak while it answers to cut it off, also on the loudspeaker. An echo canceller on this phone removes its own voice first. Turn off if it cuts itself off.",
                talkOn,
            ) {
                talkOn = it
                assistant.talkOver = it
            }
            GlassDivider()
            var waveOn by remember { mutableStateOf(assistant.waveToStop) }
            SwitchRow(
                "Wave to interrupt",
                "Wave a hand over the top of the phone while ${Branding.ASSISTANT_NAME} speaks to cut it off. With headphones you can also just talk over it.",
                waveOn,
            ) {
                waveOn = it
                assistant.waveToStop = it
            }
        }

        HandsFreeSection(assistant, wakeOn)

        // Blueprint Screen ⑫: Floating Orb control + gesture guide
        IconSection(
            title = "Floating Orb Overlay",
            subtitle = "Always-on-top holographic assistant over any app",
            icon = Icons.Filled.Star,
            accentColor = JarvisColors.Cyan,
        ) {
            val prefs = remember { AppSettings(context) }
            var orbOn by remember { mutableStateOf(prefs.floatingOrb && FloatingOrb.allowed(context)) }
            LifecycleResumeEffect(Unit) {
                orbOn = prefs.floatingOrb && FloatingOrb.allowed(context)
                onPauseOrDispose { }
            }
            SwitchRow(
                "Use ${Branding.ASSISTANT_NAME} over any app",
                "A small holographic orb floats over your apps. Needs \"Display over other apps\"; it hides while ${Branding.ASSISTANT_NAME} is open.",
                orbOn,
            ) { on ->
                prefs.floatingOrb = on
                orbOn = on && FloatingOrb.allowed(context)
                if (on && !FloatingOrb.allowed(context)) {
                    context.startActivity(
                        Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }
                FloatingOrb.sync(context)
            }
            GlassDivider()
            InfoRow("Tap", "Start talking, cut in while speaking, or stop")
            GlassDivider()
            InfoRow("Double Tap", "Open the floating Type-to-${Branding.ASSISTANT_NAME} box over any app")
            GlassDivider()
            InfoRow("Drag", "Move anywhere on screen; snaps neatly to the nearest edge")
        }
        Spacer(Modifier.height(14.dp))
    }
}

/** Blueprint Screen ②: Dedicated App Permissions Management Screen. */
@Composable
private fun PermissionsPage(onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SubPageHeader("App Permissions", "Required for full voice & phone features", ShieldIcon, JarvisColors.Amber, onBack)
        PermissionsHub(includeAccessibilityDisclosure = true)
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun PhoneControlPage(assistant: AssistantViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    var localOn by remember { mutableStateOf(assistant.localCommands) }
    var networkOn by remember { mutableStateOf(assistant.networkSpeech) }
    var engine by remember { mutableStateOf(assistant.speechEngine) }
    var batteryExempt by remember { mutableStateOf(assistant.batteryExempt) }
    LifecycleResumeEffect(Unit) {
        batteryExempt = assistant.batteryExempt
        engine = assistant.speechEngine
        onPauseOrDispose { }
    }
    val open = { action: String -> context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SubPageHeader("Phone Control & Briefings", "Accessibility, notifications & local commands", BoltIcon, JarvisColors.Mint, onBack)

        IconSection(
            title = "Phone Control",
            subtitle = "Accessibility & background permissions",
            icon = BoltIcon,
            accentColor = JarvisColors.Mint,
        ) {
            ControlCard(Modifier.padding(vertical = 8.dp), showWhenOn = true)
            GlassDivider()
            InfoRow(
                "Background running",
                if (batteryExempt) {
                    "Allowed. The phone won't stop the wake word."
                } else {
                    "The phone may stop the wake word to save battery. Allow ${Branding.ASSISTANT_NAME} under Battery → Unrestricted."
                },
            ) {
                TextButton(onClick = { open(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS) }) { Text("Open", color = JarvisColors.Cyan) }
            }
        }

        IconSection(
            title = "Notification Access",
            subtitle = "Message summaries & privacy filters",
            icon = BellIcon,
            accentColor = JarvisColors.Cyan,
        ) {
            var notifyOn by remember { mutableStateOf(NotificationWatch.allowed(context)) }
            LifecycleResumeEffect(Unit) {
                notifyOn = NotificationWatch.allowed(context)
                onPauseOrDispose { }
            }
            InfoRow(
                "What did I miss?",
                (if (notifyOn) "On. " else "Off. ") +
                    "Ask \"what did I miss?\" and hear messages from people first. Notifications stay in memory on this " +
                    "phone; Gemini gets a short summary only when you ask, with codes hidden.",
            ) {
                TextButton(onClick = { open(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS) }) {
                    Text(if (notifyOn) "Change" else "Turn on", color = JarvisColors.Cyan)
                }
            }
        }

        BriefingSection()

        IconSection(
            title = "Automation Engine",
            subtitle = "On-phone commands & speech recognition",
            icon = SlidersIcon,
            accentColor = JarvisColors.Amber,
        ) {
            SwitchRow(
                "Handle simple commands on the phone",
                "Volume, music, flashlight, apps, time, timers and alarms run here, without Gemini.",
                localOn,
            ) {
                localOn = it
                assistant.localCommands = it
            }
            GlassDivider()
            SwitchRow(
                "Use the phone's speech service",
                "Better Hinglish, but sends what you say after the wake word to that service (usually Google) and needs internet. Off: speech stays on this phone.",
                networkOn,
                enabled = localOn,
            ) {
                networkOn = it
                assistant.networkSpeech = it
                engine = assistant.speechEngine
            }
            GlassDivider()
            InfoRow("Speech heard by", engineText(engine))
        }

        LockScreenSection()
        Spacer(Modifier.height(14.dp))
    }
}

/** Blueprint Screen ⑨: Dedicated Memory & Profile Screen backed 100% by real MemoryStore & Habits. */
@Composable
private fun MemoryProfilePage(assistant: AssistantViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val memory = remember { MemoryStore(context) }
    var notes by remember { mutableStateOf(memory.notes()) }
    var learnOn by remember { mutableStateOf(assistant.learning) }
    var learned by remember { mutableStateOf(assistant.learnedSummary()) }
    var showAddNote by remember { mutableStateOf(false) }

    LifecycleResumeEffect(Unit) {
        notes = memory.notes()
        learned = assistant.learnedSummary()
        onPauseOrDispose { }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SubPageHeader("My Memory", "What ${Branding.ASSISTANT_NAME} remembers on this phone", GlobeIcon, JarvisColors.Violet, onBack)

        // Saved Notes & Personal Context
        IconSection(
            title = "Saved Info & Notes",
            subtitle = "${notes.size} note(s) stored privately on-device",
            icon = SparkleIcon,
            accentColor = JarvisColors.Cyan,
        ) {
            if (notes.isEmpty()) {
                InfoRow(
                    "Nothing saved yet",
                    "Say \"remember that my bike is parked in B2\" or add a note below. Passwords, PINs, OTPs and card numbers are never stored.",
                )
            } else {
                notes.reversed().forEachIndexed { idx, note ->
                    if (idx > 0) GlassDivider()
                    InfoRow(note.text, "Stored locally on this phone")
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NeonButton(
                    text = "+ Add Note",
                    onClick = { showAddNote = true },
                    modifier = Modifier.weight(1f),
                )
                if (notes.isNotEmpty()) {
                    NeonOutlinedButton(
                        text = "Clear Notes",
                        onClick = {
                            memory.clearNotes()
                            notes = memory.notes()
                        },
                        accentColor = JarvisColors.Coral,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Learned Habits & Routines
        IconSection(
            title = "Preferences & Habits",
            subtitle = "Shortcuts learned from how you use ${Branding.ASSISTANT_NAME}",
            icon = SlidersIcon,
            accentColor = JarvisColors.PurpleBright,
        ) {
            RoutinesRows()
            GlassDivider()
            SwitchRow(
                "Learn from how I use ${Branding.ASSISTANT_NAME}",
                "Kept only on this phone: which commands you use and when, and your own phrases once Gemini has understood them. Never contacts.",
                learnOn,
            ) {
                learnOn = it
                assistant.learning = it
            }
            GlassDivider()
            InfoRow("What it knows", learned) {
                TextButton(onClick = {
                    assistant.forgetLearned()
                    learned = assistant.learnedSummary()
                }) { Text("Forget", color = JarvisColors.Coral) }
            }
        }
        Spacer(Modifier.height(14.dp))
    }

    if (showAddNote) {
        AddMemoryNoteDialog(
            onDismiss = { showAddNote = false },
            onSave = { text ->
                memory.addNote(text)
                notes = memory.notes()
                showAddNote = false
            },
        )
    }
}

@Composable
private fun AddMemoryNoteDialog(onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = JarvisColors.CardSurfaceSolid,
        titleContentColor = JarvisColors.TextPrimary,
        textContentColor = JarvisColors.TextSecondary,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Remember Something", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Kept only on this phone. Gemini sees a note only when you ask about it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(MemoryRules.MAX_LENGTH); error = null },
                    label = { Text("Note") },
                    placeholder = { Text("e.g. Office Wi-Fi floor is 4th floor") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = JarvisColors.Cyan,
                        unfocusedBorderColor = JarvisColors.BorderSubtle,
                        focusedLabelColor = JarvisColors.Cyan,
                        cursorColor = JarvisColors.Cyan,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = JarvisColors.Coral) }
            }
        },
        confirmButton = {
            NeonButton(
                text = "Save",
                enabled = text.isNotBlank(),
                onClick = {
                    val trimmed = text.trim()
                    if (MemoryRules.looksSecret(trimmed)) {
                        error = "Passwords, PINs, OTPs and card numbers are never stored in memory."
                    } else {
                        onSave(trimmed)
                    }
                },
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) }
        },
    )
}

/** Blueprint Screen ⑩: Dedicated Subscription / Ad-Free Pass & Usage Statistics Screen. */
@Composable
private fun SubscriptionPage(assistant: AssistantViewModel, onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SubPageHeader("Subscription & Pass", "Ad-free pass & usage preferences", Icons.Filled.Star, JarvisColors.Amber, onBack)

        HolographicCard(
            accentColor = JarvisColors.Amber,
            leftGlowColor = JarvisColors.Amber,
            secondaryColor = JarvisColors.PurpleBright,
            borderAlpha = 0.50f,
        ) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                GlowingIconBadge(icon = Icons.Filled.Star, tint = JarvisColors.Amber, size = 50.dp, iconSize = 26.dp)
                Spacer(Modifier.height(10.dp))
                Text("${Branding.ASSISTANT_NAME} Ad-Free Pass", style = MaterialTheme.typography.titleLarge, color = JarvisColors.TextPrimary)
                Text(
                    "All accessibility and hands-free features are always 100% free.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }

        PassSection(assistant)
        Spacer(Modifier.height(14.dp))
    }
}

/** Blueprint Screen ⑪: Dedicated About & Support Screen. */
@Composable
private fun AboutSupportPage(onBack: () -> Unit) {
    val context = LocalContext.current
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SubPageHeader("About & Support", "App info, privacy & community support", Icons.Filled.Settings, JarvisColors.Cyan, onBack)

        HolographicCard(
            accentColor = JarvisColors.Cyan,
            secondaryColor = JarvisColors.PurpleBright,
            borderAlpha = 0.42f,
        ) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                JarvisOrb(Phase.Off, Modifier.size(116.dp), animateIdle = true)
                Spacer(Modifier.height(8.dp))
                JarvisLogoText(fontSize = 24.sp)
                Text(
                    "AI Assistant · v${versionName(context)} (Build ${BuildConfig.VERSION_CODE})",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }

        IconSection(
            title = "Privacy & Security",
            subtitle = "Zero recording · on-device wake word",
            icon = ShieldIcon,
            accentColor = JarvisColors.Cyan,
        ) {
            InfoRow(
                "What leaves the phone",
                "The wake word, local commands and voice navigation stay on this phone. Gemini gets only requests the phone can't handle: " +
                    "then your voice (or typed words), and the screen only when you ask about it, go to Google's Gemini API with your own key. " +
                    "Nothing is recorded. The diagnostic log keeps timings and states, never your words.",
            )
            GlassDivider()
            InfoRow("Standby", "Between requests only the wake word runs; Gemini is disconnected.")
        }

        SupportSection()
        Spacer(Modifier.height(14.dp))
    }
}

private fun engineText(engine: String?) = when (engine) {
    "on-device" -> "The phone's on-device recogniser. No internet needed."
    "offline" -> "Offline model on this phone (Vosk). No internet needed; best with English words."
    "network" -> "The phone's speech service (usually Google). Needs internet."
    else -> "Nothing local is available, so Gemini hears every request."
}

private fun versionName(context: android.content.Context): String =
    runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "?"
