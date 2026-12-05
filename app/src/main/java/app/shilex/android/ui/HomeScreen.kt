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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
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
    local == LocalPhase.Doing -> Status("Working", "Doing it on this phone.", "On phone", Phase.Connecting, true, JarvisColors.PurpleBright)
    local == LocalPhase.Speaking -> Status("Speaking", "Answered on this phone.", "On phone", Phase.Speaking, true, JarvisColors.Mint)
    state.phase == Phase.Connecting -> Status("Thinking", "Connecting to Gemini…", "Gemini AI", Phase.Connecting, true, JarvisColors.PurpleBright)
    state.phase == Phase.Listening -> Status("Listening", "Talk any time, in your language.", "Gemini AI", Phase.Listening, true, JarvisColors.Cyan)
    state.phase == Phase.Speaking -> Status("Speaking", "Tap the orb to cut in.", "Gemini AI", Phase.Speaking, true, JarvisColors.Mint)
    session && state.problem == null -> Status(
        "Active",
        "The screen stays on. Say \"${WakePhrase.PHRASE}\" for the next command, or \"Jarvis off\" to finish.",
        "${Branding.ASSISTANT_NAME} active",
        Phase.Off,
        false,
        JarvisColors.Mint,
    )
    else -> Status(
        "Tap to Talk",
        // The real listener state, not the setting: the user must be able to trust "on".
        state.problem ?: when (wake) {
            WakeState.Listening -> "Say \"${WakePhrase.PHRASE}\", or tap the orb…"
            WakeState.MicBusy -> "Another app is using the microphone, so \"${WakePhrase.PHRASE}\" can't be heard right now."
            WakeState.Starting -> "Starting to listen for \"${WakePhrase.PHRASE}\"…"
            WakeState.Off -> "Ask me anything…"
        },
        when (wake) {
            WakeState.Listening -> "Listening · ${WakePhrase.PHRASE}"
            WakeState.MicBusy -> "Mic busy"
            WakeState.Starting -> "Starting"
            WakeState.Off -> if (state.hasKey) "Online ✦ Gemini AI" else "Online ✦ On-Phone"
        },
        Phase.Off,
        false,
        when (wake) {
            WakeState.Listening -> JarvisColors.Mint
            WakeState.MicBusy -> JarvisColors.Amber
            WakeState.Starting -> JarvisColors.Cyan
            WakeState.Off -> JarvisColors.Mint
        },
    )
}

private fun timeGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good Morning"
        hour < 17 -> "Good Afternoon"
        else -> "Good Evening"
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
    val recentTask = task?.takeIf { now.live || System.currentTimeMillis() - it.at < TASK_SHOWN_MS }

    Column(
        Modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 16.dp),
    ) {
        if (inConversation) {
            // --- JARVIS CHAT VIEW (Top-Left Showcase) ---
            Row(
                Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                JarvisOrb(
                    phase = now.orb,
                    level = level,
                    animateIdle = true,
                    modifier = Modifier
                        .size(48.dp)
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
                    Text(
                        "${Branding.ASSISTANT_NAME} Chat",
                        style = MaterialTheme.typography.titleLarge,
                        color = JarvisColors.TextPrimary,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(Modifier.size(6.dp).background(now.accent, CircleShape))
                        Text(
                            "${now.title} · ${if (state.hasKey) "Gemini AI" else "On phone"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = now.accent,
                        )
                    }
                }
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
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(JarvisColors.Coral.copy(alpha = 0.16f))
                        .border(1.dp, JarvisColors.Coral.copy(alpha = 0.5f), CircleShape)
                        .clickable(onClick = onStop),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Stop", tint = JarvisColors.Coral, modifier = Modifier.size(18.dp))
                }
            }

            VoiceWaveform(
                phase = now.orb,
                level = level,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                barCount = 25,
            )

            // Conversation stream with embedded task progress card
            Conversation(
                lines = state.lines,
                task = recentTask,
                modifier = Modifier.fillMaxWidth().weight(1f),
            )
        } else {
            // --- JARVIS HOME SHOWCASE (Center Showcase) ---
            // Top bar: subtle emblem | centered metallic JARVIS logo | right bell -> Activity
            Row(
                Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                GlowingIconBadge(
                    icon = SparkleIcon,
                    tint = JarvisColors.Cyan,
                    size = 34.dp,
                    iconSize = 17.dp,
                )
                JarvisLogoText(fontSize = 22.sp)
                Box(
                    Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(JarvisColors.CardSurfaceSolid.copy(alpha = 0.85f))
                        .border(1.dp, JarvisColors.BorderSubtle, CircleShape)
                        .clickable(onClick = onSeeActivity),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(BellIcon, contentDescription = "Activity", tint = JarvisColors.TextPrimary, modifier = Modifier.size(18.dp))
                }
            }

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

                // Centered Personalized Greeting + Ready Subtitle + Online Pill
                Spacer(Modifier.height(if (compactHeight) 6.dp else 10.dp))
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 22.sp),
                    color = JarvisColors.TextPrimary,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = if (now.live) "Neural voice link active" else "Your AI Assistant is Ready",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 2.dp, bottom = 8.dp),
                )
                StatusIndicator(
                    text = now.badge,
                    color = now.accent,
                    pulsing = now.live || wake == WakeState.Listening,
                )

                // Centerpiece 3D Arc-Reactor Holographic Orb with Flanking Spectrum Waves
                val orbHeight = when {
                    compactHeight -> 178.dp
                    now.live -> 224.dp
                    else -> 212.dp
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(orbHeight)
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    JarvisOrb(
                        phase = now.orb,
                        level = level,
                        animateIdle = true,
                        showSpectrum = true,
                        modifier = Modifier
                            .fillMaxSize()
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

                // Animated Voice Action Title & Hint ("Tap to Talk" / "Listening" / "Thinking" / "Speaking")
                AnimatedContent(
                    targetState = now.title,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "status",
                ) { title ->
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 21.sp),
                        color = JarvisColors.TextPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Text(
                    text = now.hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (problem) Warning else Muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 3.dp, start = 12.dp, end = 12.dp, bottom = 10.dp),
                )

                // Direct interrupt chip while speaking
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
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp),
                        )
                    }
                }

                // Task card if active or recently finished
                recentTask?.let { TaskCard(it, Modifier.padding(bottom = 12.dp)) }

                // 4-Up Glowing Quick Action Tiles
                QuickActions(onQuick, favourites)
                Spacer(Modifier.height(14.dp))

                // Recent Activity Glass Card
                Recent(activity.take(3), onSeeActivity)
                Spacer(Modifier.height(8.dp))
            }
        }

        // Sleek Type-to-JARVIS bar above the floating bottom mic dock
        Box(Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp)) {
            TypeField(Modifier.fillMaxWidth())
        }
    }
}

private data class QuickTile(
    val label: String,
    val icon: ImageVector,
    val color: Color,
    val command: () -> LocalCommand,
)

/** One-tap phone actions styled as 4 glowing color-tinted square glass tiles. */
@Composable
private fun QuickActions(onQuick: (LocalCommand) -> String, favourites: List<LocalCommand>) {
    var torchOn by remember { mutableStateOf(false) }
    var answer by remember { mutableStateOf<String?>(null) }

    val learned = favourites.mapNotNull { command ->
        HabitKeys.key(command)?.let { key ->
            val label = HabitKeys.describe(key).replaceFirstChar(Char::uppercase)
            QuickTile(label, BoltIcon, JarvisColors.Cyan) { command }
        }
    }
    val defaults = listOf(
        QuickTile(if (torchOn) "Torch off" else "Torch", SunIcon, JarvisColors.Cyan) {
            torchOn = !torchOn
            LocalCommand.Torch(torchOn)
        },
        QuickTile("Battery", BatteryIcon, JarvisColors.Mint) { LocalCommand.Battery },
        QuickTile("Time", ClockIcon, JarvisColors.PurpleBright) { LocalCommand.Time },
        QuickTile("Pause", PauseIcon, JarvisColors.ElectricBlue) { LocalCommand.Media(MediaKey.Pause) },
    )
    val palette = listOf(JarvisColors.Cyan, JarvisColors.Mint, JarvisColors.PurpleBright, JarvisColors.ElectricBlue)
    val actions = (learned + defaults.filter { d -> learned.none { it.label.startsWith(d.label, ignoreCase = true) } })
        .take(4)
        .mapIndexed { idx, tile -> tile.copy(color = palette[idx % palette.size]) }

    Column(Modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            actions.forEach { tile ->
                GlassPanel(
                    modifier = Modifier.weight(1f),
                    accentColor = tile.color,
                    cornerRadius = 16.dp,
                    onClick = { answer = onQuick(tile.command()) },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Icon(
                            imageVector = tile.icon,
                            contentDescription = tile.label,
                            tint = tile.color,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = tile.label,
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
                    Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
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
    HolographicCard(
        accentColor = JarvisColors.Cyan,
        secondaryColor = JarvisColors.Violet,
        borderAlpha = 0.34f,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onSeeAll)
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Recent Activity",
                style = MaterialTheme.typography.titleMedium,
                color = JarvisColors.TextPrimary,
                modifier = Modifier.weight(1f),
            )
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "See all activity",
                tint = JarvisColors.TextSecondary,
                modifier = Modifier.size(20.dp),
            )
        }
        if (entries.isEmpty()) {
            Text(
                "Nothing yet. What you ask shows up here.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                modifier = Modifier.padding(vertical = 6.dp),
            )
        } else {
            entries.forEachIndexed { idx, entry ->
                if (idx > 0) GlassDivider()
                ActivityRow(entry)
            }
        }
    }
}

@Composable
private fun Conversation(lines: List<Line>, task: Task?, modifier: Modifier) {
    val list = rememberLazyListState()
    LaunchedEffect(lines.size, lines.lastOrNull()?.text, task?.steps?.size, task?.state) {
        val lastIdx = if (task != null) lines.size else lines.lastIndex
        if (lastIdx >= 0) list.animateScrollToItem(lastIdx)
    }
    LazyColumn(
        modifier = modifier,
        state = list,
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(lines, key = { it.id }) { line ->
            if (line.fromUser) {
                UserMessageBubble(line.text)
            } else {
                AssistantMessageBubble(line.text)
            }
        }
        if (task != null) {
            item(key = "active_task_${task.at}") {
                TaskCard(task, Modifier.padding(start = 36.dp, top = 2.dp))
            }
        }
    }
}

private const val TASK_SHOWN_MS = 2 * 60_000L
