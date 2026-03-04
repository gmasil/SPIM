package de.headshotharp.spim;

public class Memory
{
	private Binary[] mem;

	public Memory(int size)
	{
		mem = new Binary[size];
		clear();
	}

	public int getSize()
	{
		return mem.length * 4;
	}

	public Binary getByte(int addr)
	{
		return mem[addr / 4].getByte(addr % 4);
	}

	public Binary getHalf(int addr)
	{
		return mem[addr / 4].getHalf(addr % 4 / 2);
	}

	public Binary getWord(int addr)
	{
		return mem[addr / 4];
	}

	public void setWord(int addr, Binary val)
	{
		mem[addr / 4] = val.copy();
	}

	public void setHalf(int addr, Binary val)
	{
		mem[addr / 4].setHalf(addr % 4 / 2, val);
	}

	public void setByte(int addr, Binary val)
	{
		mem[addr / 4].setByte(addr % 4, val);
	}

	public void clear()
	{
		for (int i = 0; i < mem.length; i++)
		{
			mem[i] = new Binary();
		}
	}

	@Override
	public String toString()
	{
		String s = "Memory:\n";
		for (int i = 0; i < 20; i++)
		{
			s += "[" + String.format("%4s", i * 4) + "] " + mem[i].toBinaryByteString() + "(" + mem[i].toInt() + ") " + mem[i].toAssemblerCode() + "\n";
		}
		return s;
	}
}
