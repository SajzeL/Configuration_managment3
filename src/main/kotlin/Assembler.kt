/** Транслятор исходного кода ассемблера в промежуточное представление. */
class Assembler {

    private companion object {
        const val EXPECTED_ARGS_COUNT = 2
        const val COMMENT_PREFIX = ";"
        val MNEMONIC_MAP = mapOf(
            "ldc" to OpCodes.LOAD_CONST,
            "read" to OpCodes.READ_MEM,
            "write" to OpCodes.WRITE_MEM,
            "shl" to OpCodes.SHL
        )
    }

    /**
     * Разбирает список строк программы в список инструкций.
     *
     * @param lines Строки исходного файла.
     * @return Список объектов [Instruction].
     */
    fun parseProgram(lines: List<String>): List<Instruction> {
        return lines.mapNotNull { line -> parseLine(line) }
    }

    /** Разбирает одну строку исходного кода. */
    private fun parseLine(rawLine: String): Instruction? {
        val cleanLine = rawLine.substringBefore(COMMENT_PREFIX).trim()
        if (cleanLine.isEmpty()) return null

        val parts = cleanLine.split(Regex("\\s+"), limit = EXPECTED_ARGS_COUNT)
        require(parts.size == EXPECTED_ARGS_COUNT) { "Неверный формат строки: $rawLine" }

        val mnemonic = parts[0].lowercase()
        val opCode = MNEMONIC_MAP[mnemonic]
            ?: throw IllegalArgumentException("Неизвестная команда: $mnemonic")

        val args = parseArguments(parts[1], rawLine)
        return Instruction(a = opCode, b = args.first, c = args.second)
    }

    /** Извлекает два целочисленных аргумента, разделённых запятой. */
    private fun parseArguments(rawArgs: String, context: String): Pair<Int, Int> {
        val tokens = rawArgs.split(",").map { it.trim() }
        require(tokens.size == EXPECTED_ARGS_COUNT) { "Ожидалось 2 аргумента: $context" }

        val first = tokens[0].toIntOrNull()
            ?: throw IllegalArgumentException("Некорректный аргумент B: ${tokens[0]}")
        val second = tokens[1].toIntOrNull()
            ?: throw IllegalArgumentException("Некорректный аргумент C: ${tokens[1]}")

        return first to second
    }
}
