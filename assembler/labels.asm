.data
	x:
		.word 13 14
	y:
		.byte 12
	z:
		.half 5
.text
	main:
		lw $t0 x
		lb $t1 y
		lh $t2 z
		addi $v0 $zero 10
		syscall
