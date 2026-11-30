; Инициализация исходного массива по адресам 0, 1, 2
ldc 0, 1
ldc 100, 2
write 1, 2

ldc 1, 1
ldc 200, 2
write 1, 2

ldc 2, 1
ldc 300, 2
write 1, 2

; Копирование элементов из адресов 0..2 в адреса 10..12
read 0, 3
ldc 10, 4
write 4, 3

read 1, 3
ldc 11, 4
write 4, 3

read 2, 3
ldc 12, 4
write 4, 3
