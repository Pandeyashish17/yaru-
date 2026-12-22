package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PdfGoToPageDialog(
    currentPageOneBased: Int,
    pageCount: Int,
    onConfirmPageIndex: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val initialText = currentPageOneBased.coerceIn(1, pageCount.coerceAtLeast(1)).toString()
    var inputValue by remember {
        mutableStateOf(
            TextFieldValue(
                text = initialText,
                selection = TextRange(0, initialText.length)
            )
        )
    }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    val parsedPage = inputValue.text.trim().toIntOrNull()
    val isValid = parsedPage != null && parsedPage in 1..pageCount
    val showRangeError = inputValue.text.isNotEmpty() && !isValid

    fun submit() {
        val page = parsedPage ?: return
        if (page in 1..pageCount) {
            onConfirmPageIndex(page - 1)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Go to Page",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Enter page number (1 – $pageCount)",
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = inputValue,
                    onValueChange = { next ->
                        val digitsOnly = next.text.filter { it.isDigit() }
                        if (digitsOnly.length <= 6) {
                            inputValue = next.copy(text = digitsOnly)
                        }
                    },
                    singleLine = true,
                    isError = showRangeError,
                    label = { Text("Page number") },
                    supportingText = if (showRangeError) {
                        { Text("Please enter a number between 1 and $pageCount") }
                    } else null,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Go
                    ),
                    keyboardActions = KeyboardActions(onGo = { submit() }),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .focusRequester(focusRequester)
                        .testTag("pdf_go_to_page_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { submit() },
                enabled = isValid,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("pdf_go_to_page_confirm_btn")
            ) {
                Text("Go")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}
