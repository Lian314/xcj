package com.xcj2.script

import com.xcj2.model.EndingId
import com.xcj2.model.WorldState

/**
 * Pure Kotlin recursive-descent condition expression parser & evaluator.
 * Supports:
 *   quest.<id>.stage, party.has('id'), item.count('id'), ending.unlocked('id'),
 *   xingxiu.count, xingxiu.has('id'), bond.<hero>, stats.<key>, flags.<key>,
 *   &&, ||, !, ==, !=, >, >=, <, <=, +, -, parentheses, boolean/int/string literals.
 */
object ConditionEvaluator {

    private sealed interface Token {
        data class Ident(val text: String) : Token
        data class NumberLit(val value: Int) : Token
        data class StringLit(val value: String) : Token
        data class BoolLit(val value: Boolean) : Token
        data class Op(val text: String) : Token
        data object LParen : Token
        data object RParen : Token
        data object Eof : Token
    }

    fun validateSyntax(expr: String): Result<Unit> = runCatching {
        if (expr.isBlank()) return@runCatching
        val tokens = tokenize(expr)
        val parser = Parser(tokens, WorldState(), validateOnly = true)
        parser.parseOr()
        require(parser.peek() == Token.Eof) { "Unexpected trailing token: ${parser.peek()} in '$expr'" }
    }

    fun evaluate(expr: String?, state: WorldState): Boolean {
        if (expr.isNullOrBlank()) return true
        val tokens = tokenize(expr)
        val parser = Parser(tokens, state, validateOnly = false)
        val result = parser.parseOr()
        require(parser.peek() == Token.Eof) { "Unexpected trailing token: ${parser.peek()} in '$expr'" }
        return toBool(result)
    }

    private fun tokenize(input: String): List<Token> {
        val out = mutableListOf<Token>()
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            when {
                ch.isWhitespace() -> i++
                ch == '(' -> { out += Token.LParen; i++ }
                ch == ')' -> { out += Token.RParen; i++ }
                ch == '\'' || ch == '"' -> {
                    val quote = ch
                    i++
                    val sb = StringBuilder()
                    while (i < input.length && input[i] != quote) {
                        sb.append(input[i]); i++
                    }
                    require(i < input.length) { "Unterminated string literal in '$input'" }
                    i++
                    out += Token.StringLit(sb.toString())
                }
                input.startsWith("&&", i) -> { out += Token.Op("&&"); i += 2 }
                input.startsWith("||", i) -> { out += Token.Op("||"); i += 2 }
                input.startsWith("==", i) -> { out += Token.Op("=="); i += 2 }
                input.startsWith("!=", i) -> { out += Token.Op("!="); i += 2 }
                input.startsWith(">=", i) -> { out += Token.Op(">="); i += 2 }
                input.startsWith("<=", i) -> { out += Token.Op("<="); i += 2 }
                ch in setOf('!', '>', '<', '+', '-') -> { out += Token.Op(ch.toString()); i++ }
                ch.isDigit() -> {
                    val start = i
                    while (i < input.length && input[i].isDigit()) i++
                    out += Token.NumberLit(input.substring(start, i).toInt())
                }
                ch.isLetter() || ch == '_' -> {
                    val start = i
                    while (i < input.length && (input[i].isLetterOrDigit() || input[i] == '_' || input[i] == '.')) i++
                    val word = input.substring(start, i)
                    when (word) {
                        "true" -> out += Token.BoolLit(true)
                        "false" -> out += Token.BoolLit(false)
                        else -> out += Token.Ident(word)
                    }
                }
                else -> error("Unexpected character '$ch' at index $i in '$input'")
            }
        }
        out += Token.Eof
        return out
    }

    private fun toBool(v: Any): Boolean = when (v) {
        is Boolean -> v
        is Int -> v != 0
        is String -> v.isNotEmpty()
        else -> false
    }

    private fun toInt(v: Any): Int = when (v) {
        is Int -> v
        is Boolean -> if (v) 1 else 0
        is String -> v.toIntOrNull() ?: 0
        else -> 0
    }

    private class Parser(
        private val tokens: List<Token>,
        private val state: WorldState,
        private val validateOnly: Boolean
    ) {
        private var pos = 0
        fun peek(): Token = tokens[pos]
        private fun next(): Token = tokens[pos++]

        fun parseOr(): Any {
            var left = parseAnd()
            while (peek() == Token.Op("||")) {
                next()
                val right = parseAnd()
                left = toBool(left) || toBool(right)
            }
            return left
        }

        private fun parseAnd(): Any {
            var left = parseEquality()
            while (peek() == Token.Op("&&")) {
                next()
                val right = parseEquality()
                left = toBool(left) && toBool(right)
            }
            return left
        }

        private fun parseEquality(): Any {
            var left = parseComparison()
            while (peek() == Token.Op("==") || peek() == Token.Op("!=")) {
                val op = (next() as Token.Op).text
                val right = parseComparison()
                left = if (op == "==") left == right else left != right
            }
            return left
        }

        private fun parseComparison(): Any {
            var left = parseAddSub()
            while (peek() in setOf(Token.Op(">"), Token.Op(">="), Token.Op("<"), Token.Op("<="))) {
                val op = (next() as Token.Op).text
                val right = parseAddSub()
                val l = toInt(left)
                val r = toInt(right)
                left = when (op) {
                    ">" -> l > r
                    ">=" -> l >= r
                    "<" -> l < r
                    "<=" -> l <= r
                    else -> false
                }
            }
            return left
        }

        private fun parseAddSub(): Any {
            var left = parseUnary()
            while (peek() == Token.Op("+") || peek() == Token.Op("-")) {
                val op = (next() as Token.Op).text
                val right = parseUnary()
                left = if (op == "+") toInt(left) + toInt(right) else toInt(left) - toInt(right)
            }
            return left
        }

        private fun parseUnary(): Any {
            return when (peek()) {
                Token.Op("!") -> {
                    next()
                    !toBool(parseUnary())
                }
                Token.Op("-") -> {
                    next()
                    -toInt(parseUnary())
                }
                else -> parsePrimary()
            }
        }

        private fun parsePrimary(): Any {
            return when (val tok = next()) {
                is Token.NumberLit -> tok.value
                is Token.StringLit -> tok.value
                is Token.BoolLit -> tok.value
                Token.LParen -> {
                    val inner = parseOr()
                    require(next() == Token.RParen) { "Missing closing ')'" }
                    inner
                }
                is Token.Ident -> {
                    if (peek() == Token.LParen) {
                        next()
                        val arg = (next() as? Token.StringLit)?.value
                            ?: error("Function '${tok.text}' expects string literal argument")
                        require(next() == Token.RParen) { "Missing closing ')' after '${tok.text}'" }
                        evalCall(tok.text, arg)
                    } else {
                        evalVar(tok.text)
                    }
                }
                else -> error("Unexpected token: $tok")
            }
        }

        private fun evalCall(fn: String, arg: String): Any = when (fn) {
            "party.has" -> if (validateOnly) false else (arg in state.activePartyIds || arg in state.reservePartyIds || state.heroes[arg]?.unlocked == true)
            "item.count" -> if (validateOnly) 0 else (state.inventory[arg] ?: 0)
            "xingxiu.has" -> if (validateOnly) false else (arg in state.ownedXingXiu)
            "ending.unlocked" -> if (validateOnly) false else state.unlockedEndings.any { it.name == arg }
            else -> error("Unknown condition function: $fn")
        }

        private fun evalVar(path: String): Any {
            val parts = path.split(".")
            return when (parts.firstOrNull()) {
                "xingxiu" -> when (parts.getOrNull(1)) {
                    "count" -> state.xingXiuCount
                    else -> error("Unknown xingxiu property: $path")
                }
                "quest" -> {
                    require(parts.size == 3 && parts[2] == "stage") { "Invalid quest path: $path" }
                    state.questStages[parts[1]] ?: 0
                }
                "bond" -> when (parts.getOrNull(1)) {
                    "wanqing" -> state.bond.wanqing
                    "xiyu" -> state.bond.xiyu
                    "team" -> state.bond.team
                    "lu" -> state.bond.lu
                    "muyunfeng" -> state.bond.muyunfeng
                    "su" -> state.bond.su
                    else -> error("Unknown bond variable: $path")
                }
                "stats" -> when (parts.getOrNull(1)) {
                    "humanity_spark" -> state.stats.humanitySpark
                    "celestial_order" -> state.stats.celestialOrder
                    "dual_harmony" -> state.stats.dualHarmony
                    else -> error("Unknown stats variable: $path")
                }
                "flags" -> {
                    require(parts.size == 2 && parts[1].isNotBlank()) { "Invalid flag path: $path" }
                    state.flags[parts[1]] == true
                }
                else -> error("Unknown variable namespace: $path")
            }
        }
    }
}
