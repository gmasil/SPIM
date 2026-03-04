package de.headshotharp.spim;

public class RegisterInfo
{
	private int number;
	private String name;
	private boolean readonly;

	public RegisterInfo(int number, String name, boolean readonly)
	{
		this.number = number;
		this.name = name;
		this.readonly = readonly;
	}

	public int getNumber()
	{
		return number;
	}

	public String getBinaryNumber()
	{
		return String.format("%5s", Integer.toBinaryString(number)).replace(" ", "0");
	}

	public String getName()
	{
		return name;
	}

	public boolean isReadonly()
	{
		return readonly;
	}
}
