//import androidx.compose.foundation.*
//import androidx.compose.foundation.layout.*
//import androidx.compose.material.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.geometry.Offset
//import androidx.compose.ui.geometry.Size
//import androidx.compose.ui.graphics.*
//import androidx.compose.ui.graphics.drawscope.DrawScope
//import androidx.compose.ui.graphics.drawscope.rotate
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.window.Window
//import androidx.compose.ui.window.application
//import kotlin.math.*
//import kotlin.random.Random
//import java.io.File
//import javax.imageio.ImageIO
//
//data class LavaBallParams(
//    val baseColors: List<Color>,
//    val colorVariation: Float,
//    val turbulence: Float,
//    val flowSpeed: Float,
//    val rotationSpeed: Float,
//    val sphereRadius: Float,
//    val noiseScale: Float,
//    val pulseSpeed: Float,
//    val glowIntensity: Float
//)
//
//class LavaBallShader(
//    private val params: LavaBallParams
//) {
//    private var time = 0f
//
//    fun update(deltaTime: Float) {
//        time += deltaTime * params.flowSpeed
//    }
//
//    fun drawAnimatedSphere(drawScope: DrawScope, center: Offset) {
//        val radius = params.sphereRadius * drawScope.size.minDimension / 2f
//
//        // Рисуем свечение
//        drawGlow(drawScope, center, radius)
//
//        // Рисуем основную сферу с анимацией
//        drawScope.drawAnimatedLavaSphere(
//            center = center,
//            radius = radius,
//            time = time,
//            params = params
//        )
//    }
//
//    private fun drawGlow(drawScope: DrawScope, center: Offset, radius: Float) {
//        val pulse = (sin(time * params.pulseSpeed) + 1) / 2
//        val glowRadius = radius * (1.5f + pulse * 0.3f)
//
//        val glowColor = params.baseColors[0].copy(alpha = 0.2f + pulse * 0.1f)
//
//        drawScope.drawCircle(
//            brush = Brush.radialGradient(
//                colors = listOf(
//                    glowColor.copy(alpha = 0.4f),
//                    glowColor.copy(alpha = 0.1f),
//                    Color.Transparent
//                ),
//                center = center,
//                radius = glowRadius
//            ),
//            center = center,
//            radius = glowRadius
//        )
//    }
//}
//
//fun DrawScope.drawAnimatedLavaSphere(
//    center: Offset,
//    radius: Float,
//    time: Float,
//    params: LavaBallParams
//) {
//    // Рисуем с помощью сегментов для лучшей производительности
//    val segments = 72
//    val layers = 36
//
//    for (layer in 0 until layers) {
//        val layerProgress = layer.toFloat() / layers
//        val layerRadius = radius * (0.9f + sin(time * 0.5f + layer * 0.2f) * 0.1f)
//
//        // Вращение слоя
//        val layerRotation = time * params.rotationSpeed * (1 + layer * 0.1f)
//
//        for (segment in 0 until segments) {
//            val angle = (segment * 2f * PI / segments).toFloat() + layerRotation
//
//            // Положение точки на сфере
//            val x = cos(angle) * layerRadius
//            val y = sin(angle) * layerRadius
//
//            // Нормализованные координаты для вычисления цвета
//            val nx = x / radius
//            val ny = y / radius
//
//            // Вычисляем цвет с анимацией
//            val color = calculateAnimatedLavaColor(
//                normalizedPos = Offset(nx, ny),
//                layer = layer,
//                segment = segment,
//                time = time,
//                params = params
//            )
//
//            // Рисуем пиксель с эффектом свечения
//            val pixelSize = radius / 30f * (0.8f + sin(time * 2 + segment * 0.1f) * 0.2f)
//
//            drawCircle(
//                color = color,
//                center = Offset(center.x + x, center.y + y),
//                radius = pixelSize,
//                blendMode = BlendMode.Plus
//            )
//        }
//    }
//
//    // Добавляем переливающиеся потоки лавы
//    drawLavaStreams(center, radius, time, params)
//}
//
//private fun calculateAnimatedLavaColor(
//    normalizedPos: Offset,
//    layer: Int,
//    segment: Int,
//    time: Float,
//    params: LavaBallParams
//): Color {
//    // Создаем сложную анимацию с несколькими слоями шума
//    val noise1 = sin(normalizedPos.x * 10 + time) * 0.5f
//    val noise2 = cos(normalizedPos.y * 8 + time * 1.3f) * 0.3f
//    val noise3 = sin((normalizedPos.x + normalizedPos.y) * 12 + time * 0.7f) * 0.4f
//
//    val combinedNoise = (noise1 + noise2 + noise3) * params.turbulence
//
//    // Пульсация яркости
//    val pulse = (sin(time * params.pulseSpeed + layer * 0.3f) + 1) / 2
//
//    // Выбираем цвет из палитры с анимацией
//    val colorProgress = (sin(time * 0.5f + combinedNoise) + 1) / 2
//    val colorIndex = (colorProgress * (params.baseColors.size - 1)).toInt()
//    val nextColorIndex = (colorIndex + 1) % params.baseColors.size
//
//    // Интерполяция между цветами
//    val color1 = params.baseColors[colorIndex]
//    val color2 = params.baseColors[nextColorIndex]
//    val lerpAmount = colorProgress * params.baseColors.size - colorIndex
//
//    // Создаем переливающийся цвет
//    return Color(
//        red = lerp(color1.red, color2.red, lerpAmount) * (0.8f + pulse * 0.2f),
//        green = lerp(color1.green, color2.green, lerpAmount) * (0.7f + pulse * 0.3f),
//        blue = lerp(color1.blue, color2.blue, lerpAmount) * (0.6f + pulse * 0.4f),
//        alpha = 0.9f
//    )
//}
//
//private fun lerp(start: Float, stop: Float, amount: Float): Float {
//    return start + (stop - start) * amount
//}
//
//private fun DrawScope.drawLavaStreams(
//    center: Offset,
//    radius: Float,
//    time: Float,
//    params: LavaBallParams
//) {
//    val streamCount = 8
//
//    for (i in 0 until streamCount) {
//        val streamAngle = i * 2f * PI.toFloat() / streamCount + time * 0.2f
//        val streamWidth = radius / 8f
//
//        for (j in -10..10) {
//            val offset = j.toFloat() * streamWidth / 10
//            val streamRadius = radius * 0.9f
//
//            // Позиция потока
//            val x = cos(streamAngle) * streamRadius
//            val y = sin(streamAngle) * streamRadius
//
//            // Анимация потока
//            val streamTime = time * 1.5f + i * 0.5f
//            val streamPulse = (sin(streamTime + j * 0.3f) + 1) / 2
//
//            // Цвет потока
//            val streamColor = params.baseColors[i % params.baseColors.size].copy(
//                alpha = 0.7f + streamPulse * 0.3f
//            )
//
//            drawCircle(
//                color = streamColor,
//                center = Offset(center.x + x, center.y + y),
//                radius = streamWidth * (0.5f + streamPulse * 0.5f),
//                blendMode = BlendMode.Screen
//            )
//        }
//    }
//}
//
//@Composable
//fun LavaBallGenerator(
//    modifier: Modifier = Modifier,
//    onRegenerateRequest: (() -> Unit)? = null
//) {
//    var lavaBallShader by remember { mutableStateOf<LavaBallShader?>(null) }
//    var animationTime by remember { mutableStateOf(0f) }
//    var frameCount by remember { mutableStateOf(0L) }
//
//    // Динамическая палитра цветов лавы
//    val lavaColors = remember {
//        listOf(
//            Color(0xFFFF0000), // Красный
//            Color(0xFFFF4500), // Оранжево-красный
//            Color(0xFFFF8C00), // Темно-оранжевый
//            Color(0xFFFFA500), // Оранжевый
//            Color(0xFFFFD700), // Золотой
//            Color(0xFFFF6347), // Томатный
//            Color(0xFFDC143C), // Малиновый
//            Color(0xFFFF1493)  // Глубокий розовый
//        )
//    }
//
//    // Инициализация параметров
//    val defaultParams = remember {
//        LavaBallParams(
//            baseColors = lavaColors,
//            colorVariation = 0.4f,
//            turbulence = 0.9f,
//            flowSpeed = 1.0f,
//            rotationSpeed = 0.3f,
//            sphereRadius = 0.8f,
//            noiseScale = 3.0f,
//            pulseSpeed = 1.5f,
//            glowIntensity = 0.8f
//        )
//    }
//
//    // Инициализация шейдера
//    LaunchedEffect(Unit) {
//        lavaBallShader = LavaBallShader(defaultParams)
//    }
//
//    // Анимационный цикл
//    LaunchedEffect(Unit) {
//        var lastFrameTime = System.currentTimeMillis()
//
//        while (true) {
//            val currentTime = System.currentTimeMillis()
//            val deltaTime = (currentTime - lastFrameTime) / 1000f
//            lastFrameTime = currentTime
//
//            animationTime += deltaTime
//            lavaBallShader?.update(deltaTime)
//            frameCount++
//
//            // Ограничиваем FPS для плавной анимации
//            kotlinx.coroutines.delay(16) // ~60 FPS
//        }
//    }
//
//    Column(
//        modifier = modifier
//            .padding(16.dp)
//            .background(Color.Black),
//        horizontalAlignment = Alignment.CenterHorizontally
//    ) {
//
//        // Контейнер для шара
//        Box(
//            modifier = Modifier
//                .size(350.dp)
//                .background(
//                    brush = Brush.radialGradient(
//                        colors = listOf(Color(0xFF222222), Color.Black),
//                        center = Offset(0.5f, 0.5f),
//                        radius = 1.0f
//                    )
//                ),
//            contentAlignment = Alignment.Center
//        ) {
//            // Анимированный лава-шар
//            Canvas(modifier = Modifier.fillMaxSize()) {
//                lavaBallShader?.drawAnimatedSphere(
//                    drawScope = this,
//                    center = Offset(size.width / 2, size.height / 2)
//                )
//            }
//        }
//
//        Spacer(modifier = Modifier.height(20.dp))
//
//        // Панель управления
//        ControlPanel(
//            frameCount = frameCount,
//            animationTime = animationTime,
//            onRegenerate = {
//                // Создаем новую случайную палитру
//                val newColors = lavaColors.shuffled().take(6)
//                val newParams = defaultParams.copy(
//                    baseColors = newColors,
//                    flowSpeed = 0.5f + Random.nextFloat() * 1.5f,
//                    pulseSpeed = 1.0f + Random.nextFloat() * 1.0f,
//                    turbulence = 0.7f + Random.nextFloat() * 0.3f
//                )
//                lavaBallShader = LavaBallShader(newParams)
//            },
//            onAutoFix = { onRegenerateRequest?.invoke() }
//        )
//
//        Spacer(modifier = Modifier.height(16.dp))
//
//        // Настройки анимации
//        AnimationControls(
//            params = defaultParams,
//            onParamsChanged = { newParams ->
//                lavaBallShader = LavaBallShader(newParams)
//            }
//        )
//
//        // Информация о кадрах
//        Text(
//            text = "Кадр: $frameCount | Время: ${String.format("%.1f", animationTime)}с",
//            color = Color(0xFF888888),
//            modifier = Modifier.padding(top = 8.dp)
//        )
//    }
//}
//
//@Composable
//fun ControlPanel(
//    frameCount: Long,
//    animationTime: Float,
//    onRegenerate: () -> Unit,
//    onAutoFix: () -> Unit
//) {
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        backgroundColor = Color(0xFF1A1A1A),
//        elevation = 4.dp
//    ) {
//        Column(
//            modifier = Modifier.padding(16.dp),
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                // Кнопка перегенерации
//                Button(
//                    onClick = onRegenerate,
//                    colors = ButtonDefaults.buttonColors(
//                        backgroundColor = Color(0xFFFF4500),
//                        contentColor = Color.White
//                    ),
//                    modifier = Modifier.weight(1f)
//                ) {
//                    Text("🔥 Перегенерировать")
//                }
//
//                Spacer(modifier = Modifier.width(16.dp))
//
//                // Кнопка автоисправления
//                Button(
//                    onClick = onAutoFix,
//                    colors = ButtonDefaults.buttonColors(
//                        backgroundColor = Color(0xFF4CAF50),
//                        contentColor = Color.White
//                    ),
//                    modifier = Modifier.weight(1f)
//                ) {
//                    Text("⚡ Авто-исправление")
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun AnimationControls(
//    params: LavaBallParams,
//    onParamsChanged: (LavaBallParams) -> Unit
//) {
//    var expanded by remember { mutableStateOf(false) }
//
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        backgroundColor = Color(0xFF1A1A1A),
//        elevation = 4.dp
//    ) {
//        Column(
//            modifier = Modifier.padding(16.dp)
//        ) {
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Text(
//                    "⚙ Настройки анимации",
//                    color = Color(0xFFFFA500),
//                    style = MaterialTheme.typography.h6
//                )
//
//                IconButton(
//                    onClick = { expanded = !expanded },
//                    modifier = Modifier.size(24.dp)
//                ) {
//                    Text(if (expanded) "▲" else "▼", color = Color.White)
//                }
//            }
//
//            if (expanded) {
//                Spacer(modifier = Modifier.height(16.dp))
//
//                AnimatedSlider(
//                    label = "Скорость течения",
//                    emoji = "💨",
//                    value = params.flowSpeed,
//                    onValueChange = { value ->
//                        onParamsChanged(params.copy(flowSpeed = value))
//                    },
//                    valueRange = 0.1f..3.0f
//                )
//
//                AnimatedSlider(
//                    label = "Скорость вращения",
//                    emoji = "🌀",
//                    value = params.rotationSpeed,
//                    onValueChange = { value ->
//                        onParamsChanged(params.copy(rotationSpeed = value))
//                    },
//                    valueRange = 0.0f..1.0f
//                )
//
//                AnimatedSlider(
//                    label = "Турбулентность",
//                    emoji = "🌋",
//                    value = params.turbulence,
//                    onValueChange = { value ->
//                        onParamsChanged(params.copy(turbulence = value))
//                    }
//                )
//
//                AnimatedSlider(
//                    label = "Скорость пульсации",
//                    emoji = "💓",
//                    value = params.pulseSpeed,
//                    onValueChange = { value ->
//                        onParamsChanged(params.copy(pulseSpeed = value))
//                    },
//                    valueRange = 0.5f..3.0f
//                )
//
//                AnimatedSlider(
//                    label = "Интенсивность свечения",
//                    emoji = "✨",
//                    value = params.glowIntensity,
//                    onValueChange = { value ->
//                        onParamsChanged(params.copy(glowIntensity = value))
//                    }
//                )
//            }
//        }
//    }
//}
//
//@Composable
//fun AnimatedSlider(
//    label: String,
//    emoji: String,
//    value: Float,
//    onValueChange: (Float) -> Unit,
//    valueRange: ClosedFloatingPointRange<Float> = 0f..1f
//) {
//    var animatedValue by remember { mutableStateOf(value) }
//
//    LaunchedEffect(value) {
//        animatedValue = value
//    }
//
//    Column {
//        Row(
//            modifier = Modifier.fillMaxWidth(),
//            horizontalArrangement = Arrangement.SpaceBetween,
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Row(verticalAlignment = Alignment.CenterVertically) {
//                Text("$emoji ", color = Color.White)
//                Text(label, color = Color.White)
//            }
//            Text(
//                "${String.format("%.2f", animatedValue)}",
//                color = Color(0xFFFFA500)
//            )
//        }
//
//        Slider(
//            value = animatedValue,
//            onValueChange = {
//                animatedValue = it
//                onValueChange(it)
//            },
//            valueRange = valueRange,
//            colors = SliderDefaults.colors(
//                thumbColor = Color(0xFFFF4500),
//                activeTrackColor = Color(0xFFFF6347),
//                inactiveTrackColor = Color(0xFF444444)
//            )
//        )
//    }
//}
//
//fun main() = application {
//    Window(onCloseRequest = ::exitApplication) {
//        MaterialTheme(
//            colors = darkColors(
//                primary = Color(0xFFFF4500),
//                surface = Color.Black,
//                onSurface = Color.White
//            )
//        ) {
//            var autoRegenerateCount by remember { mutableStateOf(0) }
//
//            Box(
//                modifier = Modifier
//                    .fillMaxSize()
//                    .background(
//                        brush = Brush.verticalGradient(
//                            colors = listOf(
//                                Color(0xFF0A0A0A),
//                                Color(0xFF1A0F0F),
//                                Color(0xFF0A0A0A)
//                            )
//                        )
//                    )
//                    .padding(8.dp)
//            ) {
//                LavaBallGenerator(
//                    modifier = Modifier.fillMaxSize(),
//                    onRegenerateRequest = {
//                        autoRegenerateCount++
//                        println("Автоматическая оптимизация #$autoRegenerateCount")
//                        // Здесь можно добавить алгоритм оптимизации параметров
//                    }
//                )
//            }
//        }
//    }
//}