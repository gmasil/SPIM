package de.headshotharp.spim;

import de.headshotharp.spim.operation.MipsOperation;
import de.headshotharp.spim.operation.Operations;
import de.headshotharp.spim.operation.StatusChanged;

public class Processor
{
	private Registers registers;

	public Processor()
	{
		registers = new Registers();
	}

	public Registers getRegisters()
	{
		return registers;
	}

	public void executeNextCommand()
	{
		int pc = getRegisters().getPC();
		if (pc == MIPS.getMemory().getSize())
		{
			exit();
			MIPS.registerChangeListener.onRegisterChange(getRegisters());
			Console.getConsole().println("EXIT (PC outside memory range)");
			return;
		}
		Binary word = MIPS.getMemory().getWord(pc);
		getRegisters().incPC();
		MipsOperation operation = Operations.getOperation(word.getBinaryOpcode(), word.getBinaryFunction());
		boolean pcupdated = false;
		if (operation != null)
		{
			StatusChanged status = operation.execute(getRegisters(), MIPS.getMemory(), word);
			if (status == StatusChanged.MEMORY || status == StatusChanged.BOTH)
			{
				if (MIPS.memoryChangeListener != null)
				{
					MIPS.memoryChangeListener.onMemoryChange(MIPS.getMemory());
				}
			}
			else if (status == StatusChanged.REGISTERS || status == StatusChanged.BOTH)
			{
				if (MIPS.registerChangeListener != null)
				{
					MIPS.registerChangeListener.onRegisterChange(getRegisters());
					pcupdated = true;
				}
			}
		}
		if (!pcupdated) MIPS.registerChangeListener.updatePC(getRegisters());
	}

	public void exit()
	{
		getRegisters().getRegisterData("$at").set(1);
	}

	public void enablerun()
	{
		getRegisters().getRegisterData("$at").set(0);
	}

	public boolean hasExited()
	{
		return getRegisters().getRegisterData("$at").toInt() != 0;
	}
}
