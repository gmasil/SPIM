.data
	m:
		.asciiz "*"
	e:
		.asciiz "="
	nl:
		.asciiz "\n" "cool"
	thanks:
		.word 7602280 6357102 7012384 7929967 7667722
		.half 0
.text
	main:
		jal readint
		move $s0 $v0
		jal printintv0
		jal printm
		jal readint
		move $s1 $v0
		jal printintv0
		jal printm
		jal readint
		move $s2 $v0
		jal printintv0
		jal printe
		mult $s0 $s1
		mflo $s0
		mult $s0 $s2
		mflo $a0
		jal printint
		jal printnl
		jal thankyou
		j end
	end:
		li $v0 10
		syscall
	printintv0:
		move $a0 $v0
	printint:
		li $v0 1
		syscall
		jr $ra
	readint:
		li $v0 5
		syscall
		jr $ra
	printm:
		la $a0 m
		li $v0 4
		syscall
		jr $ra
	printe:
		la $a0 e
		li $v0 4
		syscall
		jr $ra
	printnl:
		la $a0 nl
		li $v0 4
		syscall
		jr $ra
	thankyou:
		la $a0 thanks
		li $v0 4
		syscall
		jr $ra
