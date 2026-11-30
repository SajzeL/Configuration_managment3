/** Конфигурация аппаратных ресурсов УВМ. */
private object VmLimits {
    const val DATA_MEMORY_SIZE = 1024
    const val REGISTERS_COUNT = 64
}

/**
 * Интерпретатор учебной виртуальной машины (Вариант №4).
 *
 * @property dataMemorySize Размер памяти данных в ячейках.
 * @property registersCount Количество регистров общего назначения.
 */
class Interpreter(
    dataMemorySize: Int = VmLimits.DATA_MEMORY_SIZE,
    registersCount: Int = VmLimits.REGISTERS_COUNT
) {
    private val dataMemory = IntArray(dataMemorySize)
    private val registers = IntArray(registersCount)
    private val decoder = MachineCodeDecoder()

    /**
     * Загружает программу в память команд и запускает цикл интерпретации.
     *
     * @param codeMemory Массив байтов с машинным кодом.
     */
    fun execute(codeMemory: ByteArray) {
        var programCounter = 0
        while (programCounter < codeMemory.size) {
            val (instruction, size) = decoder.decodeNext(codeMemory, programCounter)
            executeInstruction(instruction)
            programCounter += size
        }
    }

    /** Возвращает срез памяти данных в диапазоне. */
    fun dumpMemoryRange(startAddress: Int, endAddress: Int): List<Pair<Int, Int>> {
        require(startAddress >= 0 && endAddress < dataMemory.size && startAddress <= endAddress) {
            "Некорректный диапазон адресов: $startAddress..$endAddress"
        }
        return (startAddress..endAddress).map { addr -> addr to dataMemory[addr] }
    }

    /** Выполняет одну декодированную инструкцию. */
    private fun executeInstruction(inst: Instruction) {
        when (inst.a) {
            OpCodes.LOAD_CONST -> registers[inst.c] = inst.b
            OpCodes.READ_MEM -> registers[inst.c] = dataMemory[inst.b]
            OpCodes.WRITE_MEM -> dataMemory[registers[inst.b]] = registers[inst.c]
            OpCodes.SHL -> throw UnsupportedOperationException("Команда shl реализуется на этапе 4")
            else -> throw IllegalArgumentException("Неизвестный опкод: ${inst.a}")
        }
    }
}
