package de.headshotharp.spim;

import de.headshotharp.spim.gui.io.IORequester;

public class Console implements IORequester
{
	private static Console console = null;
	private IORequester io;

	public Console(IORequester io)
	{
		this.io = io;
	}

	@Override
	public void request()
	{
		io.request();
	}

	@Override
	public String getRequestetInput()
	{
		return io.getRequestetInput();
	}

	@Override
	public boolean requestFinished()
	{
		return io.requestFinished();
	}

	@Override
	public void interruptRequest()
	{
		io.interruptRequest();
	}

	@Override
	public void print(String s)
	{
		io.print(s);
	}

	@Override
	public void println(String s)
	{
		io.println(s);
	}

	public static Console getConsole()
	{
		return console;
	}

	public static void initConcole(IORequester io)
	{
		if (console == null) console = new Console(io);
	}
}
