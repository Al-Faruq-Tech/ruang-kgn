package com.ujereading.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ujereading.app.data.network.ActiveDay
import com.ujereading.app.ui.theme.*
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.*

/**
 * Streak Calendar Component
 * Displays monthly calendar with highlighted active reading days
 */
@Composable
fun StreakCalendar(
    currentStreak: Int,
    longestStreak: Int,
    activeDays: List<ActiveDay>,
    currentMonth: YearMonth,
    onMonthChange: (YearMonth) -> Unit,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceHomeLight),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header with streak stats
            StreakStatsHeader(currentStreak = currentStreak, longestStreak = longestStreak)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Month navigation
            MonthNavigator(
                currentMonth = currentMonth,
                onPreviousMonth = { onMonthChange(currentMonth.minusMonths(1)) },
                onNextMonth = { onMonthChange(currentMonth.plusMonths(1)) }
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Calendar grid
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PrimaryOrange, modifier = Modifier.size(32.dp))
                }
            } else {
                CalendarGrid(
                    yearMonth = currentMonth,
                    activeDays = activeDays
                )
            }
        }
    }
}

@Composable
private fun StreakStatsHeader(
    currentStreak: Int,
    longestStreak: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Current Streak
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        if (currentStreak > 0) PrimaryOrange.copy(alpha = 0.15f)
                        else Color.Gray.copy(alpha = 0.1f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = "Streak",
                    tint = if (currentStreak > 0) PrimaryOrange else Color.Gray,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "$currentStreak Hari",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )
                )
                Text(
                    text = "Streak Saat Ini",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                )
            }
        }
        
        // Longest Streak
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "$longestStreak Hari",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextMain
                )
            )
            Text(
                text = "Terpanjang",
                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
            )
        }
    }
}

@Composable
private fun MonthNavigator(
    currentMonth: YearMonth,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    val monthName = currentMonth.month.getDisplayName(TextStyle.FULL, Locale("id", "ID"))
    val year = currentMonth.year
    val canGoNext = currentMonth.isBefore(YearMonth.now())
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPreviousMonth) {
            Icon(
                imageVector = Icons.Default.ChevronLeft,
                contentDescription = "Bulan Sebelumnya",
                tint = TextMuted
            )
        }
        
        Text(
            text = "$monthName $year",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = TextMain
            )
        )
        
        IconButton(
            onClick = onNextMonth,
            enabled = canGoNext
        ) {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Bulan Selanjutnya",
                tint = if (canGoNext) TextMuted else Color.Transparent
            )
        }
    }
}

@Composable
private fun CalendarGrid(
    yearMonth: YearMonth,
    activeDays: List<ActiveDay>
) {
    val daysOfWeek = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
    val firstDayOfMonth = yearMonth.atDay(1)
    val lastDayOfMonth = yearMonth.atEndOfMonth()
    val daysInMonth = yearMonth.lengthOfMonth()
    
    // Get day of week (1 = Monday, 7 = Sunday)
    val startDayOfWeek = firstDayOfMonth.dayOfWeek.value
    
    // Create set of active day numbers for quick lookup
    val activeDayNumbers = activeDays.map { it.day }.toSet()
    val activeDayMap = activeDays.associateBy { it.day }
    
    val today = LocalDate.now()
    val isCurrentMonth = yearMonth == YearMonth.from(today)
    
    Column {
        // Day headers
        Row(modifier = Modifier.fillMaxWidth()) {
            daysOfWeek.forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextMuted,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Calendar days
        var dayCounter = 1
        val totalCells = ((startDayOfWeek - 1) + daysInMonth + (7 - ((startDayOfWeek - 1 + daysInMonth) % 7)) % 7)
        val numRows = (totalCells + 6) / 7
        
        repeat(numRows) { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                repeat(7) { dayOfWeek ->
                    val cellIndex = week * 7 + dayOfWeek
                    val dayNumber = cellIndex - (startDayOfWeek - 2)
                    
                    if (dayNumber in 1..daysInMonth) {
                        val isActive = dayNumber in activeDayNumbers
                        val isToday = isCurrentMonth && dayNumber == today.dayOfMonth
                        val activeDay = activeDayMap[dayNumber]
                        
                        CalendarDayCell(
                            day = dayNumber,
                            isActive = isActive,
                            isToday = isToday,
                            readingMinutes = activeDay?.readingMinutes ?: 0,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        // Empty cell
                        Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                    }
                }
            }
            
            if (week < numRows - 1) {
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: Int,
    isActive: Boolean,
    isToday: Boolean,
    readingMinutes: Int,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = when {
            isActive && readingMinutes >= 30 -> PrimaryOrange
            isActive -> PrimaryOrange.copy(alpha = 0.6f)
            else -> Color.Transparent
        },
        animationSpec = tween(300),
        label = "bgColor"
    )
    
    val textColor = when {
        isActive -> Color.White
        else -> TextMain
    }
    
    val scale by animateFloatAsState(
        targetValue = if (isActive) 1f else 0.9f,
        animationSpec = tween(200),
        label = "scale"
    )
    
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(backgroundColor)
            .then(
                if (isToday && !isActive) {
                    Modifier.border(2.dp, PrimaryOrange, CircleShape)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = day.toString(),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = if (isActive || isToday) FontWeight.Bold else FontWeight.Normal,
                    color = textColor,
                    fontSize = 12.sp
                )
            )
            
            // Show fire icon for high activity days
            if (isActive && readingMinutes >= 30) {
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(10.dp)
                )
            }
        }
    }
}
