package com.ssccomeback.app.ui.screens

import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ssccomeback.app.alarm.NotificationHelper
import com.ssccomeback.app.model.RevisionTask
import com.ssccomeback.app.theme.AppColors
import com.ssccomeback.app.theme.AppType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RevisionScreen(
    revisions: List<RevisionTask>,
    onUpdateRevisions: (List<RevisionTask>) -> Unit
) {
    val context = LocalContext.current
    var showDone by remember { mutableStateOf(false) }
    var fullImagePath by remember { mutableStateOf<String?>(null) }
    var delayTarget by remember { mutableStateOf<RevisionTask?>(null) }

    val nowMs = System.currentTimeMillis()
    val filtered = revisions
        .filter { if (showDone) it.completed else !it.completed }
        .sortedBy { it.dueAtMs }
    val fmt = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.US) }

    fun applyAdaptiveRating(task: RevisionTask, rating: String) {
        val (nextLabel, nextDelayMs) = NotificationHelper.nextAdaptiveInterval(task.intervalLabel, rating)
        val updated = task.copy(
            intervalLabel = nextLabel,
            dueAtMs = System.currentTimeMillis() + nextDelayMs,
            completed = (rating == "easy" && task.intervalLabel == "30d")
        )
        onUpdateRevisions(revisions.map { if (it.id == task.id) updated else it })
        if (!updated.completed) {
            NotificationHelper.scheduleRevisionAlarm(context, updated)
        }
        val msg = when (rating) {
            "forgot" -> "Reset to +1d (Active recall retry)"
            "hard" -> "Scheduled sooner: +$nextLabel"
            "good" -> "Next step: +$nextLabel"
            else -> "Great! Jumped to +$nextLabel"
        }
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    Column(modifier = Modifier.fillMaxSize().background(AppColors.Bg)) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
            Text("Revision Queue", color = AppColors.TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Adaptive 1-3-7-14-30 (SM-2 style recall grading)", color = AppColors.TextMuted, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (!showDone) AppColors.White else AppColors.Card, RoundedCornerShape(999.dp))
                        .border(1.dp, if (!showDone) AppColors.White else AppColors.Hairline, RoundedCornerShape(999.dp))
                        .clickable { showDone = false }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Pending (${revisions.count { !it.completed }})",
                        color = if (!showDone) Color.Black else AppColors.TextSecondary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (showDone) AppColors.White else AppColors.Card, RoundedCornerShape(999.dp))
                        .border(1.dp, if (showDone) AppColors.White else AppColors.Hairline, RoundedCornerShape(999.dp))
                        .clickable { showDone = true }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Done (${revisions.count { it.completed }})",
                        color = if (showDone) Color.Black else AppColors.TextSecondary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
        ) {
            if (filtered.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp)
                        .background(AppColors.Card, RoundedCornerShape(20.dp))
                        .border(1.dp, AppColors.Hairline, RoundedCornerShape(20.dp))
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = AppColors.TextPrimary, modifier = Modifier.size(40.dp))
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (showDone) "No completed revisions yet" else "All caught up!",
                        color = AppColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Study tab থেকে যেকোনো chapter-এ blurting note বা খাতার ছবি add করলে adaptive 1-3-7-14-30 alarm এখানে আসবে।",
                        color = AppColors.TextMuted,
                        fontSize = 12.5.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                filtered.forEach { task ->
                    val isDue = !task.completed && task.dueAtMs <= nowMs
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .background(AppColors.Card, RoundedCornerShape(18.dp))
                            .border(1.dp, if (isDue) AppColors.Red else AppColors.Hairline, RoundedCornerShape(18.dp))
                            .animateContentSize()
                            .padding(15.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(if (isDue) AppColors.RedSoft else Color.Black, RoundedCornerShape(999.dp))
                                    .border(1.dp, if (isDue) AppColors.Red else AppColors.Hairline, RoundedCornerShape(999.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = task.intervalLabel,
                                    color = if (isDue) AppColors.Red else AppColors.TextSecondary,
                                    fontFamily = AppType.Mono,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = if (isDue) "Due now" else fmt.format(Date(task.dueAtMs)),
                                color = if (isDue) AppColors.Red else AppColors.TextMuted,
                                fontFamily = AppType.Mono,
                                fontSize = 11.sp
                            )
                        }

                        Spacer(Modifier.height(8.dp))
                        Text(task.subjectName, color = AppColors.TextMuted, fontSize = 12.sp)
                        Text("${task.chapterTitle} • ${task.partLabel}", color = AppColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)

                        if (task.blurtingSummary.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = task.blurtingSummary,
                                color = AppColors.TextSecondary,
                                fontSize = 12.5.sp,
                                modifier = Modifier.fillMaxWidth().background(Color.Black.copy(0.6f), RoundedCornerShape(10.dp)).padding(10.dp)
                            )
                        }
                        if (task.missedPoints.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Missed: ${task.missedPoints}",
                                color = AppColors.Red,
                                fontSize = 12.sp,
                                modifier = Modifier.fillMaxWidth().background(AppColors.RedSoft, RoundedCornerShape(10.dp)).padding(10.dp)
                            )
                        }

                        task.imagePath?.let { path ->
                            val bmp = remember(path) { BitmapFactory.decodeFile(path) }
                            if (bmp != null) {
                                Spacer(Modifier.height(8.dp))
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Note Photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(12.dp)).clickable { fullImagePath = path }
                                )
                            }
                        }

                        if (!task.completed) {
                            Spacer(Modifier.height(10.dp))
                            Text("How well did you recall? (Adaptive SM-2)", color = AppColors.TextMuted, fontSize = 11.sp)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                RatingBtn("Forgot", AppColors.Red, Modifier.weight(1f)) { applyAdaptiveRating(task, "forgot") }
                                RatingBtn("Hard", AppColors.TextSecondary, Modifier.weight(1f)) { applyAdaptiveRating(task, "hard") }
                                RatingBtn("Good", AppColors.White, Modifier.weight(1f)) { applyAdaptiveRating(task, "good") }
                                RatingBtn("Easy", AppColors.CheckGreen, Modifier.weight(1f)) { applyAdaptiveRating(task, "easy") }
                            }

                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        onUpdateRevisions(revisions.map { if (it.id == task.id) it.copy(completed = true) else it })
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.White, contentColor = Color.Black),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1.4f)
                                ) {
                                    Text("Mark Done", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                        .background(Color.Black, RoundedCornerShape(12.dp))
                                        .border(1.dp, AppColors.HairlineStrong, RoundedCornerShape(12.dp))
                                        .clickable { delayTarget = task },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Alarm, contentDescription = null, tint = AppColors.White, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Delay", fontFamily = AppType.Mono, color = AppColors.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }

    delayTarget?.let { task ->
        AlertDialog(
            onDismissRequest = { delayTarget = null },
            containerColor = AppColors.Card,
            title = { Text("Revision Delay (1-3-7-14-30)", color = AppColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${task.subjectName} • ${task.chapterTitle} কত সময় পর আবার remind করবে?",
                        color = AppColors.TextSecondary,
                        fontSize = 12.5.sp
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NotificationHelper.INTERVAL_STEPS.forEach { (label, delayMs) ->
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (label == task.intervalLabel) AppColors.RedSoft else Color.Black,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (label == task.intervalLabel) AppColors.Red else AppColors.HairlineStrong,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        val updatedTask = task.copy(
                                            intervalLabel = label,
                                            dueAtMs = System.currentTimeMillis() + delayMs
                                        )
                                        onUpdateRevisions(revisions.map { if (it.id == task.id) updatedTask else it })
                                        NotificationHelper.scheduleRevisionAlarm(context, updatedTask)
                                        Toast.makeText(context, "Delayed to +$label!", Toast.LENGTH_SHORT).show()
                                        delayTarget = null
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "+$label",
                                    fontFamily = AppType.Mono,
                                    color = if (label == task.intervalLabel) AppColors.Red else AppColors.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { delayTarget = null }) {
                    Text("Close", color = AppColors.TextMuted)
                }
            }
        )
    }

    fullImagePath?.let { path ->
        val bmp = remember(path) { BitmapFactory.decodeFile(path) }
        if (bmp != null) {
            Dialog(onDismissRequest = { fullImagePath = null }) {
                Box(
                    modifier = Modifier.fillMaxWidth().background(Color.Black, RoundedCornerShape(16.dp)).border(1.dp, AppColors.HairlineStrong, RoundedCornerShape(16.dp)).padding(8.dp)
                ) {
                    Image(bitmap = bmp.asImageBitmap(), contentDescription = "Full Photo", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth().height(420.dp))
                    IconButton(onClick = { fullImagePath = null }, modifier = Modifier.align(Alignment.TopEnd)) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun RatingBtn(label: String, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .background(Color.Black, RoundedCornerShape(8.dp))
            .border(1.dp, tint.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = tint, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
