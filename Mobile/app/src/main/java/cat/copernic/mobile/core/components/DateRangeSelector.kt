package cat.copernic.mobile.core.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * DATE RANGE SELECTOR COMPONENT
 * Allows user to select start and end dates for availability check.
 * Compact version with reduced padding and font sizes.
 *
 * @param startDate Currently selected start date
 * @param endDate Currently selected end date
 * @param onStartDateChange Callback when start date changes
 * @param onEndDateChange Callback when end date changes
 * @param dateFormatter Formatter for displaying dates
 * @param minDate Minimum selectable date (usually today)
 * @param maxDate Maximum selectable date (usually 1 month from today)
 * @param modifier Modifier for styling
 */
@Suppress("UnusedPrivateProperty")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateRangeSelector(
    startDate: LocalDate,
    endDate: LocalDate,
    onStartDateChange: (LocalDate) -> Unit,
    onEndDateChange: (LocalDate) -> Unit,
    dateFormatter: DateTimeFormatter,
    minDate: LocalDate,
    maxDate: LocalDate,
    modifier: Modifier = Modifier
) {
    // State for showing/hiding date picker dialogs
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    // Container card for the date selector
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)  // Reduced padding for compact look
        ) {
            // Section title - smaller font
            Text(
                text = "Select rental period",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(8.dp))  // Reduced spacing

            // Start date selector row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showStartPicker = true }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "From:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = startDate.format(dateFormatter),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // End date selector row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showEndPicker = true }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "To:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = endDate.format(dateFormatter),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    // Start Date Picker Dialog with constraints
    if (showStartPicker) {
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            onDateSelected = { selectedDate ->
                selectedDate?.let { newDate ->
                    // Ensure date is not before minDate
                    val validStartDate = if (newDate.isBefore(minDate)) minDate else newDate
                    onStartDateChange(validStartDate)

                    // If end date is before new start date, update it
                    if (endDate.isBefore(validStartDate)) {
                        onEndDateChange(validStartDate.plusDays(1))
                    }
                }
                showStartPicker = false
            },
            minDate = minDate,      // Cannot select before today
            maxDate = maxDate       // Cannot select after max date
        )
    }

    // End Date Picker Dialog with constraints
    if (showEndPicker) {
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            onDateSelected = { selectedDate ->
                selectedDate?.let { newDate ->
                    // Ensure end date is not before start date
                    val validEndDate = if (newDate.isBefore(startDate)) {
                        startDate.plusDays(1)  // Set to next day if invalid
                    } else {
                        newDate
                    }
                    onEndDateChange(validEndDate)
                }
                showEndPicker = false
            },
            minDate = startDate.plusDays(1),  // At least one day after start
            maxDate = startDate.plusMonths(1)  // Max one month rental period
        )
    }
}