package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.LocalReduceMotion
import com.example.core.tr
import com.example.domain.Fraction
import com.example.domain.MathEngine
import com.example.ui.components.AnimatedPressKey
import com.example.ui.components.ToolTopBar
import com.example.ui.components.ZoneCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalZoneTokens

/**
 * 7 Individual Mathematics Tool Screens (Math Formula Book & Math Constants permanently removed).
 */
@Composable
fun MathToolRouterScreen(
    toolId: String,
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val clipboard = LocalClipboardManager.current
    val copyText: (String) -> Unit = { txt ->
        clipboard.setText(AnnotatedString(txt))
        onNotify("Copied: $txt")
    }

    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
        when (toolId) {
            "math_basic_calc" -> CalculatorToolView(
                title = tr("Basic Calculator", "বেসিক ক্যালকুলেটর"),
                scientific = false,
                onBack = onBack,
                onCopy = copyText
            )
            "math_scientific_calc" -> CalculatorToolView(
                title = tr("Scientific Calculator", "সায়েন্টিফিক ক্যালকুলেটর"),
                scientific = true,
                onBack = onBack,
                onCopy = copyText
            )
            "math_percentage" -> PercentageCalculatorView(onBack = onBack, onCopy = copyText)
            "math_fraction" -> FractionCalculatorView(onBack = onBack, onCopy = copyText)
            "math_geometry" -> GeometryToolsView(onBack = onBack, onCopy = copyText)
            "math_unit_converter" -> UnitConverterView(onBack = onBack, onCopy = copyText)
            "math_multiplication" -> MultiplicationTableView(onBack = onBack)
            else -> CalculatorToolView(
                title = tr("Basic Calculator", "বেসিক ক্যালকুলেটর"),
                scientific = false,
                onBack = onBack,
                onCopy = copyText
            )
        }
    }
}

@Composable
private fun CalculatorToolView(
    title: String,
    scientific: Boolean,
    onBack: () -> Unit,
    onCopy: (String) -> Unit
) {
    val tokens = LocalZoneTokens.current
    var expression by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf("0") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var useDegrees by remember { mutableStateOf(true) }
    var sciExpanded by remember { mutableStateOf(true) }
    var memoryValue by remember { mutableDoubleStateOf(0.0) }
    var hasMemory by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf(listOf<String>()) }

    fun currentNumericValue(): Double {
        return resultText.toDoubleOrNull()
            ?: expression.toDoubleOrNull()
            ?: 0.0
    }

    fun evaluateNow() {
        if (expression.isBlank()) return
        val res = MathEngine.evaluateExpression(expression, useDegrees)
        res.onSuccess { v ->
            val fmt = MathEngine.formatNumber(v)
            resultText = fmt
            errorText = null
            history = (listOf("$expression = $fmt") + history).take(8)
        }.onFailure { err ->
            errorText = err.message ?: "Syntax error"
        }
    }

    ToolTopBar(
        title = title,
        subtitle = tr("Offline precision math", "অফলাইন নির্ভুল গণিত"),
        onBack = onBack,
        actions = {
            if (scientific) {
                FilterChip(
                    selected = useDegrees,
                    onClick = { useDegrees = !useDegrees },
                    label = { Text(if (useDegrees) "DEG" else "RAD", fontWeight = FontWeight.Bold) }
                )
            }
            IconButton(onClick = { onCopy(resultText) }) {
                Icon(Icons.Default.ContentCopy, contentDescription = "Copy result")
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Two-line Expression & Result Display
        ZoneCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = tokens.accentGlow.copy(alpha = 0.4f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (scientific && hasMemory) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "M = ${MathEngine.formatNumber(memoryValue)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFamily,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                } else {
                    Spacer(Modifier.width(1.dp))
                }
                Text(
                    text = expression.ifEmpty { "0" },
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f).testTag("calc_expression")
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = errorText ?: resultText,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (errorText != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth().testTag("calc_result")
            )
        }

        // Expandable Scientific Functions + Memory Controls
        if (scientific) {
            ZoneCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { sciExpanded = !sciExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr("Scientific & Memory Functions", "সায়েন্টিফিক ও মেমরি ফাংশন"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = if (sciExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Toggle scientific panel"
                    )
                }
                AnimatedVisibility(visible = sciExpanded) {
                    Column(
                        modifier = Modifier.padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Memory Row (MC, MR, M+, M-)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("MC", "MR", "M+", "M-").forEach { mKey ->
                                AnimatedPressKey(
                                    label = mKey,
                                    onClick = {
                                        when (mKey) {
                                            "MC" -> { memoryValue = 0.0; hasMemory = false }
                                            "MR" -> {
                                                if (hasMemory) {
                                                    expression += MathEngine.formatNumber(memoryValue)
                                                    errorText = null
                                                }
                                            }
                                            "M+" -> { memoryValue += currentNumericValue(); hasMemory = true }
                                            "M-" -> { memoryValue -= currentNumericValue(); hasMemory = true }
                                        }
                                    },
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                    height = 42.dp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        val sciRows = listOf(
                            listOf("sin(", "cos(", "tan(", "sqrt(", "^"),
                            listOf("log(", "ln(", "(", ")", "π")
                        )
                        sciRows.forEach { row ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                row.forEach { btn ->
                                    AnimatedPressKey(
                                        label = btn,
                                        onClick = { expression += btn; errorText = null },
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        height = 44.dp,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Standard 4-Column Tactile Keypad (AC & ⌫ on first row, operators in right column, = strongest)
        val keypad = listOf(
            listOf("AC", "⌫", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "e", "=")
        )
        keypad.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { key ->
                    val isEquals = key == "="
                    val isOperator = key in listOf("÷", "×", "-", "+")
                    val isUtility = key in listOf("AC", "⌫", "%")
                    val bgColor = when {
                        isEquals -> MaterialTheme.colorScheme.primary
                        isOperator -> MaterialTheme.colorScheme.primaryContainer
                        isUtility -> MaterialTheme.colorScheme.secondaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    }
                    val fgColor = when {
                        isEquals -> MaterialTheme.colorScheme.onPrimary
                        isOperator -> MaterialTheme.colorScheme.onPrimaryContainer
                        isUtility -> MaterialTheme.colorScheme.onSecondaryContainer
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                    AnimatedPressKey(
                        label = key,
                        onClick = {
                            when (key) {
                                "AC" -> { expression = ""; resultText = "0"; errorText = null }
                                "⌫" -> { if (expression.isNotEmpty()) expression = expression.dropLast(1) }
                                "=" -> evaluateNow()
                                else -> { expression += key; errorText = null }
                            }
                        },
                        containerColor = bgColor,
                        contentColor = fgColor,
                        height = 58.dp,
                        modifier = Modifier.weight(1f).testTag("calc_key_$key")
                    )
                }
            }
        }

        if (history.isNotEmpty()) {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tr("Recent Calculations", "সাম্প্রতিক হিসাব"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { history = emptyList() }) { Text(tr("Clear", "মুছুন")) }
                }
                history.forEach { line ->
                    Text(
                        text = line,
                        fontFamily = JetBrainsMonoFamily,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val exprPart = line.substringBefore(" = ").trim()
                                if (exprPart.isNotEmpty()) expression = exprPart
                            }
                            .padding(vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PercentageCalculatorView(onBack: () -> Unit, onCopy: (String) -> Unit) {
    var mode by remember { mutableIntStateOf(0) }
    var valA by remember { mutableStateOf("") }
    var valB by remember { mutableStateOf("") }

    val enterValuesPrompt = tr("Enter both values to see worked steps.", "ফলাফল দেখতে দুটি মান লিখুন।")

    val (resultStr, explanation) = remember(mode, valA, valB, enterValuesPrompt) {
        val a = valA.toDoubleOrNull(); val b = valB.toDoubleOrNull()
        if (a == null || b == null) "—" to enterValuesPrompt
        else try {
            when (mode) {
                0 -> {
                    val v = MathEngine.percentOf(a, b)
                    MathEngine.formatNumber(v) to "${MathEngine.formatNumber(a)}% of ${MathEngine.formatNumber(b)} = (${MathEngine.formatNumber(a)} ÷ 100) × ${MathEngine.formatNumber(b)}"
                }
                1 -> {
                    val v = MathEngine.whatPercent(a, b)
                    "${MathEngine.formatNumber(v)}%" to "${MathEngine.formatNumber(a)} is ${MathEngine.formatNumber(v)}% of ${MathEngine.formatNumber(b)}"
                }
                else -> {
                    val v = MathEngine.percentChange(a, b)
                    val dir = if (v >= 0) "increase" else "decrease"
                    "${MathEngine.formatNumber(v)}%" to "Change from ${MathEngine.formatNumber(a)} to ${MathEngine.formatNumber(b)} is a ${MathEngine.formatNumber(kotlin.math.abs(v))}% $dir"
                }
            }
        } catch (e: Exception) { (e.message ?: "Error") to "" }
    }

    ToolTopBar(title = tr("Percentage Calculator", "শতাংশ ক্যালকুলেটর"), subtitle = tr("Percentages, ratios & change", "শতাংশ ও পরিবর্তন হিসাব"), onBack = onBack)
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = mode == 0, onClick = { mode = 0 }, label = { Text("X% of Y") })
            FilterChip(selected = mode == 1, onClick = { mode = 1 }, label = { Text("X / Y %") })
            FilterChip(selected = mode == 2, onClick = { mode = 2 }, label = { Text("% Change") })
        }
        ZoneCard(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(value = valA, onValueChange = { valA = it }, label = { Text(when (mode) { 0 -> "Percentage (%)"; 1 -> "Part Value (X)"; else -> "Original Value" }) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(value = valB, onValueChange = { valB = it }, label = { Text(when (mode) { 0 -> "Total Value (Y)"; 1 -> "Total Value (Y)"; else -> "New Value" }) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
        }
        ZoneCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(tr("Calculated Result", "হিসাবকৃত ফলাফল"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(resultStr, style = MaterialTheme.typography.headlineMedium, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = { onCopy(resultStr) }) { Icon(Icons.Default.ContentCopy, contentDescription = "Copy") }
            }
            if (explanation.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun FractionCalculatorView(onBack: () -> Unit, onCopy: (String) -> Unit) {
    var n1 by remember { mutableStateOf("1") }
    var d1 by remember { mutableStateOf("2") }
    var n2 by remember { mutableStateOf("1") }
    var d2 by remember { mutableStateOf("3") }
    var op by remember { mutableStateOf("+") }

    val computed = remember(n1, d1, n2, d2, op) {
        val aN = n1.toLongOrNull(); val aD = d1.toLongOrNull()
        val bN = n2.toLongOrNull(); val bD = d2.toLongOrNull()
        if (aN == null || aD == null || bN == null || bD == null || aD == 0L || bD == 0L) null to "Enter valid non-zero denominators"
        else { val r = MathEngine.computeFraction(Fraction(aN, aD), Fraction(bN, bD), op); r.getOrNull() to r.exceptionOrNull()?.message }
    }

    ToolTopBar(title = tr("Fraction Calculator", "ভগ্নাংশ ক্যালকুলেটর"), subtitle = tr("Stacked fractions & auto-simplification", "লব-হর ভগ্নাংশ ও সরলীকরণ"), onBack = onBack)
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Two Stacked Fraction Cards with Operation Selector Centered
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ZoneCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(12.dp)) {
                Text(tr("Fraction 1", "ভগ্নাংশ ১"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = n1,
                    onValueChange = { n1 = it },
                    label = { Text("Num") },
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(thickness = 3.dp, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = d1,
                    onValueChange = { d1 = it },
                    label = { Text("Den") },
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("+", "-", "×", "÷").forEach { symbol ->
                    val selected = op == symbol
                    Surface(
                        onClick = { op = symbol },
                        shape = CircleShape,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = symbol,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            ZoneCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(12.dp)) {
                Text(tr("Fraction 2", "ভগ্নাংশ ২"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = n2,
                    onValueChange = { n2 = it },
                    label = { Text("Num") },
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(thickness = 3.dp, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = d2,
                    onValueChange = { d2 = it },
                    label = { Text("Den") },
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Result Card
        ZoneCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        ) {
            val frac = computed.first
            if (frac != null) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(tr("Simplified Fraction", "সরল ভগ্নাংশ"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(frac.formatted(), style = MaterialTheme.typography.headlineMedium, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(4.dp))
                        Text("${tr("Decimal", "দশমিক")}: ${MathEngine.formatNumber(frac.toDecimal())}", style = MaterialTheme.typography.bodyMedium, fontFamily = JetBrainsMonoFamily)
                    }
                    IconButton(onClick = { onCopy(frac.formatted()) }) { Icon(Icons.Default.ContentCopy, contentDescription = "Copy fraction") }
                }
            } else {
                Text(computed.second ?: "Error", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun GeometryToolsView(onBack: () -> Unit, onCopy: (String) -> Unit) {
    val shapes = listOf("Circle", "Rectangle", "Triangle", "Cylinder", "Sphere", "Cube", "Cone")
    var shape by remember { mutableStateOf("Circle") }
    var aText by remember { mutableStateOf("5") }
    var bText by remember { mutableStateOf("10") }

    val a = aText.toDoubleOrNull() ?: 0.0
    val b = bText.toDoubleOrNull() ?: 0.0
    val outputs = remember(shape, a, b) {
        when (shape) {
            "Circle" -> listOf("Area" to MathEngine.circleArea(a), "Circumference" to MathEngine.circleCircumference(a))
            "Rectangle" -> listOf("Area" to MathEngine.rectangleArea(a, b), "Perimeter" to MathEngine.rectanglePerimeter(a, b))
            "Triangle" -> listOf("Area" to MathEngine.triangleArea(a, b))
            "Cylinder" -> listOf("Volume" to MathEngine.cylinderVolume(a, b))
            "Sphere" -> listOf("Volume" to MathEngine.sphereVolume(a))
            "Cube" -> listOf("Volume" to MathEngine.cubeVolume(a), "Surface Area" to 6 * a * a)
            else -> listOf("Volume" to MathEngine.coneVolume(a, b))
        }
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val accentColor = LocalZoneTokens.current.accentGlow

    ToolTopBar(title = tr("Geometry Tools", "জ্যামিতি টুলস"), subtitle = tr("Interactive shapes, area & volume", "জ্যামিতিক চিত্র, ক্ষেত্রফল ও আয়তন"), onBack = onBack)
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            shapes.forEach { s -> FilterChip(selected = shape == s, onClick = { shape = s }, label = { Text(s) }) }
        }

        // Live Central Shape Diagram
        ZoneCard(modifier = Modifier.fillMaxWidth()) {
            Text(shape, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = primaryColor)
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(18.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val minDim = minOf(size.width, size.height)
                    val stroke = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    val fillBrush = Brush.linearGradient(
                        listOf(primaryColor.copy(alpha = 0.25f), accentColor.copy(alpha = 0.18f))
                    )
                    when (shape) {
                        "Circle" -> {
                            val r = minDim * 0.42f
                            drawCircle(brush = fillBrush, radius = r, center = Offset(cx, cy))
                            drawCircle(color = primaryColor, radius = r, center = Offset(cx, cy), style = stroke)
                            drawLine(color = accentColor, start = Offset(cx, cy), end = Offset(cx + r, cy), strokeWidth = 5f)
                        }
                        "Rectangle" -> {
                            val w = size.width * 0.68f
                            val h = size.height * 0.68f
                            val tl = Offset(cx - w / 2f, cy - h / 2f)
                            drawRect(brush = fillBrush, topLeft = tl, size = Size(w, h))
                            drawRect(color = primaryColor, topLeft = tl, size = Size(w, h), style = stroke)
                        }
                        "Triangle" -> {
                            val w = size.width * 0.64f
                            val h = size.height * 0.74f
                            val path = Path().apply {
                                moveTo(cx, cy - h / 2f)
                                lineTo(cx + w / 2f, cy + h / 2f)
                                lineTo(cx - w / 2f, cy + h / 2f)
                                close()
                            }
                            drawPath(path, brush = fillBrush)
                            drawPath(path, color = primaryColor, style = stroke)
                            drawLine(color = accentColor, start = Offset(cx, cy - h / 2f), end = Offset(cx, cy + h / 2f), strokeWidth = 4f)
                        }
                        "Cylinder" -> {
                            val w = minDim * 0.68f
                            val h = minDim * 0.76f
                            val ovalH = h * 0.24f
                            val left = cx - w / 2f
                            val top = cy - h / 2f
                            drawRect(brush = fillBrush, topLeft = Offset(left, top + ovalH / 2f), size = Size(w, h - ovalH))
                            drawOval(color = primaryColor, topLeft = Offset(left, top), size = Size(w, ovalH), style = stroke)
                            drawOval(color = primaryColor, topLeft = Offset(left, top + h - ovalH), size = Size(w, ovalH), style = stroke)
                            drawLine(color = primaryColor, start = Offset(left, top + ovalH / 2f), end = Offset(left, top + h - ovalH / 2f), strokeWidth = 6f)
                            drawLine(color = primaryColor, start = Offset(left + w, top + ovalH / 2f), end = Offset(left + w, top + h - ovalH / 2f), strokeWidth = 6f)
                        }
                        "Sphere" -> {
                            val r = minDim * 0.42f
                            drawCircle(brush = fillBrush, radius = r, center = Offset(cx, cy))
                            drawCircle(color = primaryColor, radius = r, center = Offset(cx, cy), style = stroke)
                            drawOval(color = accentColor, topLeft = Offset(cx - r, cy - r * 0.32f), size = Size(r * 2f, r * 0.64f), style = Stroke(width = 4f))
                        }
                        "Cube" -> {
                            val s = minDim * 0.54f
                            val d = s * 0.28f
                            val tl = Offset(cx - s / 2f - d / 2f, cy - s / 2f + d / 2f)
                            val back = Offset(tl.x + d, tl.y - d)
                            drawRect(brush = fillBrush, topLeft = tl, size = Size(s, s))
                            drawRect(color = primaryColor, topLeft = tl, size = Size(s, s), style = stroke)
                            drawRect(color = accentColor, topLeft = back, size = Size(s, s), style = Stroke(width = 4f))
                            drawLine(color = primaryColor, start = tl, end = back, strokeWidth = 4f)
                            drawLine(color = primaryColor, start = Offset(tl.x + s, tl.y), end = Offset(back.x + s, back.y), strokeWidth = 4f)
                            drawLine(color = primaryColor, start = Offset(tl.x + s, tl.y + s), end = Offset(back.x + s, back.y + s), strokeWidth = 4f)
                        }
                        else -> { // Cone
                            val w = minDim * 0.72f
                            val h = minDim * 0.78f
                            val ovalH = h * 0.24f
                            val apex = Offset(cx, cy - h / 2f)
                            val baseY = cy + h / 2f - ovalH / 2f
                            val path = Path().apply {
                                moveTo(apex.x, apex.y)
                                lineTo(cx + w / 2f, baseY)
                                lineTo(cx - w / 2f, baseY)
                                close()
                            }
                            drawPath(path, brush = fillBrush)
                            drawLine(color = primaryColor, start = apex, end = Offset(cx - w / 2f, baseY), strokeWidth = 6f)
                            drawLine(color = primaryColor, start = apex, end = Offset(cx + w / 2f, baseY), strokeWidth = 6f)
                            drawOval(color = primaryColor, topLeft = Offset(cx - w / 2f, baseY - ovalH / 2f), size = Size(w, ovalH), style = stroke)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            val labelA = when (shape) { "Circle", "Cylinder", "Sphere", "Cone" -> "Radius (r)"; "Rectangle" -> "Width (w)"; "Triangle" -> "Base (b)"; else -> "Side (a)" }
            OutlinedTextField(value = aText, onValueChange = { aText = it }, label = { Text(labelA) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
            if (shape in listOf("Rectangle", "Triangle", "Cylinder", "Cone")) {
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = bText, onValueChange = { bText = it }, label = { Text("Height (h)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
            }
        }

        // Separate Elevated Result Cards
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            outputs.forEach { (label, value) ->
                val fmt = MathEngine.formatNumber(value)
                ZoneCard(
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        IconButton(onClick = { onCopy(fmt) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy $label", modifier = Modifier.size(16.dp))
                        }
                    }
                    Text(
                        text = fmt,
                        style = MaterialTheme.typography.headlineSmall,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun UnitConverterView(onBack: () -> Unit, onCopy: (String) -> Unit) {
    val reduceMotion = LocalReduceMotion.current
    var category by remember { mutableStateOf(MathEngine.UnitCategory.LENGTH) }
    var fromUnit by remember(category) { mutableStateOf(category.units.first()) }
    var toUnit by remember(category) { mutableStateOf(category.units.getOrElse(1) { category.units.first() }) }
    var inputStr by remember { mutableStateOf("1") }
    var swapCount by remember { mutableIntStateOf(0) }

    val swapRotation by animateFloatAsState(
        targetValue = if (reduceMotion) 0f else swapCount * 180f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "unit_swap_rotation"
    )

    val result = remember(inputStr, fromUnit, toUnit, category) {
        val v = inputStr.toDoubleOrNull() ?: return@remember "—"
        MathEngine.formatNumber(MathEngine.convertUnit(v, fromUnit, toUnit, category))
    }

    ToolTopBar(title = tr("Unit Converter", "একক রূপান্তরক"), subtitle = tr("Instant offline conversion", "অফলাইন একক রূপান্তর"), onBack = onBack)
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            MathEngine.UnitCategory.entries.forEach { cat -> FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.title) }) }
        }

        // From Panel
        ZoneCard(modifier = Modifier.fillMaxWidth()) {
            Text(tr("From", "থেকে"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = inputStr, onValueChange = { inputStr = it }, label = { Text("Value ($fromUnit)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                category.units.forEach { u -> FilterChip(selected = fromUnit == u, onClick = { fromUnit = u }, label = { Text(u) }) }
            }
        }

        // Rotating Swap Control
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            FilledTonalIconButton(
                onClick = {
                    val tmp = fromUnit; fromUnit = toUnit; toUnit = tmp
                    swapCount++
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.SwapVert,
                    contentDescription = "Swap units",
                    modifier = Modifier.rotate(swapRotation)
                )
            }
        }

        // To Panel with Visual Focus on Result
        ZoneCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
        ) {
            Text(tr("To", "রূপান্তর"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                category.units.forEach { u -> FilterChip(selected = toUnit == u, onClick = { toUnit = u }, label = { Text(u) }) }
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("$result $toUnit", style = MaterialTheme.typography.headlineMedium, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                IconButton(onClick = { onCopy("$result $toUnit") }) { Icon(Icons.Default.ContentCopy, contentDescription = "Copy result") }
            }
        }
    }
}

@Composable
private fun MultiplicationTableView(onBack: () -> Unit) {
    val tokens = LocalZoneTokens.current
    var baseNum by remember { mutableIntStateOf(7) }
    var maxRange by remember { mutableIntStateOf(12) }
    var practiceMode by remember { mutableStateOf(false) }
    var revealedRows by remember(baseNum, practiceMode) { mutableStateOf(setOf<Int>()) }

    ToolTopBar(
        title = tr("Multiplication Table", "নামতা টেবিল"),
        subtitle = tr("Interactive tables & practice reveal", "নামতা ও অনুশীলন মোড"),
        onBack = onBack
    )
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            ZoneCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${tr("Table of", "নামতা")}: $baseNum", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    FilterChip(
                        selected = practiceMode,
                        onClick = { practiceMode = !practiceMode },
                        label = { Text(if (practiceMode) tr("Practice On", "অনুশীলন চালু") else tr("Practice", "অনুশীলন")) },
                        leadingIcon = {
                            Icon(
                                if (practiceMode) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
                Slider(value = baseNum.toFloat(), onValueChange = { baseNum = it.toInt().coerceIn(1, 100) }, valueRange = 1f..100f)
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(2, 5, 7, 9, 12, 15, 20).forEach { preset ->
                        AssistChip(onClick = { baseNum = preset }, label = { Text("$preset") })
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("Range:", "সীমা:"), style = MaterialTheme.typography.labelMedium)
                    listOf(10, 12, 20).forEach { r ->
                        FilterChip(selected = maxRange == r, onClick = { maxRange = r }, label = { Text("1–$r") })
                    }
                }
                if (practiceMode) {
                    Text(
                        text = tr("Tap any row below to reveal the answer.", "উত্তর দেখতে যেকোনো সারিতে ট্যাপ করুন।"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        items((1..maxRange).toList()) { i ->
            val isRevealed = !practiceMode || (i in revealedRows)
            val cardTint = if (tokens.isPlayful && i % 2 == 0) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
            } else null
            ZoneCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = cardTint,
                onClick = if (practiceMode) {
                    { revealedRows = if (i in revealedRows) revealedRows - i else revealedRows + i }
                } else null,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("$baseNum × $i", fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (isRevealed) "= ${baseNum * i}" else "=  ?",
                        fontFamily = JetBrainsMonoFamily,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isRevealed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
