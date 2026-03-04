package de.headshotharp.spim.operation;

import java.util.ArrayList;

import de.headshotharp.spim.Binary;
import de.headshotharp.spim.Console;
import de.headshotharp.spim.Memory;
import de.headshotharp.spim.Registers;
import de.headshotharp.spim.interpreter.Label;
import de.headshotharp.utils.DataUtils;

public class Operations
{
	private static final ArrayList<MipsOperation> operations = new ArrayList<MipsOperation>();
	static
	{
		// REAL MIPS
		operations.add(new MipsOperation("add", "000000", ArgumentType.R, "100000", new Executable()
		{
			@Override
			public StatusChanged execute(Registers regs, Memory mem, Binary[] args)
			{
				int rs = regs.getRegisterData(args[1].toInt()).toInt();
				int rt = regs.getRegisterData(args[2].toInt()).toInt();
				regs.getRegisterData(args[3].toInt()).set(rs + rt);
				return StatusChanged.REGISTERS;
			}
		}, new WordCreator()
		{

			@Override
			public Binary createWord(MipsOperation o, ArrayList<Label> labels, String... args) throws RuntimeException
			{
				Binary[] bins = new Binary[6];
				bins[0] = o.getOpcode();
				int rs = Registers.getRegisterNumber(args[2]);
				if (rs == -1) throw new RuntimeException("No register like '" + args[2] + "'");
				int rt = Registers.getRegisterNumber(args[3]);
				if (rt == -1) throw new RuntimeException("No register like '" + args[3] + "'");
				int rd = Registers.getRegisterNumber(args[1]);
				if (rd == -1) throw new RuntimeException("No register like '" + args[1] + "'");
				bins[1] = new Binary(rs);
				bins[2] = new Binary(rt);
				bins[3] = new Binary(rd);
				bins[4] = new Binary();
				bins[5] = o.getFunction();
				return o.getArgumentType().createWord(bins);
			}
		}, "add $rd $rs $rt\n$rd = $rs + $rt"));

		operations.add(new MipsOperation("addi", "001000", ArgumentType.I, new Executable()
		{
			@Override
			public StatusChanged execute(Registers regs, Memory mem, Binary[] args)
			{
				int rs = regs.getRegisterData(args[1].toInt()).toInt();
				int imm = args[3].toImmediate();
				regs.getRegisterData(args[2].toInt()).set(rs + imm);
				return StatusChanged.REGISTERS;
			}
		}, new WordCreator()
		{

			@Override
			public Binary createWord(MipsOperation o, ArrayList<Label> labels, String... args) throws RuntimeException
			{
				Binary[] bins = new Binary[4];
				bins[0] = o.getOpcode();
				int rt = Registers.getRegisterNumber(args[1]);
				if (rt == -1) throw new RuntimeException("No register like '" + args[1] + "'");
				int rs = Registers.getRegisterNumber(args[2]);
				if (rs == -1) throw new RuntimeException("No register like '" + args[2] + "'");
				int imm = getLabelAdrOrImm(args[3], labels);
				bins[1] = new Binary(rs);
				bins[2] = new Binary(rt);
				bins[3] = new Binary(imm);
				return o.getArgumentType().createWord(bins);
			}
		}, "addi $rt $rs imm\n$rt = $rs + imm"));

		operations.add(new MipsOperation("sub", "000000", ArgumentType.R, "100010", new Executable()
		{
			@Override
			public StatusChanged execute(Registers regs, Memory mem, Binary[] args)
			{
				int rs = regs.getRegisterData(args[1].toInt()).toInt();
				int rt = regs.getRegisterData(args[2].toInt()).toInt();
				regs.getRegisterData(args[3].toInt()).set(rs - rt);
				return StatusChanged.REGISTERS;
			}
		}, new WordCreator()
		{

			@Override
			public Binary createWord(MipsOperation o, ArrayList<Label> labels, String... args) throws RuntimeException
			{
				Binary[] bins = new Binary[6];
				bins[0] = o.getOpcode();
				int rs = Registers.getRegisterNumber(args[2]);
				if (rs == -1) throw new RuntimeException("No register like '" + args[2] + "'");
				int rt = Registers.getRegisterNumber(args[3]);
				if (rt == -1) throw new RuntimeException("No register like '" + args[3] + "'");
				int rd = Registers.getRegisterNumber(args[1]);
				if (rd == -1) throw new RuntimeException("No register like '" + args[1] + "'");
				bins[1] = new Binary(rs);
				bins[2] = new Binary(rt);
				bins[3] = new Binary(rd);
				bins[4] = new Binary();
				bins[5] = o.getFunction();
				return o.getArgumentType().createWord(bins);
			}
		}, "add $rd $rs $rt\n$rd = $rs - $rt"));

		operations.add(new MipsOperation("mult", "000000", ArgumentType.R, "011000", new Executable()
		{

			@Override
			public StatusChanged execute(Registers regs, Memory mem, Binary[] args)
			{
				int rs = regs.getRegisterData(args[1].toInt()).toInt();
				int rt = regs.getRegisterData(args[2].toInt()).toInt();
				long mult = rs * rt;
				String bin = DataUtils.toBinaryString(mult, 64);
				regs.setHI(new Binary(bin.substring(0, 64)));
				regs.setLO(new Binary(bin.substring(32)));
				return StatusChanged.REGISTERS;
			}
		}, new WordCreator()
		{

			@Override
			public Binary createWord(MipsOperation o, ArrayList<Label> labels, String... args) throws RuntimeException
			{
				Binary[] bins = new Binary[6];
				bins[0] = o.getOpcode();
				int rs = Registers.getRegisterNumber(args[1]);
				int rt = Registers.getRegisterNumber(args[2]);
				bins[1] = new Binary(rs);
				bins[2] = new Binary(rt);
				bins[3] = new Binary();
				bins[4] = new Binary();
				bins[5] = o.getFunction();
				return o.getArgumentType().createWord(bins);
			}
		}, "mult $rs $rt\nHI,LO = $rs * $rt"));
		operations.add(new MipsOperation("div", "000000", ArgumentType.R, "011010", new Executable()
		{

			@Override
			public StatusChanged execute(Registers regs, Memory mem, Binary[] args)
			{
				int rs = regs.getRegisterData(args[1].toInt()).toInt();
				int rt = regs.getRegisterData(args[2].toInt()).toInt();
				regs.setHI(new Binary(rs % rt));
				regs.setLO(new Binary(rs / rt));
				return StatusChanged.REGISTERS;
			}
		}, new WordCreator()
		{

			@Override
			public Binary createWord(MipsOperation o, ArrayList<Label> labels, String... args) throws RuntimeException
			{
				Binary[] bins = new Binary[6];
				bins[0] = o.getOpcode();
				int rs = Registers.getRegisterNumber(args[1]);
				int rt = Registers.getRegisterNumber(args[2]);
				bins[1] = new Binary(rs);
				bins[2] = new Binary(rt);
				bins[3] = new Binary();
				bins[4] = new Binary();
				bins[5] = o.getFunction();
				return o.getArgumentType().createWord(bins);
			}
		}, "div $rs $rt\nLO = $rs / $rt, HI = $rs % $rt"));
		operations.add(new MipsOperation("mfhi", "000000", ArgumentType.R, "010000", new Executable()
		{

			@Override
			public StatusChanged execute(Registers regs, Memory mem, Binary[] args)
			{
				regs.getRegisterData(args[1].toInt()).set(regs.getHI().toInt());
				return StatusChanged.REGISTERS;
			}
		}, new WordCreator()
		{

			@Override
			public Binary createWord(MipsOperation o, ArrayList<Label> labels, String... args) throws RuntimeException
			{
				Binary[] bins = new Binary[6];
				bins[0] = o.getOpcode();
				int rd = Registers.getRegisterNumber(args[1]);
				bins[1] = new Binary(rd);
				bins[2] = new Binary();
				bins[3] = new Binary();
				bins[4] = new Binary();
				bins[5] = o.getFunction();
				return o.getArgumentType().createWord(bins);
			}
		}, "mfhi $rd\n$rd = HI"));
		operations.add(new MipsOperation("mflo", "000000", ArgumentType.R, "010010", new Executable()
		{

			@Override
			public StatusChanged execute(Registers regs, Memory mem, Binary[] args)
			{
				regs.getRegisterData(args[1].toInt()).set(regs.getLO().toInt());
				return StatusChanged.REGISTERS;
			}
		}, new WordCreator()
		{

			@Override
			public Binary createWord(MipsOperation o, ArrayList<Label> labels, String... args) throws RuntimeException
			{
				Binary[] bins = new Binary[6];
				bins[0] = o.getOpcode();
				int rd = Registers.getRegisterNumber(args[1]);
				bins[1] = new Binary(rd);
				bins[2] = new Binary();
				bins[3] = new Binary();
				bins[4] = new Binary();
				bins[5] = o.getFunction();
				return o.getArgumentType().createWord(bins);
			}
		}, "mflo $rd\n$rd = LO"));
		operations.add(new MipsOperation("lb", "100000", ArgumentType.I, new Executable()
		{
			@Override
			public StatusChanged execute(Registers regs, Memory mem, Binary[] args)
			{
				regs.getRegisterData(args[2].toInt()).set(mem.getByte(regs.getRegisterData(args[1].toInt()).toInt() + args[3].toImmediate()).toInt());
				return StatusChanged.REGISTERS;
			}
		}, new WordCreator()
		{

			@Override
			public Binary createWord(MipsOperation o, ArrayList<Label> labels, String... args) throws RuntimeException
			{
				Binary[] bins = new Binary[4];
				bins[0] = o.getOpcode();
				int rs = 0;
				int rt = Registers.getRegisterNumber(args[1]);
				if (rt == -1) throw new RuntimeException("No register like '" + args[1] + "'");
				int imm = getLabelAdr(args[2], labels);
				if (imm == -1)
				{
					rs = Registers.getRegisterNumber(args[2]);
					if (rs == -1) throw new RuntimeException("No register like '" + args[2] + "'");
					imm = 0;
				}
				bins[1] = new Binary(rs);
				bins[2] = new Binary(rt);
				bins[3] = new Binary(imm);
				return o.getArgumentType().createWord(bins);
			}
		}, "lb $rt imm\nMEM[imm] = $rt"));
		operations.add(new MipsOperation("lh", "100001", ArgumentType.I, new Executable()
		{
			@Override
			public StatusChanged execute(Registers regs, Memory mem, Binary[] args)
			{
				regs.getRegisterData(args[2].toInt()).set(mem.getHalf(regs.getRegisterData(args[1].toInt()).toInt() + args[3].toImmediate()).toInt());
				return StatusChanged.REGISTERS;
			}
		}, new WordCreator()
		{

			@Override
			public Binary createWord(MipsOperation o, ArrayList<Label> labels, String... args) throws RuntimeException
			{
				Binary[] bins = new Binary[4];
				bins[0] = o.getOpcode();
				int rs = 0;
				int rt = Registers.getRegisterNumber(args[1]);
				if (rt == -1) throw new RuntimeException("No register like '" + args[1] + "'");
				int imm = getLabelAdr(args[2], labels);
				if (imm == -1)
				{
					rs = Registers.getRegisterNumber(args[2]);
					if (rs == -1) throw new RuntimeException("No register like '" + args[2] + "'");
					imm = 0;
				}
				bins[1] = new Binary(rs);
				bins[2] = new Binary(rt);
				bins[3] = new Binary(imm);
				return o.getArgumentType().createWord(bins);
			}
		}, "lh $rt imm\nMEM[imm] = $rt"));
		operations.add(new MipsOperation("lw", "100011", ArgumentType.I, new Executable()
		{
			@Override
			public StatusChanged execute(Registers regs, Memory mem, Binary[] args)
			{
				regs.getRegisterData(args[2].toInt()).set(mem.getWord(regs.getRegisterData(args[1].toInt()).toInt() + args[3].toImmediate()).toInt());
				return StatusChanged.REGISTERS;
			}
		}, new WordCreator()
		{
			@Override
			public Binary createWord(MipsOperation o, ArrayList<Label> labels, String... args) throws RuntimeException
			{
				Binary[] bins = new Binary[4];
				bins[0] = o.getOpcode();
				int rs = 0;
				int rt = Registers.getRegisterNumber(args[1]);
				if (rt == -1) throw new RuntimeException("No register like '" + args[1] + "'");
				int imm = getLabelAdr(args[2], labels);
				if (imm == -1)
				{
					rs = Registers.getRegisterNumber(args[2]);
					if (rs == -1) throw new RuntimeException("No register like '" + args[2] + "'");
					imm = 0;
				}
				bins[1] = new Binary(rs);
				bins[2] = new Binary(rt);
				bins[3] = new Binary(imm);
				return o.getArgumentType().createWord(bins);
			}
		}, "lw $rt imm\nMEM[imm] = $rt"));
		operations.add(new MipsOperation("sb", "101000", ArgumentType.I, new Executable()
		{
			@Override
			public StatusChanged execute(Registers regs, Memory mem, Binary[] args)
			{
				mem.setByte(regs.getRegisterData(args[1].toInt()).toInt() + args[3].toImmediate(), regs.getRegisterData(args[2].toInt()));
				return StatusChanged.MEMORY;
			}
		}, new WordCreator()
		{
			@Override
			public Binary createWord(MipsOperation o, ArrayList<Label> labels, String... args) throws RuntimeException
			{
				Binary[] bins = new Binary[4];
				bins[0] = o.getOpcode();
				int rs = 0;
				int rt = Registers.getRegisterNumber(args[1]);
				if (rt == -1) throw new RuntimeException("No register like '" + args[1] + "'");
				int imm = getLabelAdr(args[2], labels);
				if (imm == -1)
				{
					rs = Registers.getRegisterNumber(args[2]);
					if (rs == -1) throw new RuntimeException("No register like '" + args[2] + "'");
					imm = 0;
				}
				bins[1] = new Binary(rs);
				bins[2] = new Binary(rt);
				bins[3] = new Binary(imm);
				return o.getArgumentType().createWord(bins);
			}
		}, "sb $rt imm\nMem[imm] = $rt"));
		operations.add(new MipsOperation("sh", "101001", ArgumentType.I, new Executable()
		{
			@Override
			public StatusChanged execute(Registers regs, Memory mem, Binary[] args)
			{
				mem.setHalf(regs.getRegisterData(args[1].toInt()).toInt() + args[3].toImmediate(), regs.getRegisterData(args[2].toInt()));
				return StatusChanged.MEMORY;
			}
		}, new WordCreator()
		{
			@Override
			public Binary createWord(MipsOperation o, ArrayList<Label> labels, String... args) throws RuntimeException
			{
				Binary[] bins = new Binary[4];
				bins[0] = o.getOpcode();
				int rs = 0;
				int rt = Registers.getRegisterNumber(args[1]);
				if (rt == -1) throw new RuntimeException("No register like '" + args[1] + "'");
				int imm = getLabelAdr(args[2], labels);
				if (imm == -1)
				{
					rs = Registers.getRegisterNumber(args[2]);
					if (rs == -1) throw new RuntimeException("No register like '" + args[2] + "'");
					imm = 0;
				}
				bins[1] = new Binary(rs);
				bins[2] = new Binary(rt);
				bins[3] = new Binary(imm);
				return o.getArgumentType().createWord(bins);
			}
		}, "sh $rt imm\nMem[imm] = $rt"));
		operations.add(new MipsOperation("sw", "101011", ArgumentType.I, new Executable()
		{
			@Override
			public StatusChanged execute(Registers regs, Memory mem, Binary[] args)
			{
				mem.setWord(regs.getRegisterData(args[1].toInt()).toInt() + args[3].toImmediate(), regs.getRegisterData(args[2].toInt()));
				return StatusChanged.MEMORY;
			}
		}, new WordCreator()
		{
			@Override
			public Binary createWord(MipsOperation o, ArrayList<Label> labels, String... args) throws RuntimeException
			{
				Binary[] bins = new Binary[4];
				bins[0] = o.getOpcode();
				int rs = 0;
				int rt = Registers.getRegisterNumber(args[1]);
				if (rt == -1) throw new RuntimeException("No register like '" + args[1] + "'");
				int imm = getLabelAdr(args[2], labels);
				if (imm == -1)
				{
					rs = Registers.getRegisterNumber(args[2]);
					if (rs == -1) throw new RuntimeException("No register like '" + args[2] + "'");
					imm = 0;
				}
				bins[1] = new Binary(rs);
				bins[2] = new Binary(rt);
				bins[3] = new Binary(imm);
				return o.getArgumentType().createWord(bins);
			}
		}, "sw $rt imm\nMem[imm] = $rt"));
		operations.add(new MipsOperation("j", "000010", ArgumentType.J, new Executable()
		{
			@Override
			public StatusChanged execute(Registers regs, Memory mem, Binary[] args)
			{
				regs.setPC((args[1].toInt() + 3) / 4 * 4);
				return StatusChanged.NONE;
			}
		}, new WordCreator()
		{

			@Override
			public Binary createWord(MipsOperation o, ArrayList<Label> labels, String... args) throws RuntimeException
			{
				Binary[] bins = new Binary[2];
				bins[0] = o.getOpcode();
				int dest = getLabelAdrOrImm(args[1], labels);
				bins[1] = new Binary(dest);
				return o.getArgumentType().createWord(bins);
			}
		}, "j destination\nPC = destination / 4 * 4"));
		operations.add(new MipsOperation("jr", "000000", ArgumentType.R, "001000", new Executable()
		{

			@Override
			public StatusChanged execute(Registers regs, Memory mem, Binary[] args)
			{
				int rs = regs.getRegisterData(args[1].toInt()).toInt();
				regs.setPC(rs);
				return StatusChanged.NONE;
			}
		}, new WordCreator()
		{

			@Override
			public Binary createWord(MipsOperation o, ArrayList<Label> labels, String... args) throws RuntimeException
			{
				Binary[] bins = new Binary[6];
				bins[0] = o.getOpcode();
				int rs = Registers.getRegisterNumber(args[1]);
				bins[1] = new Binary(rs);
				bins[2] = new Binary();
				bins[3] = new Binary();
				bins[4] = new Binary();
				bins[5] = o.getFunction();
				return o.getArgumentType().createWord(bins);
			}
		}, "jr $rs\nPC = $rs"));
		operations.add(new MipsOperation("jal", "000011", ArgumentType.J, new Executable()
		{

			@Override
			public StatusChanged execute(Registers regs, Memory mem, Binary[] args)
			{
				regs.getRegisterData("$ra").set(regs.getPC());
				regs.setPC((args[1].toInt() + 3) / 4 * 4);
				return StatusChanged.REGISTERS;
			}
		}, new WordCreator()
		{

			@Override
			public Binary createWord(MipsOperation o, ArrayList<Label> labels, String... args) throws RuntimeException
			{
				Binary[] bins = new Binary[2];
				bins[0] = o.getOpcode();
				int dest = getLabelAdrOrImm(args[1], labels);
				bins[1] = new Binary(dest);
				return o.getArgumentType().createWord(bins);
			}
		}, "jal destination\n$ra = PC; PC = destination / 4 * 4"));
		operations.add(new MipsOperation("beq", "000100", ArgumentType.I, new Executable()
		{

			@Override
			public StatusChanged execute(Registers regs, Memory mem, Binary[] args)
			{
				int rs = regs.getRegisterData(args[1].toInt()).toInt();
				int rt = regs.getRegisterData(args[2].toInt()).toInt();
				int imm = args[3].toImmediate();
				if (rs == rt) regs.setPC(regs.getPC() + imm);
				return StatusChanged.NONE;
			}
		}, new WordCreator()
		{

			@Override
			public Binary createWord(MipsOperation o, ArrayList<Label> labels, String... args) throws RuntimeException
			{
				Binary[] bins = new Binary[4];
				bins[0] = o.getOpcode();
				int rs = Registers.getRegisterNumber(args[1]);
				if (rs == -1) throw new RuntimeException("No register like '" + args[1] + "'");
				int rt = Registers.getRegisterNumber(args[2]);
				if (rt == -1) throw new RuntimeException("No register like '" + args[2] + "'");
				int imm = getImm(args[3]);
				bins[1] = new Binary(rs);
				bins[2] = new Binary(rt);
				bins[3] = new Binary(imm);
				return o.getArgumentType().createWord(bins);
			}
		}, "beq $rs $rt imm\nif($rs == $rt) PC = PC + imm"));
		operations.add(new MipsOperation("bne", "000101", ArgumentType.I, new Executable()
		{

			@Override
			public StatusChanged execute(Registers regs, Memory mem, Binary[] args)
			{
				int rs = regs.getRegisterData(args[1].toInt()).toInt();
				int rt = regs.getRegisterData(args[2].toInt()).toInt();
				int imm = args[3].toImmediate();
				if (rs != rt) regs.setPC(regs.getPC() + imm);
				return StatusChanged.NONE;
			}
		}, new WordCreator()
		{

			@Override
			public Binary createWord(MipsOperation o, ArrayList<Label> labels, String... args) throws RuntimeException
			{
				Binary[] bins = new Binary[4];
				bins[0] = o.getOpcode();
				int rs = Registers.getRegisterNumber(args[1]);
				if (rs == -1) throw new RuntimeException("No register like '" + args[1] + "'");
				int rt = Registers.getRegisterNumber(args[2]);
				if (rt == -1) throw new RuntimeException("No register like '" + args[2] + "'");
				int imm = getImm(args[3]);
				bins[1] = new Binary(rs);
				bins[2] = new Binary(rt);
				bins[3] = new Binary(imm);
				return o.getArgumentType().createWord(bins);
			}
		}, "bne $rs $rt imm\nif($rs != $rt) PC = PC + imm"));
		operations.add(new MipsOperation("bgtz", "000111", ArgumentType.I, new Executable()
		{

			@Override
			public StatusChanged execute(Registers regs, Memory mem, Binary[] args)
			{
				int rs = regs.getRegisterData(args[1].toInt()).toInt();
				if (rs > 0)
				{
					int label = args[3].toImmediate();
					regs.setPC(label);
				}
				return StatusChanged.NONE;
			}
		}, new WordCreator()
		{

			@Override
			public Binary createWord(MipsOperation o, ArrayList<Label> labels, String... args) throws RuntimeException
			{
				Binary[] bins = new Binary[4];
				bins[0] = o.getOpcode();
				int rs = Registers.getRegisterNumber(args[1]);
				if (rs == -1) throw new RuntimeException("No register like '" + args[1] + "'");
				int imm = getLabelAdrOrImm(args[2], labels);
				bins[1] = new Binary(rs);
				bins[2] = new Binary();
				bins[3] = new Binary(imm);
				return o.getArgumentType().createWord(bins);
			}
		}, "bgtz $rs label\nif($rs > 0) PC = label"));
		operations.add(new MipsOperation("blez", "000110", ArgumentType.I, new Executable()
		{

			@Override
			public StatusChanged execute(Registers regs, Memory mem, Binary[] args)
			{
				int rs = regs.getRegisterData(args[1].toInt()).toInt();
				if (rs <= 0)
				{
					int label = args[3].toImmediate();
					regs.setPC(label);
				}
				return StatusChanged.NONE;
			}
		}, new WordCreator()
		{

			@Override
			public Binary createWord(MipsOperation o, ArrayList<Label> labels, String... args) throws RuntimeException
			{
				Binary[] bins = new Binary[4];
				bins[0] = o.getOpcode();
				int rs = Registers.getRegisterNumber(args[1]);
				if (rs == -1) throw new RuntimeException("No register like '" + args[1] + "'");
				int imm = getLabelAdrOrImm(args[2], labels);
				bins[1] = new Binary(rs);
				bins[2] = new Binary();
				bins[3] = new Binary(imm);
				return o.getArgumentType().createWord(bins);
			}
		}, "bgtz $rs label\nif($rs > 0) PC = label"));
		// SYSCALL
		operations.add(new MipsOperation("syscall", "111111", ArgumentType.J, new Executable()
		{

			@Override
			public StatusChanged execute(Registers regs, Memory mem, Binary[] args)
			{
				int v0 = regs.getRegisterData("$v0").toInt();
				if (v0 == 1)
				{
					// print_int
					Binary a0 = regs.getRegisterData("$a0");
					syscallMsg(a0.toInt() + "");
					return StatusChanged.NONE;
				}
				else if (v0 == 4)
				{
					// print_string
					int addr = regs.getRegisterData("$a0").toInt();
					String s = "";
					char c;
					while ((c = (char) mem.getHalf(addr).toInt()) != '\0')
					{
						s += c;
						addr += 2;
					}
					syscallMsg(s);
					return StatusChanged.NONE;
				}
				else if (v0 == 5)
				{
					String ret = syscallInput();
					if (ret != null)
					{
						int i = 0;
						try
						{
							i = Integer.parseInt(ret);
						}
						catch (Exception e)
						{
							syscallMsg("Could not parse input '" + ret + "', using 0\n");
						}
						regs.getRegisterData("$v0").set(i);
					}
					return StatusChanged.REGISTERS;
				}
				else if (v0 == 10)
				{
					// exit
					regs.getRegisterData("$at").set(1);
					syscallMsg("EXIT\n");
					return StatusChanged.NONE;
				}
				return StatusChanged.NONE;
			}
		}, new WordCreator()
		{

			@Override
			public Binary createWord(MipsOperation o, ArrayList<Label> labels, String... args) throws RuntimeException
			{
				Binary[] bins = new Binary[2];
				bins[0] = o.getOpcode();
				bins[1] = new Binary();
				return o.getArgumentType().createWord(bins);
			}
		}, "Executes depending on value in $v0\n" + "\nCode  1: print integer decimal from register $a0" + "\nCode  4: print string until null character starting at address stored in register $a0" + "\nCode  5: read integer from console and store result in $v0, 0 if input is not parseable" + "\nCode 10: exit program"));
	}

	public static ArrayList<PseudoOperation> pseudoOperations = new ArrayList<PseudoOperation>();
	static
	{
		pseudoOperations.add(new PseudoOperation("la", getOperation("add"), new PseudoOperationConverter()
		{
			@Override
			public String convertPseudoOperation(String code)
			{
				String[] parts = code.split(" ");
				return "addi " + parts[1] + " $zero " + parts[2];
			}
		}, "la $rt LABEL\n$rt = ADDR[LABEL]"));
		pseudoOperations.add(new PseudoOperation("li", getOperation("add"), new PseudoOperationConverter()
		{
			@Override
			public String convertPseudoOperation(String code)
			{
				String[] parts = code.split(" ");
				return "addi " + parts[1] + " $zero " + parts[2];
			}
		}, "li $rt imm\n$rt = imm"));
		pseudoOperations.add(new PseudoOperation("move", getOperation("add"), new PseudoOperationConverter()
		{
			@Override
			public String convertPseudoOperation(String code)
			{
				String[] parts = code.split(" ");
				return "add " + parts[1] + " $zero " + parts[2];
			}
		}, "move $rd $rs\n$rd = $rs"));
	}

	private static void syscallMsg(String msg)
	{
		Console.getConsole().print(msg);
	}

	private static String syscallInput()
	{
		Console.getConsole().request();
		while (!Console.getConsole().requestFinished())
		{
			try
			{
				Thread.sleep(100);
			}
			catch (InterruptedException e)
			{
				Console.getConsole().interruptRequest();
				return null;
			}
		}
		return Console.getConsole().getRequestetInput();
	}

	public static MipsOperation getOperation(Binary code, Binary function)
	{
		for (MipsOperation operation : operations)
		{
			if (operation.getOpcode().equals(code))
			{
				if (operation.getArgumentType().hasFunction())
				{
					if (operation.getFunction().equals(function)) return operation;
				}
				else
				{
					return operation;
				}
			}
		}
		return null;
	}

	private static int getImm(String s)
	{
		int imm = 0;
		try
		{
			imm = Short.parseShort(s);
		}
		catch (Exception e)
		{
			try
			{
				imm = Integer.parseInt(s);
			}
			catch (Exception e2)
			{
				throw new RuntimeException("Cannot parse number '" + s + "', using 0");
			}
			Console.getConsole().println("Warning: Expecting immediate, but '" + s + "' is outside 16Bit range, using 32Bit, misbehavior may occur");
		}
		return imm;
	}

	private static int getLabelAdr(String s, ArrayList<Label> labels)
	{
		for (Label label : labels)
		{
			if (label.name.equals(s)) return label.addr;
		}
		return -1;
	}

	private static int getLabelAdrOrImm(String s, ArrayList<Label> labels)
	{
		int imm = getLabelAdr(s, labels);
		if (imm == -1)
		{
			imm = getImm(s);
		}
		return imm;
	}

	public static String convertPseudo(String code)
	{
		for (PseudoOperation op : pseudoOperations)
		{
			if (code.startsWith(op.getName())) return op.convertPseudoOperation(code);
		}
		return null;
	}

	public static MipsOperation getOperation(String name)
	{
		for (MipsOperation operation : operations)
		{
			if (operation.getName().equalsIgnoreCase(name)) return operation;
		}
		return null;
	}

	public static PseudoOperation getPseudoOperation(String name)
	{
		for (PseudoOperation operation : pseudoOperations)
		{
			if (operation.getName().equalsIgnoreCase(name)) return operation;
		}
		return null;
	}

	public static MipsOperation[] values()
	{
		MipsOperation[] ops = new MipsOperation[operations.size()];
		for (int i = 0; i < operations.size(); i++)
		{
			ops[i] = operations.get(i);
		}
		return ops;
	}

	public static String getDescription(String name)
	{
		for (PseudoOperation operation : pseudoOperations)
		{
			if (operation.getName().equalsIgnoreCase(name)) return operation.getDescription();
		}
		for (MipsOperation operation : operations)
		{
			if (operation.getName().equalsIgnoreCase(name)) return operation.getDescription();
		}
		return null;
	}

	public static boolean exists(String name)
	{
		for (PseudoOperation operation : pseudoOperations)
		{
			if (operation.getName().equalsIgnoreCase(name)) return true;
		}
		for (MipsOperation operation : operations)
		{
			if (operation.getName().equalsIgnoreCase(name)) return true;
		}
		return false;
	}

	public static PseudoOperation[] pseudoValues()
	{
		PseudoOperation[] ops = new PseudoOperation[pseudoOperations.size()];
		for (int i = 0; i < pseudoOperations.size(); i++)
		{
			ops[i] = pseudoOperations.get(i);
		}
		return ops;
	}

	public static String getOperationNameIfExists(Binary bin)
	{
		Operation o = getOperation(bin.getBinaryOpcode(), bin.getBinaryFunction());
		if (o != null) return o.getName();
		return "";
	}
}
