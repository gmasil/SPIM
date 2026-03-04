.data
x: .word 13
y: .word 9
.text
    main:
        lw $t0 x
        lw $t1 y
        li $t2 0
    if:
        beq $t0 $zero end
    loop:
        add $t2 $t2 $t1
        addi $t0 $t0 -1
        j if
    end:
        add $a0 $t2 $zero
        li $v0 1
        syscall
        li $v0 10
        syscall




