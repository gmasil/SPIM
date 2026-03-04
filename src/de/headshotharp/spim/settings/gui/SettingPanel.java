package de.headshotharp.spim.settings.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import de.headshotharp.spim.gui.dialog.Dialog;
import de.headshotharp.spim.gui.dialog.DialogButton;
import de.headshotharp.spim.settings.Category;
import de.headshotharp.spim.settings.Set;
import de.headshotharp.spim.settings.Setting;

public class SettingPanel extends JPanel
{
	private static final long serialVersionUID = 1L;
	private Set set = null;
	private JLabel desc, name;
	private JButton save, cancel;
	private JTextField txtData = new JTextField();
	private Setting<?> origin = null;

	public SettingPanel()
	{
		setLayout(new BorderLayout());
		desc = new JLabel();
		desc.setHorizontalAlignment(SwingConstants.CENTER);
		add(desc, BorderLayout.NORTH);
		JPanel mid = new JPanel();
		mid.setLayout(new FlowLayout(FlowLayout.LEFT));
		name = new JLabel();
		mid.add(name);
		txtData = new JTextField();
		Dimension datasize = new Dimension(200, 20);
		txtData.setPreferredSize(datasize);
		txtData.setSize(datasize);
		mid.add(txtData);
		add(mid, BorderLayout.CENTER);
		JPanel bot = new JPanel();
		bot.setLayout(new FlowLayout(FlowLayout.RIGHT));
		save = new JButton("Save");
		save.addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				save();
			}
		});
		bot.add(save);
		cancel = new JButton("Cancel");
		cancel.addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				cancel();
			}
		});
		bot.add(cancel);
		add(bot, BorderLayout.SOUTH);
		prepareCategory();
	}

	public void save()
	{
		if (origin == null) return;
		if (!origin.parse(txtData.getText()))
		{
			Dialog.makeDialog(this, "Parsing error", "Couldn't parse input '" + txtData.getText() + "'", DialogButton.OK, DialogButton.OK);
		}
	}

	public void cancel()
	{
		if (origin == null) return;
		txtData.setText(origin.toString());
	}

	public void prepareCategory()
	{
		save.setVisible(false);
		cancel.setVisible(false);
		txtData.setVisible(false);
	}

	public void prepareSetting()
	{
		save.setVisible(true);
		cancel.setVisible(true);
		txtData.setVisible(true);
	}

	public void update()
	{
		if (set != null)
		{
			name.setText(set.getName());
			desc.setText("<html><pre>" + split("", set.getDescription(), 50) + "</pre></html>");
			if (set instanceof Category)
			{
				prepareCategory();
				origin = null;
			}
			else if (set instanceof Setting<?>)
			{
				prepareSetting();
				origin = (Setting<?>) set;
				cancel();
			}
		}
	}

	public String split(String pre, String s, int length)
	{
		if (s.length() > length)
		{
			int lastspace = -1;
			for (int i = 0; i < length; i++)
			{
				if ((s.charAt(i) == ' ')) lastspace = i;
			}
			int offs = 1;
			if (lastspace == -1)
			{
				offs = 0;
				lastspace = length;
			}
			String pre2 = s.substring(0, lastspace);
			String past = s.substring(lastspace + offs);
			return pre + (pre.length() > 0 ? "\n" : "") + split(pre2, past, length);
		}
		else
		{
			return pre + (pre.length() > 0 ? "\n" : "") + s;
		}
	}

	public void setSet(Set s)
	{
		set = s;
		update();
	}
}
