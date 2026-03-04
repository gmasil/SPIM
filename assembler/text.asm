.data
nl: .asciiz "\n"
.text
	main:
				
	end:
		li $v0 10
		syscall
	printnl:
		la $a0 nl
		li $v0 4
		syscall
		jr $ra

