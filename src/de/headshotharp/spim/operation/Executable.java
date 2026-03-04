package de.headshotharp.spim.operation;

import de.headshotharp.spim.Binary;
import de.headshotharp.spim.Memory;
import de.headshotharp.spim.Registers;

public interface Executable
{
	public StatusChanged execute(Registers regs, Memory mem, Binary[] args);
}
