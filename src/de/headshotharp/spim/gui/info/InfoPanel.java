package de.headshotharp.spim.gui.info;

import java.awt.BorderLayout;

import javax.swing.JPanel;
import javax.swing.JTextArea;

import de.headshotharp.spim.gui.general.FocusRequester;

public class InfoPanel extends JPanel implements InfoUpdater
{
	private static final long serialVersionUID = 1L;
	private JTextArea info;
	private FocusRequester fr;

	public InfoPanel(FocusRequester fr)
	{
		this.fr = fr;
		setLayout(new BorderLayout());
		info = new JTextArea();
		info.setEditable(false);
		add(info, BorderLayout.CENTER);
	}

	@Override
	public void updateInfo(String s, boolean btf)
	{
		info.setText(s);
		if (fr != null && btf) fr.onFocusRequested();
	}
}
