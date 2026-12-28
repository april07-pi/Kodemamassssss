package com.example

import com.example.ui.buildSimulatorCsp
import com.example.ui.formatSimulatorHtml
import com.example.ui.generateCspNonce
import com.example.ui.isAllowedSimulatorNavigation
import com.example.ui.isAllowedSimulatorRequest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SimulatorCspTest {

    @Test
    fun `csp policy blocks external connections and unsafe inline scripts`() {
        val nonce = generateCspNonce()
        val otherNonce = generateCspNonce()
        assertNotEquals(nonce, otherNonce)

        val csp = buildSimulatorCsp(nonce)
        assertTrue(csp.contains("default-src 'none'"))
        assertTrue(csp.contains("script-src 'self'"))
        assertTrue(csp.contains("style-src 'self' 'nonce-$nonce'"))
        assertTrue(csp.contains("connect-src 'none'"))
        assertTrue(csp.contains("object-src 'none'"))
        assertTrue(csp.contains("base-uri 'none'"))
        assertTrue(csp.contains("form-action 'none'"))
        assertFalse(csp.contains("'unsafe-inline'"))
        assertFalse(csp.contains("'unsafe-eval'"))
    }

    @Test
    fun `formatSimulatorHtml injects csp meta and matching nonce across all modes`() {
        val nonce = "testNonce123456=="

        val emptyHtml = formatSimulatorHtml("", "", styleNonce = nonce)
        assertTrue(emptyHtml.contains("http-equiv=\"Content-Security-Policy\""))
        assertTrue(emptyHtml.contains("<style nonce=\"$nonce\">"))

        val fragmentHtml = formatSimulatorHtml("<h1>Sawubona</h1>", styleNonce = nonce)
        assertTrue(fragmentHtml.contains("http-equiv=\"Content-Security-Policy\""))
        assertTrue(fragmentHtml.contains("<style nonce=\"$nonce\">"))

        val codeHtml = formatSimulatorHtml("print('hello')", "hello", styleNonce = nonce)
        assertTrue(codeHtml.contains("http-equiv=\"Content-Security-Policy\""))
        assertTrue(codeHtml.contains("<style nonce=\"$nonce\">"))

        val fullDoc = "<!DOCTYPE html><html><head><title>Test</title></head><body>Hi</body></html>"
        val protectedFullDoc = formatSimulatorHtml(fullDoc, styleNonce = nonce)
        assertTrue(protectedFullDoc.contains("http-equiv=\"Content-Security-Policy\""))
        assertTrue(protectedFullDoc.indexOf("Content-Security-Policy") < protectedFullDoc.indexOf("<title>"))

        val fullDocNoHead = "<!DOCTYPE html><html><body>Hi</body></html>"
        val protectedNoHead = formatSimulatorHtml(fullDocNoHead, styleNonce = nonce)
        assertTrue(protectedNoHead.contains("<head>"))
        assertTrue(protectedNoHead.contains("http-equiv=\"Content-Security-Policy\""))
    }

    @Test
    fun `request and navigation guards block external and deceptive origins`() {
        assertTrue(isAllowedSimulatorNavigation("https://kodemamas.local/"))
        assertTrue(isAllowedSimulatorNavigation("https://kodemamas.local/index.html"))
        assertTrue(isAllowedSimulatorNavigation("about:blank"))

        assertFalse(isAllowedSimulatorNavigation("https://kodemamas.local.evil.com/"))
        assertFalse(isAllowedSimulatorNavigation("https://evil.example/script.js"))
        assertFalse(isAllowedSimulatorNavigation("http://kodemamas.local/"))
        assertFalse(isAllowedSimulatorNavigation("javascript:alert(1)"))
        assertFalse(isAllowedSimulatorNavigation("data:text/html,<script>alert(1)</script>"))
        assertFalse(isAllowedSimulatorNavigation(null))

        assertTrue(isAllowedSimulatorRequest("https://kodemamas.local/style.css"))
        assertTrue(isAllowedSimulatorRequest("data:image/png;base64,AAAA"))
        assertFalse(isAllowedSimulatorRequest("data:text/html,<script>alert(1)</script>"))
        assertFalse(isAllowedSimulatorRequest("https://fonts.googleapis.com/css2?family=Inter"))
        assertFalse(isAllowedSimulatorRequest("https://cdn.example.com/app.js"))
    }
}
