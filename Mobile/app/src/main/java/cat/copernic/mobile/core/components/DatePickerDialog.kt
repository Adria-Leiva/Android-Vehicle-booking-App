package cat.copernic.mobile.core.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import java.time.LocalDate
import java.util.concurrent.TimeUnit

/**
 * DATE PICKER DIALOG COMPONENT
 * Shows a material date picker for selecting a date.
 * Restricts selection to dates between minDate and maxDate.
 *
 * @param onDismissRequest Callback when dialog is dismissed
 * @param onDateSelected Callback when a date is selected
 * @param minDate Minimum selectable date
 * @param maxDate Maximum selectable date
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerDialog(
    onDismissRequest: () -> Unit,
    onDateSelected: (LocalDate?) -> Unit,
    minDate: LocalDate,
    maxDate: LocalDate?
) {
    // Convert dates to milliseconds for comparison
    val minMillis = minDate.toEpochDay() * 86400000
    val maxMillis = maxDate?.toEpochDay()?.times(86400000)

    // State for the date picker with date constraints
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = null,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                // Check minimum date constraint
                if (utcTimeMillis < minMillis) return false

                // Check maximum date constraint if defined
                if (maxMillis != null && utcTimeMillis > maxMillis) return false

                // Date is within allowed range
                return true
            }
        }
    )

    // Date Picker Dialog
    DatePickerDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        // Convert milliseconds to days since epoch, then to LocalDate
                        val selectedDate = LocalDate.ofEpochDay(
                            TimeUnit.MILLISECONDS.toDays(millis)
                        )
                        onDateSelected(selectedDate)
                    } ?: onDateSelected(null)  // No date selected
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    ) {
        // The actual date picker UI with constraints
        DatePicker(state = datePickerState)
    }
}