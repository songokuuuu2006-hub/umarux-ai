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
    // First original offline document pack. More packs can be added without increasing
    // the base APK with large PDF collections.
    if (levelId == "middle_9" && subject == "الرياضيات") return StudyDocument(
        title = "الأعداد الحقيقية والجذور المربعة",
        lesson = """
            **1. الأعداد الحقيقية**

            تضم مجموعة الأعداد الحقيقية الأعداد النسبية وغير النسبية. نرمز إليها بالرمز ℝ.
            العدد النسبي يمكن كتابته على شكل كسر a/b حيث a وb عددان صحيحان وb لا يساوي الصفر.
            مثال: 3/4 و-2 و0.5 أعداد نسبية.
            أما العدد غير النسبي فلا يمكن كتابته على شكل كسر من عددين صحيحين، مثل √2 وπ.

            **2. الجذر المربع**

            إذا كان a عدداً موجباً أو منعدماً، فإن √a هو العدد الموجب أو المنعدم الذي مربعه يساوي a.
            أمثلة: √25 = 5 لأن 5² = 25، و√0 = 0.
            لا نكتب √(a+b) = √a + √b بصفة عامة؛ فمثلاً √(9+16)=5 بينما √9+√16=7.

            **3. تبسيط الجذور**

            نبحث عن مربع كامل داخل العدد:
            √72 = √(36×2) = 6√2.
            و√50 = √(25×2) = 5√2.

            **4. العمليات**

            إذا كان a وb موجبين أو منعدمين:
            √a × √b = √(ab).
            وإذا كان b موجباً: √a / √b = √(a/b).
            مثال: √3 × √12 = √36 = 6.

            **5. مقارنة الأعداد**

            لمقارنة جذرين موجبين يمكن مقارنة مربعيهما.
            مثال: √7 أصغر من 3 لأن 7 أصغر من 9 و3²=9.

            **خلاصة**
            - الجذر المربع عدد غير سالب.
            - نستخرج المربعات الكاملة لتبسيط الجذور.
            - خاصية √(a+b)=√a+√b غير صحيحة عموماً.
            - عند مقارنة عددين موجبين يمكن الاستعانة بمربعيهما.
        """.trimIndent(),
        exercises = """
            **التمرين 1 — تصنيف**
            صنّف الأعداد التالية إلى نسبية وغير نسبية:  -3 ؛ 0.25 ؛ √5 ؛ 7/2 ؛ π.

            **التمرين 2 — تبسيط**
            بسّط:  √48 ، √75 ، √108.

            **التمرين 3 — عمليات**
            احسب وبسّط:  √2×√18 ، √5×√20 ، √72/√2.

            **التمرين 4 — انتبه للخاصية**
            هل المساواة √(16+9)=√16+√9 صحيحة؟ علّل جوابك بالحساب.

            **التمرين 5 — مقارنة**
            قارن بين √11 و3، ثم بين √20 و4.
        """.trimIndent(),
        solutions = """
            **تصحيح التمرين 1**
            الأعداد النسبية: -3 و0.25 و7/2. الأعداد غير النسبية: √5 وπ.

            **تصحيح التمرين 2**
            √48=√(16×3)=4√3.
            √75=√(25×3)=5√3.
            √108=√(36×3)=6√3.

            **تصحيح التمرين 3**
            √2×√18=√36=6.
            √5×√20=√100=10.
            √72/√2=√36=6.

            **تصحيح التمرين 4**
            الطرف الأيسر √25=5، والطرف الأيمن 4+3=7؛ إذن المساواة خاطئة.

            **تصحيح التمرين 5**
            √11 أكبر من 3 لأن 11 أكبر من 9.
            √20 أكبر من 4 لأن 20 أكبر من 16 و4²=16.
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
                    onOfficialResources = {
                        val cycle = when {
                            levelId.startsWith("primary") -> "1"
                            levelId.startsWith("middle") -> "2"
                            else -> "3"
                        }
                        startActivity(Intent(this, OfficialLibraryActivity::class.java)
                            .putExtra("cycle", cycle)
                            .putExtra("level_label", level)
                            .putExtra("subject", subject))
                    },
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
    doc: StudyDocument?, onBack: () -> Unit,
    onOfficialResources: () -> Unit, onAsk: () -> Unit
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
            Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text("📚", fontSize = 38.sp)
                Spacer(Modifier.height(12.dp))
                Text("هذه الوثيقة لم تُضف إلى المكتبة بعد", color = DocText, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(8.dp))
                Text("هذه المادة لم تُضف بعد إلى وثائق UMARUX الداخلية. للوصول إلى الدروس والملخصات والتمارين المصححة الرسمية، افتح مكتبة TelmidTICE التابعة للوزارة. لن نعرض محتوى ناقصاً على أنه مقرر السنة كاملاً.", color = DocMuted)
                Spacer(Modifier.height(18.dp))
                Button(onClick = onOfficialResources, colors = ButtonDefaults.buttonColors(containerColor = DocGold, contentColor = DocBg)) {
                    Text("فتح مكتبة الدروس الرسمية")
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onAsk) {
                    Text("لم أفهم — اسأل المساعد", color = DocGold)
                }
            }
        } else {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(doc.title, color = DocGold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("وثيقة تجريبية واحدة — لا تمثل جميع دروس السنة", color = DocMuted, fontSize = 12.sp)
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
