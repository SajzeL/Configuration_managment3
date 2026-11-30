; Вектор 1: [1, 1, 1, 1, 1, 1]
ldc 0, 1
ldc 1, 2
write 1, 2
ldc 1, 1
write 1, 2
ldc 2, 1
write 1, 2
ldc 3, 1
write 1, 2
ldc 4, 1
write 1, 2
ldc 5, 1
write 1, 2

; Вектор 2: [0, 4, 8, 12, 16, 20]
ldc 10, 1
ldc 0, 2
write 1, 2
ldc 11, 1
ldc 4, 2
write 1, 2
ldc 12, 1
ldc 8, 2
write 1, 2
ldc 13, 1
ldc 12, 2
write 1, 2
ldc 14, 1
ldc 16, 2
write 1, 2
ldc 15, 1
ldc 20, 2
write 1, 2

; Вычисления и запись в Вектор 1
read 0, 2
read 10, 3
shl 2, 3
ldc 0, 1
write 1, 2

read 1, 2
read 11, 3
shl 2, 3
ldc 1, 1
write 1, 2

read 2, 2
read 12, 3
shl 2, 3
ldc 2, 1
write 1, 2

read 3, 2
read 13, 3
shl 2, 3
ldc 3, 1
write 1, 2

read 4, 2
read 14, 3
shl 2, 3
ldc 4, 1
write 1, 2

read 5, 2
read 15, 3
shl 2, 3
ldc 5, 1
write 1, 2
