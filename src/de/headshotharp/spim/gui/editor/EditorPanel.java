package de.headshotharp.spim.gui.editor;

import java.awt.BorderLayout;
import java.io.File;

import javax.swing.JPanel;
import javax.swing.JScrollPane;

public class EditorPanel extends JPanel
{
	private static final long serialVersionUID = 1L;
	private JAssemblerEditor editor;
	private JScrollPane scroll;
	private File f;

	public EditorPanel(File f, FileNameChangeListener listener)
	{
		setLayout(new BorderLayout());
		this.f = f;
		editor = new JAssemblerEditor(f, listener);
		scroll = new JScrollPane(editor);
		add(scroll, BorderLayout.CENTER);
	}

	public File getFile()
	{
		return f;
	}

	public String getFilename()
	{
		if (f == null) return "new File";
		return f.getName();
	}

	public JAssemblerEditor getEditor()
	{
		return editor;
	}
}
