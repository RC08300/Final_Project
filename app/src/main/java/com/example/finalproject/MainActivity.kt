package com.example.finalproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.acos
import kotlin.math.sqrt

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            PaperOrigamiApp()
        }
    }
}

private val PaperBackground = Color(0xFFF7F2E8)
private val PaperWhite = Color(0xFFFFFCF5)
private val Ink = Color(0xFF253247)
private val Muted = Color(0xFF737B86)
private val Indigo = Color(0xFF536B91)
private val IndigoLight = Color(0xFFDCE5F0)
private val Orange = Color(0xFFD9824B)
private val OrangeLight = Color(0xFFF5E1D1)
private val Green = Color(0xFF6F8B78)
private val GreenLight = Color(0xFFE2EAE2)

// 每一個摺紙步驟的資料
private data class FoldStep(
    val title: String,
    val instruction: String,

    // 摺線起點與終點，使用 0.0～1.0 的比例
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,

    // 正確滑動方向
    val gestureX: Float,
    val gestureY: Float
)

// 每一個作品的資料
private data class FoldLevel(
    val title: String,
    val subtitle: String,
    val steps: List<FoldStep>,
    val emoji: String
)

// 三種不同作品的摺紙流程
private val foldLevels = listOf(

    // 第一關：基礎幾何
    FoldLevel(
        title = "基礎幾何",
        subtitle = "從簡單形狀開始",
        emoji = "◇",
        steps = listOf(
            FoldStep(
                "第一次對摺",
                "沿著左上角到右下角的虛線摺疊",
                0f, 0f, 1f, 1f,
                1f, 1f
            ),
            FoldStep(
                "第二次對摺",
                "沿著右上角到左下角的虛線摺疊",
                1f, 0f, 0f, 1f,
                -1f, 1f
            ),
            FoldStep(
                "完成幾何形狀",
                "沿著中央摺線再次摺疊",
                0.5f, 0f, 0.5f, 1f,
                0f, 1f
            )
        )
    ),

    // 第二關：小狗
    FoldLevel(
        title = "可愛動物：小狗",
        subtitle = "一起摺出可愛的小狗",
        emoji = "🐶",
        steps = listOf(
            FoldStep(
                "第一步：摺出三角形",
                "將正方形紙張沿著對角線對摺",
                0f, 0f, 1f, 1f,
                1f, 1f
            ),
            FoldStep(
                "第二步：摺出左耳朵",
                "將左側角落向下摺，形成小狗的左耳",
                0f, 0.5f, 0.5f, 0.8f,
                1f, 0.3f
            ),
            FoldStep(
                "第三步：摺出右耳朵",
                "將右側角落向下摺，形成小狗的右耳",
                1f, 0.5f, 0.5f, 0.8f,
                -1f, 0.3f
            ),
            FoldStep(
                "第四步：摺出嘴巴",
                "將下方角落向上摺出小狗的嘴巴",
                0.3f, 0.75f, 0.7f, 0.75f,
                0f, -1f
            ),
            FoldStep(
                "第五步：完成小狗",
                "檢查摺紙位置，完成小狗造型",
                0.3f, 0.55f, 0.7f, 0.55f,
                0f, 1f
            )
        )
    ),

    // 第三關：紙飛機
    FoldLevel(
        title = "交通工具：紙飛機",
        subtitle = "一起摺出可以飛的紙飛機",
        emoji = "✈️",
        steps = listOf(
            FoldStep(
                "第一步：建立中心線",
                "將紙張左右對摺後打開",
                0.5f, 0f, 0.5f, 1f,
                0f, 1f
            ),
            FoldStep(
                "第二步：摺左上角",
                "將左上角向中心線摺疊",
                0f, 0f, 0.5f, 0.5f,
                1f, 1f
            ),
            FoldStep(
                "第三步：摺右上角",
                "將右上角向中心線摺疊",
                1f, 0f, 0.5f, 0.5f,
                -1f, 1f
            ),
            FoldStep(
                "第四步：再次摺疊",
                "將兩側沿著中心方向再次摺疊",
                0.15f, 0.35f, 0.5f, 0.65f,
                1f, 1f
            ),
            FoldStep(
                "第五步：摺出機翼",
                "將紙飛機向外摺出左右機翼",
                0.2f, 0.7f, 0.8f, 0.7f,
                0f, 1f
            )
        )
    )
)
private data class PaperColor(val name: String, val color: Color)

private val paperColors = listOf(
    PaperColor("暖橘", Color(0xFFF2B77E)),
    PaperColor("天空藍", Color(0xFF9DBBDD)),
    PaperColor("草木綠", Color(0xFFA8C4A8)),
    PaperColor("柔和粉", Color(0xFFE9B8BE)),
    PaperColor("奶油黃", Color(0xFFF0D889))
)

@Composable
fun PaperOrigamiApp() {
    var selectedColor by remember { mutableStateOf(paperColors.first()) }
    var selectedLevel by remember { mutableStateOf<FoldLevel?>(null) }
    var stepIndex by remember { mutableStateOf(0) }
    var completed by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf(false) }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = PaperBackground
        ) {
            when {
                selectedLevel == null -> HomeScreen(
                    selectedColor = selectedColor,
                    onColorSelected = { selectedColor = it },
                    onLevelSelected = {
                        selectedLevel = it
                        stepIndex = 0
                        completed = false
                        showHint = false
                    }
                )

                completed -> CompleteScreen(
                    level = selectedLevel!!,
                    onAgain = {
                        stepIndex = 0
                        completed = false
                        showHint = false
                    },
                    onHome = {
                        selectedLevel = null
                        stepIndex = 0
                        completed = false
                        showHint = false
                    }
                )

                else -> FoldScreen(
                    level = selectedLevel!!,
                    paperColor = selectedColor.color,
                    stepIndex = stepIndex,
                    showHint = showHint,
                    onBack = {
                        selectedLevel = null
                        stepIndex = 0
                        showHint = false
                    },
                    onWrongGesture = { showHint = true },
                    onCorrectGesture = {
                        showHint = false
                        if (stepIndex + 1 >= selectedLevel!!.steps.size) {
                            completed = true
                        } else {
                            stepIndex++
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(
    selectedColor: PaperColor,
    onColorSelected: (PaperColor) -> Unit,
    onLevelSelected: (FoldLevel) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("紙要你開心", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text(
            "互動式認知與專注力訓練摺紙遊戲",
            fontSize = 14.sp,
            color = Muted,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(22.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = PaperWhite),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("① 選擇你的色紙", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink)
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    paperColors.forEach { paper ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onColorSelected(paper) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(43.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(paper.color)
                                    .then(
                                        if (selectedColor == paper)
                                            Modifier.border(3.dp, Ink, RoundedCornerShape(10.dp))
                                        else Modifier
                                    )
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(paper.name, fontSize = 11.sp, color = Muted)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(22.dp))
        Text(
            "② 選擇摺紙關卡",
            modifier = Modifier.fillMaxWidth(),
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Spacer(Modifier.height(12.dp))

        foldLevels.forEachIndexed { index, level ->
            val accent = listOf(Indigo, Orange, Green)[index]
            val tint = listOf(IndigoLight, OrangeLight, GreenLight)[index]
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 11.dp)
                    .clickable { onLevelSelected(level) },
                colors = CardDefaults.cardColors(containerColor = PaperWhite),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(tint),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(level.emoji, fontSize = 27.sp, color = accent)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(level.title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Text(level.subtitle, fontSize = 12.sp, color = Muted)
                    }
                    Text("開始 ›", fontSize = 14.sp, color = accent, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Text("慢慢來，每一次嘗試都值得鼓勵。", fontSize = 12.sp, color = Muted)
    }
}

@Composable
private fun FoldScreen(
    level: FoldLevel,
    paperColor: Color,
    stepIndex: Int,
    showHint: Boolean,
    onBack: () -> Unit,
    onWrongGesture: () -> Unit,
    onCorrectGesture: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) { Text("‹ 返回", color = Indigo) }
            Spacer(Modifier.weight(1f))
            Text(level.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.weight(1f))
            Text("${stepIndex + 1}/${level.steps.size}", color = Muted, fontSize = 13.sp)
        }

        Spacer(Modifier.height(8.dp))
        Text("跟著虛線方向，輕輕滑動手指", color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            repeat(level.steps.size) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(if (index <= stepIndex) Orange else Color(0xFFE4DED4))
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(containerColor = PaperWhite),
            shape = RoundedCornerShape(24.dp)
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                FoldCanvas(
                    paperColor = paperColor,
                    steps = level.steps,
                    step = level.steps[stepIndex],
                    stepIndex = stepIndex,
                    showHint = showHint,
                    onWrongGesture = onWrongGesture,
                    onCorrectGesture = onCorrectGesture
                )
            }
        }

        Spacer(Modifier.height(15.dp))
        Text(
            level.steps[stepIndex].title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Spacer(Modifier.height(5.dp))
        Text(
            level.steps[stepIndex].instruction,
            fontSize = 15.sp,
            color = Ink,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))

        AnimatedVisibility(visible = showHint) {
            Text(
                "沒關係！看看光圈提示，再試一次 🌱",
                color = Orange,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
        if (!showHint) {
            Text("沿著虛線滑動即可完成這一步", color = Muted, fontSize = 12.sp)
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onCorrectGesture) {
            Text("示範：完成這一步", color = Indigo)
        }
        Text(
            "提示：目前為操作原型，示範按鈕可用來測試後續步驟。",
            color = Muted,
            fontSize = 10.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun FoldCanvas(
    paperColor: Color,
    steps: List<FoldStep>,
    step: FoldStep,
    stepIndex: Int,
    showHint: Boolean,
    onWrongGesture: () -> Unit,
    onCorrectGesture: () -> Unit
) {
    var dragStart by remember { mutableStateOf<Offset?>(null) }
    var dragEnd by remember { mutableStateOf<Offset?>(null) }

    val pulse by animateFloatAsState(
        targetValue = if (showHint) 1f else 0f,
        animationSpec = tween(350),
        label = "hintPulse"
    )

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
            .pointerInput(stepIndex, step) {

                detectDragGestures(
                    onDragStart = { start ->
                        dragStart = start
                        dragEnd = start
                    },

                    onDrag = { change, _ ->
                        dragEnd = change.position
                    },

                    onDragEnd = {

                        val start = dragStart
                        val end = dragEnd

                        if (start != null && end != null) {

                            val dx = end.x - start.x
                            val dy = end.y - start.y

                            val length = sqrt(dx * dx + dy * dy)

                            if (length < minOf(
                                    size.width,
                                    size.height
                                ) * 0.12f
                            ) {
                                onWrongGesture()

                            } else {

                                // 取得目前步驟要求的滑動方向
                                val expectedX = step.gestureX
                                val expectedY = step.gestureY

                                // 計算滑動方向的相似程度
                                val dot =
                                    dx * expectedX + dy * expectedY

                                val expectedLength = sqrt(
                                    expectedX * expectedX +
                                            expectedY * expectedY
                                )

                                val cosine = dot /
                                        (length * expectedLength)

                                // 允許約 40 度的方向誤差
                                if (cosine >= 0.766f) {
                                    onCorrectGesture()
                                } else {
                                    onWrongGesture()
                                }
                            }
                        }

                        dragStart = null
                        dragEnd = null
                    }
                )
            }
    ) {

        val side = minOf(size.width, size.height) * 0.66f

        val left = (size.width - side) / 2f
        val top = (size.height - side) / 2f

        val right = left + side
        val bottom = top + side

        // 紙張本體
        drawRect(
            color = paperColor,
            topLeft = Offset(left, top),
            size = androidx.compose.ui.geometry.Size(
                side,
                side
            )
        )

        // 紙張外框
        drawRect(
            color = Color(0xFFB9AD9D),
            topLeft = Offset(left, top),
            size = androidx.compose.ui.geometry.Size(
                side,
                side
            ),
            style = Stroke(width = 2.dp.toPx())
        )

        // 顯示之前已完成的摺痕
        for (i in 0 until stepIndex) {

            val oldStep = steps[i]

            val oldStart = Offset(
                left + oldStep.startX * side,
                top + oldStep.startY * side
            )

            val oldEnd = Offset(
                left + oldStep.endX * side,
                top + oldStep.endY * side
            )

            drawLine(
                color = Green.copy(alpha = 0.55f),
                start = oldStart,
                end = oldEnd,
                strokeWidth = 2.dp.toPx()
            )
        }

        // 取得目前步驟專屬的摺線
        val start = Offset(
            left + step.startX * side,
            top + step.startY * side
        )

        val end = Offset(
            left + step.endX * side,
            top + step.endY * side
        )

        // 畫出目前摺紙虛線
        drawLine(
            color = Indigo,
            start = start,
            end = end,
            strokeWidth = 3.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(
                floatArrayOf(12f, 9f)
            )
        )

        // 摺線起點
        drawCircle(
            color = Orange,
            radius = 6.dp.toPx(),
            center = start
        )

        // 摺線終點
        drawCircle(
            color = Orange,
            radius = 6.dp.toPx(),
            center = end
        )

        // 錯誤時的溫柔光圈
        if (showHint) {

            val center = Offset(
                size.width / 2f,
                size.height / 2f
            )

            drawCircle(
                color = Orange.copy(
                    alpha = 0.18f + 0.12f * pulse
                ),
                radius = side * (0.40f + 0.04f * pulse),
                center = center
            )

            drawCircle(
                color = Orange,
                radius = side * 0.40f,
                center = center,
                style = Stroke(width = 4.dp.toPx())
            )
        }
    }
}

@Composable
private fun CompleteScreen(
    level: FoldLevel,
    onAgain: () -> Unit,
    onHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🎉", fontSize = 64.sp)
        Spacer(Modifier.height(14.dp))
        Text("太棒了！", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Orange)
        Text("你完成了「${level.title}」！", fontSize = 18.sp, color = Ink)
        Spacer(Modifier.height(22.dp))
        Box(
            modifier = Modifier
                .size(170.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(GreenLight),
            contentAlignment = Alignment.Center
        ) {
            Text(level.emoji, fontSize = 76.sp)
        }
        Spacer(Modifier.height(18.dp))
        Text(
            "每一次練習都讓你更進步，\n今天的你做得很好！",
            fontSize = 16.sp,
            color = Muted,
            textAlign = TextAlign.Center,
            lineHeight = 25.sp
        )
        Spacer(Modifier.height(28.dp))
        Button(
            onClick = onAgain,
            colors = ButtonDefaults.buttonColors(containerColor = Indigo),
            modifier = Modifier.fillMaxWidth(0.75f)
        ) {
            Text("再玩一次", fontSize = 16.sp)
        }
        OutlinedButton(
            onClick = onHome,
            modifier = Modifier.fillMaxWidth(0.75f)
        ) {
            Text("回到首頁", color = Indigo)
        }
    }
}
