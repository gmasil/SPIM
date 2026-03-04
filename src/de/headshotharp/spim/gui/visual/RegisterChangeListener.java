package de.headshotharp.spim.gui.visual;

import de.headshotharp.spim.Registers;

public interface RegisterChangeListener
{
	public void onRegisterChange(Registers regs);

	public void updatePC(Registers regs);
}
