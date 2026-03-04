package de.headshotharp.spim.gui.visual;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

import de.headshotharp.spim.Binary;
import de.headshotharp.spim.MIPS;
import de.headshotharp.spim.Memory;
import de.headshotharp.spim.gui.general.JGridView;
import de.headshotharp.spim.gui.info.InfoUpdater;
import de.headshotharp.spim.operation.Operations;
import de.headshotharp.utils.DataUtils;

public class MemoryPanel extends JPanel implements MemoryChangeListener
{
	private static final long serialVersionUID = 1L;
	private JGridView gridView;

	public MemoryPanel(final InfoUpdater updater)
	{
		setLayout(new BorderLayout());
		gridView = new JGridView("Addr", "Binary");
		gridView.getColumnModel().getColumn(0).setPreferredWidth(50);
		gridView.getColumnModel().getColumn(1).setPreferredWidth(400);
		for (int i = 0; i < MIPS.getMemory().getSize(); i += 4)
		{
			gridView.addRow("" + i, "");
		}
		add(new JLabel("Memory"), BorderLayout.NORTH);
		add(new JScrollPane(gridView), BorderLayout.CENTER);
		MIPS.memoryChangeListener = this;
		final Component inv = this;
		gridView.addMouseListener(new MouseAdapter()
		{
			public void mousePressed(MouseEvent e)
			{
				if (e.getButton() == 1)
				{
					updater.updateInfo(makeInfo(gridView.getSelectedRow()), false);
				}
				else if (e.getButton() == 3)
				{
					int row = gridView.rowAtPoint(e.getPoint());
					gridView.setRowSelectionInterval(row, row);
					JPopupMenu menu = new JPopupMenu();
					JMenuItem item = new JMenuItem("Info");
					item.addActionListener(new ActionListener()
					{
						public void actionPerformed(ActionEvent e)
						{
							updater.updateInfo(makeInfo(gridView.getSelectedRow()), true);
						}
					});
					menu.add(item);
					menu.show(inv, e.getPoint().x, e.getPoint().y + 40);
				}
			}

			public void mouseReleased(MouseEvent e)
			{
				mousePressed(e);
			}
		});
		gridView.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		gridView.addKeyListener(new KeyListener()
		{

			@Override
			public void keyTyped(KeyEvent e)
			{

			}

			@Override
			public void keyReleased(KeyEvent e)
			{
				updater.updateInfo(makeInfo(gridView.getSelectedRow()), false);
			}

			@Override
			public void keyPressed(KeyEvent e)
			{

			}
		});
	}

	public MemoryPanel(Memory mem, InfoUpdater updater)
	{
		this(updater);
		onMemoryChange(mem);
	}

	private String makeInfo(int i)
	{
		String info = "Memory " + (i * 4) + ":\n";
		Memory mem = MIPS.getMemory();
		int addr = i * 4;
		Binary word = mem.getWord(addr);
		String bytes = mem.getByte(addr).toInt() + " " + mem.getByte(addr + 1).toInt() + " " + mem.getByte(addr + 2).toInt() + " " + mem.getByte(addr + 3).toInt();
		int first = mem.getHalf(addr).toInt();
		int last = mem.getHalf(addr + 2).toInt();
		info += word.toBinaryByteString() + "\n\tDecimal:\t" + word.toInt();
		String op = Operations.getOperationNameIfExists(word);
		if (op.length() > 0) info += "\nOperation:\t" + op;
		info += "\n4 Bytes\n\tDecimal: " + bytes;
		info += "\n2 Halfs\n\tDecimal: " + first + " " + last + "\n\tCharacter: [" + DataUtils.getCharRepresentative((char) first) + "] [" + DataUtils.getCharRepresentative((char) last) + "]";
		return info;
	}

	@Override
	public void onMemoryChange(Memory mem)
	{
		for (int i = 0; i < mem.getSize() / 4; i++)
		{
			int addr = i * 4;
			Binary word = mem.getWord(addr);
			gridView.set(i, 1, word.toBinaryByteString());
		}
	}
}
