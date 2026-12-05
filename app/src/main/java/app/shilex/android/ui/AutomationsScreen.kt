package app.shilex.android.ui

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
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.shilex.android.local.LocalTurn
import app.shilex.android.memory.MemoryRules
import app.shilex.android.memory.MemoryStore
import app.shilex.android.memory.Routine
import app.shilex.android.wake.WakePhrase

private enum class AutoMode(val label: String) {
    Automations("Automations"),
    Routines("Routines"),
}

private class Command(val title: String, val examples: String)

private val LOCAL = listOf(
    Command("Volume", "\"Volume 30 percent kar do\" · \"volume badhao\" · \"phone mute karo\""),
    Command("Music", "\"Music pause kar do\" · \"agla gaana\" · \"resume\""),
    Command("Flashlight", "\"Flashlight on karo\" · \"torch band karo\""),
    Command("Open apps", "\"YouTube kholo\" · \"open Calendar\" · \"Camera chalu karo\""),
    Command("Time, date, battery", "\"Kitne baje hai?\" · \"aaj ki date\" · \"kitni battery hai\""),
    Command("Timers and alarms", "\"5 minute ka timer\" · \"subah 6:30 ka alarm\""),
    Command("Stop", "\"Bas\" · \"stop\" · \"never mind\""),
)

private val TASKS = listOf(
    Command(
        "WhatsApp message",
        "\"WhatsApp Rahul ko bolo main 7 baje aaunga\". Asks if several Rahuls match, opens the chat with the message; " +
            "you check it and tap Send. With phone control on, it only says \"sent\" once the message shows in the chat.",
    ),
    Command(
        "Movie tickets",
        "\"Book 4 tickets for Pushpa tomorrow evening\". Opens your ticket app (BookMyShow, District or Paytm) or a web " +
            "search; you pick the show and seats and pay there. It never pays or books for you.",
    ),
    Command("Calls", "\"Call Mom\". Opens the dialer with the number; you tap Call."),
)

private val CLOUD = listOf(
    Command("Songs", "\"Play Kesariya on YouTube Music\""),
    Command("Your screen", "\"What's on my screen?\" · \"reply to this\" (needs phone control)"),
    Command("Questions", "Weather, facts, explanations, anything else"),
    Command("Reminders", "\"Remind me to call the bank at 5\""),
)

/**
 * Automations & Routines hub matching Blueprint Screens ⑤ (Automations) and ⑧ (Routines / Tasks).
 * Backed 100% by real MemoryStore routines and LocalTurn execution.
 */
@Composable
fun AutomationsScreen() {
    var mode by rememberSaveable { mutableStateOf(AutoMode.Automations) }
    val context = LocalContext.current
    val store = remember { MemoryStore(context) }
    var routines by remember { mutableStateOf(store.routines()) }
    var showCreate by remember { mutableStateOf(false) }
    var ranNotice by remember { mutableStateOf<String?>(null) }

    LifecycleResumeEffect(Unit) {
        routines = store.routines()
        onPauseOrDispose { }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header
        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlowingIconBadge(
                icon = if (mode == AutoMode.Automations) BoltIcon else SunIcon,
                tint = if (mode == AutoMode.Automations) JarvisColors.Cyan else JarvisColors.Amber,
                size = 44.dp,
                iconSize = 23.dp,
            )
            Column(Modifier.weight(1f)) {
                Text(
                    if (mode == AutoMode.Automations) "Automations" else "Routines",
                    style = MaterialTheme.typography.headlineSmall,
                    color = JarvisColors.TextPrimary,
                )
                Text(
                    if (mode == AutoMode.Automations) {
                        "Create and manage your routines · Say \"${WakePhrase.PHRASE}\""
                    } else {
                        "Automate your daily life · Tap Play or say its name"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
        }

        // Blueprint ⑤ <-> ⑧ Segmented Switcher
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(JarvisColors.CardSurfaceSolid)
                .border(1.dp, JarvisColors.BorderSubtle, RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            AutoMode.entries.forEach { tab ->
                val selected = mode == tab
                val shape = RoundedCornerShape(12.dp)
                Box(
                    Modifier
                        .weight(1f)
                        .clip(shape)
                        .background(
                            if (selected) {
                                Brush.horizontalGradient(listOf(JarvisColors.Cyan.copy(alpha = 0.25f), JarvisColors.Violet.copy(alpha = 0.28f)))
                            } else {
                                Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                            },
                        )
                        .border(1.dp, if (selected) JarvisColors.Cyan.copy(alpha = 0.65f) else Color.Transparent, shape)
                        .clickable { mode = tab }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (tab == AutoMode.Routines) "${tab.label} (${routines.size})" else tab.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) JarvisColors.Cyan else JarvisColors.TextSecondary,
                    )
                }
            }
        }

        ranNotice?.let { msg ->
            GlassPanel(modifier = Modifier.fillMaxWidth(), accentColor = JarvisColors.Mint, cornerRadius = 14.dp) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(Modifier.size(7.dp).background(JarvisColors.Mint, CircleShape))
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = JarvisColors.TextPrimary, modifier = Modifier.weight(1f))
                    TextButton(onClick = { ranNotice = null }) { Text("Hide", color = Muted) }
                }
            }
        }

        if (mode == AutoMode.Automations) {
            // Quick Routines summary card (tap to open Screen ⑧ Routines)
            HolographicCard(
                accentColor = JarvisColors.Amber,
                leftGlowColor = JarvisColors.Amber,
                secondaryColor = JarvisColors.Violet,
                borderAlpha = 0.45f,
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { mode = AutoMode.Routines }
                        .padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    GlowingIconBadge(icon = SunIcon, tint = JarvisColors.Amber, size = 40.dp, iconSize = 21.dp)
                    Column(Modifier.weight(1f)) {
                        Text("Voice Routines", style = MaterialTheme.typography.titleMedium, color = JarvisColors.TextPrimary)
                        Text("Good morning & custom daily flows", style = MaterialTheme.typography.bodySmall, color = Muted)
                    }
                    StatusIndicator("${routines.size} active", JarvisColors.Amber, dot = false)
                }
                routines.take(2).forEach { r ->
                    GlassDivider()
                    RoutineMiniRow(
                        routine = r,
                        onRun = {
                            LocalTurn.get(context).typed(r.name)
                            ranNotice = "Running \"${r.name}\"…"
                        },
                    )
                }
                Spacer(Modifier.height(8.dp))
                NeonOutlinedButton(
                    text = "Manage All Routines & Create New →",
                    onClick = { mode = AutoMode.Routines },
                    accentColor = JarvisColors.Amber,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Group("On this phone", "Works without internet and doesn't use your Gemini key.", JarvisColors.Mint, "Local", SlidersIcon, LOCAL)
            Group("Tasks with your OK", "Gemini plans them; you finish anything that sends, calls or pays.", JarvisColors.PurpleBright, "Needs you", ShieldIcon, TASKS)
            Group("With Gemini", "Needs internet; uses your Gemini key.", JarvisColors.Cyan, "Gemini", SparkleIcon, CLOUD)
        } else {
            // Blueprint Screen ⑧: Dedicated Routines / Tasks View
            val accents = listOf(JarvisColors.Amber, JarvisColors.Cyan, JarvisColors.PurpleBright, JarvisColors.Mint)
            routines.forEachIndexed { idx, routine ->
                val accent = accents[idx % accents.size]
                HolographicCard(
                    accentColor = accent,
                    leftGlowColor = accent,
                    borderAlpha = 0.44f,
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        GlowingIconBadge(
                            icon = if (idx == 0) SunIcon else BoltIcon,
                            tint = accent,
                            size = 42.dp,
                            iconSize = 21.dp,
                            circular = false,
                        )
                        Column(Modifier.weight(1f)) {
                            Text(routine.name, style = MaterialTheme.typography.titleMedium, color = JarvisColors.TextPrimary)
                            Text(
                                routine.steps.joinToString(" · "),
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                        // Glowing Play trigger -> runs routine through real LocalTurn.typed()
                        Box(
                            Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.2f))
                                .border(1.2.dp, accent, CircleShape)
                                .clickable {
                                    LocalTurn.get(context).typed(routine.name)
                                    ranNotice = "Running \"${routine.name}\"…"
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Run ${routine.name}",
                                tint = accent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    if (routine !== MemoryRules.GOOD_MORNING) {
                        Row(
                            Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(onClick = {
                                store.deleteRoutine(routine.name)
                                routines = store.routines()
                            }) {
                                Text("Delete routine", color = JarvisColors.Coral)
                            }
                        }
                    }
                }
            }

            HolographicCard(accentColor = JarvisColors.Violet, borderAlpha = 0.30f) {
                Text("Tip: Create by voice too", style = MaterialTheme.typography.titleMedium, color = JarvisColors.TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Say \"make a routine called good night: alarm at 6:30, what's on tomorrow\", or tap Create Routine below.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }

            NeonButton(
                text = "+ Create Routine",
                onClick = { showCreate = true },
                accentStart = JarvisColors.Cyan,
                accentEnd = JarvisColors.PurpleBright,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(Modifier.height(14.dp))
    }

    if (showCreate) {
        CreateRoutineDialog(
            onDismiss = { showCreate = false },
            onSave = { name, steps ->
                store.saveRoutine(Routine(name, steps))
                routines = store.routines()
                showCreate = false
            },
        )
    }
}

@Composable
private fun RoutineMiniRow(routine: Routine, onRun: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(routine.name, style = MaterialTheme.typography.titleMedium, color = JarvisColors.TextPrimary)
            Text(routine.steps.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = Muted)
        }
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(JarvisColors.Amber.copy(alpha = 0.18f))
                .border(1.dp, JarvisColors.Amber.copy(alpha = 0.7f), CircleShape)
                .clickable(onClick = onRun),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = "Run ${routine.name}", tint = JarvisColors.Amber, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun CreateRoutineDialog(
    onDismiss: () -> Unit,
    onSave: (String, List<String>) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var stepsRaw by remember { mutableStateOf("") }
    val steps = stepsRaw.split('\n', ',', ';').map { it.trim() }.filter { it.isNotEmpty() }.take(MemoryRules.MAX_STEPS)
    val canSave = name.trim().isNotEmpty() && steps.isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = JarvisColors.CardSurfaceSolid,
        titleContentColor = JarvisColors.TextPrimary,
        textContentColor = JarvisColors.TextSecondary,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Create Routine", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Saved on this phone in MemoryStore. Say the routine's name or tap Play to run its steps.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Routine name") },
                    placeholder = { Text("e.g. Work Mode") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = JarvisColors.Cyan,
                        unfocusedBorderColor = JarvisColors.BorderSubtle,
                        focusedLabelColor = JarvisColors.Cyan,
                        cursorColor = JarvisColors.Cyan,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = stepsRaw,
                    onValueChange = { stepsRaw = it },
                    label = { Text("Steps (one per line or comma-separated)") },
                    placeholder = { Text("Mute phone, Set alarm for 7 AM, Today's weather") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = JarvisColors.Cyan,
                        unfocusedBorderColor = JarvisColors.BorderSubtle,
                        focusedLabelColor = JarvisColors.Cyan,
                        cursorColor = JarvisColors.Cyan,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            NeonButton(
                text = "Save Routine",
                enabled = canSave,
                onClick = { onSave(name.trim(), steps) },
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) }
        },
    )
}

@Composable
private fun Group(
    title: String,
    detail: String,
    color: Color,
    badge: String,
    icon: ImageVector,
    commands: List<Command>,
) {
    HolographicCard(
        accentColor = color,
        leftGlowColor = color,
        borderAlpha = 0.40f,
    ) {
        Row(
            Modifier.fillMaxWidth().padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlowingIconBadge(icon = icon, tint = color, size = 38.dp, iconSize = 19.dp)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = JarvisColors.TextPrimary)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = Muted)
            }
            StatusIndicator(badge, color)
        }
        commands.forEach { command ->
            GlassDivider()
            InfoRow(command.title, command.examples)
        }
    }
}
