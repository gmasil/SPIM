package de.headshotharp.spim.operation;

import java.util.ArrayList;

import de.headshotharp.spim.Binary;
import de.headshotharp.spim.Memory;
import de.headshotharp.spim.Registers;
import de.headshotharp.spim.interpreter.Label;

public class MipsOperation extends Operation
{
	private Binary opcode;
	private Binary function;
	private Executable executable;
	private WordCreator creator;
	private ArgumentType type;

	public MipsOperation(String name, String opcode, ArgumentType type, Executable executable, WordCreator creator, String desc)
	{
		this(name, opcode, type, "", executable, creator, desc);
	}

	public MipsOperation(String name, String opcode, ArgumentType type, String function, Executable executable, WordCreator creator, String desc)
	{
		super(name, desc);
		this.opcode = new Binary(opcode);
		this.function = new Binary(function);
		this.type = type;
		this.executable = executable;
		this.creator = creator;
	}

	public StatusChanged execute(Registers regs, Memory mem, Binary code) throws RuntimeException
	{
		return executable.execute(regs, mem, type.parseArguments(code));
	}

	public Binary createWord(ArrayList<Label> labels, String... args)
	{
		return creator.createWord(this, labels, args);
	}

	public ArgumentType getArgumentType()
	{
		return type;
	}

	public Binary getOpcode()
	{
		return opcode;
	}

	public Binary getFunction()
	{
		return function;
	}
}
