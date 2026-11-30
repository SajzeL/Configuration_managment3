@echo off
chcp 65001 > nul

echo === 1. Тест спецификации УВМ ===
call gradlew.bat run --args="asm tests/test_spec.asm spec.bin --test"

echo === 2. Тест копирования массива ===
call gradlew.bat run --args="asm tests/test_copy.asm copy.bin"
call gradlew.bat run --args="run copy.bin dump_copy.xml 0-15"

echo === 3. Основная задача: сдвиг двух векторов длины 6 ===
call gradlew.bat run --args="asm tests/vector_shl_1.asm vec1.bin"
call gradlew.bat run --args="run vec1.bin dump_vec1.xml 0-15"
