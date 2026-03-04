.data
	plus:
		.asciiz "+"
	gleich:
		.asciiz "="
	nl:
		.asciiz "\n"
	enterint:
		.asciiz "enter decimal integer:"
.text
	main:
		la $a0 enterint
		jal print
		la $a0 nl
		jal print
		jal readint
		move $s0 $v0
		move $a0 $v0
		jal printint
		jal printplus
		jal readint
		move $s1 $v0
		move $a0 $v0
		jal printint
		jal printgleich
		add $a0 $s0 $s1
		jal printint
		la $a0 nl
		jal print
		j end
	end:
		li $v0 10
		syscall
	print:
		li $v0 4
		syscall
		jr $ra
	readint:
		li $v0 5
		syscall
		jr $ra
	printint:
		li $v0 1
		syscall
		jr $ra
	printgleich:
		la $a0 gleich
		li $v0 4
		syscall
		jr $ra
	printplus:
		la $a0 plus
		li $v0 4
		syscall
		jr $ra
