package de.headshotharp.utils;

public abstract class OSInit
{
	public abstract void initWindows();

	public abstract void initMac();

	public abstract void initLinux();

	public void initUnknown()
	{
	}

	public void init()
	{
		if (OperatingSystem.getCurrentOS() == OperatingSystem.WINDOWS)
		{
			initWindows();
		}
		else if (OperatingSystem.getCurrentOS() == OperatingSystem.MAC)
		{
			initMac();
		}
		else if (OperatingSystem.getCurrentOS() == OperatingSystem.LINUX)
		{
			initLinux();
		}
		else
		{
			initUnknown();
		}
	}
}
