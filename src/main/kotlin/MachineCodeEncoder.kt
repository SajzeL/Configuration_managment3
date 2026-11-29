/** Параметры битовой упаковки команд УВМ (Вариант №4). */
private object EncodingSpec {
    const val BYTE_SIZE_SHORT = 3
    const val BYTE_SIZE_LONG = 5
    const val BYTE_MASK = 0xFFL
    const val BITS_PER_BYTE = 8

    const val MASK_6_BITS = 0x3FL
    const val MASK_10_BITS = 0x3FFL
    const val MASK_24_BITS = 0xFFFFFFL

    const val SHIFT_B = 8
    const val SHIFT_C_SHORT = 14
    const val SHIFT_C_CONST = 18
    const val SHIFT_C_LONG = 32
}

/** Кодировщик промежуточного представления команд в машинный код. */
class MachineCodeEncoder {

    /**
     * Преобразует список инструкций в единый массив байтов.
     *
     * @param instructions Список инструкций программы.
     * @return Массив байтов машинного кода.
     */
    fun encodeProgram(instructions: List<Instruction>): ByteArray {
        val result = mutableListOf<Byte>()
        for (instruction in instructions) {
            result.addAll(encodeInstruction(instruction).toList())
        }
        return result.toByteArray()
    }

    /** Кодирует одну инструкцию согласно её коду операции. */
    fun encodeInstruction(instruction: Instruction): ByteArray {
        return when (instruction.a) {
            OpCodes.LOAD_CONST -> packLoadConst(instruction)
            OpCodes.READ_MEM -> packReadMem(instruction)
            OpCodes.WRITE_MEM -> packRegisterPair(instruction)
            OpCodes.SHL -> packRegisterPair(instruction)
            else -> throw IllegalArgumentException("Неизвестный опкод: ${instruction.a}")
        }
    }

    /** Упаковывает команду загрузки константы (3 байта). */
    private fun packLoadConst(inst: Instruction): ByteArray {
        val aPart = inst.a.toLong() and EncodingSpec.BYTE_MASK
        val bPart = (inst.b.toLong() and EncodingSpec.MASK_10_BITS) shl EncodingSpec.SHIFT_B
        val cPart = (inst.c.toLong() and EncodingSpec.MASK_6_BITS) shl EncodingSpec.SHIFT_C_CONST
        return toLittleEndian(aPart or bPart or cPart, EncodingSpec.BYTE_SIZE_SHORT)
    }

    /** Упаковывает команду чтения из памяти (5 байт). */
    private fun packReadMem(inst: Instruction): ByteArray {
        val aPart = inst.a.toLong() and EncodingSpec.BYTE_MASK
        val bPart = (inst.b.toLong() and EncodingSpec.MASK_24_BITS) shl EncodingSpec.SHIFT_B
        val cPart = (inst.c.toLong() and EncodingSpec.MASK_6_BITS) shl EncodingSpec.SHIFT_C_LONG
        return toLittleEndian(aPart or bPart or cPart, EncodingSpec.BYTE_SIZE_LONG)
    }

    /** Упаковывает команды write и shl (3 байта). */
    private fun packRegisterPair(inst: Instruction): ByteArray {
        val aPart = inst.a.toLong() and EncodingSpec.BYTE_MASK
        val bPart = (inst.b.toLong() and EncodingSpec.MASK_6_BITS) shl EncodingSpec.SHIFT_B
        val cPart = (inst.c.toLong() and EncodingSpec.MASK_6_BITS) shl EncodingSpec.SHIFT_C_SHORT
        return toLittleEndian(aPart or bPart or cPart, EncodingSpec.BYTE_SIZE_SHORT)
    }

    /** Преобразует целое число в массив байтов формата Little-Endian. */
    private fun toLittleEndian(value: Long, size: Int): ByteArray {
        return ByteArray(size) { index ->
            ((value shr (index * EncodingSpec.BITS_PER_BYTE)) and EncodingSpec.BYTE_MASK).toByte()
        }
    }
}
