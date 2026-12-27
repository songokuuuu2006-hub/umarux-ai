package com.umarux.ai

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DocBg = Color(0xFF061A12)
private val DocPanel = Color(0xFF0C2E21)
private val DocCard = Color(0xFF103827)
private val DocGold = Color(0xFFF5C451)
private val DocText = Color(0xFFF3FAF6)
private val DocMuted = Color(0xFF9FC2B0)

private data class StudyDocument(
    val title: String,
    val lesson: String,
    val exercises: String,
    val solutions: String
)

private fun documentFor(levelId: String, subject: String): StudyDocument? {
    if (levelId == "middle_9" && subject == "الرياضيات") return StudyDocument(
        title = "الأعداد الحقيقية والجذور المربعة",
        lesson = """
            **1. الأعداد الحقيقية**
            تضم مجموعة الأعداد الحقيقية الأعداد النسبية وغير النسبية، ونرمز إليها بـ ℝ.
            العدد النسبي يمكن كتابته على شكل a/b حيث a وb صحيحان وb لا يساوي الصفر.
            مثال: 3/4 و-2 و0.5. أما √2 وπ فعددان غير نسبيين.

            **2. الجذر المربع**
            إذا كان a موجباً أو منعدماً، فإن √a هو العدد غير السالب الذي مربعه a.
            مثال: √25 = 5 لأن 5² = 25.

            **3. تبسيط الجذور**
            نبحث عن مربع كامل داخل العدد:
            √72 = √(36×2) = 6√2، و√50 = 5√2.

            **4. العمليات**
            √a × √b = √(ab) عندما يكون a وb غير سالبين.
            مثال: √3 × √12 = √36 = 6.
            انتبه: √(a+b) لا تساوي عموماً √a + √b.

            **5. المقارنة**
            لمقارنة جذرين موجبين يمكن مقارنة مربعيهما.
            مثال: √7 أصغر من 3 لأن 7 أصغر من 9.
        """.trimIndent(),
        exercises = """
            **التمرين 1 — تصنيف**
            صنّف: -3 ؛ 0.25 ؛ √5 ؛ 7/2 ؛ π إلى أعداد نسبية وغير نسبية.

            **التمرين 2 — تبسيط**
            بسّط: √48 ، √75 ، √108.

            **التمرين 3 — عمليات**
            احسب وبسّط: √2×√18 ، √5×√20 ، √72/√2.

            **التمرين 4 — تحقق**
            هل √(16+9)=√16+√9؟ علّل بالحساب.

            **التمرين 5 — مقارنة**
            قارن بين √11 و3، ثم بين √20 و4.
        """.trimIndent(),
        solutions = """
            **تصحيح 1**
            النسبية: -3 و0.25 و7/2. غير النسبية: √5 وπ.

            **تصحيح 2**
            √48=4√3، و√75=5√3، و√108=6√3.

            **تصحيح 3**
            √2×√18=6، و√5×√20=10، و√72/√2=6.

            **تصحيح 4**
            الطرف الأيسر √25=5، والطرف الأيمن 4+3=7؛ المساواة خاطئة.

            **تصحيح 5**
            √11 أكبر من 3 لأن 11 أكبر من 9.
            √20 أكبر من 4 لأن 20 أكبر من 16.
        """.trimIndent()
    )
    return null
}

class DocumentActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val levelId = intent.getStringExtra("level_id").orEmpty()
        val level = intent.getStringExtra("level_label").orEmpty()
        val path = intent.getStringExtra("path_label").orEmpty()
        val subject = intent.getStringExtra("subject").orEmpty()
        val section = intent.getStringExtra("section").orEmpty()
        val doc = documentFor(levelId, subject)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFF22C55E), secondary = DocGold, background = DocBg, surface = DocPanel, onSurface = DocText)) {
                DocumentScreen(
                    level = level, path = path, subject = subject, section = section, doc = doc,
                    onBack = { finish() },
                    onAsk = {
                        val prompt = "أنا أراجع $level — $path — $subject — درس: ${doc?.title ?: "المادة"}. اشرح لي النقطة التي لم أفهمها خطوة بخطوة وبأمثلة مناسبة لمستواي."
                        startActivity(Intent(this, MainActivity::class.java).putExtra("curriculum_prompt", prompt))
                    }
                )
            }
        }
    }
}

@Composable
private fun DocumentScreen(
    level: String, path: String, subject: String, section: String,
    doc: StudyDocument?, onBack: () -> Unit, onAsk: () -> Unit
) {
    BackHandler { onBack() }
    val heading = when (section) {
        "lessons" -> "وثيقة الدرس"
        "exercises" -> "دفتر التمارين"
        else -> "التصحيح"
    }
    val body = when (section) {
        "lessons" -> doc?.lesson
        "exercises" -> doc?.exercises
        else -> doc?.solutions
    }
    Column(Modifier.fillMaxSize().background(DocBg)) {
        Row(Modifier.fillMaxWidth().background(DocPanel).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = DocText) }
            Column(Modifier.weight(1f)) {
                Text(heading, color = DocText, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("$level • $path • $subject", color = DocMuted, fontSize = 11.sp)
            }
        }
        if (doc == null) {
            Column(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text("📚", fontSize = 38.sp)
                Spacer(Modifier.height(12.dp))
                Text("هذا المحتوى لم يُضف بعد إلى مكتبة UMARUX", color = DocText, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(8.dp))
                Text("لن نفتح منصة خارجية ولن نطلب أي حساب مدرسي. ستظهر هنا وثائق الدروس والتمارين والتصحيحات التي تُضاف إلى مكتبة UMARUX نفسها. لا نعرض محتوى غير موجود على أنه درس كامل.", color = DocMuted)
                Spacer(Modifier.height(18.dp))
                OutlinedButton(onClick = onAsk) { Text("لم أفهم — اسأل المساعد", color = DocGold) }
            }
        } else {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(doc.title, color = DocGold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("وثيقة أولية ضمن المكتبة — ليست تغطية كاملة للمقرر", color = DocMuted, fontSize = 12.sp)
                Surface(color = DocCard, shape = RoundedCornerShape(16.dp)) {
                    Text(body.orEmpty(), color = DocText, fontSize = 16.sp, lineHeight = 27.sp, modifier = Modifier.padding(17.dp))
                }
            }
            Row(Modifier.fillMaxWidth().background(DocPanel).padding(12.dp), horizontalArrangement = Arrangement.Center) {
                OutlinedButton(onClick = onAsk) { Text("ما فهمتش؟ اسأل UMARUX AI", color = DocGold) }
            }
        }
    }
}
