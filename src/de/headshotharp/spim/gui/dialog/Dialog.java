package de.headshotharp.spim.gui.dialog;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class Dialog extends JDialog
{
	private static final long serialVersionUID = 1L;
	private DialogButton ret;
	private int offset = 5;

	public Dialog(Component owner, String title, String message, DialogButton def, DialogButton... buttons)
	{
		ret = def;
		setTitle(title);
		JPanel labelpanel = new JPanel();
		labelpanel.setLayout(new BorderLayout(offset, offset));
		JLabel label = new JLabel("<html><pre>" + message + "</pre></html>", SwingConstants.CENTER);
		labelpanel.add(label, BorderLayout.CENTER);
		JPanel buttonpanel = new JPanel();
		buttonpanel.setLayout(new FlowLayout());
		for (final DialogButton db : buttons)
		{
			JButton btn = new JButton(db.getName());
			btn.addActionListener(new ActionListener()
			{
				@Override
				public void actionPerformed(ActionEvent e)
				{
					ret = db;
					setVisible(false);
				}
			});
			buttonpanel.add(btn);
		}
		JPanel panel = new JPanel();
		panel.setLayout(new BorderLayout());
		panel.add(labelpanel, BorderLayout.CENTER);
		panel.add(buttonpanel, BorderLayout.SOUTH);
		setContentPane(panel);
		setVisible(true);
		setVisible(false);
		setModal(true);
		Dimension dim = panel.getPreferredSize();
		Insets ins = getInsets();
		setSize(dim.width + ins.left + ins.right + offset, dim.height + ins.top + ins.bottom + offset);
		setResizable(false);
		setLocationRelativeTo(owner);
	}

	public DialogButton showDialog()
	{

		setVisible(true);
		return ret;
	}

	public static DialogButton makeDialog(Component owner, String title, String message, DialogButton def, DialogButton... buttons)
	{
		return new Dialog(owner, title, message, def, buttons).showDialog();
	}
}
