.data
nl: .asciiz \n
.text
    main:
        addi $v0 $zero 5
        syscall
        add $a0 $v0 $zero
        addi $v0 $zero 1
        syscall
        jal pn
        addi $v0 $zero 10
        syscall
    pn:
        la $a0 nl
        li $v0 4
        syscall
        jr $ra



