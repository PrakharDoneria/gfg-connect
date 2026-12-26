package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SubmissionsHeatmapData
import com.example.ui.theme.GfgBorderHairline
import com.example.ui.theme.GfgGreenMint
import com.example.ui.theme.GfgGreenPrimary
import com.example.ui.theme.GfgGreenTint
import com.example.ui.theme.GfgSurfaceElevated
import com.example.ui.theme.GfgTextMuted
import com.example.ui.theme.GfgTextPrimary
import com.example.ui.theme.GfgTextSecondary
import com.example.ui.theme.HeatmapLevel0
import com.example.ui.theme.HeatmapLevel1
import com.example.ui.theme.HeatmapLevel2
import com.example.ui.theme.HeatmapLevel3
import com.example.ui.theme.HeatmapLevel4
import com.example.ui.theme.TabularNumberStyle
import java.util.Calendar
import java.util.Locale

private val MONTH_LABELS = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
)

private fun heatmapColorForCount(count: Int): Color = when {
    count <= 0 -> HeatmapLevel0
    count == 1 -> HeatmapLevel1
    count <= 3 -> HeatmapLevel2
    count <= 6 -> HeatmapLevel3
    else -> HeatmapLevel4
}

@Composable
fun SubmissionHeatmapCard(
    heatmap: SubmissionsHeatmapData?,
    selectedYear: String,
    selectedMonth: String,
    availableYears: List<String>,
    isLoading: Boolean,
    onYearSelected: (String) -> Unit,
    onMonthSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    GfgCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = "Submission Heatmap",
                    style = MaterialTheme.typography.titleMedium,
                    color = GfgTextPrimary,
                )
                val subtitle = if (heatmap == null) {
                    "Year $selectedYear"
                } else if (selectedMonth.isNotBlank()) {
                    val mIdx = selectedMonth.toIntOrNull()?.minus(1)?.coerceIn(0, 11) ?: 0
                    "${heatmap.totalSubmissions} submissions in ${MONTH_LABELS[mIdx]} $selectedYear"
                } else {
                    "${heatmap.totalSubmissions} submissions • ${heatmap.activeDays} active days"
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = GfgTextMuted,
                )
            }
            if (heatmap != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = heatmap.totalSubmissions.toString(),
                            style = TabularNumberStyle.copy(fontSize = 18.sp),
                            color = GfgGreenMint,
                        )
                        Text(
                            text = "TOTAL",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = GfgTextMuted,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Year selector chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            availableYears.forEach { yr ->
                val active = yr == selectedYear
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) GfgGreenTint else GfgSurfaceElevated)
                        .border(1.dp, if (active) GfgGreenPrimary else GfgBorderHairline, RoundedCornerShape(10.dp))
                        .clickable { onYearSelected(yr) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = yr,
                        style = TabularNumberStyle.copy(fontSize = 12.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium),
                        color = if (active) GfgGreenMint else GfgTextSecondary,
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Month filter chips (All Year + Jan..Dec)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val allSelected = selectedMonth.isBlank()
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (allSelected) GfgGreenPrimary else GfgSurfaceElevated)
                    .clickable { onMonthSelected("") }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
            ) {
                Text(
                    text = "All Year",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (allSelected) Color.White else GfgTextSecondary,
                )
            }
            MONTH_LABELS.forEachIndexed { idx, label ->
                val mVal = String.format(Locale.US, "%02d", idx + 1)
                val active = selectedMonth == mVal
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) GfgGreenPrimary else GfgSurfaceElevated)
                        .clickable { onMonthSelected(mVal) }
                        .padding(horizontal = 11.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) Color.White else GfgTextSecondary,
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        if (isLoading) {
            ShimmerBox(modifier = Modifier.fillMaxWidth().height(98.dp), cornerRadius = 10.dp)
        } else {
            val yearInt = selectedYear.toIntOrNull() ?: 2026
            val dailyMap = heatmap?.dailyCounts.orEmpty()
            val monthFilterInt = selectedMonth.toIntOrNull()

            if (monthFilterInt != null && monthFilterInt in 1..12) {
                MonthHeatmapGrid(year = yearInt, month1Based = monthFilterInt, dailyCounts = dailyMap)
            } else {
                YearHeatmapGrid(year = yearInt, dailyCounts = dailyMap)
            }
        }

        Spacer(Modifier.height(10.dp))

        // 5-step Legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Less", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = GfgTextMuted)
            Spacer(Modifier.width(6.dp))
            listOf(HeatmapLevel0, HeatmapLevel1, HeatmapLevel2, HeatmapLevel3, HeatmapLevel4).forEach { color ->
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(color)
                )
                Spacer(Modifier.width(3.dp))
            }
            Spacer(Modifier.width(3.dp))
            Text("More", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = GfgTextMuted)
        }
    }
}

@Composable
private fun YearHeatmapGrid(year: Int, dailyCounts: Map<String, Int>) {
    val weeks = remember(year, dailyCounts) {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, Calendar.JANUARY, 1)
        }
        val firstDayOffset = cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY // 0..6
        val daysInYear = if (cal.getActualMaximum(Calendar.DAY_OF_YEAR) == 366) 366 else 365
        val cells = MutableList<Pair<String, Int>?>(firstDayOffset) { null }
        for (dayOfYear in 1..daysInYear) {
            val m = cal.get(Calendar.MONTH) + 1
            val d = cal.get(Calendar.DAY_OF_MONTH)
            val key = String.format(Locale.US, "%04d-%02d-%02d", year, m, d)
            cells.add(key to (dailyCounts[key] ?: 0))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        cells.chunked(7)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        weeks.forEach { week ->
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                for (rowIdx in 0 until 7) {
                    val cell = week.getOrNull(rowIdx)
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                if (cell == null) Color.Transparent else heatmapColorForCount(cell.second)
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthHeatmapGrid(year: Int, month1Based: Int, dailyCounts: Map<String, Int>) {
    val days = remember(year, month1Based, dailyCounts) {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, month1Based - 1, 1)
        }
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        (1..daysInMonth).map { d ->
            val key = String.format(Locale.US, "%04d-%02d-%02d", year, month1Based, d)
            val count = dailyCounts[key] ?: dailyCounts[key.trimStart('0')] ?: 0
            d to count
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        days.chunked(7).forEach { rowDays ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                rowDays.forEach { (dayNum, count) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(heatmapColorForCount(count))
                            .border(
                                1.dp,
                                if (count > 0) GfgGreenPrimary.copy(alpha = 0.5f) else GfgBorderHairline.copy(alpha = 0.5f),
                                RoundedCornerShape(8.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = dayNum.toString(),
                                style = TabularNumberStyle.copy(fontSize = 10.sp),
                                color = if (count > 0) Color.White else GfgTextMuted,
                            )
                            if (count > 0) {
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                    color = GfgGreenMint,
                                )
                            }
                        }
                    }
                }
                repeat(7 - rowDays.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
