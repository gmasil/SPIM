package de.headshotharp.utils;

public enum OperatingSystem
{
	WINDOWS, MAC, LINUX, UNKNOWN;

	static OperatingSystem os = null;

	public static OperatingSystem getCurrentOS()
	{
		if (os == null)
		{
			String osname = System.getProperty("os.name").toLowerCase();
			if (osname.contains("win")) os = WINDOWS;
			else if (osname.contains("mac")) os = MAC;
			else if (osname.contains("lin")) os = LINUX;
			else os = UNKNOWN;
		}
		return os;
	}

	public static void enableMacMenuBar()
	{
		if (getCurrentOS() == MAC) System.setProperty("apple.laf.useScreenMenuBar", "true");
	}
}
