package com.example.ui

import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.BuildProject
import com.example.ui.theme.CodeBg
import com.example.ui.theme.CodeFunction
import com.example.ui.theme.MamaAmber
import com.example.ui.theme.MamaCoral
import com.example.ui.theme.MamaTeal

import androidx.compose.ui.platform.LocalContext

@Composable
fun BuildsScreens(
    viewModel: MainViewModel,
    langCode: String = "en",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val projects by viewModel.allProjects.collectAsState()
    val starterTemplates = remember(projects) {
        val t = projects.filter { it.isTemplate }
        t.ifEmpty { projects }
    }
    val savedBuilds = remember(projects) { projects.filter { !it.isTemplate } }

    val defaultTemplateCode = remember {
        "<!DOCTYPE html>\n<html>\n<head>\n  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n  <title>Mama Lerato Spaza</title>\n  <style>\n    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; background: #FFFBF5; margin: 0; padding: 16px; color: #333; }\n    .header { background: #00796B; color: white; padding: 20px; border-radius: 12px; text-align: center; margin-bottom: 20px; box-shadow: 0 4px 10px rgba(0,0,0,0.1); }\n    .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 16px; }\n    .card { background: white; border-radius: 12px; padding: 16px; border: 1px solid #E2E8F0; text-align: center; }\n    .price { font-size: 20px; font-weight: bold; color: #E65100; margin: 8px 0; }\n    button { background: #FF6F61; color: white; border: none; padding: 10px 16px; border-radius: 8px; font-weight: bold; cursor: pointer; width: 100%; }\n    .cart-box { background: white; border-radius: 12px; padding: 16px; margin-top: 24px; border: 2px dashed #00796B; }\n  </style>\n</head>\n<body>\n  <div class=\"header\">\n    <h1 style=\"margin:0;\">🥖 Mama Lerato's Spaza</h1>\n    <p style=\"margin:4px 0 0;\">Fresh Bakes & Daily Essentials</p>\n  </div>\n  <div class=\"grid\">\n    <div class=\"card\">\n      <h3>Golden Scone</h3>\n      <div class=\"price\">R 12.00</div>\n      <button onclick=\"addToCart('Scone', 12)\">Add to Order</button>\n    </div>\n    <div class=\"card\">\n      <h3>Artisan Chai Tea</h3>\n      <div class=\"price\">R 18.00</div>\n      <button onclick=\"addToCart('Chai Tea', 18)\">Add to Order</button>\n    </div>\n    <div class=\"card\">\n      <h3>Farm Fresh Eggs (6)</h3>\n      <div class=\"price\">R 22.00</div>\n      <button onclick=\"addToCart('Eggs 6pk', 22)\">Add to Order</button>\n    </div>\n  </div>\n  <div class=\"cart-box\">\n    <h3>🛒 Your Order</h3>\n    <p id=\"cart-items\">No items yet.</p>\n    <h2 id=\"cart-total\">Total: R 0.00</h2>\n  </div>\n  <script>\n    let total = 0;\n    let items = [];\n    function addToCart(name, price) {\n      items.push(name);\n      total += price;\n      document.getElementById('cart-items').innerText = items.join(', ');\n      document.getElementById('cart-total').innerText = 'Total: R ' + total.toFixed(2);\n    }\n  </script>\n</body>\n</html>"
    }

    var activeProjectTitle by remember { mutableStateOf("Mama's Spaza Shop Storefront") }
    var activeTemplateResetCode by remember { mutableStateOf(defaultTemplateCode) }
    var activeCode by remember { mutableStateOf(defaultTemplateCode) }

    var selectedViewMode by remember { mutableIntStateOf(0) } // 0: Editor, 1: Computer Desktop Preview
    var consoleLogs by remember { mutableStateOf("Server ready. Running on http://kodemamas.local:3000\nLoaded initial Spaza storefront template.") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("builds_screen")
    ) {
        // 1. Header & Project Templates / Saved Builds Bar
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text(
                text = com.example.ui.theme.Localization.translate("code_studio", langCode),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = com.example.ui.theme.Localization.translate("compiler_sandbox", langCode),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Templates Picker
            Text(text = com.example.ui.theme.Localization.translate("starter_templates", langCode), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 16.dp)
            ) {
                items(starterTemplates) { proj ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (activeProjectTitle == proj.title) MamaTeal.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (activeProjectTitle == proj.title) BorderStroke(1.5.dp, MamaTeal) else null,
                        modifier = Modifier.clickable {
                            activeProjectTitle = proj.title
                            activeTemplateResetCode = proj.code
                            activeCode = proj.code
                            consoleLogs = "Loaded template: ${proj.title}\nReady to preview in simulator."
                        }
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(text = proj.title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(text = proj.category, fontSize = 11.sp, color = MamaCoral)
                        }
                    }
                }
            }

            if (savedBuilds.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = com.example.ui.theme.Localization.translate("saved_builds", langCode),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MamaTeal
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 16.dp)
                ) {
                    items(savedBuilds) { proj ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MamaAmber.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, MamaAmber.copy(alpha = 0.5f)),
                            modifier = Modifier.clickable {
                                activeProjectTitle = proj.title
                                activeTemplateResetCode = proj.code
                                activeCode = proj.code
                                consoleLogs = "Loaded saved build: ${proj.title}"
                            }
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)) {
                                Text(text = proj.title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(text = proj.category, fontSize = 10.5.sp, color = MamaAmber)
                            }
                        }
                    }
                }
            }
        }

        // 2. View Mode Tabs: Editor vs Desktop Browser Preview
        TabRow(
            selectedTabIndex = selectedViewMode,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Tab(
                selected = selectedViewMode == 0,
                onClick = { selectedViewMode = 0 },
                text = {
                    AutoFitText(
                        text = com.example.ui.theme.Localization.translate("code_editor", langCode),
                        maxFontSize = 12.5.sp,
                        minFontSize = 9.5.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                },
                icon = { Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
            Tab(
                selected = selectedViewMode == 1,
                onClick = {
                    selectedViewMode = 1
                    val time = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
                    consoleLogs = "[$time] Compiled ${activeCode.lines().size} lines of code.\n[$time] Rendered into Desktop Simulator view."
                },
                text = {
                    AutoFitText(
                        text = com.example.ui.theme.Localization.translate("emulator_preview", langCode) + " 🖥️",
                        maxFontSize = 12.5.sp,
                        minFontSize = 9.5.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                },
                icon = { Icon(Icons.Default.Laptop, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
        }

        // 3. Main Workspace Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (selectedViewMode == 0) {
                // Code Editor View
                Column(modifier = Modifier.fillMaxSize()) {
                    // Syntax insertion bar with beginner symbol keys
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1E2632))
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val symbols = listOf("<", ">", "/", "=", "\"\"")
                        symbols.forEach { sym ->
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MamaAmber.copy(alpha = 0.24f),
                                modifier = Modifier.clickable { activeCode += sym }
                            ) {
                                Text(
                                    text = sym,
                                    color = MamaAmber,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                        val tags = listOf("<button>", "<h1>", "<div>", "<span>", "<style>", "<script>", "alert('')")
                        tags.forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color.White.copy(alpha = 0.12f),
                                modifier = Modifier.clickable { activeCode += "\n" + tag }
                            ) {
                                Text(
                                    text = tag,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Monospace Code Editor
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(CodeBg)
                            .padding(12.dp)
                    ) {
                        BasicTextField(
                            value = activeCode,
                            onValueChange = { activeCode = it },
                            textStyle = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                color = Color(0xFFF8F8F2),
                                lineHeight = 18.sp
                            ),
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("ide_code_editor")
                        )
                    }

                    // Terminal Console Output Drawer
                    Surface(
                        color = Color(0xFF161A22),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Terminal, contentDescription = null, tint = CodeFunction, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Terminal Console", color = CodeFunction, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                }
                                Text("Online/Offline Simulator", color = Color.Gray, fontSize = 10.sp)
                            }
                            Text(
                                text = consoleLogs,
                                color = Color(0xFFD1D5DB),
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.verticalScroll(rememberScrollState())
                            )
                        }
                    }
                }
            } else {
                // Desktop Computer Browser Simulator View
                BuildDesktopSimulator(
                    code = activeCode,
                    url = "https://kodemamas-spaza.internal:3000",
                    onReload = {
                        val time = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
                        consoleLogs = "[$time] Reloaded desktop simulator: 200 OK."
                    }
                )
            }
        }

        // 4. Studio Action Controls Bar
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        activeCode = activeTemplateResetCode
                        consoleLogs = "Restored template code for $activeProjectTitle."
                        Toast.makeText(context, com.example.ui.theme.Localization.translate("reset_code", langCode), Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = com.example.ui.theme.Localization.translate("reset_code", langCode),
                        tint = MamaAmber
                    )
                }

                OutlinedButton(
                    onClick = {
                        viewModel.saveProject(
                            title = activeProjectTitle,
                            code = activeCode,
                            language = "html",
                            category = "Custom Build"
                        )
                        consoleLogs += "\nProject saved locally in Room database!"
                        Toast.makeText(context, "Saved: $activeProjectTitle", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .heightIn(min = 44.dp)
                ) {
                    Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    AutoFitText(
                        text = com.example.ui.theme.Localization.translate("save", langCode),
                        maxFontSize = 13.sp,
                        minFontSize = 9.5.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }

                Button(
                    onClick = {
                        val time = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
                        consoleLogs = "[$time] Built successfully: 0 warnings.\n[$time] Simulator live on desktop monitor."
                        selectedViewMode = 1
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MamaCoral),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .heightIn(min = 44.dp)
                        .testTag("execute_simulator_button")
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    AutoFitText(
                        text = com.example.ui.theme.Localization.translate("run_code", langCode),
                        maxFontSize = 13.sp,
                        minFontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }
        }
    }
}

/**
 * Desktop Computer Monitor Frame with Traffic Lights and Address Bar
 */
@Composable
fun BuildDesktopSimulator(
    code: String,
    url: String,
    onReload: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE2E8F0))
            .padding(12.dp)
            .testTag("computer_desktop_simulator")
    ) {
        Card(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Monitor Window Titlebar
                Surface(
                    color = Color(0xFFF1F5F9),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Traffic light buttons
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(modifier = Modifier.size(11.dp).clip(CircleShape).background(Color(0xFFFF5F56)))
                            Box(modifier = Modifier.size(11.dp).clip(CircleShape).background(Color(0xFFFFBD2E)))
                            Box(modifier = Modifier.size(11.dp).clip(CircleShape).background(Color(0xFF27C93F)))
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // URL Bar
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = MamaTeal,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = url,
                                    fontSize = 12.sp,
                                    color = Color(0xFF475569),
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(
                            onClick = onReload,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reload", modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Divider(color = Color(0xFFE2E8F0))

                // WebView Container
                Box(modifier = Modifier.fillMaxSize().weight(1f)) {
                    AndroidView(
                        factory = { context ->
                            WebView(context).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.loadWithOverviewMode = true
                                settings.useWideViewPort = true
                                webViewClient = WebViewClient()
                                webChromeClient = WebChromeClient()
                                loadDataWithBaseURL("https://kodemamas.local/", code, "text/html", "UTF-8", null)
                            }
                        },
                        update = { webView ->
                            webView.loadDataWithBaseURL("https://kodemamas.local/", code, "text/html", "UTF-8", null)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
