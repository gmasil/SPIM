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
import de.headshotharp.spim.RegisterInfo;
import de.headshotharp.spim.Registers;
import de.headshotharp.spim.gui.general.JGridView;
import de.headshotharp.spim.gui.info.InfoUpdater;

public class RegisterPanel extends JPanel implements RegisterChangeListener
{
	private static final long serialVersionUID = 1L;
	private JGridView gridView;

	public RegisterPanel(final InfoUpdater updater)
	{
		setLayout(new BorderLayout());
		gridView = new JGridView("No.", "Name", "Binary", "Decimal");
		gridView.getColumnModel().getColumn(0).setPreferredWidth(40);
		gridView.getColumnModel().getColumn(1).setPreferredWidth(40);
		gridView.getColumnModel().getColumn(2).setPreferredWidth(250);
		gridView.getColumnModel().getColumn(3).setPreferredWidth(70);
		for (RegisterInfo info : Registers.getRegisterInfos())
		{
			gridView.addRow("" + info.getNumber(), info.getName(), "", "");
		}
		gridView.addRow("", "PC", "", "");
		gridView.addRow("", "HI", "", "");
		gridView.addRow("", "LO", "", "");
		add(new JLabel("Registers"), BorderLayout.NORTH);
		add(new JScrollPane(gridView), BorderLayout.CENTER);
		MIPS.registerChangeListener = this;
		final Component inv = this;
		gridView.addMouseListener(new MouseAdapter()
		{
			public void mousePressed(MouseEvent e)
			{
				if (e.getButton() == 1)
				{
					updateInfo(gridView.getSelectedRow(), updater, false);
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
							updateInfo(gridView.getSelectedRow(), updater, true);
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
				updateInfo(gridView.getSelectedRow(), updater, false);
			}

			@Override
			public void keyPressed(KeyEvent e)
			{

			}
		});
	}

	private void updateInfo(int i, InfoUpdater updater, boolean btf)
	{
		Binary bin;
		String reg;
		if (i == 32)
		{
			bin = MIPS.getProcessor().getRegisters().getBinaryPC();
			reg = "PC";
		}
		else if (i == 33)
		{
			bin = MIPS.getProcessor().getRegisters().getHI();
			reg = "HI";
		}
		else if (i == 34)
		{
			bin = MIPS.getProcessor().getRegisters().getLO();
			reg = "LO";
		}
		else
		{
			bin = MIPS.getProcessor().getRegisters().getRegisterData(i);
			reg = Registers.getRegisterInfo(i).getName();
		}
		updater.updateInfo("Register " + i + " (" + reg + "):\n" + bin.toBinaryByteString() + "\n\tDecimal: " + bin.toInt(), btf);
	}

	public RegisterPanel(Registers regs, InfoUpdater updater)
	{
		this(updater);
		onRegisterChange(regs);
	}

	@Override
	public void updatePC(Registers regs)
	{
		gridView.set(32, 2, regs.getBinaryPC().toBinaryByteString());
		gridView.set(32, 3, "" + regs.getPC());
	}

	@Override
	public void onRegisterChange(Registers regs)
	{
		for (int i = 0; i < 32; i++)
		{
			Binary b = regs.getRegisterData(i);
			gridView.set(i, 2, b.toBinaryByteString());
			gridView.set(i, 3, "" + b.toInt());
		}
		updatePC(regs);
		gridView.set(33, 2, regs.getHI().toBinaryByteString());
		gridView.set(33, 3, "" + regs.getHI().toInt());
		gridView.set(34, 2, regs.getLO().toBinaryByteString());
		gridView.set(34, 3, "" + regs.getHI().toInt());
	}
}
