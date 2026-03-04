package de.headshotharp.utils;

import java.awt.HeadlessException;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.KeyEvent;
import java.io.IOException;

public class DataUtils
{
	public static String toBinaryString(int val, int length)
	{
		return String.format("%" + length + "s", Integer.toBinaryString(val)).replace(" ", "0");
	}

	public static String toBinaryString(long val, int length)
	{
		return String.format("%" + length + "s", Long.toBinaryString(val)).replace(" ", "0");
	}

	public static boolean isPrintableChar(char c)
	{
		Character.UnicodeBlock block = Character.UnicodeBlock.of(c);
		return (!Character.isISOControl(c)) && c != KeyEvent.CHAR_UNDEFINED && block != null && block != Character.UnicodeBlock.SPECIALS;
	}

	public static boolean isInteger(String s)
	{
		try
		{
			Integer.parseInt(s);
			return true;
		}
		catch (NumberFormatException e)
		{
			return false;
		}
	}

	public static String getCharRepresentative(char c)
	{
		int i = (int) c;
		if (c >= 32 && c <= 126)
		{
			return "" + c;
		}
		else
		{
			if (i == 0) return "NULL";
			else if (i == 10) return "NEWLINE";
		}
		return "";
	}

	public static String getClipboard() throws HeadlessException, UnsupportedFlavorException, IOException
	{
		return (String) Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
	}

	public static void setClipboard(String s)
	{
		StringSelection selection = new StringSelection(s);
		Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
		clipboard.setContents(selection, selection);
	}
}
