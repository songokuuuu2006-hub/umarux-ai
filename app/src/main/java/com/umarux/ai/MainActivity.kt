package com.umarux.ai

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

private val Bg = Color(0xFF061A12)
private val Panel = Color(0xFF0C2E21)
private val Card = Color(0xFF103827)
private val Green = Color(0xFF22C55E)
private val Gold = Color(0xFFF5C451)
private val MainText = Color(0xFFF3FAF6)
private val Muted = Color(0xFF9FC2B0)

data class ChatMessage(val role: String, val text: String)
class ChatThread(
    val id: String = UUID.randomUUID().toString(),
    var title: String = "محادثة جديدة",
    val messages: MutableList<ChatMessage> = mutableStateListOf()
)

class MainActivity : ComponentActivity() {
    private val threads = mutableStateListOf<ChatThread>()
    private var activeId by mutableStateOf("")
    private var language by mutableStateOf("darija")
    private var sending by mutableStateOf(false)
    private var drawerOpen by mutableStateOf(false)
    private var errorText by mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadChats()
        if (threads.isEmpty()) newChat()
        if (threads.none { it.id == activeId }) activeId = threads.first().id

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Green, secondary = Gold, background = Bg,
                    surface = Panel, onBackground = MainText, onSurface = MainText
                )
            ) {
                MainScreen()
            }
        }
    }

    private fun activeChat() = threads.firstOrNull { it.id == activeId }

    private fun newChat() {
        val chat = ChatThread()
        threads.add(0, chat)
        activeId = chat.id
        saveChats()
    }

    private fun saveChats() {
        val root = JSONArray()
        threads.forEach { chat ->
            val item = JSONObject().put("id", chat.id).put("title", chat.title)
            val messages = JSONArray()
            chat.messages.forEach { messages.put(JSONObject().put("role", it.role).put("text", it.text)) }
            item.put("messages", messages)
            root.put(item)
        }
        getSharedPreferences("umarux_ai", Context.MODE_PRIVATE).edit()
            .putString("chats", root.toString()).putString("active", activeId)
            .putString("language", language).apply()
    }

    private fun loadChats() {
        val prefs = getSharedPreferences("umarux_ai", Context.MODE_PRIVATE)
        language = prefs.getString("language", "darija") ?: "darija"
        activeId = prefs.getString("active", "") ?: ""
        val raw = prefs.getString("chats", null) ?: return
        try {
            val root = JSONArray(raw)
            for (i in 0 until root.length()) {
                val item = root.getJSONObject(i)
                val chat = ChatThread(item.optString("id"), item.optString("title", "محادثة جديدة"))
                val msgs = item.optJSONArray("messages") ?: JSONArray()
                for (j in 0 until msgs.length()) {
                    val msg = msgs.getJSONObject(j)
                    chat.messages.add(ChatMessage(msg.optString("role"), msg.optString("text")))
                }
                threads.add(chat)
            }
        } catch (_: Exception) { threads.clear() }
    }

    private fun sendMessage(text: String) {
        val clean = text.trim()
        val chat = activeChat() ?: return
        if (clean.isEmpty() || sending) return
        chat.messages.add(ChatMessage("user", clean))
        if (chat.title == "محادثة جديدة") chat.title = clean.take(34)
        saveChats()
        sending = true
        errorText = ""
        lifecycleScope.launch {
            try {
                val reply = withContext(Dispatchers.IO) { askUmarux(chat.messages.toList(), language) }
                chat.messages.add(ChatMessage("model", reply))
                saveChats()
            } catch (e: Exception) {
                errorText = e.message ?: "تعذر الاتصال بالخادم. تحقق من الإنترنت وحاول مجدداً."
            } finally {
                sending = false
            }
        }
    }

    private fun askUmarux(history: List<ChatMessage>, lang: String): String {
        val contents = JSONArray()
        history.takeLast(12).forEach { msg ->
            contents.put(JSONObject()
                .put("role", if (msg.role == "user") "user" else "model")
                .put("parts", JSONArray().put(JSONObject().put("text", msg.text))))
        }
        val languagePrompt = when (lang) {
            "fr" -> "Réponds en français simple. Explique progressivement et aide l'élève à comprendre."
            "en" -> "Answer in clear, simple English. Explain step by step and help the student understand."
            else -> "جاوب بالدارجة المغربية الواضحة. شرح بشوية وبأمثلة، وساعد التلميذ يفهم قبل ما تعطيه الجواب."
        }
        val body = JSONObject()
            .put("contents", contents)
            .put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", languagePrompt))))
        val connection = (URL("https://umarux-ai.netlify.app/.netlify/functions/chat").openConnection() as HttpURLConnection)
        connection.requestMethod = "POST"
        connection.connectTimeout = 20000
        connection.readTimeout = 60000
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
        connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        val status = connection.responseCode
        val stream = if (status in 200..299) connection.inputStream else connection.errorStream
        val response = stream.bufferedReader().use { it.readText() }
        connection.disconnect()
        val json = JSONObject(response)
        if (status !in 200..299) throw IllegalStateException(json.optString("error", "خطأ في الخادم ($status)"))
        val candidates = json.optJSONArray("candidates") ?: JSONArray()
        val parts = candidates.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")
            ?: throw IllegalStateException("ما وصلنيش رد واضح، عاود صيفط السؤال.")
        return buildString {
            for (i in 0 until parts.length()) append(parts.optJSONObject(i)?.optString("text", "").orEmpty())
        }.trim().ifBlank { "ما وصلنيش رد واضح، عاود صيفط السؤال." }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun MainScreen() {
        val context = LocalContext.current
        val chat = activeChat()
        val listState = rememberLazyListState()
        var draft by remember { mutableStateOf(intent.getStringExtra("curriculum_prompt") ?: "") }
        val snackbar = remember { SnackbarHostState() }

        LaunchedEffect(Unit) {
            val initialPrompt = draft.trim()
            if (initialPrompt.isNotEmpty()) {
                draft = ""
                sendMessage(initialPrompt)
            }
        }
        val drawerState = rememberDrawerState(DrawerValue.Closed)

        LaunchedEffect(chat?.messages?.size, sending) {
            if (chat != null && chat.messages.isNotEmpty()) listState.animateScrollToItem(chat.messages.size - 1)
        }
        LaunchedEffect(drawerOpen) {
            if (drawerOpen) drawerState.open() else drawerState.close()
        }
        LaunchedEffect(errorText) {
            if (errorText.isNotBlank()) snackbar.showSnackbar(errorText)
        }
        BackHandler(drawerOpen) { drawerOpen = false }

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = Panel,
                    modifier = Modifier.width(310.dp)
                ) {
                    Text("محادثاتك", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(18.dp))
                    Button(onClick = { newChat(); drawerOpen = false },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Bg)) {
                        Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("محادثة جديدة")
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = .1f), modifier = Modifier.padding(vertical = 10.dp))
                    LazyColumn {
                        items(threads, key = { it.id }) { item ->
                            Row(
                                Modifier.fillMaxWidth().clickable { activeId = item.id; saveChats(); drawerOpen = false }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Chat, null, tint = if (item.id == activeId) Green else Muted)
                                Spacer(Modifier.width(12.dp))
                                Text(item.title, color = MainText, maxLines = 1, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text("UMARUX AI · نفهمك قبل ما نجاوبك", color = Muted, fontSize = 12.sp,
                        modifier = Modifier.align(Alignment.CenterHorizontally).padding(16.dp))
                }
            },
            gesturesEnabled = true
        ) {
            Scaffold(
                containerColor = Bg,
                snackbarHost = { SnackbarHost(snackbar) },
                topBar = {
                    Row(
                        Modifier.fillMaxWidth().background(Panel).padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { drawerOpen = true }) { Icon(Icons.Default.Menu, null, tint = MainText) }
                        Column(Modifier.weight(1f)) {
                            Text("UMARUX AI", color = MainText, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                            Text(chat?.title ?: "نفهمك قبل ما نجاوبك", color = Muted, fontSize = 11.sp, maxLines = 1)
                        }
                        IconButton(onClick = { startActivity(Intent(context, CurriculumActivity::class.java)) }) { Icon(Icons.Default.MenuBook, null, tint = Gold) }
                        IconButton(onClick = { newChat(); draft = "" }) { Icon(Icons.Default.Add, null, tint = Green) }
                        IconButton(onClick = {
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"; putExtra(Intent.EXTRA_TEXT, "https://umarux-ai.netlify.app")
                            }
                            context.startActivity(Intent.createChooser(share, "مشاركة UMARUX AI"))
                        }) { Icon(Icons.Default.Share, null, tint = MainText) }
                    }
                },
                bottomBar = {
                    Column(Modifier.fillMaxWidth().background(Panel).navigationBarsPadding().padding(12.dp)) {
                        Row(Modifier.align(Alignment.CenterHorizontally).padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("darija" to "الدارجة", "fr" to "Français", "en" to "English").forEach { (code, label) ->
                                val selected = language == code
                                Surface(
                                    onClick = { language = code; saveChats() },
                                    shape = CircleShape,
                                    color = if (selected) Green else Color.White.copy(alpha = .06f)
                                ) {
                                    Text(label, color = if (selected) Bg else Muted, fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                                }
                            }
                        }
                        Row(
                            Modifier.fillMaxWidth().background(Bg, RoundedCornerShape(20.dp)).padding(7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BasicTextField(
                                value = draft, onValueChange = { draft = it },
                                modifier = Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 10.dp),
                                textStyle = androidx.compose.ui.text.TextStyle(color = MainText, fontSize = 16.sp),
                                cursorBrush = androidx.compose.ui.graphics.SolidColor(Green),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(onSend = { sendMessage(draft); draft = "" }),
                                decorationBox = { inner ->
                                    Box {
                                        if (draft.isEmpty()) Text("سول على شي درس...", color = Muted, fontSize = 14.sp)
                                        inner()
                                    }
                                }
                            )
                            IconButton(
                                enabled = draft.isNotBlank() && !sending,
                                onClick = { sendMessage(draft); draft = "" },
                                modifier = Modifier.background(Green, RoundedCornerShape(14.dp))
                            ) { Icon(Icons.Default.ArrowUpward, null, tint = Bg) }
                        }
                    }
                }
            ) { padding ->
                Column(Modifier.fillMaxSize().padding(padding)) {
                    Box(Modifier.fillMaxWidth().weight(1f)) {
                        if (chat == null || chat.messages.isEmpty()) {
                            Column(
                                Modifier.fillMaxSize().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    Modifier.size(82.dp).background(
                                        Brush.linearGradient(listOf(Green, Panel)), RoundedCornerShape(26.dp)
                                    ),
                                    contentAlignment = Alignment.Center
                                ) { Icon(Icons.Default.School, null, tint = Gold, modifier = Modifier.size(42.dp)) }
                                Spacer(Modifier.height(18.dp))
                                Text("مرحبا بك في UMARUX AI", color = MainText, fontWeight = FontWeight.Bold, fontSize = 21.sp)
                                Text("نفهمك قبل ما نجاوبك", color = Gold, fontSize = 15.sp, modifier = Modifier.padding(top = 6.dp, bottom = 20.dp))
                                Text("مساعدك التعليمي لفهم الدروس وحل التمارين والاستعداد للامتحانات.", color = Muted,
                                    textAlign = TextAlign.Center, lineHeight = 23.sp)
                                Spacer(Modifier.height(22.dp))
                                listOf("شرح درس في مادة معينة", "ساعدني نفهم تمرين", "وجد لي خطة للمراجعة").forEach { suggestion ->
                                    Surface(
                                        onClick = { draft = suggestion },
                                        color = Card, shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                    ) { Text(suggestion, color = MainText, modifier = Modifier.padding(14.dp)) }
                                }
                            }
                        } else {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(chat.messages) { message ->
                                    val isUser = message.role == "user"
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start) {
                                        Surface(
                                            color = if (isUser) Color(0xFF167B42) else Card,
                                            shape = RoundedCornerShape(
                                                topStart = 18.dp, topEnd = 18.dp,
                                                bottomStart = if (isUser) 18.dp else 5.dp,
                                                bottomEnd = if (isUser) 5.dp else 18.dp
                                            ),
                                            modifier = Modifier.widthIn(max = 330.dp)
                                        ) {
                                            Text(message.text, color = MainText, fontSize = 15.sp, lineHeight = 24.sp,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp))
                                        }
                                    }
                                }
                                if (sending) item {
                                    Text("UMARUX AI كايفكر...", color = Gold, modifier = Modifier.padding(8.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
