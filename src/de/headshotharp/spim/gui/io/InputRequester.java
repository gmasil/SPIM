package de.headshotharp.spim.gui.io;

public interface InputRequester
{
	public void request();

	public String getRequestetInput();

	public boolean requestFinished();

	public void interruptRequest();
}
