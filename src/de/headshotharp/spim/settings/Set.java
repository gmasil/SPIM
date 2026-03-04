package de.headshotharp.spim.settings;

public abstract class Set
{
	private String name, desc;

	public Set(String name, String desc)
	{
		this.name = name;
		this.desc = desc;
	}

	public abstract Set getSet(String s);

	public String getName()
	{
		return name;
	}

	public String getDescription()
	{
		return desc;
	}
}
