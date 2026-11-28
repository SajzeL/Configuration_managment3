/** Коды операций (поле A) учебной виртуальной машины. */
object OpCodes {
    const val LOAD_CONST = 10
    const val READ_MEM = 230
    const val WRITE_MEM = 18
    const val SHL = 141
}

/**
 * Промежуточное представление команды УВМ.
 *
 * @property a Код операции.
 * @property b Первый операнд.
 * @property c Второй операнд.
 */
data class Instruction(
    val a: Int,
    val b: Int,
    val c: Int
) {
    /** Форматирует команду в виде полей и значений для режима тестирования. */
    fun toTestString(): String = "A=$a, B=$b, C=$c"
}
