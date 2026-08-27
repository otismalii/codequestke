package com.example.domain.engine

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.domain.model.CodeExecutionResult
import com.example.domain.model.TestCase
import com.example.domain.model.TestResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

class CodeExecutionEngine(private val context: Context) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var webView: WebView? = null

    init {
        mainHandler.post {
            try {
                webView = WebView(context.applicationContext).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = false
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.databaseEnabled = false
                    webViewClient = WebViewClient()
                }
            } catch (e: Exception) {
                // Headless fallback
            }
        }
    }

    suspend fun executeCodeWithTests(
        userCode: String,
        testCases: List<TestCase>
    ): CodeExecutionResult = withContext(Dispatchers.Main) {
        val startTime = System.currentTimeMillis()
        
        suspendCancellableCoroutine { continuation ->
            val isDone = AtomicBoolean(false)
            val logsList = mutableListOf<String>()
            val testResults = mutableListOf<TestResult>()

            try {
                val wv = webView ?: WebView(context.applicationContext).apply {
                    settings.javaScriptEnabled = true
                    webViewClient = WebViewClient()
                }

                val jsBridge = object {
                    @JavascriptInterface
                    fun log(message: String) {
                        logsList.add(message)
                    }

                    @JavascriptInterface
                    fun recordTestResult(name: String, passed: Boolean, expected: String, actual: String, message: String) {
                        testResults.add(
                            TestResult(
                                testName = name,
                                passed = passed,
                                expected = expected,
                                actual = actual,
                                message = if (message.isEmpty()) null else message
                            )
                        )
                    }

                    @JavascriptInterface
                    fun onComplete(success: Boolean, errorMsg: String) {
                        if (isDone.compareAndSet(false, true)) {
                            val duration = System.currentTimeMillis() - startTime
                            continuation.resume(
                                CodeExecutionResult(
                                    isSuccess = success && testResults.all { it.passed },
                                    outputLogs = logsList.toList(),
                                    error = if (errorMsg.isEmpty()) null else errorMsg,
                                    testResults = testResults.toList(),
                                    executionTimeMs = duration
                                )
                            )
                        }
                    }
                }

                wv.addJavascriptInterface(jsBridge, "AndroidBridge")

                // Build Sandboxed Execution Harness
                val testCasesJson = JSONArray().apply {
                    testCases.forEach { tc ->
                        put(JSONObject().apply {
                            put("name", tc.name)
                            put("inputCode", tc.inputCode)
                            put("expectedOutput", tc.expectedOutput)
                        })
                    }
                }.toString()

                val executionScript = """
                    (function() {
                        const logs = [];
                        const originalLog = console.log;
                        const originalError = console.error;
                        
                        console.log = function(...args) {
                            const formatted = args.map(a => typeof a === 'object' ? JSON.stringify(a) : String(a)).join(' ');
                            AndroidBridge.log(formatted);
                            logs.push(formatted);
                        };
                        console.error = function(...args) {
                            const formatted = args.map(a => typeof a === 'object' ? JSON.stringify(a) : String(a)).join(' ');
                            AndroidBridge.log("ERR: " + formatted);
                        };

                        try {
                            // Execute user code in scope
                            ${userCode}

                            const testCases = ${testCasesJson};
                            let allPassed = true;

                            for (let i = 0; i < testCases.length; i++) {
                                const tc = testCases[i];
                                if (!tc.inputCode || tc.inputCode.trim() === '') {
                                    // Output or prediction check
                                    const actual = logs.length > 0 ? logs[logs.length - 1] : "";
                                    const expected = tc.expectedOutput.trim();
                                    const passed = actual.trim() === expected || (logs.join('\n').trim().includes(expected));
                                    if (!passed) allPassed = false;
                                    AndroidBridge.recordTestResult(tc.name, passed, expected, actual, passed ? "" : "Mismatch");
                                } else {
                                    try {
                                        const actualVal = eval(tc.inputCode);
                                        const actualStr = typeof actualVal === 'object' ? JSON.stringify(actualVal) : String(actualVal);
                                        const expectedStr = tc.expectedOutput.trim();
                                        const passed = actualStr === expectedStr || (actualStr.replace(/\s+/g, '') === expectedStr.replace(/\s+/g, ''));
                                        if (!passed) allPassed = false;
                                        AndroidBridge.recordTestResult(tc.name, passed, expectedStr, actualStr, passed ? "" : "Expected " + expectedStr + " but got " + actualStr);
                                    } catch (testErr) {
                                        allPassed = false;
                                        AndroidBridge.recordTestResult(tc.name, false, tc.expectedOutput, "Error: " + testErr.message, testErr.message);
                                    }
                                }
                            }

                            AndroidBridge.onComplete(allPassed, "");
                        } catch (globalErr) {
                            AndroidBridge.log("Runtime Error: " + globalErr.message);
                            AndroidBridge.onComplete(false, globalErr.message);
                        }
                    })();
                """.trimIndent()

                val html = "<!DOCTYPE html><html><head></head><body><script>$executionScript</script></body></html>"
                wv.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)

                // Timeout safety guard (3.5 seconds)
                mainHandler.postDelayed({
                    if (isDone.compareAndSet(false, true)) {
                        continuation.resume(
                            CodeExecutionResult(
                                isSuccess = false,
                                outputLogs = logsList.toList(),
                                error = "Execution timed out (3500ms limit). Check for infinite loops.",
                                testResults = testResults.toList(),
                                executionTimeMs = 3500L
                            )
                        )
                    }
                }, 3500)

            } catch (e: Exception) {
                if (isDone.compareAndSet(false, true)) {
                    continuation.resume(
                        CodeExecutionResult(
                            isSuccess = false,
                            outputLogs = listOf("Failed to initialize sandbox: ${e.message}"),
                            error = e.message ?: "Unknown sandbox error",
                            testResults = emptyList(),
                            executionTimeMs = 0
                        )
                    )
                }
            }
        }
    }
}
