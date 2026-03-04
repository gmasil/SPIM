package de.headshotharp.spim.operation;

public abstract class Operation
{
	private String name;
	private String desc;

	public Operation(String name, String desc)
	{
		this.name = name;
		this.desc = desc;
	}

	public String getName()
	{
		return name;
	}

	public String getDescription()
	{
		return desc;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
