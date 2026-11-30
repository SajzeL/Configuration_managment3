/** Параметры декодирования команд УВМ (Вариант №4). */
private object DecodingSpec {
    const val SIZE_SHORT = 3
    const val SIZE_LONG = 5
    const val BYTE_MASK = 0xFF
    const val LONG_BYTE_MASK = 0xFFL
    const val BITS_PER_BYTE = 8

    const val MASK_6_BITS = 0x3F
    const val MASK_10_BITS = 0x3FF
    const val MASK_24_BITS = 0xFFFFFF

    const val SHIFT_B = 8
    const val SHIFT_C_SHORT = 14
    const val SHIFT_C_CONST = 18
    const val SHIFT_C_LONG = 32
}

/** Декодер машинного кода УВМ в промежуточное представление. */
class MachineCodeDecoder {

    /**
     * Декодирует одну инструкцию из массива байтов начиная с позиции [offset].
     *
     * @param code Память команд.
     * @param offset Текущий указатель команд.
     * @return Пара из декодированной [Instruction] и её размера в байтах.
     */
    fun decodeNext(code: ByteArray, offset: Int): Pair<Instruction, Int> {
        val opCode = code[offset].toInt() and DecodingSpec.BYTE_MASK
        return when (opCode) {
            OpCodes.LOAD_CONST -> decodeLoadConst(code, offset)
            OpCodes.READ_MEM -> decodeReadMem(code, offset)
            OpCodes.WRITE_MEM, OpCodes.SHL -> decodeRegisterPair(code, offset, opCode)
            else -> throw IllegalStateException("Неизвестный код операции: $opCode")
        }
    }

    /** Декодирует команду загрузки константы (3 байта). */
    private fun decodeLoadConst(code: ByteArray, offset: Int): Pair<Instruction, Int> {
        val raw = readLittleEndian(code, offset, DecodingSpec.SIZE_SHORT)
        val b = ((raw shr DecodingSpec.SHIFT_B) and DecodingSpec.MASK_10_BITS.toLong()).toInt()
        val c = ((raw shr DecodingSpec.SHIFT_C_CONST) and DecodingSpec.MASK_6_BITS.toLong()).toInt()
        return Instruction(OpCodes.LOAD_CONST, b, c) to DecodingSpec.SIZE_SHORT
    }

    /** Декодирует команду чтения из памяти (5 байт). */
    private fun decodeReadMem(code: ByteArray, offset: Int): Pair<Instruction, Int> {
        val raw = readLittleEndian(code, offset, DecodingSpec.SIZE_LONG)
        val b = ((raw shr DecodingSpec.SHIFT_B) and DecodingSpec.MASK_24_BITS.toLong()).toInt()
        val c = ((raw shr DecodingSpec.SHIFT_C_LONG) and DecodingSpec.MASK_6_BITS.toLong()).toInt()
        return Instruction(OpCodes.READ_MEM, b, c) to DecodingSpec.SIZE_LONG
    }

    /** Декодирует команды write и shl (3 байта). */
    private fun decodeRegisterPair(
        code: ByteArray,
        offset: Int,
        opCode: Int
    ): Pair<Instruction, Int> {
        val raw = readLittleEndian(code, offset, DecodingSpec.SIZE_SHORT)
        val b = ((raw shr DecodingSpec.SHIFT_B) and DecodingSpec.MASK_6_BITS.toLong()).toInt()
        val c = ((raw shr DecodingSpec.SHIFT_C_SHORT) and DecodingSpec.MASK_6_BITS.toLong()).toInt()
        return Instruction(opCode, b, c) to DecodingSpec.SIZE_SHORT
    }

    /** Считывает [size] байтов в формате Little-Endian в целое число. */
    private fun readLittleEndian(code: ByteArray, offset: Int, size: Int): Long {
        require(offset + size <= code.size) { "Неожиданный конец памяти команд" }
        var result = 0L
        for (i in 0 until size) {
            val byteVal = code[offset + i].toLong() and DecodingSpec.LONG_BYTE_MASK
            result = result or (byteVal shl (i * DecodingSpec.BITS_PER_BYTE))
        }
        return result
    }
}
