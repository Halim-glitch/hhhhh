package app.shilex.android.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.shilex.android.task.Risk
import app.shilex.android.task.Task
import app.shilex.android.task.TaskState

/** The task in progress: its steps as they really happened, and what is true now. */
@Composable
fun TaskCard(task: Task, modifier: Modifier = Modifier) {
    val (label, color) = stateLabel(task.state)
    val safetySensitive = task.risk >= Risk.High ||
        task.state == TaskState.AwaitingConfirmation ||
        task.state == TaskState.WaitingForYou
    val borderAccent = if (safetySensitive) JarvisColors.Amber else color

    val totalSteps = task.steps.size.coerceAtLeast(1)
    val doneSteps = task.steps.count { it.done == true }
    val progress = when (task.state) {
        TaskState.Completed -> 1f
        TaskState.Failed -> (doneSteps.toFloat() / totalSteps).coerceIn(0.15f, 1f)
        else -> ((doneSteps + 0.35f) / totalSteps).coerceIn(0.12f, 0.95f)
    }

    HolographicCard(
        modifier = modifier.animateContentSize(),
        accentColor = borderAccent,
        leftGlowColor = borderAccent,
        borderAlpha = if (safetySensitive) 0.56f else 0.42f,
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            GlowingIconBadge(
                icon = if (safetySensitive) ShieldIcon else BoltIcon,
                tint = borderAccent,
                size = 34.dp,
                iconSize = 17.dp,
                circular = false,
            )
            Text(
                task.title,
                style = MaterialTheme.typography.titleMedium,
                color = JarvisColors.TextPrimary,
                modifier = Modifier.weight(1f),
            )
            if (task.risk >= Risk.High) {
                StatusIndicator(
                    text = if (task.risk == Risk.Financial) "Payment: you" else "Needs you",
                    color = JarvisColors.Amber,
                    dot = false,
                )
            }
            StatusIndicator(
                text = label,
                color = color,
                pulsing = task.state == TaskState.Executing || task.state == TaskState.AwaitingConfirmation || task.state == TaskState.WaitingForYou,
            )
        }

        // Neon horizontal progress bar matching showcase embedded action card
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(JarvisColors.BackgroundSecondary),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(progress)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        Brush.horizontalGradient(
                            if (task.state == TaskState.Failed) {
                                listOf(JarvisColors.Coral, JarvisColors.Amber)
                            } else {
                                listOf(JarvisColors.Cyan, JarvisColors.Mint)
                            },
                        ),
                    ),
            )
        }

        if (task.steps.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            task.steps.forEachIndexed { i, step ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 3.dp),
                ) {
                    StepMark(step.done)
                    Text(
                        "${i + 1}. ${step.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = when (step.done) {
                            false -> JarvisColors.Coral
                            true -> JarvisColors.Mint
                            null -> JarvisColors.TextPrimary
                        },
                        modifier = Modifier.padding(start = 10.dp),
                    )
                }
            }
        }
        if (task.detail.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(JarvisColors.Background.copy(alpha = 0.55f))
                    .border(1.dp, borderAccent.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
            ) {
                Text(task.detail, style = MaterialTheme.typography.bodySmall, color = JarvisColors.TextSecondary)
            }
        }
    }
}

@Composable
private fun StepMark(done: Boolean?) {
    Box(Modifier.size(16.dp), contentAlignment = Alignment.Center) {
        when (done) {
            null -> CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp, color = JarvisColors.Cyan)
            true -> Box(Modifier.size(9.dp).background(JarvisColors.Mint, CircleShape))
            false -> Box(Modifier.size(9.dp).background(JarvisColors.Coral, CircleShape))
        }
    }
}

@Composable
private fun stateLabel(state: TaskState): Pair<String, Color> = when (state) {
    TaskState.Understanding -> "Understanding" to JarvisColors.Cyan
    TaskState.Planning -> "Needs your answer" to JarvisColors.Amber
    TaskState.AwaitingConfirmation -> "Awaiting your OK" to JarvisColors.Amber
    TaskState.Executing -> "Working" to JarvisColors.Cyan
    TaskState.WaitingForYou -> "Your turn" to JarvisColors.Amber
    TaskState.Completed -> "✓ Done" to JarvisColors.Mint
    TaskState.Failed -> "Didn't work" to JarvisColors.Coral
}
