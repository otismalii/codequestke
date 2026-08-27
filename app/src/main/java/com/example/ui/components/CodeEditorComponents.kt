package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.CodeExecutionResult
import com.example.ui.theme.*

@Composable
fun CodeEditorView(
    code: String,
    onCodeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    fontSize: Int = 14,
    readOnly: Boolean = false
) {
    val lines = remember(code) { code.lines() }
    val lineCount = lines.size.coerceAtLeast(1)
    val horizontalScrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(CodeCanvas)
            .border(1.dp, BorderSubtle, RoundedCornerShape(8.dp))
    ) {
        // Editor Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceDarkVariant)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(EmeraldPrimary)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "javascript.js",
                    fontFamily = CodeFontFamily,
                    fontSize = 11.sp,
                    color = TextMediumEmphasis
                )
            }
            Text(
                text = "$lineCount lines",
                fontFamily = CodeFontFamily,
                fontSize = 11.sp,
                color = TextMediumEmphasis
            )
        }

        // Editor Body with Gutter & Monospace Text
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            // Line numbers Gutter
            Column(
                modifier = Modifier
                    .width(36.dp)
                    .padding(end = 6.dp),
                horizontalAlignment = Alignment.End
            ) {
                for (i in 1..lineCount) {
                    Text(
                        text = "$i",
                        fontFamily = CodeFontFamily,
                        fontSize = fontSize.sp,
                        lineHeight = (fontSize + 6).sp,
                        color = TextSubtleEmphasis
                    )
                }
            }

            // Code Text Field with syntax styling
            Box(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(horizontalScrollState)
                    .padding(end = 8.dp)
            ) {
                BasicTextField(
                    value = code,
                    onValueChange = onCodeChange,
                    readOnly = readOnly,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("code_input_field"),
                    textStyle = TextStyle(
                        fontFamily = CodeFontFamily,
                        fontSize = fontSize.sp,
                        lineHeight = (fontSize + 6).sp,
                        color = TextHighEmphasis
                    ),
                    cursorBrush = SolidColor(EmeraldPrimary)
                )
            }
        }
    }
}

@Composable
fun ConsoleOutputView(
    result: CodeExecutionResult?,
    isExecuting: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = CodeCanvas),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(BorderSubtle))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Terminal,
                        contentDescription = "Console",
                        tint = CyanSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "CONSOLE OUTPUT",
                        fontFamily = CodeFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextHighEmphasis
                    )
                }
                if (result != null) {
                    Text(
                        text = "${result.executionTimeMs}ms",
                        fontFamily = CodeFontFamily,
                        fontSize = 11.sp,
                        color = TextMediumEmphasis
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (isExecuting) {
                Row(
                    modifier = Modifier.padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = CyanSecondary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Executing in isolated local runtime...",
                        fontFamily = CodeFontFamily,
                        fontSize = 12.sp,
                        color = TextMediumEmphasis
                    )
                }
            } else if (result == null) {
                Text(
                    text = "Press 'Run Code' to execute and verify tests locally.",
                    fontFamily = CodeFontFamily,
                    fontSize = 12.sp,
                    color = TextMediumEmphasis
                )
            } else {
                // Display Output Logs
                if (result.outputLogs.isNotEmpty()) {
                    Text(
                        text = "Output:",
                        fontFamily = CodeFontFamily,
                        fontSize = 11.sp,
                        color = TextMediumEmphasis
                    )
                    result.outputLogs.forEach { logLine ->
                        val isErr = logLine.startsWith("ERR:") || logLine.startsWith("Runtime Error")
                        Text(
                            text = "> $logLine",
                            fontFamily = CodeFontFamily,
                            fontSize = 12.sp,
                            color = if (isErr) CoralDanger else Color(0xFF7EE787)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Display Error if any
                if (result.error != null) {
                    Text(
                        text = "Error: ${result.error}",
                        fontFamily = CodeFontFamily,
                        fontSize = 12.sp,
                        color = CoralDanger,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Display Test Case Assertions
                if (result.testResults.isNotEmpty()) {
                    Divider(color = BorderSubtle, modifier = Modifier.padding(vertical = 6.dp))
                    Text(
                        text = "Test Results (${result.testResults.count { it.passed }}/${result.testResults.size} Passed):",
                        fontFamily = CodeFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (result.isSuccess) EmeraldPrimary else AmberAccent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    result.testResults.forEach { tr ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (tr.passed) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                contentDescription = if (tr.passed) "Passed" else "Failed",
                                tint = if (tr.passed) EmeraldPrimary else CoralDanger,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = tr.testName,
                                    fontFamily = CodeFontFamily,
                                    fontSize = 12.sp,
                                    color = TextHighEmphasis
                                )
                                if (!tr.passed) {
                                    Text(
                                        text = "Expected: ${tr.expected} | Got: ${tr.actual}",
                                        fontFamily = CodeFontFamily,
                                        fontSize = 11.sp,
                                        color = CoralDanger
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
