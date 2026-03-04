.data
sum: .asciiz =
plus: .asciiz +
nl: .asciiz \n
length: .byte 7
array: .half 27 56 37 48 28 59 27
.text
    main:
        lb $t0 length
        li $s1 0
        la $s0 array
    loop:
        lh $a0 $s0
        li $v0 1
        syscall
        add $s1 $s1 $a0
        addi $s0 $s0 2
        addi $t0 $t0 -1
        jal pp
        bgtz $t0 loop
    erg:
        la $a0 sum
        li $v0 4
        syscall
        move $a0 $s1
        li $v0 1
        syscall
        jal pn
    end:
        li $v0 10
        syscall
    pp:
        blez $t0 back
        la $a0 plus
        li $v0 4
        syscall
    back:
        jr $ra
    pn:
        la $a0 nl
        li $v0 4
        syscall
        jr $ra




