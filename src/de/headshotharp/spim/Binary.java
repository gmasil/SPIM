package de.headshotharp.spim;

import de.headshotharp.spim.operation.MipsOperation;
import de.headshotharp.spim.operation.Operations;

public class Binary implements Comparable<Binary>
{
	private int value;

	public Binary()
	{
		value = 0;
	}

	public Binary(int val)
	{
		value = val;
	}

	public Binary(String bin)
	{
		if (bin.equals(""))
		{
			value = 0;
		}
		else
		{
			set(bin);
		}
	}

	public int increment()
	{
		value++;
		return value;
	}

	public int decrement()
	{
		value--;
		return value;
	}

	public int toInt()
	{
		return value;
	}

	public void set(String bin)
	{
		bin = bin.replace(" ", "");
		value = Binary.toInt(bin);
	}

	public static int toInt(String bin)
	{
		return toInt(bin, false);
	}

	public static int toInt(String bin, boolean unsigned)
	{
		if (unsigned)
		{
			int val = 0;
			for (int i = 0; i < bin.length(); i++)
			{
				if (bin.charAt(bin.length() - 1 - i) != '0')
				{
					val += Math.pow(2, i);
				}
			}
			return val;
		}
		if (bin.charAt(0) == '0')
		{
			int val = 0;
			for (int i = 0; i < bin.length() - 1; i++)
			{
				if (bin.charAt(bin.length() - 1 - i) != '0')
				{
					val += Math.pow(2, i);
				}
			}
			return val;
		}
		else
		{
			int val = -1;
			for (int i = 0; i < bin.length() - 1; i++)
			{
				if (bin.charAt(bin.length() - 1 - i) == '0')
				{
					val -= Math.pow(2, i);
				}
			}
			return val;
		}
	}

	public int getSubvalueUnsigned(int start, int length)
	{
		String bin = toBinaryString(32);
		String sub = bin.substring(start, start + length);
		return Binary.toInt(sub, true);
	}

	public int getSubvalue(int start, int length)
	{
		String bin = toBinaryString(32);
		String sub = bin.substring(start, start + length);
		return Binary.toInt(sub);
	}

	public int getSubvalue(int start)
	{
		String bin = toBinaryString(32);
		String sub = bin.substring(start);
		return Binary.toInt(sub);
	}

	public Binary getBinarySubvalueUnsigned(int start, int length)
	{
		return new Binary(getSubvalueUnsigned(start, length));
	}

	public Binary getBinarySubvalue(int start, int length)
	{
		return new Binary(getSubvalue(start, length));
	}

	public Binary getBinarySubvalue(int start)
	{
		return new Binary(getSubvalue(start));
	}

	public String getOpcode()
	{
		String bin = toBinaryString(32);
		return bin.substring(0, 6);
	}

	public Binary getBinaryOpcode()
	{
		return new Binary(getOpcode());
	}

	public Binary getByte(int i)
	{
		return getBinarySubvalue(i * 8, 8);
	}

	public Binary getHalf(int i)
	{
		return getBinarySubvalue(i * 16, 16);
	}

	public void setHalf(int pos, Binary val)
	{
		String s = "";
		for (int i = 0; i < 2; i++)
		{
			if (i == pos)
			{
				s += val.toBinaryString(16);
			}
			else
			{
				s += getHalf(i).toBinaryString(16);
			}
		}
		set(s);
	}

	public void setByte(int pos, Binary val)
	{
		String s = "";
		for (int i = 0; i < 4; i++)
		{
			if (i == pos)
			{
				s += val.toBinaryString(8);
			}
			else
			{
				s += getByte(i).toBinaryString(8);
			}
		}
		set(s);
	}

	public String getFunction()
	{
		String bin = toBinaryString(32);
		return bin.substring(26);
	}

	public Binary getBinaryFunction()
	{
		return new Binary(getFunction());
	}

	public void set(int val)
	{
		value = val;
	}

	@Override
	public String toString()
	{
		return Integer.toBinaryString(value);
	}

	@Override
	public int compareTo(Binary o)
	{
		return Integer.compare(value, o.toInt());
	}

	public String toBinaryString()
	{
		return Integer.toBinaryString(value);
	}

	public String toBinaryString(int length)
	{
		return Binary.toBinaryString(value, length);
	}

	public int toImmediate()
	{
		String bin = toBinaryString(32).substring(16, 32);
		int val = 0;
		if (bin.charAt(0) != '0')
		{
			val--;
			for (int i = 0; i < 16; i++)
			{
				if (bin.charAt(15 - i) == '0')
				{
					val -= Math.pow(2, i);
				}
			}
		}
		else
		{
			for (int i = 0; i < 16; i++)
			{
				if (bin.charAt(15 - i) != '0')
				{
					val += Math.pow(2, i);
				}
			}
		}
		return val;
	}

	public static String toBinaryString(int val, int length)
	{
		String s = String.format("%" + length + "s", Integer.toBinaryString(val)).replace(" ", "0");
		if (s.length() > length)
		{
			s = s.substring(s.length() - length);
		}
		return s;
	}

	public String toBinaryByteString()
	{
		String bin = toBinaryString(32);
		String s = "";
		for (int i = 0; i < 32; i++)
		{
			s += bin.charAt(i);
			if ((i + 1) % 8 == 0) s += " ";
		}
		return s;
	}

	public Binary copy()
	{
		return new Binary(value);
	}

	@Override
	public boolean equals(Object o)
	{
		return value == ((Binary) o).toInt();
	}

	public String toAssemblerCode()
	{
		MipsOperation op = Operations.getOperation(getBinaryOpcode(), getBinaryFunction());
		if (op != null) return op.getName();
		return "";
	}
}
