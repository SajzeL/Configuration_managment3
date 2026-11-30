import java.io.File

/** Константы аргументов командной строки. */
private object CliConfig {
    const val MODE_INDEX = 0
    const val ASM_MIN_ARGS = 3
    const val RUN_ARGS_COUNT = 4
    const val INPUT_INDEX = 1
    const val OUTPUT_INDEX = 2
    const val RANGE_INDEX = 3
    const val RANGE_PARTS = 2
    const val MODE_ASM = "asm"
    const val MODE_RUN = "run"
    const val TEST_FLAG = "--test"
}

/**
 * Точка входа CLI-приложения УВМ.
 *
 * @param args Аргументы: asm <in> <out> [--test] или run <bin> <dump.xml> <start-end>.
 */
fun main(args: Array<String>) {
    require(args.isNotEmpty()) {
        "Укажите режим: asm <in> <out> [--test] или run <bin> <dump.xml> <start-end>"
    }

    when (args[CliConfig.MODE_INDEX]) {
        CliConfig.MODE_ASM -> runAssembler(args)
        CliConfig.MODE_RUN -> runInterpreter(args)
        else -> throw IllegalArgumentException("Неизвестный режим: ${args[CliConfig.MODE_INDEX]}")
    }
}

/** Запускает трансляцию исходного кода в бинарный файл. */
private fun runAssembler(args: Array<String>) {
    require(args.size >= CliConfig.ASM_MIN_ARGS) {
        "Использование: asm <исходный_файл> <выходной_файл> [--test]"
    }
    val inputFile = File(args[CliConfig.INPUT_INDEX])
    val outputFile = File(args[CliConfig.OUTPUT_INDEX])
    require(inputFile.exists()) { "Файл не найден: ${inputFile.path}" }

    val instructions = Assembler().parseProgram(inputFile.readLines())
    val encoder = MachineCodeEncoder()
    outputFile.writeBytes(encoder.encodeProgram(instructions))
    println("Ассемблировано команд: ${instructions.size}")

    if (args.contains(CliConfig.TEST_FLAG)) {
        instructions.forEach { inst ->
            val hex = encoder.encodeInstruction(inst).joinToString(", ") { "0x%02X".format(it) }
            println(hex)
        }
    }
}

/** Запускает интерпретатор бинарного файла и сохраняет XML-дамп памяти. */
private fun runInterpreter(args: Array<String>) {
    require(args.size == CliConfig.RUN_ARGS_COUNT) {
        "Использование: run <бинарный_файл> <дамп.xml> <начало-конец>"
    }
    val binFile = File(args[CliConfig.INPUT_INDEX])
    val dumpFile = File(args[CliConfig.OUTPUT_INDEX])
    require(binFile.exists()) { "Файл не найден: ${binFile.path}" }

    val (startAddr, endAddr) = parseRange(args[CliConfig.RANGE_INDEX])
    val interpreter = Interpreter()
    interpreter.execute(binFile.readBytes())

    val dump = interpreter.dumpMemoryRange(startAddr, endAddr)
    XmlDumpWriter().write(dumpFile, dump)
    println("Дамп памяти ($startAddr..$endAddr) сохранён в ${dumpFile.path}")
}

/** Разбирает строку диапазона адресов вида "0-15". */
private fun parseRange(rawRange: String): Pair<Int, Int> {
    val parts = rawRange.split("-")
    require(parts.size == CliConfig.RANGE_PARTS) { "Ожидался диапазон вида start-end: $rawRange" }
    val start = parts[0].toIntOrNull() ?: throw IllegalArgumentException("Неверный адрес: $rawRange")
    val end = parts[1].toIntOrNull() ?: throw IllegalArgumentException("Неверный адрес: $rawRange")
    return start to end
}
