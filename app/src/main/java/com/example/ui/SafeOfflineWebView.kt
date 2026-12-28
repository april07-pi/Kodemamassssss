package com.example.ui

import android.os.Build
import android.os.Handler
import android.os.Looper
import android.text.Html
import android.view.View
import android.util.Base64
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import java.io.ByteArrayInputStream
import java.security.SecureRandom
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.MamaTeal

internal const val SIMULATOR_BASE_URL = "https://kodemamas.local/"
private val SIMULATOR_ORIGIN = SIMULATOR_BASE_URL.trimEnd('/')
private val cspNonceRandom = SecureRandom()

internal fun generateCspNonce(): String {
    val bytes = ByteArray(16)
    cspNonceRandom.nextBytes(bytes)
    return Base64.encodeToString(bytes, Base64.NO_WRAP)
}

/**
 * Strict Content Security Policy for the offline simulator WebView.
 * Blocks all external connections, plugins, base-uri overrides, form actions,
 * and unauthorized inline scripts. Only app-generated `<style>` tags carrying
 * the matching per-render [styleNonce] are permitted.
 */
internal fun buildSimulatorCsp(styleNonce: String): String {
    return "default-src 'none'; " +
        "script-src 'self'; " +
        "style-src 'self' 'nonce-$styleNonce'; " +
        "img-src 'self' data:; " +
        "font-src 'self'; " +
        "connect-src 'none'; " +
        "object-src 'none'; " +
        "base-uri 'none'; " +
        "form-action 'none'; " +
        "upgrade-insecure-requests;"
}

internal fun isAllowedSimulatorNavigation(url: String?): Boolean {
    if (url.isNullOrBlank()) return false
    return url == SIMULATOR_ORIGIN ||
        url.startsWith(SIMULATOR_BASE_URL) ||
        url == "about:blank"
}

internal fun isAllowedSimulatorRequest(url: String?): Boolean {
    if (url.isNullOrBlank()) return false
    val lower = url.lowercase()
    return url == SIMULATOR_ORIGIN ||
        url.startsWith(SIMULATOR_BASE_URL) ||
        url == "about:blank" ||
        lower.startsWith("data:image/")
}

internal fun injectCspIntoFullDocument(html: String, cspMetaTag: String): String {
    val headOpenMatch = Regex("<head\\b[^>]*>", RegexOption.IGNORE_CASE).find(html)
    if (headOpenMatch != null) {
        val insertIndex = headOpenMatch.range.last + 1
        return html.substring(0, insertIndex) + "\n  $cspMetaTag" + html.substring(insertIndex)
    }
    val htmlOpenMatch = Regex("<html\\b[^>]*>", RegexOption.IGNORE_CASE).find(html)
    if (htmlOpenMatch != null) {
        val insertIndex = htmlOpenMatch.range.last + 1
        return html.substring(0, insertIndex) +
            "\n<head>\n  $cspMetaTag\n</head>" +
            html.substring(insertIndex)
    }
    return "<head>\n  $cspMetaTag\n</head>\n$html"
}

/**
 * Normalizes HTML fragments and non-HTML code snippets (Python, Kotlin, JS, CSS)
 * into clean, well-formed HTML documents protected by a strict CSP so Chromium
 * parses safely offline without external requests or unauthorized inline scripts.
 */
fun formatSimulatorHtml(
    rawCode: String,
    consoleOutput: String = "",
    styleNonce: String = generateCspNonce()
): String {
    val cspPolicy = buildSimulatorCsp(styleNonce)
    val cspMetaTag = """<meta http-equiv="Content-Security-Policy" content="$cspPolicy" />"""
    val trimmed = rawCode.trim()
    if (trimmed.isEmpty()) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8" />
              $cspMetaTag
              <meta name="viewport" content="width=device-width, initial-scale=1.0" />
              <style nonce="$styleNonce">
                body { font-family: sans-serif; margin: 20px; color: #475569; background: #ffffff; }
              </style>
            </head>
            <body>
              <p>Write or edit code, then tap <strong>Run &amp; Verify Code</strong> to preview it here.</p>
            </body>
            </html>
        """.trimIndent()
    }

    val lower = trimmed.lowercase()
    val hasFullDocument = lower.contains("<!doctype") || lower.contains("<html")
    if (hasFullDocument) {
        return injectCspIntoFullDocument(trimmed, cspMetaTag)
    }

    val htmlIndicators = listOf(
        "<body", "<head", "<h1", "<h2", "<h3", "<p>", "<p ",
        "<div", "<span", "<ul", "<ol", "<li", "<form", "<input",
        "<button", "<section", "<header", "<footer", "<nav", "<table", "<style"
    )
    val looksLikeHtml = htmlIndicators.any { lower.contains(it) }
    if (looksLikeHtml) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8" />
              $cspMetaTag
              <meta name="viewport" content="width=device-width, initial-scale=1.0" />
              <style nonce="$styleNonce">
                body { font-family: -apple-system, Roboto, sans-serif; margin: 16px; color: #0f172a; background: #ffffff; line-height: 1.5; }
              </style>
            </head>
            <body>
              $trimmed
            </body>
            </html>
        """.trimIndent()
    }

    val escapedCode = Html.escapeHtml(trimmed)
    val escapedOutput = Html.escapeHtml(
        consoleOutput.trim().ifEmpty { "Ready in offline simulator. Tap Run to execute." }
    )
    return """
        <!DOCTYPE html>
        <html>
        <head>
          <meta charset="utf-8" />
          $cspMetaTag
          <meta name="viewport" content="width=device-width, initial-scale=1.0" />
          <style nonce="$styleNonce">
            body { font-family: -apple-system, Roboto, sans-serif; margin: 16px; background: #f8fafc; color: #0f172a; }
            .card { background: #ffffff; border: 1px solid #cbd5e1; border-radius: 12px; padding: 14px; margin-bottom: 12px; }
            .label { font-size: 11px; font-weight: 700; text-transform: uppercase; letter-spacing: 0.05em; color: #0f766e; margin-bottom: 6px; }
            pre { margin: 0; white-space: pre-wrap; word-break: break-word; font-family: monospace; font-size: 13px; line-height: 1.45; }
            .console { background: #0f172a; color: #a7f3d0; border-radius: 10px; padding: 12px; }
          </style>
        </head>
        <body>
          <div class="card">
            <div class="label">Simulator Output</div>
            <div class="console"><pre>$escapedOutput</pre></div>
          </div>
          <div class="card">
            <div class="label">Active Code</div>
            <pre>$escapedCode</pre>
          </div>
        </body>
        </html>
    """.trimIndent()
}

/**
 * Lifecycle-safe offline WebView wrapper with:
 * - explicit Compose `onRelease` teardown (`stopLoading`, `clearHistory`, `removeAllViews`, `destroy`)
 * - deduplicated `loadDataWithBaseURL` updates via `view.tag`
 * - software layer rendering to prevent virtualized/emulator Chromium GPU rasterizer crashes
 * - `onRenderProcessGone` handling + native Compose fallback card with one-tap reload recovery
 */
@Composable
fun SafeOfflineWebView(
    rawCode: String,
    consoleOutput: String = "",
    reloadTrigger: Int = 0,
    onRequestReload: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val renderedHtml = remember(rawCode, consoleOutput) {
        formatSimulatorHtml(rawCode, consoleOutput)
    }

    var rendererCrashed by remember { mutableStateOf(false) }
    var webViewUnavailable by remember { mutableStateOf(false) }
    var reloadGeneration by remember { mutableIntStateOf(0) }
    var activeWebView by remember { mutableStateOf<WebView?>(null) }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    LaunchedEffect(reloadTrigger) {
        if (reloadTrigger > 0) {
            if (rendererCrashed || webViewUnavailable || activeWebView == null) {
                rendererCrashed = false
                webViewUnavailable = false
                reloadGeneration += 1
            } else {
                activeWebView?.let { wv ->
                    try {
                        wv.tag = renderedHtml
                        wv.loadDataWithBaseURL(
                            "https://kodemamas.local/",
                            renderedHtml,
                            "text/html",
                            "UTF-8",
                            null
                        )
                    } catch (_: Throwable) {
                        rendererCrashed = true
                    }
                }
            }
        }
    }

    if (rendererCrashed || webViewUnavailable) {
        NativeSimulatorFallbackPane(
            rawCode = rawCode,
            consoleOutput = consoleOutput,
            onReloadClick = {
                rendererCrashed = false
                webViewUnavailable = false
                reloadGeneration += 1
                onRequestReload()
            },
            modifier = modifier
        )
    } else {
        Box(modifier = modifier) {
            key(reloadGeneration) {
                AndroidView(
                    factory = { context ->
                        try {
                            WebView(context).apply {
                                setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    setRendererPriorityPolicy(
                                        WebView.RENDERER_PRIORITY_IMPORTANT,
                                        false
                                    )
                                }
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.loadWithOverviewMode = true
                                settings.useWideViewPort = true
                                settings.allowFileAccess = false
                                settings.allowContentAccess = false
                                settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW

                                webChromeClient = WebChromeClient()
                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?
                                    ): Boolean {
                                        val reqUrl = request?.url?.toString() ?: return true
                                        return !isAllowedSimulatorNavigation(reqUrl)
                                    }

                                    override fun shouldInterceptRequest(
                                        view: WebView?,
                                        request: WebResourceRequest?
                                    ): WebResourceResponse? {
                                        val reqUrl = request?.url?.toString()
                                        if (!isAllowedSimulatorRequest(reqUrl)) {
                                            return WebResourceResponse(
                                                "text/plain",
                                                "UTF-8",
                                                403,
                                                "Blocked by offline security policy",
                                                emptyMap(),
                                                ByteArrayInputStream(ByteArray(0))
                                            )
                                        }
                                        return super.shouldInterceptRequest(view, request)
                                    }

                                    override fun onRenderProcessGone(
                                        view: WebView?,
                                        detail: RenderProcessGoneDetail?
                                    ): Boolean {
                                        mainHandler.post {
                                            if (activeWebView === view) {
                                                activeWebView = null
                                            }
                                            try {
                                                view?.webChromeClient = null
                                                view?.stopLoading()
                                                view?.removeAllViews()
                                                view?.destroy()
                                            } catch (_: Throwable) {
                                            }
                                            rendererCrashed = true
                                        }
                                        return true
                                    }
                                }
                                tag = renderedHtml
                                loadDataWithBaseURL(
                                    "https://kodemamas.local/",
                                    renderedHtml,
                                    "text/html",
                                    "UTF-8",
                                    null
                                )
                                activeWebView = this
                            }
                        } catch (_: Throwable) {
                            mainHandler.post { webViewUnavailable = true }
                            FrameLayout(context)
                        }
                    },
                    update = { view ->
                        val webView = view as? WebView ?: return@AndroidView
                        if (webView.tag != renderedHtml) {
                            webView.tag = renderedHtml
                            webView.loadDataWithBaseURL(
                                "https://kodemamas.local/",
                                renderedHtml,
                                "text/html",
                                "UTF-8",
                                null
                            )
                        }
                    },
                    onRelease = { view ->
                        val webView = view as? WebView ?: return@AndroidView
                        if (activeWebView === webView) {
                            activeWebView = null
                        }
                        try {
                            webView.webChromeClient = null
                            webView.stopLoading()
                            webView.clearHistory()
                            webView.removeAllViews()
                            webView.destroy()
                        } catch (_: Throwable) {
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun NativeSimulatorFallbackPane(
    rawCode: String,
    consoleOutput: String,
    onReloadClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFE6FFFA),
            border = BorderStroke(1.dp, MamaTeal.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Icon(
                    imageVector = Icons.Default.Laptop,
                    contentDescription = "Offline Simulator",
                    tint = MamaTeal,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Offline Preview Mode",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = "Showing native simulator output safely. Tap reload to reopen the browser view.",
                    fontSize = 12.sp,
                    color = Color(0xFF475569)
                )
            }
        }

        if (consoleOutput.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF0F172A),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = consoleOutput,
                    color = Color(0xFFA7F3D0),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = rawCode.ifBlank { "// No code entered yet" },
                color = Color(0xFF1E293B),
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(12.dp)
            )
        }

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = onReloadClick,
                colors = ButtonDefaults.buttonColors(containerColor = MamaTeal),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("reload_webview_fallback_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Reload Browser Preview",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
