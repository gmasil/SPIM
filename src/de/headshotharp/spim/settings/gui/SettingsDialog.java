package de.headshotharp.spim.settings.gui;

import java.awt.Dimension;
import java.awt.Window;

import javax.swing.JDialog;
import javax.swing.JSplitPane;

public class SettingsDialog extends JDialog
{
	private static final long serialVersionUID = 1L;

	public SettingsDialog(Window owner)
	{
		super(owner, ModalityType.DOCUMENT_MODAL);
		setTitle("Settings");
		setSize(700, 500);
		setMinimumSize(new Dimension(600, 400));
		SettingPanel panel = new SettingPanel();
		panel.setMinimumSize(new Dimension(400, 400));
		SettingsPanel settings = new SettingsPanel(panel);
		settings.setMinimumSize(new Dimension(200, 200));
		settings.setPreferredSize(new Dimension(200, 200));
		JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, settings, panel);
		split.setOneTouchExpandable(false);
		split.setResizeWeight(0.3f);
		setContentPane(split);
		setLocationRelativeTo(owner);
	}

	public void showDialog()
	{
		setVisible(true);
	}
}
