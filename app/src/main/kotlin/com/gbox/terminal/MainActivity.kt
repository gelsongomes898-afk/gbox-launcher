package com.gbox.terminal

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Web
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.gbox.terminal.core.designsystem.GboxColors
import com.gbox.terminal.core.designsystem.GboxTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class WorkspaceMode(val label: String) {
    TERMINAL("Terminal"),
    SPLIT("Dividido"),
    PREVIEW("Preview")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.BLACK),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.BLACK)
        )
        setContent {
            GboxTheme {
                GboxWorkspaceScreen()
            }
        }
    }
}

@Composable
fun GboxWorkspaceScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val workspaceRoot = remember {
        File(context.filesDir, "workspace").apply {
            if (!exists()) mkdirs()
            val demoFile = File(this, "index.html")
            if (!demoFile.exists()) {
                demoFile.writeText(DEFAULT_LAUNCHER_HTML)
            }
        }
    }

    var currentDir by remember { mutableStateOf(workspaceRoot) }
    var mode by remember { mutableStateOf(WorkspaceMode.SPLIT) }
    var commandInput by remember { mutableStateOf("") }
    var previewVersion by remember { mutableIntStateOf(0) }

    val logs = remember {
        mutableStateListOf(
            "GBOX Terminal v0.1 [AMOLED Neon]",
            "Workspace: ${workspaceRoot.absolutePath}",
            "Dica: digite 'ls', 'cat index.html' ou edite index.html e clique em Atualizar no Preview."
        )
    }

    fun executeCommand(raw: String) {
        val cmd = raw.trim()
        if (cmd.isEmpty()) return
        logs.add("${currentDir.name} $ $cmd")
        commandInput = ""

        if (cmd == "clear") {
            logs.clear()
            return
        }

        if (cmd == "cd" || cmd.startsWith("cd ")) {
            val target = cmd.removePrefix("cd").trim()
            val nextDir = when {
                target.isEmpty() || target == "~" -> workspaceRoot
                target == ".." -> currentDir.parentFile ?: currentDir
                else -> File(currentDir, target).canonicalFile
            }
            if (nextDir.exists() && nextDir.isDirectory) {
                currentDir = nextDir
            } else {
                logs.add("cd: diretório não encontrado: $target")
            }
            return
        }

        scope.launch {
            val output = withContext(Dispatchers.IO) {
                try {
                    val process = ProcessBuilder("sh", "-c", cmd)
                        .directory(currentDir)
                        .redirectErrorStream(true)
                        .start()
                    val text = process.inputStream.bufferedReader().readText()
                    process.waitFor()
                    text.ifBlank { "(ok)" }
                } catch (e: Exception) {
                    "Erro: ${e.message}"
                }
            }
            output.lines().forEach { line -> logs.add(line) }
            previewVersion++
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GboxColors.AmoledBlack)
            .systemBarsPadding()
    ) {
        // Barra Superior
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(GboxColors.SurfaceDark)
                .border(0.5.dp, GboxColors.BorderDim)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Terminal,
                    contentDescription = null,
                    tint = GboxColors.NeonPurple,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "GBOX",
                    color = GboxColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 15.sp
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                WorkspaceMode.entries.forEach { item ->
                    val selected = mode == item
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) GboxColors.NeonPurple.copy(alpha = 0.22f) else GboxColors.SurfaceElevated)
                            .border(
                                1.dp,
                                if (selected) GboxColors.NeonPurple else GboxColors.BorderDim,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { mode = item }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = item.label,
                            color = if (selected) GboxColors.NeonGlow else GboxColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Área Principal (Terminal + Preview)
        Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (mode == WorkspaceMode.TERMINAL || mode == WorkspaceMode.SPLIT) {
                TerminalPane(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    currentFolderName = currentDir.name,
                    logs = logs,
                    commandInput = commandInput,
                    onCommandChange = { commandInput = it },
                    onExecute = { executeCommand(commandInput) },
                    onQuickInsert = { snippet -> commandInput += snippet }
                )
            }

            if (mode == WorkspaceMode.SPLIT) {
                HorizontalDivider(color = GboxColors.NeonPurple.copy(alpha = 0.5f), thickness = 1.dp)
            }

            if (mode == WorkspaceMode.PREVIEW || mode == WorkspaceMode.SPLIT) {
                PreviewPane(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    indexFile = File(workspaceRoot, "index.html"),
                    version = previewVersion,
                    onReload = { previewVersion++ }
                )
            }
        }
    }
}

@Composable
fun TerminalPane(
    modifier: Modifier = Modifier,
    currentFolderName: String,
    logs: List<String>,
    commandInput: String,
    onCommandChange: (String) -> Unit,
    onExecute: () -> Unit,
    onQuickInsert: (String) -> Unit
) {
    val listState = rememberLazyListState()

    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) listState.animateScrollToItem(logs.lastIndex)
    }

    Column(
        modifier = modifier
            .background(GboxColors.AmoledBlack)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            items(logs) { line ->
                val color = when {
                    line.contains(" $ ") -> GboxColors.NeonGlow
                    line.startsWith("Erro") -> GboxColors.ErrorRed
                    line.startsWith("GBOX") -> GboxColors.TerminalGreen
                    else -> GboxColors.TextPrimary
                }
                Text(
                    text = line,
                    color = color,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }

        // Barra rápida estilo Termux
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("ls -la", "pwd", "cat index.html", "clear").forEach { shortcut ->
                Text(
                    text = shortcut,
                    color = GboxColors.NeonGlow,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(GboxColors.SurfaceElevated)
                        .border(0.5.dp, GboxColors.BorderDim, RoundedCornerShape(6.dp))
                        .clickable { onQuickInsert(shortcut) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Prompt de Entrada
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(GboxColors.SurfaceDark)
                .border(1.dp, GboxColors.NeonPurple.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$currentFolderName $ ",
                color = GboxColors.TerminalGreen,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            BasicTextField(
                value = commandInput,
                onValueChange = onCommandChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = GboxColors.TextPrimary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp
                ),
                cursorBrush = SolidColor(GboxColors.NeonPurple),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onExecute() }),
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onExecute,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Executar",
                    tint = GboxColors.NeonPurple
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PreviewPane(
    modifier: Modifier = Modifier,
    indexFile: File,
    version: Int,
    onReload: () -> Unit
) {
    Column(modifier = modifier.background(GboxColors.SurfaceDark)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(GboxColors.SurfaceElevated)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Web,
                    contentDescription = null,
                    tint = GboxColors.NeonMagenta,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "PREVIEW • ${indexFile.name}",
                    color = GboxColors.TextSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp
                )
            }
            IconButton(onClick = onReload, modifier = Modifier.size(24.dp)) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Atualizar Preview",
                    tint = GboxColors.NeonGlow,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                WebView(ctx).apply {
                    setBackgroundColor(AndroidColor.BLACK)
                    settings.javaScriptEnabled = true
                    settings.allowFileAccess = true
                    settings.domStorageEnabled = true
                    webViewClient = WebViewClient()
                }
            },
            update = { webView ->
                webView.loadUrl("file://${indexFile.absolutePath}?v=$version")
            }
        )
    }
}

private val DEFAULT_LAUNCHER_HTML = """
<!DOCTYPE html>
<html lang="pt-BR">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<style>
  body { margin:0; background:#000; color:#f5f3ff; font-family:sans-serif; padding:20px; }
  .header { font-size:18px; font-weight:bold; color:#c084fc; margin-bottom:14px; }
  .grid { display:grid; grid-template-columns:repeat(3, 1fr); gap:12px; }
  .app { background:#110e1b; border:1px solid #a855f7; border-radius:14px; padding:14px 8px; text-align:center; font-size:12px; }
  .app:active { background:#2e1065; }
</style>
</head>
<body>
  <div class="header">Meu Launcher (Preview)</div>
  <div class="grid">
    <div class="app" onclick="alert('Terminal!')">Terminal</div>
    <div class="app" onclick="alert('Arquivos!')">Arquivos</div>
    <div class="app" onclick="alert('Config!')">Config</div>
  </div>
</body>
</html>
""".trimIndent()
