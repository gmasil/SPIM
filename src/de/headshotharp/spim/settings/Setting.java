package de.headshotharp.spim.settings;

public class Setting<T> extends Set
{
	private T data;
	private ArgumentParser<T> parser;

	public Setting(String name, T data, String desc, ArgumentParser<T> parser)
	{
		super(name, desc);
		this.data = data;
		this.parser = parser;
	}

	public void setValue(T data)
	{
		this.data = data;
	}

	public T getValue()
	{
		return data;
	}

	public Class<?> getType()
	{
		return data.getClass();
	}

	@Override
	public Set getSet(String s)
	{
		return null;
	}

	public boolean parse(String s)
	{
		T data = parser.parse(s);
		if (data != null)
		{
			setValue(data);
			return true;
		}
		return false;
	}

	@Override
	public String toString()
	{
		return data.toString();
	}
}
