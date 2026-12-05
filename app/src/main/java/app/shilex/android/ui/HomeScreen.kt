package app.shilex.android.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.shilex.android.Branding
import app.shilex.android.assistant.Line
import app.shilex.android.assistant.Phase
import app.shilex.android.assistant.UiState
import app.shilex.android.assistant.VoiceService
import app.shilex.android.learn.HabitKeys
import app.shilex.android.local.ActivityLog
import app.shilex.android.local.LocalCommand
import app.shilex.android.local.LocalPhase
import app.shilex.android.local.MediaKey
import app.shilex.android.task.Task
import app.shilex.android.wake.WakePhrase
import app.shilex.android.wake.WakeState
import java.util.Calendar

/** What the assistant is doing, in words and a colour, from the session and the local turn. */
private data class Status(
    val title: String,
    val hint: String,
    val badge: String,
    val orb: Phase,
    val live: Boolean,
    val accent: Color,
)

private fun status(state: UiState, local: LocalPhase, wake: WakeState, session: Boolean): Status = when {
    local == LocalPhase.Listening -> Status("Listening", "Say a command. Simple ones run on this phone.", "On phone", Phase.Listening, true, JarvisColors.Cyan)
    local == LocalPhase.Doing -> Status("Working", "Doing it on this phone.", "On phone", Phase.Connecting, true, JarvisColors.Violet)
    local == LocalPhase.Speaking -> Status("Speaking", "Answered on this phone.", "On phone", Phase.Speaking, true, JarvisColors.Mint)
    state.phase == Phase.Connecting -> Status("Thinking", "Connecting to Gemini…", "Gemini", Phase.Connecting, true, JarvisColors.Violet)
    state.phase == Phase.Listening -> Status("Listening", "Talk any time, in your language.", "Gemini", Phase.Listening, true, JarvisColors.Cyan)
    state.phase == Phase.Speaking -> Status("Speaking", "Tap the orb to cut in.", "Gemini", Phase.Speaking, true, JarvisColors.Mint)
    session && state.problem == null -> Status(
        "Active",
        "The screen stays on. Say \"${WakePhrase.PHRASE}\" for the next command, or \"Jarvis off\" to finish.",
        "${Branding.ASSISTANT_NAME} active",
        Phase.Off,
        false,
        JarvisColors.Mint,
    )
    else -> Status(
        "Standby",
        // The real listener state, not the setting: the user must be able to trust "on".
        state.problem ?: when (wake) {
            WakeState.Listening -> "Say \"${WakePhrase.PHRASE}\", or tap the mic."
            WakeState.MicBusy -> "Another app is using the microphone, so \"${WakePhrase.PHRASE}\" can't be heard right now."
            WakeState.Starting -> "Starting to listen for \"${WakePhrase.PHRASE}\"…"
            WakeState.Off -> "Tap the mic to talk."
        },
        when (wake) {
            WakeState.Listening -> "Listening for \"${WakePhrase.PHRASE}\""
            WakeState.MicBusy -> "Mic busy"
            WakeState.Starting -> "Starting"
            WakeState.Off -> "Mic off"
        },
        Phase.Off,
        false,
        when (wake) {
            WakeState.Listening -> JarvisColors.Mint
            WakeState.MicBusy -> JarvisColors.Amber
            WakeState.Starting -> JarvisColors.Cyan
            WakeState.Off -> JarvisColors.TextSecondary
        },
    )
}

private fun timeGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good morning"
        hour < 17 -> "Good afternoon"
        else -> "Good evening"
    }
}

@Composable
fun HomeScreen(
    state: UiState,
    localPhase: LocalPhase,
    level: Float,
    task: Task?,
    activity: List<ActivityLog.Entry>,
    wakeOn: Boolean,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onInterrupt: () -> Unit,
    onMicDenied: () -> Unit,
    onPermissionAnswered: (Boolean) -> Unit,
    onQuick: (LocalCommand) -> String,
    onSeeActivity: () -> Unit,
    favourites: List<LocalCommand> = emptyList(),
) {
    val context = LocalContext.current
    val askMic = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) onStart() else onMicDenied()
    }
    // A tool needs Contacts or notifications: show Android's own Allow dialog.
    val askForTool = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission(), onPermissionAnswered)
    LaunchedEffect(state.permissionNeeded) {
        state.permissionNeeded?.let(askForTool::launch)
    }
    val startListening = {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (granted) onStart() else askMic.launch(Manifest.permission.RECORD_AUDIO)
    }
    val wake by VoiceService.wakeState.collectAsStateWithLifecycle()
    val session by app.shilex.android.control.ControlSession.active.collectAsStateWithLifecycle()
    val now = status(state, localPhase, wake, session)
    val problem = state.problem != null && !now.live
    val inConversation = state.phase != Phase.Off && state.lines.isNotEmpty()
    val compactHeight = LocalConfiguration.current.screenHeightDp < 680
    val greeting = remember { timeGreeting() }

    Column(
        Modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 18.dp),
    ) {
        // 1. Premium JARVIS Header + Personalized Greeting + Online/Offline Status
        Row(
            Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = Branding.ASSISTANT_NAME,
                        style = MaterialTheme.typography.titleLarge.copy(
                            letterSpacing = 2.6.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = JarvisColors.TextPrimary,
                    )
                    // Subtle online/local capability tag
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                (if (state.hasKey) JarvisColors.Cyan else JarvisColors.Violet).copy(alpha = 0.14f),
                            )
                            .border(
                                1.dp,
                                (if (state.hasKey) JarvisColors.Cyan else JarvisColors.Violet).copy(alpha = 0.35f),
                                RoundedCornerShape(6.dp),
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = if (state.hasKey) "ONLINE" else "LOCAL",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = if (state.hasKey) JarvisColors.Cyan else JarvisColors.Violet,
                        )
                    }
                }
                Text(
                    text = if (now.live) "Neural voice link active" else "$greeting · Ready to assist",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
            StatusIndicator(
                text = now.badge,
                color = now.accent,
                pulsing = now.live || wake == WakeState.Listening,
            )
        }

        // 2. Scrollable / Dynamic Middle Region
        if (inConversation) {
            // Active conversation mode: compact orb + live waveform + full scrollable transcript
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                JarvisOrb(
                    phase = now.orb,
                    level = level,
                    animateIdle = true,
                    modifier = Modifier
                        .size(if (compactHeight) 86.dp else 104.dp)
                        .semantics { contentDescription = "${Branding.ASSISTANT_NAME}: ${now.title}" }
                        .clickable(remember { MutableInteractionSource() }, indication = null) {
                            when (state.phase) {
                                Phase.Off -> if (localPhase == LocalPhase.Idle) startListening()
                                Phase.Speaking -> onInterrupt()
                                else -> Unit
                            }
                        },
                )
                Column(Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = now.title,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "convStatus",
                    ) { title ->
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            color = JarvisColors.TextPrimary,
                        )
                    }
                    Text(
                        text = now.hint,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (problem) Warning else Muted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        VoiceWaveform(
                            phase = now.orb,
                            level = level,
                            modifier = Modifier.weight(1f),
                            barCount = 15,
                        )
                        if (state.phase == Phase.Speaking) {
                            GlassPanel(
                                accentColor = JarvisColors.Mint,
                                cornerRadius = 50.dp,
                                onClick = onInterrupt,
                            ) {
                                Text(
                                    "Cut in",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = JarvisColors.Mint,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Task card if active/recent
            val recentTask = task?.takeIf { now.live || System.currentTimeMillis() - it.at < TASK_SHOWN_MS }
            recentTask?.let { TaskCard(it, Modifier.padding(bottom = 10.dp)) }

            // Real-time streaming transcript
            HolographicCard(
                modifier = Modifier.fillMaxWidth().weight(1f),
                accentColor = now.accent,
                borderAlpha = 0.25f,
                contentPadding = PaddingValues(12.dp),
            ) {
                Conversation(state.lines, Modifier.fillMaxSize())
            }
        } else {
            // Dashboard / Standby / Pre-transcript Voice Mode (smoothly scrollable on small/landscape displays)
            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (wake == WakeState.Off && !session) {
                    MicOffCard()
                }

                // Central 3D Holographic Orb Showcase
                val orbSize = when {
                    compactHeight -> 176.dp
                    now.live -> 228.dp
                    else -> 216.dp
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = if (compactHeight) 6.dp else 14.dp, bottom = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    JarvisOrb(
                        phase = now.orb,
                        level = level,
                        animateIdle = true,
                        modifier = Modifier
                            .size(orbSize)
                            .semantics { contentDescription = "${Branding.ASSISTANT_NAME}: ${now.title}" }
                            .clickable(remember { MutableInteractionSource() }, indication = null) {
                                when (state.phase) {
                                    Phase.Off -> if (localPhase == LocalPhase.Idle) startListening()
                                    Phase.Speaking -> onInterrupt()
                                    else -> Unit
                                }
                            },
                    )
                }

                // Live Audio Waveform Visualizer
                VoiceWaveform(
                    phase = now.orb,
                    level = level,
                    modifier = Modifier
                        .fillMaxWidth(0.58f)
                        .padding(bottom = 8.dp),
                )

                // Animated Voice State Title & Guidance
                AnimatedContent(
                    targetState = now.title,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "status",
                ) { title ->
                    Text(
                        text = title,
                        style = MaterialTheme.typography.displaySmall,
                        color = JarvisColors.TextPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Text(
                    text = now.hint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (problem) Warning else Muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, start = 8.dp, end = 8.dp, bottom = 10.dp),
                )

                // Direct interrupt control when JARVIS is speaking
                AnimatedVisibility(visible = state.phase == Phase.Speaking) {
                    GlassPanel(
                        accentColor = JarvisColors.Mint,
                        cornerRadius = 50.dp,
                        onClick = onInterrupt,
                        modifier = Modifier.padding(bottom = 12.dp),
                    ) {
                        Text(
                            text = "Tap to interrupt",
                            style = MaterialTheme.typography.labelLarge,
                            color = JarvisColors.Mint,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                        )
                    }
                }

                // Task in progress, or one that just finished (2 minutes).
                val recentTask = task?.takeIf { now.live || System.currentTimeMillis() - it.at < TASK_SHOWN_MS }
                recentTask?.let { TaskCard(it, Modifier.padding(bottom = 14.dp)) }

                // Quick Actions Shortcuts
                QuickActions(onQuick, favourites)
                Spacer(Modifier.height(16.dp))

                // Recent Activity Preview
                Recent(activity.take(2), onSeeActivity)
                Spacer(Modifier.height(8.dp))
            }
        }

        // 3. Bottom Voice & Text Command Dock
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val live = now.live
            TypeField(Modifier.weight(1f))
            // Glowing circular Mic / Stop control
            val buttonShape = CircleShape
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(buttonShape)
                    .background(
                        if (live) {
                            Brush.linearGradient(
                                listOf(JarvisColors.Coral.copy(alpha = 0.25f), JarvisColors.CardSurfaceSolid),
                            )
                        } else {
                            Brush.linearGradient(
                                listOf(JarvisColors.Cyan, JarvisColors.ElectricBlue),
                            )
                        },
                    )
                    .border(
                        width = 1.4.dp,
                        color = if (live) JarvisColors.Coral.copy(alpha = 0.75f) else JarvisColors.Cyan.copy(alpha = 0.85f),
                        shape = buttonShape,
                    )
                    .clickable { if (live) onStop() else startListening() }
                    .semantics { contentDescription = if (live) "Stop" else "Talk" },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (live) Icons.Filled.Close else MicIcon,
                    contentDescription = if (live) "Stop" else "Talk",
                    tint = if (live) JarvisColors.Coral else Color(0xFF04101B),
                    modifier = Modifier.size(26.dp),
                )
            }
        }
    }
}

/** One-tap phone actions; they run here, with no network. */
@Composable
private fun QuickActions(onQuick: (LocalCommand) -> String, favourites: List<LocalCommand>) {
    var torchOn by remember { mutableStateOf(false) }
    var answer by remember { mutableStateOf<String?>(null) }
    // Learned favourites first, topped up with the defaults.
    val learned = favourites.mapNotNull { command ->
        HabitKeys.key(command)?.let { HabitKeys.describe(it).replaceFirstChar(Char::uppercase) to { command } }
    }
    val defaults = listOf(
        (if (torchOn) "Torch off" else "Torch") to {
            torchOn = !torchOn
            LocalCommand.Torch(torchOn)
        },
        "Battery" to { LocalCommand.Battery },
        "Time" to { LocalCommand.Time },
        "Pause" to { LocalCommand.Media(MediaKey.Pause) },
    )
    val actions = (learned + defaults.filter { d -> learned.none { it.first.startsWith(d.first, ignoreCase = true) } }).take(4)

    Column(Modifier.fillMaxWidth()) {
        SectionHeader(
            title = "Quick actions",
            trailing = {
                Text(
                    "ON PHONE",
                    style = MaterialTheme.typography.labelSmall,
                    color = JarvisColors.TextTertiary,
                )
            },
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            actions.forEachIndexed { idx, (label, command) ->
                val accent = if (idx % 2 == 0) JarvisColors.Cyan else JarvisColors.Violet
                GlassPanel(
                    modifier = Modifier.weight(1f),
                    accentColor = accent,
                    cornerRadius = 14.dp,
                    onClick = { answer = onQuick(command()) },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(
                            Modifier
                                .size(6.dp)
                                .background(accent.copy(alpha = 0.85f), CircleShape),
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = JarvisColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
        answer?.let {
            Spacer(Modifier.height(8.dp))
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                accentColor = JarvisColors.Mint,
                cornerRadius = 12.dp,
            ) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(Modifier.size(6.dp).background(JarvisColors.Mint, CircleShape))
                    Text(it, style = MaterialTheme.typography.bodySmall, color = JarvisColors.TextPrimary)
                }
            }
        }
    }
}

@Composable
private fun Recent(entries: List<ActivityLog.Entry>, onSeeAll: () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        SectionHeader(
            title = "Recent activity",
            accentColor = JarvisColors.Violet,
            trailing = {
                TextButton(
                    onClick = onSeeAll,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                ) {
                    Text("See all", style = MaterialTheme.typography.labelMedium, color = JarvisColors.Cyan)
                }
            },
        )
        HolographicCard(
            accentColor = JarvisColors.Violet,
            borderAlpha = 0.22f,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        ) {
            if (entries.isEmpty()) {
                Text(
                    "Nothing yet. What you ask shows up here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            } else {
                entries.forEachIndexed { idx, entry ->
                    ActivityRow(entry)
                    if (idx < entries.lastIndex) GlassDivider()
                }
            }
        }
    }
}

@Composable
private fun Conversation(lines: List<Line>, modifier: Modifier) {
    val list = rememberLazyListState()
    LaunchedEffect(lines.size, lines.lastOrNull()?.text) {
        if (lines.isNotEmpty()) list.animateScrollToItem(lines.lastIndex)
    }
    LazyColumn(
        modifier = modifier,
        state = list,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(lines, key = { it.id }) { line ->
            if (line.fromUser) {
                UserMessageBubble(line.text)
            } else {
                AssistantMessageBubble(line.text)
            }
        }
    }
}

private const val TASK_SHOWN_MS = 2 * 60_000L
