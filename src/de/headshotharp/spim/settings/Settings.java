package de.headshotharp.spim.settings;

public class Settings
{
	private static ArgumentParser<Integer> PARSER_INTEGER = new ArgumentParser<Integer>()
	{
		@Override
		public Integer parse(String s)
		{
			try
			{
				return Integer.parseInt(s);
			}
			catch (NumberFormatException e)
			{
				return null;
			}
		}
	};
	private static Category settings;
	static
	{
		settings = new Category("Settings", "Settings");
		Category mipsSettings = new Category("MIPS", "Settings refering to the MIPS execution routine.");
		Setting<Integer> delay = new Setting<Integer>("MIPS Execution Delay", Integer.valueOf(500), "The time in milliseconds how long the processor should wait until executing the next command.", PARSER_INTEGER);
		mipsSettings.getSettings().add(delay);
		settings.getCategorys().add(mipsSettings);
	}

	public static Object getSettingData(Object... path)
	{
		Set set = getSet(path);
		if (set == null) return null;
		if (set instanceof Setting<?>)
		{
			Setting<?> setting = (Setting<?>) set;
			return setting.getValue();
		}
		return null;
	}

	public static Set getSet(Object... path)
	{
		if (path.length == 0) return null;
		try
		{
			Set set = getSettings();
			for (int i = 1; i < path.length; i++)
			{
				set = set.getSet(path[i].toString());
			}
			return set;
		}
		catch (NullPointerException e)
		{
			return null;
		}
	}

	public static Category getSettings()
	{
		return settings;
	}
}
