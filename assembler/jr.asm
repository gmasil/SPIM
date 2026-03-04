.data

.text
    main:
        li $t0 4
        li $a0 0
        li $t0 4
    loop:
        addi $a0 $a0 1
        li $v0 1
        syscall
        j loop
        li $v0 10
        syscall




