package com.ionicbyte.dnicalc

enum class Kind { DNI, NIE, ENTITY }
data class Check(val kind: Kind, val valid: Boolean)

object Documents {
    private const val letters = "TRWAGMYFPDXBNJZSQVHLCKE"
    private val dni = Regex("[0-9]{8}")
    private val nie = Regex("[XYZ][0-9]{7}")
    private val entity = Regex("[ABCDEFGHJNPQRSUVW][0-9]{7}")
    private val separators = Regex("[.\\s\\u00a0-]")

    fun normalize(text: String) = text.replace(separators, "").map {
        if (it in 'a'..'z') it.uppercaseChar() else it
    }.joinToString("")

    fun calculate(text: String): String? {
        val body = normalize(text)
        val numeric = when {
            dni.matches(body) -> body
            nie.matches(body) -> "XYZ".indexOf(body.first()).toString() + body.drop(1)
            else -> return null
        }
        return body + letters[numeric.toInt() % 23]
    }

    fun check(text: String): Check? {
        val value = normalize(text)
        if (value.length != 9) return null
        val body = value.dropLast(1)
        val last = value.last()
        if (entity.matches(body)) {
            val sum = body.drop(1).mapIndexed { index, c ->
                val n = c.digitToInt() * if (index % 2 == 0) 2 else 1
                n / 10 + n % 10
            }.sum()
            val digit = (10 - sum % 10) % 10
            val matchesDigit = last == digit.digitToChar()
            val matchesLetter = last == "JABCDEFGHI"[digit]
            return Check(Kind.ENTITY, when (body.first()) {
                in "ABEH" -> matchesDigit
                in "PQRSW" -> matchesLetter
                else -> matchesDigit || matchesLetter
            })
        }
        val expected = calculate(body) ?: return null
        return Check(if (body.first().isDigit()) Kind.DNI else Kind.NIE, expected == value)
    }
}
