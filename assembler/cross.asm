.data
	cross:
		.half 8224 0
	nl:
		.asciiz "\n"
.text
		la $a0 cross
		li $v0 4
		syscall
		jal printnl
		li $v0 10
		syscall
	printcross:
		la $a0 cross
		move $s7 $ra
		jal print
		jr $s7
	printnl:
		move $s7 $ra
		la $a0 nl
		jal print
		jr $s7
	print:
		li $v0 4
		syscall
		jr $ra

		