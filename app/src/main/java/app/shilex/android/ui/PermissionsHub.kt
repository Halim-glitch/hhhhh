package app.shilex.android.ui

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings as AndroidSettings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.shilex.android.control.ControlService
import app.shilex.android.notify.NotificationWatch
import app.shilex.android.orb.FloatingOrb

private data class PermissionEntry(
    val title: String,
    val detail: String,
    val icon: ImageVector,
    val accent: Color,
    val granted: Boolean,
    val onRequest: () -> Unit,
)

/**
 * Unified App Permissions checklist matching Screen ② of the JARVIS blueprint.
 * Every row inspects real Android system state and invokes Android's real runtime dialog
 * or system settings screen for permissions already declared in AndroidManifest.xml.
 */
@Composable
fun PermissionsHub(
    modifier: Modifier = Modifier,
    includeAccessibilityDisclosure: Boolean = true,
) {
    val context = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) {
        tick++
        onPauseOrDispose { }
    }

    val requestSingle = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        tick++
    }
    val requestMultiple = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        tick++
    }

    val openSettings: (String) -> Unit = { action ->
        runCatching {
            context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    val micGranted = remember(tick) { hasPerm(context, Manifest.permission.RECORD_AUDIO) }
    val accessibilityGranted = remember(tick) { isAccessibilityOn(context) }
    val notifyListenerGranted = remember(tick) { NotificationWatch.allowed(context) }
    val postNotifyGranted = remember(tick) {
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || hasPerm(context, Manifest.permission.POST_NOTIFICATIONS)
    }
    val phoneGranted = remember(tick) { hasPerm(context, Manifest.permission.CALL_PHONE) }
    val contactsGranted = remember(tick) { hasPerm(context, Manifest.permission.READ_CONTACTS) }
    val calendarGranted = remember(tick) { hasPerm(context, Manifest.permission.READ_CALENDAR) }
    val overlayGranted = remember(tick) { FloatingOrb.allowed(context) }
    val batteryGranted = remember(tick) {
        context.getSystemService(PowerManager::class.java)
            ?.isIgnoringBatteryOptimizations(context.packageName) == true
    }

    val missingRuntime = buildList {
        if (!micGranted) add(Manifest.permission.RECORD_AUDIO)
        if (!contactsGranted) add(Manifest.permission.READ_CONTACTS)
        if (!phoneGranted) add(Manifest.permission.CALL_PHONE)
        if (!calendarGranted) add(Manifest.permission.READ_CALENDAR)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !postNotifyGranted) {
            add(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val entries = listOf(
        PermissionEntry(
            title = "Microphone",
            detail = "Voice commands, live conversation & wake word",
            icon = MicIcon,
            accent = JarvisColors.Cyan,
            granted = micGranted,
            onRequest = { requestSingle.launch(Manifest.permission.RECORD_AUDIO) },
        ),
        PermissionEntry(
            title = "Accessibility Service",
            detail = "Screen awareness, voice numbers & safe app control",
            icon = BoltIcon,
            accent = JarvisColors.Mint,
            granted = accessibilityGranted,
            onRequest = { openSettings(AndroidSettings.ACTION_ACCESSIBILITY_SETTINGS) },
        ),
        PermissionEntry(
            title = "Notification Access",
            detail = "Message summaries, alerts & \"What did I miss?\"",
            icon = BellIcon,
            accent = JarvisColors.Amber,
            granted = notifyListenerGranted && postNotifyGranted,
            onRequest = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !postNotifyGranted) {
                    requestSingle.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    openSettings(AndroidSettings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                }
            },
        ),
        PermissionEntry(
            title = "Phone & Contacts",
            detail = "Call and message people by name (always confirmed)",
            icon = ShieldIcon,
            accent = JarvisColors.ElectricBlue,
            granted = phoneGranted && contactsGranted,
            onRequest = {
                requestMultiple.launch(
                    arrayOf(Manifest.permission.CALL_PHONE, Manifest.permission.READ_CONTACTS),
                )
            },
        ),
        PermissionEntry(
            title = "Calendar",
            detail = "Read today's schedule for briefings & reminders",
            icon = ClockIcon,
            accent = JarvisColors.PurpleBright,
            granted = calendarGranted,
            onRequest = { requestSingle.launch(Manifest.permission.READ_CALENDAR) },
        ),
        PermissionEntry(
            title = "Display Over Other Apps",
            detail = "Floating holographic orb & quick type overlay",
            icon = Icons.Filled.Star,
            accent = JarvisColors.Cyan,
            granted = overlayGranted,
            onRequest = {
                runCatching {
                    context.startActivity(
                        Intent(
                            AndroidSettings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}"),
                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }
            },
        ),
        PermissionEntry(
            title = "Ignore Battery Optimization",
            detail = "Keep wake word & background service reliable",
            icon = BatteryIcon,
            accent = JarvisColors.Mint,
            granted = batteryGranted,
            onRequest = { openSettings(AndroidSettings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS) },
        ),
    )

    val grantedCount = entries.count { it.granted }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Summary pill bar
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                "Tap any item to grant or review",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
            StatusIndicator(
                text = "$grantedCount / ${entries.size} active",
                color = if (grantedCount == entries.size) JarvisColors.Mint else JarvisColors.Cyan,
                dot = true,
            )
        }

        entries.forEach { entry ->
            PermissionTileRow(entry)
        }

        if (missingRuntime.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            NeonButton(
                text = "Grant Runtime Permissions (${missingRuntime.size})",
                onClick = { requestMultiple.launch(missingRuntime.toTypedArray()) },
                accentStart = JarvisColors.Cyan,
                accentEnd = JarvisColors.PurpleBright,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (includeAccessibilityDisclosure && !accessibilityGranted) {
            Spacer(Modifier.height(4.dp))
            ControlCard(showWhenOn = false)
        }
    }
}

@Composable
private fun PermissionTileRow(entry: PermissionEntry) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        entry.accent.copy(alpha = if (entry.granted) 0.12f else 0.18f),
                        JarvisColors.CardSurface.copy(alpha = 0.92f),
                    ),
                ),
            )
            .border(
                width = 1.dp,
                color = if (entry.granted) JarvisColors.Mint.copy(alpha = 0.42f) else entry.accent.copy(alpha = 0.36f),
                shape = shape,
            )
            .clickable(onClick = entry.onRequest)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        GlowingIconBadge(
            icon = entry.icon,
            tint = entry.accent,
            size = 38.dp,
            iconSize = 19.dp,
            circular = false,
        )
        Column(Modifier.weight(1f)) {
            Text(
                entry.title,
                style = MaterialTheme.typography.titleMedium,
                color = JarvisColors.TextPrimary,
            )
            Text(
                entry.detail,
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
        }
        if (entry.granted) {
            Box(
                Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(JarvisColors.Mint.copy(alpha = 0.22f))
                    .border(1.dp, JarvisColors.Mint, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Granted",
                    tint = JarvisColors.Mint,
                    modifier = Modifier.size(15.dp),
                )
            }
        } else {
            StatusIndicator(text = "Allow", color = entry.accent, dot = false)
        }
    }
}

private fun hasPerm(context: Context, permission: String): Boolean =
    ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

private fun isAccessibilityOn(context: Context): Boolean {
    if (ControlService.instance != null) return true
    val wanted = ComponentName(context, ControlService::class.java).flattenToString()
    val enabled = AndroidSettings.Secure.getString(
        context.contentResolver,
        AndroidSettings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
    ).orEmpty()
    return enabled.split(':').any { it.equals(wanted, ignoreCase = true) }
}
