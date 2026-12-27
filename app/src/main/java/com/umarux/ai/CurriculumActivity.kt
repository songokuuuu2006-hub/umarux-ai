package com.umarux.ai

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CBg = Color(0xFF061A12)
private val CPanel = Color(0xFF0C2E21)
private val CCard = Color(0xFF103827)
private val CGreen = Color(0xFF22C55E)
private val CGold = Color(0xFFF5C451)
private val CText = Color(0xFFF3FAF6)
private val CMuted = Color(0xFF9FC2B0)

private val subjectMap = mapOf(
    "primary" to listOf("اللغة العربية", "اللغة الفرنسية", "الرياضيات", "النشاط العلمي", "التربية الإسلامية", "الاجتماعيات"),
    "middle" to listOf("اللغة العربية", "اللغة الفرنسية", "اللغة الإنجليزية", "الرياضيات", "علوم الحياة والأرض", "الفيزياء والكيمياء", "الاجتماعيات", "التربية الإسلامية", "التكنولوجيا"),
    "science" to listOf("الرياضيات", "الفيزياء والكيمياء", "علوم الحياة والأرض", "اللغة الفرنسية", "اللغة العربية", "اللغة الإنجليزية", "الفلسفة", "التربية الإسلامية"),
    "literature" to listOf("اللغة العربية", "اللغة الفرنسية", "اللغة الإنجليزية", "الفلسفة", "التاريخ والجغرافيا", "التربية الإسلامية"),
    "economics" to listOf("الاقتصاد العام والإحصاء", "المحاسبة", "التنظيم الإداري", "الرياضيات", "القانون", "اللغة العربية", "اللغة الفرنسية", "اللغة الإنجليزية"),
    "bac2" to listOf("الرياضيات", "الفيزياء والكيمياء", "علوم الحياة والأرض", "الفلسفة", "اللغة العربية", "اللغة الفرنسية", "اللغة الإنجليزية", "التربية الإسلامية")
)

private fun subjectsFor(levelId: String, pathId: String): List<String> = when {
    levelId.startsWith("primary") -> subjectMap.getValue("primary")
    levelId.startsWith("middle") -> subjectMap.getValue("middle")
    pathId.contains("economics") -> subjectMap.getValue("economics")
    pathId.contains("literature") || pathId.contains("humanities") -> subjectMap.getValue("literature")
    levelId == "bac_2" -> subjectMap.getValue("bac2")
    else -> subjectMap.getValue("science")
}

class CurriculumActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = CGreen, secondary = CGold, background = CBg,
                surface = CPanel, onBackground = CText, onSurface = CText
            )) {
                CurriculumScreen(
                    onBack = { finish() },
                    onAsk = { level, path, subject, section ->
                        val request = when (section) {
                            "lessons" -> "اعرض فهرساً منظماً لمحاور ودروس مادة $subject لهذا المستوى والمسلك وفق المنهاج المغربي. بعد الفهرس ابدأ بشرح أول درس شرحاً أصلياً ومفصلاً مع الأهداف والمفاهيم والأمثلة والخلاصة. لا تنسب درساً للمنهاج إذا لم تكن متأكداً، وصرح بما يحتاج تحققاً."
                            "exercises" -> "أنشئ سلسلة تمارين أصلية ومتدرجة في مادة $subject لهذا المستوى والمسلك، تغطي أهم مكتسبات المنهاج المغربي. ابدأ بتمارين تطبيقية ثم تمارين إدماجية، واترك الحلول لطلبها لاحقاً. اذكر المهارة المستهدفة لكل تمرين."
                            else -> "قدّم التصحيح النموذجي المفصل لتمارين مادة $subject لهذا المستوى والمسلك، مع خطوات الحل والتعليل والأخطاء الشائعة وطريقة التحقق من الجواب. إذا لم أرسل تمريناً، أنشئ تمارين أصلية قصيرة ثم صححها."
                        }
                        val prompt = "السياق الدراسي: ${level.label} — ${path.label} — مادة $subject.\nالمطلوب: $request\nاللغة: العربية المبسطة مع المصطلحات الفرنسية عند الحاجة. المحتوى مجاني وأصلي، منظم بعناوين واضحة، ولا تنسخ كتاباً مدرسياً محمياً."
                        startActivity(Intent(this, MainActivity::class.java).putExtra("curriculum_prompt", prompt))
                    }
                )
            }
        }
    }
}

@Composable
private fun CurriculumScreen(
    onBack: () -> Unit,
    onAsk: (StudyLevel, StudyPath, String, String) -> Unit
) {
    var level by remember { mutableStateOf(CurriculumCatalog.levels.first()) }
    var path by remember { mutableStateOf(level.paths.first()) }
    var expanded by remember { mutableStateOf(false) }
    var selectedSubject by remember { mutableStateOf("") }
    BackHandler { onBack() }

    Column(Modifier.fillMaxSize().background(CBg)) {
        Row(
            Modifier.fillMaxWidth().background(CPanel).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = CText) }
            Column(Modifier.weight(1f)) {
                Text("المكتبة الدراسية", color = CText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("اختار المستوى والمسلك والمادة", color = CMuted, fontSize = 12.sp)
            }
            Icon(Icons.Default.MenuBook, null, tint = CGold, modifier = Modifier.size(28.dp))
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("المستوى الدراسي", color = CGold, fontWeight = FontWeight.Bold)
            Box {
                Surface(onClick = { expanded = true }, color = CCard, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(level.label, color = CText, modifier = Modifier.weight(1f))
                        Text("⌄", color = CGold, fontSize = 22.sp)
                    }
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    CurriculumCatalog.levels.forEach { item ->
                        DropdownMenuItem(text = { Text(item.label) }, onClick = {
                            level = item
                            path = item.paths.first()
                            expanded = false
                        })
                    }
                }
            }
            Text("المسلك", color = CGold, fontWeight = FontWeight.Bold)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                level.paths.forEach { item ->
                    Surface(onClick = { path = item },
                        color = if (path.id == item.id) CGreen.copy(alpha = .22f) else CCard,
                        shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(item.label, color = CText, modifier = Modifier.weight(1f))
                            if (path.id == item.id) Text("✓", color = CGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        Text("المواد الدراسية", color = CGold, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
        LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(subjectsFor(level.id, path.id)) { subject ->
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Surface(onClick = { selectedSubject = if (selectedSubject == subject) "" else subject },
                        color = if (selectedSubject == subject) CGreen.copy(alpha = .18f) else CCard,
                        shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.School, null, tint = CGreen)
                            Spacer(Modifier.width(12.dp))
                            Text(subject, color = CText, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                            Text(if (selectedSubject == subject) "إغلاق ↑" else "المحتوى ↓", color = CGold, fontSize = 12.sp)
                        }
                    }
                    if (selectedSubject == subject) {
                        Text("اختار شنو بغيتي فـ $subject:", color = CMuted, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("lessons" to "📚 الدروس", "exercises" to "✍️ التمارين", "solutions" to "✅ التصحيح").forEach { (key, label) ->
                                Surface(onClick = { onAsk(level, path, subject, key) },
                                    color = CPanel, shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)) {
                                    Text(label, color = CGold, fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 3.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
