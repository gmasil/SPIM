package de.headshotharp.utils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class FileUtils
{
	public static boolean writeFile(File f, String s)
	{
		BufferedWriter writer = null;
		try
		{
			writer = new BufferedWriter(new FileWriter(f));
			writer.write(s);
		}
		catch (IOException e)
		{

		}
		finally
		{
			try
			{
				if (writer != null) writer.close();
				return true;
			}
			catch (IOException e)
			{
			}
		}
		return false;
	}
}
