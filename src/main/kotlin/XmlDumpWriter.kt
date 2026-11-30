import java.io.File

/** Сериализатор дампа памяти УВМ в формат XML. */
class XmlDumpWriter {

    /**
     * Записывает список пар (адрес, значение) в XML-файл.
     *
     * @param file Целевой файл дампа.
     * @param memoryDump Список пар адрес-значение.
     */
    fun write(file: File, memoryDump: List<Pair<Int, Int>>) {
        val builder = StringBuilder()
        builder.appendLine("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
        builder.appendLine("<memory>")
        for ((address, value) in memoryDump) {
            builder.appendLine("  <cell address=\"$address\">$value</cell>")
        }
        builder.appendLine("</memory>")
        file.writeText(builder.toString())
    }
}
