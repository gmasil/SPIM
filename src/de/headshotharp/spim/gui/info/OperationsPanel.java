package de.headshotharp.spim.gui.info;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

import de.headshotharp.spim.operation.MipsOperation;
import de.headshotharp.spim.operation.Operations;
import de.headshotharp.spim.operation.PseudoOperation;

public class OperationsPanel extends JPanel
{
	private static final long serialVersionUID = 1L;

	public OperationsPanel(final InfoUpdater updater)
	{
		setLayout(new BorderLayout());
		DefaultListModel<String> model = new DefaultListModel<String>();
		for (PseudoOperation o : Operations.pseudoValues())
		{
			model.addElement(o.getName());
		}
		for (MipsOperation o : Operations.values())
		{
			model.addElement(o.getName());
		}
		final JList<String> list = new JList<String>(model);
		final Component inv = this;
		list.addMouseListener(new MouseAdapter()
		{
			public void mousePressed(MouseEvent e)
			{
				if (e.getButton() == 1)
				{
					String desc = Operations.getDescription(list.getSelectedValue());
					if (desc != null)
					{
						updater.updateInfo("Operation:\n" + desc, false);
					}
				}
				else if (e.getButton() == 3)
				{
					int row = list.locationToIndex(e.getPoint());
					list.setSelectedIndex(row);
					JPopupMenu menu = new JPopupMenu();
					JMenuItem item = new JMenuItem("Info");
					item.addActionListener(new ActionListener()
					{
						public void actionPerformed(ActionEvent e)
						{
							String desc = Operations.getDescription(list.getSelectedValue());
							if (desc != null)
							{
								updater.updateInfo("Operation:\n" + desc, true);
							}
						}
					});
					menu.add(item);
					menu.show(inv, 5, list.getCellBounds(list.getSelectedIndex(), list.getSelectedIndex()).y + 20);
				}
			}

			public void mouseReleased(MouseEvent e)
			{
				mousePressed(e);
			}
		});
		list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		list.setLayoutOrientation(JList.VERTICAL);
		JScrollPane listScroller = new JScrollPane(list);
		add(listScroller, BorderLayout.CENTER);
		list.addKeyListener(new KeyListener()
		{

			@Override
			public void keyTyped(KeyEvent e)
			{

			}

			@Override
			public void keyReleased(KeyEvent e)
			{
				String desc = Operations.getDescription(list.getSelectedValue());
				if (desc != null)
				{
					updater.updateInfo("Operation:\n" + desc, true);
				}
			}

			@Override
			public void keyPressed(KeyEvent e)
			{

			}
		});
	}
}
