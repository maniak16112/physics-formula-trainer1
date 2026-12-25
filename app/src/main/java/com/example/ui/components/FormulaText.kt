package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ManropeFontFamily
import com.example.ui.theme.NotoSerifMathFamily

sealed interface MathNode {
    data class Symbol(val text: String, val italic: Boolean, val uprightText: Boolean = false) : MathNode
    data class Scripted(
        val base: MathNode,
        val sub: List<MathNode>?,
        val sup: List<MathNode>?,
    ) : MathNode
    data class Fraction(val numerator: List<MathNode>, val denominator: List<MathNode>) : MathNode
    data class Sqrt(val inner: List<MathNode>) : MathNode
}

private val symbolMap = mapOf(
    "rho" to "ρ",
    "Delta" to "Δ",
    "delta" to "δ",
    "lambda" to "λ",
    "eta" to "η",
    "nu" to "ν",
    "pi" to "π",
    "alpha" to "α",
    "beta" to "β",
    "omega" to "ω",
    "phi" to "φ",
    "varepsilon" to "ε",
    "epsilon" to "ε",
    "cdot" to "·",
    "times" to "×",
    "pm" to "±",
    "approx" to "≈",
    "leq" to "≤",
    "geq" to "≥",
    "neq" to "≠",
)

private val operatorChars = setOf('=', '+', '−', '-', '·', '×', '/', '(', ')', '|', ',', '°', '%')

private class MathParser(private val input: String) {
    private var pos = 0

    fun parseSequence(stopAtCloseBrace: Boolean = false): List<MathNode> {
        val nodes = mutableListOf<MathNode>()
        while (pos < input.length) {
            val ch = input[pos]
            if (stopAtCloseBrace && ch == '}') {
                pos++
                break
            }
            if (ch.isWhitespace()) {
                pos++
                continue
            }
            val atom = parseAtom() ?: continue
            var sub: List<MathNode>? = null
            var sup: List<MathNode>? = null

            while (pos < input.length) {
                skipSpaces()
                if (pos >= input.length) break
                when (input[pos]) {
                    '_' -> {
                        pos++
                        sub = parseScriptArgument()
                    }
                    '^' -> {
                        pos++
                        sup = parseScriptArgument()
                    }
                    else -> break
                }
            }

            if (sub != null || sup != null) {
                nodes.add(MathNode.Scripted(atom, sub, sup))
            } else {
                nodes.add(atom)
            }
        }
        return nodes
    }

    private fun parseScriptArgument(): List<MathNode> {
        skipSpaces()
        if (pos >= input.length) return emptyList()
        return if (input[pos] == '{') {
            pos++
            parseSequence(stopAtCloseBrace = true)
        } else {
            val atom = parseAtom()
            if (atom != null) listOf(atom) else emptyList()
        }
    }

    private fun parseAtom(): MathNode? {
        if (pos >= input.length) return null
        return when (val ch = input[pos]) {
            '\\' -> parseCommand()
            '{' -> {
                pos++
                val seq = parseSequence(stopAtCloseBrace = true)
                if (seq.size == 1) seq.first() else MathNode.Symbol("", false)
            }
            '-' -> {
                pos++
                MathNode.Symbol("−", italic = false)
            }
            in operatorChars -> {
                pos++
                MathNode.Symbol(ch.toString(), italic = false)
            }
            in '0'..'9' -> {
                val start = pos
                while (pos < input.length && (input[pos].isDigit() || input[pos] == ',' || input[pos] == '.')) {
                    pos++
                }
                MathNode.Symbol(input.substring(start, pos), italic = false)
            }
            else -> {
                pos++
                val isItalic = ch.isLetter() && ch != 'Δ' && ch !in 'А'..'я' && ch != 'ё' && ch != 'Ё'
                MathNode.Symbol(ch.toString(), italic = isItalic, uprightText = ch in 'А'..'я' || ch == 'ё' || ch == 'Ё')
            }
        }
    }

    private fun parseCommand(): MathNode? {
        pos++ // skip '\'
        val start = pos
        while (pos < input.length && input[pos].isLetter()) {
            pos++
        }
        val cmd = input.substring(start, pos)
        return when (cmd) {
            "frac" -> {
                skipSpaces()
                val num = if (pos < input.length && input[pos] == '{') {
                    pos++
                    parseSequence(stopAtCloseBrace = true)
                } else emptyList()
                skipSpaces()
                val den = if (pos < input.length && input[pos] == '{') {
                    pos++
                    parseSequence(stopAtCloseBrace = true)
                } else emptyList()
                MathNode.Fraction(num, den)
            }
            "sqrt" -> {
                skipSpaces()
                val inner = if (pos < input.length && input[pos] == '{') {
                    pos++
                    parseSequence(stopAtCloseBrace = true)
                } else emptyList()
                MathNode.Sqrt(inner)
            }
            "text" -> {
                skipSpaces()
                val content = readBracedRaw()
                MathNode.Symbol(content, italic = false, uprightText = true)
            }
            else -> {
                val mapped = symbolMap[cmd] ?: cmd
                val italic = cmd in setOf("rho", "lambda", "eta", "nu", "pi", "alpha", "beta", "omega", "phi", "varepsilon", "epsilon", "delta")
                MathNode.Symbol(mapped, italic = italic)
            }
        }
    }

    private fun readBracedRaw(): String {
        if (pos >= input.length || input[pos] != '{') return ""
        pos++
        val start = pos
        var depth = 1
        while (pos < input.length && depth > 0) {
            if (input[pos] == '{') depth++
            else if (input[pos] == '}') depth--
            if (depth > 0) pos++
        }
        val text = input.substring(start, pos)
        if (pos < input.length && input[pos] == '}') pos++
        return text
    }

    private fun skipSpaces() {
        while (pos < input.length && input[pos].isWhitespace()) {
            pos++
        }
    }
}

/**
 * Renders physics formulas using clean math typography with stacked fractions,
 * radical signs, subscripts, superscripts, Greek symbols, and italicized variables.
 */
@Composable
fun FormulaText(
    formula: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 24.sp,
    color: Color = LocalContentColor.current,
    fontWeight: FontWeight = FontWeight.Medium,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Center,
) {
    val nodes = remember(formula) {
        MathParser(formula).parseSequence()
    }
    MathSequenceRow(
        nodes = nodes,
        modifier = modifier,
        fontSize = fontSize,
        color = color,
        fontWeight = fontWeight,
        horizontalArrangement = horizontalArrangement,
    )
}

@Composable
private fun MathSequenceRow(
    nodes: List<MathNode>,
    modifier: Modifier = Modifier,
    fontSize: TextUnit,
    color: Color,
    fontWeight: FontWeight,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Center,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = horizontalArrangement,
    ) {
        nodes.forEachIndexed { idx, node ->
            val prev = nodes.getOrNull(idx - 1)
            val isBinaryOp = node is MathNode.Symbol && node.text in setOf("=", "+", "−", "·", "×", "≈", "≠", "≤", "≥")
            val prevIsBinaryOp = prev is MathNode.Symbol && prev.text in setOf("=", "+", "−", "·", "×", "≈", "≠", "≤", "≥")
            val gapDp = when {
                idx == 0 -> 0.dp
                node is MathNode.Symbol && node.text == "=" -> 5.dp
                prev is MathNode.Symbol && prev.text == "=" -> 5.dp
                isBinaryOp || prevIsBinaryOp -> 3.dp
                node is MathNode.Fraction || prev is MathNode.Fraction -> 3.dp
                else -> 0.5.dp
            }
            if (gapDp > 0.dp) {
                Spacer(modifier = Modifier.width(gapDp))
            }
            MathNodeView(
                node = node,
                fontSize = fontSize,
                color = color,
                fontWeight = fontWeight,
            )
        }
    }
}

@Composable
private fun MathNodeView(
    node: MathNode,
    fontSize: TextUnit,
    color: Color,
    fontWeight: FontWeight,
) {
    when (node) {
        is MathNode.Symbol -> {
            val isSlash = node.text == "/"
            val displayText = if (isSlash) " / " else node.text
            Text(
                text = displayText,
                color = color,
                fontSize = fontSize,
                lineHeight = fontSize * 1.15f,
                fontWeight = fontWeight,
                fontFamily = if (node.uprightText) ManropeFontFamily else NotoSerifMathFamily,
                fontStyle = if (node.italic) FontStyle.Italic else FontStyle.Normal,
                maxLines = 1,
                softWrap = false,
            )
        }

        is MathNode.Scripted -> {
            val scriptSize = (fontSize.value * 0.60f).sp
            val subOffset = (fontSize.value * 0.22f).dp
            val supOffset = (-(fontSize.value * 0.26f)).dp
            Row(verticalAlignment = Alignment.CenterVertically) {
                MathNodeView(
                    node = node.base,
                    fontSize = fontSize,
                    color = color,
                    fontWeight = fontWeight,
                )
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start,
                ) {
                    if (node.sup != null) {
                        Box(modifier = Modifier.offset(x = 1.dp, y = supOffset)) {
                            MathSequenceRow(
                                nodes = node.sup,
                                fontSize = scriptSize,
                                color = color,
                                fontWeight = fontWeight,
                                horizontalArrangement = Arrangement.Start,
                            )
                        }
                    }
                    if (node.sub != null) {
                        Box(modifier = Modifier.offset(x = 1.dp, y = if (node.sup != null) 0.dp else subOffset)) {
                            MathSequenceRow(
                                nodes = node.sub,
                                fontSize = scriptSize,
                                color = color,
                                fontWeight = fontWeight,
                                horizontalArrangement = Arrangement.Start,
                            )
                        }
                    }
                }
            }
        }

        is MathNode.Fraction -> {
            val fracFontSize = (fontSize.value * 0.84f).sp
            val barThickness = (fontSize.value * 0.065f).coerceIn(1.2f, 2.2f).dp
            Column(
                modifier = Modifier
                    .width(IntrinsicSize.Max)
                    .padding(horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    MathSequenceRow(
                        nodes = node.numerator,
                        fontSize = fracFontSize,
                        color = color,
                        fontWeight = fontWeight,
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(barThickness)
                        .background(color),
                )
                Box(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    MathSequenceRow(
                        nodes = node.denominator,
                        fontSize = fracFontSize,
                        color = color,
                        fontWeight = fontWeight,
                    )
                }
            }
        }

        is MathNode.Sqrt -> {
            val strokePx = (fontSize.value * 0.075f).coerceIn(1.4f, 2.4f)
            val radWidth = (fontSize.value * 0.50f).coerceIn(10f, 18f).dp
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                verticalAlignment = Alignment.Bottom,
            ) {
                Canvas(
                    modifier = Modifier
                        .width(radWidth)
                        .fillMaxHeight(),
                ) {
                    val w = size.width
                    val h = size.height
                    val stroke = Stroke(
                        width = strokePx.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    )
                    val path = Path().apply {
                        moveTo(0f, h * 0.58f)
                        lineTo(w * 0.28f, h * 0.52f)
                        lineTo(w * 0.58f, h * 0.92f)
                        lineTo(w, stroke.width * 0.8f)
                    }
                    drawPath(path = path, color = color, style = stroke)
                }
                Column(modifier = Modifier.width(IntrinsicSize.Max)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(strokePx.dp)
                            .background(color),
                    )
                    Box(
                        modifier = Modifier
                            .padding(start = 3.dp, end = 4.dp, top = 2.dp),
                    ) {
                        MathSequenceRow(
                            nodes = node.inner,
                            fontSize = fontSize,
                            color = color,
                            fontWeight = fontWeight,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Formats a builder token cleanly so tokens with subscripts/superscripts/sqrt look authentic.
 */
fun normalizeTokenToFormula(token: String): String {
    return when {
        token.startsWith("\\sqrt") -> token
        token == "ρ" -> "\\rho"
        token == "λ" -> "\\lambda"
        token == "η" -> "\\eta"
        token == "ν" -> "\\nu"
        token == "π" -> "\\pi"
        token == "2π" -> "2 \\cdot \\pi"
        token == "Δx" -> "\\Delta x"
        token == "Δt" -> "\\Delta t"
        token == "Δx^{2}" -> "\\Delta x^{2}"
        token == "F_{т}" -> "F_{\\text{т}}"
        token == "F_{упр}" -> "F_{\\text{упр}}"
        token == "F_{А}" -> "F_{\\text{А}}"
        token == "F_{Л}" -> "F_{\\text{Л}}"
        token == "E_{к}" -> "E_{\\text{к}}"
        token == "E_{п}" -> "E_{\\text{п}}"
        token == "A_{вых}" -> "A_{\\text{вых}}"
        token == "h·ν" -> "h \\cdot \\nu"
        token == "p·V" -> "p \\cdot V"
        token == "L·C" -> "L \\cdot C"
        token == "v - v_{0}" -> "v - v_{0}"
        token == "|q_{1}·q_{2}|" -> "|q_{1} \\cdot q_{2}|"
        token == "√(L/C)" -> "\\sqrt{\\frac{L}{C}}"
        else -> token
    }
}
