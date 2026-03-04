package de.headshotharp.spim.gui.editor;

import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

import javax.swing.JFileChooser;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JTextPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import de.headshotharp.spim.gui.AssemblerFileFilter;
import de.headshotharp.spim.gui.IntegratedDevelopmentEnvironment;
import de.headshotharp.spim.gui.dialog.Dialog;
import de.headshotharp.spim.gui.dialog.DialogButton;
import de.headshotharp.spim.interpreter.Assembler;
import de.headshotharp.utils.FileUtils;

public class JAssemblerEditor extends JTextPane implements DocumentListener
{
	private static final long serialVersionUID = 1L;
	private File f;
	private boolean modified = false;
	private AssemblerStyleDocument doc;
	private FileNameChangeListener listener;

	public JAssemblerEditor(File f, FileNameChangeListener listener)
	{
		this.f = f;
		this.listener = listener;
		doc = new AssemblerStyleDocument(this);
		setDocument(doc);
		final Component inv = this;
		addMouseListener(new MouseAdapter()
		{
			public void mousePressed(MouseEvent e)
			{
				if (e.getButton() == 3)
				{
					JPopupMenu menu = new JPopupMenu();
					JMenuItem item = new JMenuItem("Format");
					item.addActionListener(new ActionListener()
					{
						public void actionPerformed(ActionEvent e)
						{
							Assembler a = new Assembler(getText());
							setText(a.format());
						}
					});
					menu.add(item);
					menu.show(inv, e.getPoint().x, e.getPoint().y);
				}
			}
		});
		if (f != null) loadFromFile(f);
		doc.setUpdate(true);
		doc.addDocumentListener(this);
	}

	public File getFile()
	{
		return f;
	}

	public void loadFromFile(File f)
	{
		try
		{
			String content = "";
			FileInputStream inp = new FileInputStream(f);
			byte[] bf = new byte[(int) f.length()];
			inp.read(bf);
			content = new String(bf, "UTF-8");
			inp.close();
			setText(content);
		}
		catch (FileNotFoundException fnfe)
		{
			Dialog.makeDialog(this, "File not found", "The file\n'" + f.getAbsolutePath() + "'\nwas not found!", DialogButton.OK, DialogButton.OK);
		}
		catch (IOException ioe)
		{
			Dialog.makeDialog(this, "Error reading file", "An error occurred while reading file\n'" + f.getAbsolutePath() + "'", DialogButton.OK, DialogButton.OK);
		}
	}

	public void setModified(boolean b)
	{
		if (listener != null && !modified && b) listener.onFileNameChange((f != null ? f.getName() : "new File") + "*");
		if (listener != null && modified && !b) listener.onFileNameChange((f != null ? f.getName() : "new File"));
		modified = b;
	}

	private boolean saveFile(File f)
	{
		if (FileUtils.writeFile(f, getText()))
		{
			setModified(false);
			return true;
		}
		else
		{
			Dialog.makeDialog(this, "File write error", "An error occurred while writing into file\n" + f.getAbsolutePath(), DialogButton.OK, DialogButton.OK);
			return false;
		}
	}

	public boolean save()
	{
		if (f != null)
		{
			return saveFile(f);
		}
		else
		{
			return saveAs() != null;
		}
	}

	public File saveAs()
	{
		JFileChooser fc = new JFileChooser(IntegratedDevelopmentEnvironment.lastChooserDirectory);
		fc.addChoosableFileFilter(new AssemblerFileFilter());
		if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION)
		{
			File f = fc.getSelectedFile();
			IntegratedDevelopmentEnvironment.lastChooserDirectory = f.getAbsolutePath();
			if (!f.getAbsolutePath().endsWith(".asm"))
			{
				f = new File(f.getAbsolutePath() + ".asm");
			}
			if (f.exists())
			{
				DialogButton ret = Dialog.makeDialog(this, "File already exists", "Do you want to overwrite it?", DialogButton.NO, DialogButton.YES, DialogButton.NO);
				if (ret != DialogButton.OK) return null;
			}
			saveFile(f);
			this.f = f;
			if (listener != null) listener.onFileNameChange(f.getName());
			return f;
		}
		return null;
	}

	public boolean isModified()
	{
		return modified;
	}

	@Override
	public void insertUpdate(DocumentEvent e)
	{
		setModified(true);
	}

	@Override
	public void removeUpdate(DocumentEvent e)
	{
		setModified(true);
	}

	@Override
	public void changedUpdate(DocumentEvent e)
	{
		setModified(true);
	}
}
