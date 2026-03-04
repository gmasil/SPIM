package de.headshotharp.spim.gui.general;

import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;

public abstract class ResizeListener implements ComponentListener
{

	public abstract void onComponentResize();

	@Override
	public void componentResized(ComponentEvent e)
	{
		onComponentResize();
	}

	@Override
	public void componentMoved(ComponentEvent e)
	{

	}

	@Override
	public void componentShown(ComponentEvent e)
	{

	}

	@Override
	public void componentHidden(ComponentEvent e)
	{

	}
}
