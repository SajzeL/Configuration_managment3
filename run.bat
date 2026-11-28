@echo off
call gradlew.bat run --args="tests/test_spec.asm out.bin --test"
