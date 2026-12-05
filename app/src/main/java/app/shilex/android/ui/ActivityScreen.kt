package app.shilex.android.ui

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.shilex.android.local.ActivityLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** What the assistant did recently, newest first; kept in memory only. */
@Composable
fun ActivityScreen(entries: List<ActivityLog.Entry>, onClear: () -> Unit, quiet: Boolean = false) {
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Activity", style = MaterialTheme.typography.headlineSmall, color = JarvisColors.TextPrimary, modifier = Modifier.weight(1f))
            if (entries.isNotEmpty()) {
                TextButton(onClick = onClear) { Text("Clear", color = JarvisColors.Coral) }
            }
        }
        Text(
            "What was done, not what was said. Cleared when the app closes.",
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
            modifier = Modifier.padding(bottom = 14.dp),
        )
        if (entries.isEmpty()) {
            HolographicCard(
                accentColor = JarvisColors.Violet,
                borderAlpha = 0.24f,
                modifier = Modifier.padding(top = 8.dp),
            ) {
                Text("No commands logged yet.", style = MaterialTheme.typography.titleMedium, color = JarvisColors.TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Actions run on this phone or with Gemini will appear here in real time.",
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
                items(entries, key = { it.at.toString() + it.what }) { entry ->
                    HolographicCard(
                        accentColor = if (entry.local) JarvisColors.Cyan else JarvisColors.Violet,
                        borderAlpha = 0.24f,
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
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(entry.what, style = MaterialTheme.typography.titleMedium, color = JarvisColors.TextPrimary)
            if (entry.result.isNotEmpty()) {
                Text(entry.result, style = MaterialTheme.typography.bodySmall, color = Muted, modifier = Modifier.padding(top = 2.dp))
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.End) {
            StatusIndicator(
                text = if (entry.local) "On phone" else "Gemini",
                color = if (entry.local) JarvisColors.Cyan else JarvisColors.Violet,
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
