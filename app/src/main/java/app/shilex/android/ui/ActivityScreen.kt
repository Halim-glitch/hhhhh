package app.shilex.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import app.shilex.android.local.ActivityLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class ActivityFilter(val label: String) {
    All("All"),
    Local("On Phone"),
    Gemini("Gemini AI"),
}

/** What the assistant did recently, newest first; kept in memory only. Matches Blueprint Screen ⑦. */
@Composable
fun ActivityScreen(entries: List<ActivityLog.Entry>, onClear: () -> Unit, quiet: Boolean = false) {
    var filter by rememberSaveable { mutableStateOf(ActivityFilter.All) }
    val filtered = when (filter) {
        ActivityFilter.All -> entries
        ActivityFilter.Local -> entries.filter { it.local }
        ActivityFilter.Gemini -> entries.filter { !it.local }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlowingIconBadge(icon = ClockIcon, tint = JarvisColors.Cyan, size = 42.dp, iconSize = 21.dp)
            Column(Modifier.weight(1f)) {
                Text("Activity", style = MaterialTheme.typography.headlineSmall, color = JarvisColors.TextPrimary)
                Text(
                    "Your recent interactions · Cleared on close",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
            if (entries.isNotEmpty()) {
                TextButton(onClick = onClear) { Text("Clear", color = JarvisColors.Coral) }
            }
        }

        // Blueprint Screen ⑦ Filter Tabs: All | On Phone | Gemini AI
        Row(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ActivityFilter.entries.forEach { tab ->
                val selected = filter == tab
                val count = when (tab) {
                    ActivityFilter.All -> entries.size
                    ActivityFilter.Local -> entries.count { it.local }
                    ActivityFilter.Gemini -> entries.count { !it.local }
                }
                val shape = RoundedCornerShape(50)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(shape)
                        .background(
                            if (selected) {
                                Brush.horizontalGradient(listOf(JarvisColors.Cyan.copy(alpha = 0.28f), JarvisColors.ElectricBlue.copy(alpha = 0.28f)))
                            } else {
                                Brush.horizontalGradient(listOf(JarvisColors.CardSurfaceSolid, JarvisColors.CardSurfaceSolid))
                            },
                        )
                        .border(
                            width = 1.dp,
                            color = if (selected) JarvisColors.Cyan else JarvisColors.BorderSubtle,
                            shape = shape,
                        )
                        .clickable { filter = tab }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (count > 0) "${tab.label} ($count)" else tab.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) JarvisColors.Cyan else JarvisColors.TextSecondary,
                        maxLines = 1,
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            HolographicCard(
                accentColor = JarvisColors.Violet,
                leftGlowColor = JarvisColors.Violet,
                borderAlpha = 0.32f,
            ) {
                Text(
                    if (entries.isEmpty()) "No commands logged yet." else "No ${filter.label.lowercase()} items yet.",
                    style = MaterialTheme.typography.titleMedium,
                    color = JarvisColors.TextPrimary,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Actions run on this phone or with Gemini will appear here in real time. Only what was done is logged, never your voice.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
            Spacer(Modifier.weight(1f))
        } else {
            LazyColumn(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
            ) {
                items(filtered, key = { it.at.toString() + it.what }) { entry ->
                    HolographicCard(
                        accentColor = if (entry.local) JarvisColors.Cyan else JarvisColors.PurpleBright,
                        borderAlpha = 0.30f,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    ) {
                        ActivityRow(entry)
                    }
                }
            }
        }
        // A natural break, away from buttons; Play build only, never during a command.
        app.shilex.android.store.Store.AdBanner(quiet = quiet)
    }
}

@Composable
fun ActivityRow(entry: ActivityLog.Entry) {
    val accent = if (entry.local) JarvisColors.Cyan else JarvisColors.PurpleBright
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlowingIconBadge(
            icon = if (entry.local) BoltIcon else SparkleIcon,
            tint = accent,
            size = 34.dp,
            iconSize = 17.dp,
            circular = false,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(entry.what, style = MaterialTheme.typography.titleMedium, color = JarvisColors.TextPrimary)
            if (entry.result.isNotEmpty()) {
                Text(entry.result, style = MaterialTheme.typography.bodySmall, color = Muted, modifier = Modifier.padding(top = 2.dp))
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            StatusIndicator(
                text = if (entry.local) "On phone" else "Gemini",
                color = accent,
                dot = false,
            )
            Text(
                SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Date(entry.at)),
                style = MaterialTheme.typography.labelSmall,
                color = JarvisColors.TextTertiary,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}
