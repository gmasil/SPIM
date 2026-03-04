package de.headshotharp.spim;

import de.headshotharp.spim.gui.visual.MemoryChangeListener;
import de.headshotharp.spim.gui.visual.RegisterChangeListener;
import de.headshotharp.spim.settings.Settings;

public class MIPS
{
	public static MemoryChangeListener memoryChangeListener = null;
	public static RegisterChangeListener registerChangeListener = null;
	private static Processor processor = new Processor();
	private static Memory memory = new Memory(32768);
	static
	{
		MIPS.reset();
	}

	public static void reset()
	{
		processor.exit();
		processor.getRegisters().clear();
		memory.clear();
	}

	public static void run()
	{
		int sleep = ((Integer) Settings.getSettingData("Settings", "MIPS", "MIPS Execution Delay")).intValue();
		while (!getProcessor().hasExited())
		{
			getProcessor().executeNextCommand();
			try
			{
				Thread.sleep(sleep);
			}
			catch (InterruptedException e)
			{
			}
		}
	}

	public static void step()
	{
		if (!getProcessor().hasExited())
		{
			getProcessor().executeNextCommand();
		}
	}

	public static Processor getProcessor()
	{
		return processor;
	}

	public static Memory getMemory()
	{
		return memory;
	}

	public static void setMemory(Memory m)
	{
		memory = m;
	}
}
