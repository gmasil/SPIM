package de.headshotharp.spim.gui.io;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class ConsolePanel extends JPanel implements KeyListener, IORequester
{
	private static final long serialVersionUID = 1L;
	private JTextArea out;
	private JTextField in;
	private boolean requestin = false;
	private String input = "";

	public ConsolePanel()
	{
		setLayout(new BorderLayout());
		out = new JTextArea();
		out.setEditable(false);
		add(new JScrollPane(out), BorderLayout.CENTER);
		in = new JTextField();
		add(in, BorderLayout.SOUTH);
		in.addKeyListener(this);
		in.setEditable(false);
		final Component inv = this;
		out.addMouseListener(new MouseAdapter()
		{
			public void mousePressed(MouseEvent e)
			{
				if (e.getButton() == 3)
				{
					JPopupMenu menu = new JPopupMenu();
					JMenuItem item = new JMenuItem("Clear");
					item.addActionListener(new ActionListener()
					{
						public void actionPerformed(ActionEvent e)
						{
							out.setText("");
						}
					});
					menu.add(item);
					menu.show(inv, e.getPoint().x, e.getPoint().y);
				}
			}
		});
	}

	public void clear()
	{
		out.setText("");
		in.setText("");
	}

	@Override
	public void keyTyped(KeyEvent e)
	{

	}

	@Override
	public void keyPressed(KeyEvent e)
	{
		if (e.getKeyCode() == (int) '\n')
		{
			if (requestin)
			{
				input = in.getText();
				requestin = false;
				in.setEditable(false);
				in.setText("");
				in.setBackground(Color.white);
				in.getCaret().setVisible(false);
			}
		}
	}

	@Override
	public void keyReleased(KeyEvent e)
	{

	}

	@Override
	public void request()
	{
		requestin = true;
		in.setEditable(true);
		in.setBackground(Color.green);
		in.getCaret().setVisible(true);
	}

	@Override
	public String getRequestetInput()
	{
		return input;
	}

	@Override
	public boolean requestFinished()
	{
		return !requestin;
	}

	@Override
	public void print(String s)
	{
		out.setText(out.getText() + s);
		scrollDown();
	}

	@Override
	public void println(String s)
	{
		out.setText(out.getText() + s + "\n");
		scrollDown();
	}

	public void scrollDown()
	{
		out.setCaretPosition(out.getText().length());
	}

	@Override
	public void interruptRequest()
	{
		input = "";
		requestin = false;
		in.setEditable(false);
		in.setText("");
		in.setBackground(Color.white);
		in.getCaret().setVisible(false);
	}
}
