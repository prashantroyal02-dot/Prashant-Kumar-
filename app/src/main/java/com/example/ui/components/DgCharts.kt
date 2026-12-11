package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AttendanceStatus
import com.example.data.model.ClubGroup
import com.example.data.model.Meeting
import com.example.data.model.Member
import com.example.data.model.MemberStatus
import com.example.data.model.MonthlyGrowthPoint
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceHighest
import com.example.ui.theme.RoseInactive
import com.example.ui.theme.SlateTextSecondary
import kotlin.math.max

@Composable
fun MemberGrowthChartCard(
    points: List<MonthlyGrowthPoint>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        border = BorderStroke(1.dp, NavyOutline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Member Growth",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "6-month cumulative club trajectory",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateTextSecondary
                    )
                }
                val latest = points.lastOrNull()?.totalMembers ?: 0
                Text(
                    text = "$latest total",
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = JetBrainsMono,
                    color = CyanAccent
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (points.size < 2) {
                Text(
                    text = "Not enough history to plot growth.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateTextSecondary
                )
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    val maxVal = max(1, points.maxOf { it.totalMembers }).toFloat()
                    val padX = 16.dp.toPx()
                    val padTop = 14.dp.toPx()
                    val padBottom = 10.dp.toPx()
                    val usableW = size.width - padX * 2
                    val usableH = size.height - padTop - padBottom

                    // Horizontal guide lines
                    for (i in 0..3) {
                        val y = padTop + (usableH * i / 3f)
                        drawLine(
                            color = NavyOutline.copy(alpha = 0.65f),
                            start = Offset(padX, y),
                            end = Offset(size.width - padX, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    val coords = points.mapIndexed { idx, pt ->
                        val x = padX + (usableW * idx / (points.size - 1).toFloat())
                        val y = padTop + usableH * (1f - (pt.totalMembers / maxVal))
                        Offset(x, y)
                    }

                    val linePath = Path().apply {
                        moveTo(coords.first().x, coords.first().y)
                        for (i in 1 until coords.size) {
                            val prev = coords[i - 1]
                            val curr = coords[i]
                            val midX = (prev.x + curr.x) / 2f
                            cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                        }
                    }

                    val areaPath = Path().apply {
                        addPath(linePath)
                        lineTo(coords.last().x, padTop + usableH)
                        lineTo(coords.first().x, padTop + usableH)
                        close()
                    }

                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                ElectricBlue.copy(alpha = 0.35f),
                                Color.Transparent
                            ),
                            startY = padTop,
                            endY = padTop + usableH
                        )
                    )

                    drawPath(
                        path = linePath,
                        brush = Brush.horizontalGradient(listOf(ElectricBlue, CyanAccent)),
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )

                    coords.forEach { pt ->
                        drawCircle(
                            color = CyanAccent.copy(alpha = 0.28f),
                            radius = 7.dp.toPx(),
                            center = pt
                        )
                        drawCircle(
                            color = CyanAccent,
                            radius = 3.5.dp.toPx(),
                            center = pt
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    points.forEach { pt ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = pt.monthLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateTextSecondary
                            )
                            Text(
                                text = "${pt.totalMembers}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GroupPerformanceChartCard(
    groups: List<ClubGroup>,
    members: List<Member>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        border = BorderStroke(1.dp, NavyOutline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Group Performance",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Total vs active members per group",
                style = MaterialTheme.typography.bodySmall,
                color = SlateTextSecondary
            )
            Spacer(modifier = Modifier.height(14.dp))

            if (groups.isEmpty()) {
                Text(
                    text = "No groups available.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateTextSecondary
                )
            } else {
                val maxMembers = max(1, groups.maxOf { g -> members.count { it.groupId == g.id } })
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    groups.forEach { group ->
                        val groupMembers = members.filter { it.groupId == group.id }
                        val total = groupMembers.size
                        val active = groupMembers.count { it.status == MemberStatus.ACTIVE }
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = group.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "$active/$total active",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanAccent
                                )
                            }
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(12.dp)
                            ) {
                                drawRoundRect(
                                    color = NavySurfaceHighest,
                                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                    size = size
                                )
                                val totalRatio = total.toFloat() / maxMembers.toFloat()
                                val activeRatio = active.toFloat() / maxMembers.toFloat()
                                if (totalRatio > 0f) {
                                    drawRoundRect(
                                        color = ElectricBlue.copy(alpha = 0.45f),
                                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                        size = Size(size.width * totalRatio, size.height)
                                    )
                                }
                                if (activeRatio > 0f) {
                                    drawRoundRect(
                                        brush = Brush.horizontalGradient(listOf(ElectricBlue, CyanAccent)),
                                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                        size = Size(size.width * activeRatio, size.height)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MeetingAttendanceChartCard(
    meetings: List<Meeting>,
    modifier: Modifier = Modifier
) {
    val presentCount = meetings.sumOf { mtg -> mtg.attendance.values.count { it == AttendanceStatus.PRESENT } }
    val absentCount = meetings.sumOf { mtg -> mtg.attendance.values.count { it == AttendanceStatus.ABSENT } }
    val totalMarks = presentCount + absentCount
    val attendancePct = if (totalMarks > 0) (presentCount * 100) / totalMarks else 0

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        border = BorderStroke(1.dp, NavyOutline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Meeting Attendance",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Overall Present vs Absent rate across ${meetings.size} sessions",
                style = MaterialTheme.typography.bodySmall,
                color = SlateTextSecondary
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Box(
                    modifier = Modifier.size(116.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(116.dp)) {
                        val strokeW = 14.dp.toPx()
                        drawArc(
                            color = NavySurfaceHighest,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokeW)
                        )
                        if (totalMarks > 0) {
                            val presentSweep = (presentCount.toFloat() / totalMarks.toFloat()) * 360f
                            val absentSweep = 360f - presentSweep
                            if (absentSweep > 0f) {
                                drawArc(
                                    color = RoseInactive.copy(alpha = 0.85f),
                                    startAngle = -90f + presentSweep,
                                    sweepAngle = absentSweep,
                                    useCenter = false,
                                    style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                                )
                            }
                            if (presentSweep > 0f) {
                                drawArc(
                                    brush = Brush.sweepGradient(listOf(EmeraldActive, CyanAccent, EmeraldActive)),
                                    startAngle = -90f,
                                    sweepAngle = presentSweep,
                                    useCenter = false,
                                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                )
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$attendancePct%",
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Present",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateTextSecondary
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AttendanceLegendRow(
                        label = "Present",
                        count = presentCount,
                        color = EmeraldActive
                    )
                    AttendanceLegendRow(
                        label = "Absent",
                        count = absentCount,
                        color = RoseInactive
                    )
                    AttendanceLegendRow(
                        label = "Total Marks",
                        count = totalMarks,
                        color = ElectricBlue
                    )
                }
            }
        }
    }
}

@Composable
private fun AttendanceLegendRow(label: String, count: Int, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = SlateTextSecondary
            )
        }
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelLarge,
            fontFamily = JetBrainsMono,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
