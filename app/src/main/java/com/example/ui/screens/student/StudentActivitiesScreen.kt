package com.example.ui.screens.student

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ActivityEntity
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.CreamBorder
import com.example.ui.theme.DoneBlue
import com.example.ui.theme.DoneBlueSoft
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MaroonPrimary
import com.example.ui.theme.MaroonSoft
import com.example.ui.theme.ScoutBrown
import com.example.util.Formatters

@Composable
fun StudentActivitiesScreen(
    activities: List<ActivityEntity>
) {
    val upcoming = activities.filter { !it.isDone }
    val done = activities.filter { it.isDone }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Jadwal & Kegiatan", style = MaterialTheme.typography.headlineSmall, color = InkDark)
                Text(
                    "Agenda latihan mingguan, perkemahan, dan pelantikan Penggalang. Kegiatan selesai ditandai biru.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryBadgeCard(
                    count = upcoming.size,
                    label = "Mendatang",
                    container = MaroonSoft,
                    content = MaroonPrimary,
                    modifier = Modifier.weight(1f)
                )
                SummaryBadgeCard(
                    count = done.size,
                    label = "Selesai",
                    container = DoneBlueSoft,
                    content = DoneBlue,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (activities.isEmpty()) {
            item {
                EmptyStateBox(
                    icon = Icons.Filled.CalendarMonth,
                    title = "Belum ada jadwal",
                    message = "Pembina belum menambahkan jadwal latihan atau perkemahan."
                )
            }
        } else {
            if (upcoming.isNotEmpty()) {
                item {
                    Text("Agenda Mendatang", style = MaterialTheme.typography.titleMedium, color = InkDark)
                }
                items(upcoming, key = { it.id }) { act ->
                    ActivityItemCard(activity = act)
                }
            }
            if (done.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    Text("Sudah Selesai", style = MaterialTheme.typography.titleMedium, color = DoneBlue)
                }
                items(done, key = { it.id }) { act ->
                    ActivityItemCard(activity = act)
                }
            }
        }
    }
}

@Composable
fun ActivityItemCard(
    activity: ActivityEntity,
    trailingActions: (@Composable () -> Unit)? = null
) {
    val isDone = activity.isDone
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = if (isDone) DoneBlueSoft.copy(alpha = 0.55f) else com.example.ui.theme.GlassWhite,
        borderColor = if (isDone) DoneBlue.copy(alpha = 0.4f) else CreamBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(
                text = if (isDone) "Selesai" else activity.category,
                containerColor = if (isDone) DoneBlue else GoldSoft,
                contentColor = if (isDone) com.example.ui.theme.PureWhite else ScoutBrown,
                icon = if (isDone) Icons.Filled.CheckCircle else Icons.Filled.Schedule
            )
            Text(
                text = Formatters.formatIsoDate(activity.date),
                style = MaterialTheme.typography.labelMedium,
                color = if (isDone) DoneBlue else MaroonPrimary,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = activity.title,
            style = MaterialTheme.typography.titleMedium,
            color = InkDark
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = activity.description,
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Filled.AccessTime, contentDescription = null, tint = if (isDone) DoneBlue else ScoutBrown, modifier = Modifier.size(14.dp))
                Text(activity.time, style = MaterialTheme.typography.labelSmall, color = InkDark)
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = if (isDone) DoneBlue else MaroonPrimary, modifier = Modifier.size(14.dp))
            Text(activity.location, style = MaterialTheme.typography.bodySmall, color = InkMuted)
        }
        if (trailingActions != null) {
            Spacer(Modifier.height(10.dp))
            trailingActions()
        }
    }
}

@Composable
private fun SummaryBadgeCard(
    count: Int,
    label: String,
    container: androidx.compose.ui.graphics.Color,
    content: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = container
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(count.toString(), style = MaterialTheme.typography.headlineMedium, color = content, fontWeight = FontWeight.ExtraBold)
            Text(label, style = MaterialTheme.typography.labelMedium, color = content)
        }
    }
}
