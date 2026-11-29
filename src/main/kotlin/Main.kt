import java.io.File

/** Константы аргументов командной строки. */
private object CliConfig {
    const val MIN_ARGS_COUNT = 2
    const val INPUT_ARG_INDEX = 0
    const val OUTPUT_ARG_INDEX = 1
    const val TEST_FLAG = "--test"
}

/**
 * Точка входа CLI-приложения ассемблера.
 *
 * @param args Аргументы командной строки: <input> <output> [--test].
 */
fun main(args: Array<String>) {
    require(args.size >= CliConfig.MIN_ARGS_COUNT) {
        "Использование: assembler <исходный_файл> <выходной_файл> [--test]"
    }

    val inputFile = File(args[CliConfig.INPUT_ARG_INDEX])
    val outputFile = File(args[CliConfig.OUTPUT_ARG_INDEX])
    require(inputFile.exists()) { "Файл не найден: ${inputFile.path}" }

    val instructions = Assembler().parseProgram(inputFile.readLines())
    val encoder = MachineCodeEncoder()
    val binaryData = encoder.encodeProgram(instructions)

    outputFile.writeBytes(binaryData)
    println("Ассемблировано команд: ${instructions.size}")

    if (args.contains(CliConfig.TEST_FLAG)) {
        printTestBytes(instructions, encoder)
    }
}

/** Выводит байтовое представление каждой команды в формате спецификации. */
private fun printTestBytes(instructions: List<Instruction>, encoder: MachineCodeEncoder) {
    for (instruction in instructions) {
        val bytes = encoder.encodeInstruction(instruction)
        val formatted = bytes.joinToString(", ") { byte -> "0x%02X".format(byte) }
        println(formatted)
    }
}
