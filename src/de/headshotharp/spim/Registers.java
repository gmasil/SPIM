package de.headshotharp.spim;

public class Registers
{
	private static RegisterInfo[] infos = new RegisterInfo[32];
	static
	{
		infos[0] = new RegisterInfo(0, "$zero", true);
		infos[1] = new RegisterInfo(1, "$at", false);
		infos[2] = new RegisterInfo(2, "$v0", false);
		infos[3] = new RegisterInfo(3, "$v1", false);
		infos[4] = new RegisterInfo(4, "$a0", false);
		infos[5] = new RegisterInfo(5, "$a1", false);
		infos[6] = new RegisterInfo(6, "$a2", false);
		infos[7] = new RegisterInfo(7, "$a3", false);
		infos[8] = new RegisterInfo(8, "$t0", false);
		infos[9] = new RegisterInfo(9, "$t1", false);
		infos[10] = new RegisterInfo(10, "$t2", false);
		infos[11] = new RegisterInfo(11, "$t3", false);
		infos[12] = new RegisterInfo(12, "$t4", false);
		infos[13] = new RegisterInfo(13, "$t5", false);
		infos[14] = new RegisterInfo(14, "$t6", false);
		infos[15] = new RegisterInfo(15, "$t7", false);
		infos[16] = new RegisterInfo(16, "$s0", false);
		infos[17] = new RegisterInfo(17, "$s1", false);
		infos[18] = new RegisterInfo(18, "$s2", false);
		infos[19] = new RegisterInfo(19, "$s3", false);
		infos[20] = new RegisterInfo(20, "$s4", false);
		infos[21] = new RegisterInfo(21, "$s5", false);
		infos[22] = new RegisterInfo(22, "$s6", false);
		infos[23] = new RegisterInfo(23, "$s7", false);
		infos[24] = new RegisterInfo(24, "$t8", false);
		infos[25] = new RegisterInfo(25, "$t9", false);
		infos[26] = new RegisterInfo(26, "$k0", true);
		infos[27] = new RegisterInfo(27, "$k1", true);
		infos[28] = new RegisterInfo(28, "$gp", true);
		infos[29] = new RegisterInfo(29, "$sp", false);
		infos[30] = new RegisterInfo(30, "$fp", false);
		infos[31] = new RegisterInfo(31, "$ra", false);
	}
	private Binary PC = new Binary(), HI = new Binary(), LO = new Binary();
	private Binary[] data;

	public Registers()
	{
		clear();
	}

	public void clear()
	{
		data = new Binary[32];
		data[0] = new Binary();
		data[1] = new Binary();
		data[2] = new Binary();
		data[3] = new Binary();
		data[4] = new Binary();
		data[5] = new Binary();
		data[6] = new Binary();
		data[7] = new Binary();
		data[8] = new Binary();
		data[9] = new Binary();
		data[10] = new Binary();
		data[11] = new Binary();
		data[12] = new Binary();
		data[13] = new Binary();
		data[14] = new Binary();
		data[15] = new Binary();
		data[16] = new Binary();
		data[17] = new Binary();
		data[18] = new Binary();
		data[19] = new Binary();
		data[20] = new Binary();
		data[21] = new Binary();
		data[22] = new Binary();
		data[23] = new Binary();
		data[24] = new Binary();
		data[25] = new Binary();
		data[26] = new Binary();
		data[27] = new Binary();
		data[28] = new Binary();
		data[29] = new Binary();
		data[30] = new Binary();
		data[31] = new Binary();
		PC = new Binary();
		HI = new Binary();
		LO = new Binary();
	}

	public int getPC()
	{
		return PC.toInt();
	}

	public Binary getBinaryPC()
	{
		return PC;
	}

	public void incPC()
	{
		PC.set(PC.toInt() + 4);
	}

	public void setPC(int pc)
	{
		PC.set(pc);
	}

	public Binary getHI()
	{
		return HI;
	}

	public void setHI(int hi)
	{
		HI.set(hi);
	}

	public void setHI(Binary hi)
	{
		HI = hi;
	}

	public Binary getLO()
	{
		return LO;
	}

	public void setLO(int lo)
	{
		LO.set(lo);
	}

	public void setLO(Binary lo)
	{
		LO = lo;
	}

	public static RegisterInfo getRegisterInfo(int number)
	{
		return infos[number];
	}

	public Binary getRegisterData(int i)
	{
		if (getRegisterInfo(i).isReadonly()) return data[i].copy();
		return data[i];
	}

	public Binary getRegisterData(String name)
	{
		int i = getRegisterNumber(name);
		if (i == -1) return null;
		if (getRegisterInfo(i).isReadonly()) return data[i].copy();
		return data[i];
	}

	public static RegisterInfo[] getRegisterInfos()
	{
		return infos;
	}

	public static int getRegisterNumber(String name)
	{
		for (int i = 0; i < infos.length; i++)
		{
			if (infos[i].getName().equalsIgnoreCase(name)) return i;
		}
		return -1;
	}

	public static boolean exists(String name)
	{
		return getRegisterNumber(name) >= 0;
	}

	@Override
	public String toString()
	{
		String s = "Registers:\n";
		for (int i = 0; i < 32; i++)
		{
			s += infos[i].getName() + ":\t" + data[i].toBinaryByteString() + "(" + data[i].toInt() + ")\n";
		}
		s += "PC:\t" + PC.toBinaryByteString() + "(" + PC.toInt() + ")\nHI:\t" + HI.toBinaryByteString() + "(" + HI.toInt() + ")\nLO:\t" + LO.toBinaryByteString() + "(" + LO.toInt() + ")\n";
		return s;
	}
}
