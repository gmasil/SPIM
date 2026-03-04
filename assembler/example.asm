.data
    x: .word 13
    y: .word 28
.text
    main:
        lw $t0 x                # load x into reg $t0
        lw $t1 y                # load y int reg $t1
        add $a0 $t0 $t1     # $a0 = $t0 + $t1 (x+y)
        addi $v0 $zero 1                # prepare print $a0 (x+y)
        syscall                  # print
        addi $v0 $zero 10               # prepare SYSTEM HALT
        syscall                  # HALT




