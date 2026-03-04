.data

.text
    main:
        li $v0 5
        syscall
        add $s0 $v0 $zero
        li $v0 5
        syscall
        add $s1 $v0 $zero

        li $t0 0

    loop:
        add $t0 $t0 $s0
        addi $s1 $s1 -1
        bgtz $s1 loop

        li $v0 1
        add $a0 $t0 $zero
        syscall

        li $v0 10
        syscall

