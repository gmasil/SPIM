package de.headshotharp.spim.gui.visual;

import java.awt.BorderLayout;

import javax.swing.JPanel;
import javax.swing.JSplitPane;

import de.headshotharp.spim.MIPS;
import de.headshotharp.spim.gui.info.InfoUpdater;

public class MemRegPanel extends JPanel
{
	private static final long serialVersionUID = 1L;
	private RegisterPanel reg;
	private MemoryPanel mem;

	public MemRegPanel(InfoUpdater updater)
	{
		setLayout(new BorderLayout());
		reg = new RegisterPanel(MIPS.getProcessor().getRegisters(), updater);
		mem = new MemoryPanel(MIPS.getMemory(), updater);
		JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, reg, mem);
		split.setOneTouchExpandable(false);
		split.setResizeWeight(0.57f);
		add(split, BorderLayout.CENTER);
	}

	public RegisterPanel getReg()
	{
		return reg;
	}

	public MemoryPanel getMem()
	{
		return mem;
	}
}
