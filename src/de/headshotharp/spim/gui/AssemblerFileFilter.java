package de.headshotharp.spim.gui;

import java.io.File;

import javax.swing.filechooser.FileFilter;

public class AssemblerFileFilter extends FileFilter
{

	@Override
	public String getDescription()
	{
		return "Assembler files | *.asm";
	}

	@Override
	public boolean accept(File f)
	{
		if (f.isDirectory()) return true;
		try
		{
			String[] filedata = f.getName().split("\\.");
			if (filedata[filedata.length - 1].equalsIgnoreCase("asm")) return true;
		}
		catch (Exception e)
		{
			return false;
		}
		return false;
	}

}
