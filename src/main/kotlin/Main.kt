import java.io.File

/** Константы аргументов командной строки. */
private object CliConfig {
    const val MIN_ARGS_COUNT = 2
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

    val inputFile = File(args[0])
    require(inputFile.exists()) { "Файл не найден: ${args[0]}" }

    val isTestMode = args.contains(CliConfig.TEST_FLAG)
    val assembler = Assembler()
    val instructions = assembler.parseProgram(inputFile.readLines())

    if (isTestMode) {
        instructions.forEach { println(it.toTestString()) }
    }
}
