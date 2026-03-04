package de.headshotharp.spim.settings.gui;

import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTree;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreePath;

import de.headshotharp.spim.settings.Category;
import de.headshotharp.spim.settings.Setting;
import de.headshotharp.spim.settings.Settings;

public class SettingsPanel extends JPanel
{
	private static final long serialVersionUID = 1L;
	private SettingPanel settingPanel;

	public SettingsPanel(SettingPanel panel)
	{
		settingPanel = panel;
		setLayout(new BorderLayout());
		DefaultMutableTreeNode root = addNode(null, Settings.getSettings());
		final JTree tree = new JTree(root);
		tree.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mousePressed(MouseEvent e)
			{
				TreePath path = tree.getPathForLocation(e.getX(), e.getY());
				if (path != null)
				{
					settingPanel.setSet(Settings.getSet(path.getPath()));
				}
			}
		});
		add(new JScrollPane(tree), BorderLayout.CENTER);
		tree.setSelectionPath(tree.getPathForRow(0));
		settingPanel.setSet(Settings.getSettings());
	}

	private DefaultMutableTreeNode addNode(DefaultMutableTreeNode node, Category cat)
	{
		if (node != null)
		{
			DefaultMutableTreeNode next_node = new DefaultMutableTreeNode(cat.getName());
			node.add(next_node);
			for (Category c : cat.getCategorys())
			{
				addNode(next_node, c);
			}
			for (Setting<?> setting : cat.getSettings())
			{
				next_node.add(new DefaultMutableTreeNode(setting.getName()));
			}
		}
		else
		{
			node = new DefaultMutableTreeNode(cat.getName());
			for (Category c : cat.getCategorys())
			{
				addNode(node, c);
			}
			for (Setting<?> setting : cat.getSettings())
			{
				node.add(new DefaultMutableTreeNode(setting.getName()));
			}
		}
		return node;
	}
}
