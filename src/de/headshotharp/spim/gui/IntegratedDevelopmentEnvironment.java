package de.headshotharp.spim.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.ArrayList;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;

import de.headshotharp.spim.Console;
import de.headshotharp.spim.MIPS;
import de.headshotharp.spim.gui.dialog.Dialog;
import de.headshotharp.spim.gui.dialog.DialogButton;
import de.headshotharp.spim.gui.editor.EditorPanel;
import de.headshotharp.spim.gui.editor.FileNameChangeListener;
import de.headshotharp.spim.gui.general.FocusRequester;
import de.headshotharp.spim.gui.info.InfoPanel;
import de.headshotharp.spim.gui.info.OperationsPanel;
import de.headshotharp.spim.gui.io.ConsolePanel;
import de.headshotharp.spim.gui.visual.MemRegPanel;
import de.headshotharp.spim.interpreter.Assembler;
import de.headshotharp.spim.settings.gui.SettingsDialog;

public class IntegratedDevelopmentEnvironment extends JFrame implements FileNameChangeListener, FocusRequester
{
	private static final long serialVersionUID = 1L;
	private JTabbedPane filetabs;
	private ArrayList<EditorPanel> panels = new ArrayList<EditorPanel>();
	public static String lastChooserDirectory = System.getProperty("user.home");
	private JMenuBar menuBar;
	private Thread executer;
	private ConsolePanel console;
	private JTabbedPane tabConsoleInfo;
	private InfoPanel infoPanel;
	private MemRegPanel memRegPanel;

	public IntegratedDevelopmentEnvironment()
	{
		setTitle("MIPS Assembler IDE");
		setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
		addWindowListener(new WindowAdapter()
		{
			public void windowClosing(WindowEvent e)
			{
				closeIDE();
			}
		});
		// left
		infoPanel = new InfoPanel(this);
		OperationsPanel operationsPanel = new OperationsPanel(infoPanel);
		Dimension dim = new Dimension(70, 70);
		operationsPanel.setPreferredSize(dim);
		// mid (top + bottom)
		filetabs = new JTabbedPane(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
		// create tabConsoleInfo from console and OperationsInfoPanel
		tabConsoleInfo = new JTabbedPane(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
		console = new ConsolePanel();
		Console.initConcole(console);
		tabConsoleInfo.add("Console", console);
		tabConsoleInfo.add("Info", infoPanel);
		tabConsoleInfo.setMinimumSize(new Dimension(200, 100));
		// finished creating tabConsoleInfo
		filetabs.setMinimumSize(new Dimension(200, 100));
		JSplitPane splitTopBottom = new JSplitPane(JSplitPane.VERTICAL_SPLIT, filetabs, tabConsoleInfo);
		splitTopBottom.setOneTouchExpandable(true);
		splitTopBottom.setResizeWeight(0.7f);
		// left + mid
		JPanel splitLeftMidPanel = new JPanel();
		splitLeftMidPanel.setLayout(new BorderLayout());
		splitLeftMidPanel.add(operationsPanel, BorderLayout.WEST);
		splitLeftMidPanel.add(splitTopBottom, BorderLayout.CENTER);
		// right
		memRegPanel = new MemRegPanel(infoPanel);
		memRegPanel.setPreferredSize(new Dimension(600, 200));
		memRegPanel.setMinimumSize(new Dimension(200, 200));
		// (left+mid) + right
		JSplitPane splitMidRight = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, splitLeftMidPanel, memRegPanel);
		splitMidRight.setOneTouchExpandable(true);
		splitMidRight.setResizeWeight(0.9f);
		getContentPane().add(splitMidRight, BorderLayout.CENTER);
		// panel finished
		pack();
		initMenu();
		setSize(700, 600);
		setMinimumSize(new Dimension(500, 300));
		center();
		setVisible(true);
		setExtendedState(JFrame.MAXIMIZED_BOTH);
	}

	public void closeIDE()
	{
		int size = panels.size();
		for (int i = 0; i < size; i++)
		{
			closeFile();
		}
		System.exit(0);
	}

	public boolean isEditorModified()
	{
		for (EditorPanel panel : panels)
		{
			if (panel.getEditor().isModified()) return true;
		}
		return false;
	}

	public void closeFileNoSave()
	{
		int i = filetabs.getSelectedIndex();
		filetabs.remove(i);
		panels.remove(i);
	}

	public void closeFile()
	{
		EditorPanel p = getActiveEditorPanel();
		if (p != null)
		{
			if (p.getEditor().isModified())
			{
				DialogButton ret = Dialog.makeDialog(this, "File not saved", "Do you want to save the file\n" + p.getFilename() + "\nnow?", DialogButton.NO, DialogButton.YES, DialogButton.NO);
				if (ret == DialogButton.YES)
				{
					p.getEditor().save();
				}
			}
			closeFileNoSave();
		}
	}

	private void compile()
	{
		stopExecute();
		EditorPanel panel = getActiveEditorPanel();
		if (panel != null)
		{
			tabConsoleInfo.setSelectedIndex(0);
			try
			{
				MIPS.reset();
				Assembler a = new Assembler(getActiveEditorPanel().getEditor().getText());
				a.createMemory();
			}
			catch (Exception e)
			{
				Console.getConsole().println("Compile error:\n\t" + e.getMessage());
				e.printStackTrace();
			}
			memRegPanel.getMem().onMemoryChange(MIPS.getMemory());
			memRegPanel.getReg().onRegisterChange(MIPS.getProcessor().getRegisters());
		}
		else
		{
			Console.getConsole().println("No file to compile");
		}
	}

	private void step()
	{
		try
		{
			MIPS.step();
		}
		catch (Exception e)
		{
			Console.getConsole().println("Runtime error:\n\t" + e.getMessage() + "\n");
			e.printStackTrace();
		}
	}

	private void execute()
	{
		stopExecute();
		tabConsoleInfo.setSelectedIndex(0);
		executer = new Thread(new Runnable()
		{
			@Override
			public void run()
			{
				try
				{
					MIPS.run();
				}
				catch (Exception e)
				{
					Console.getConsole().println("Runtime error:\n\t" + e.getMessage() + "\n");
					e.printStackTrace();
				}
			}
		});
		executer.start();
	}

	private void stopExecute()
	{
		if (executer != null)
		{
			MIPS.getProcessor().exit();
			executer.interrupt();
		}
		executer = null;
	}

	public EditorPanel getEditorPanel(int i)
	{
		return panels.get(i);
	}

	public EditorPanel getActiveEditorPanel()
	{
		if (filetabs.getSelectedIndex() == -1) return null;
		return panels.get(filetabs.getSelectedIndex());
	}

	public void openFile(File f)
	{
		EditorPanel panel = new EditorPanel(f, this);
		panels.add(panel);
		if (f != null)
		{
			filetabs.addTab(f.getName(), panel);
		}
		else
		{
			filetabs.addTab("new File", panel);
		}
		filetabs.setSelectedIndex(filetabs.getTabCount() - 1);
	}

	public void setTabTitle(int i, String title)
	{
		filetabs.setTitleAt(i, title);
	}

	public File openFileChooser()
	{
		JFileChooser fc = new JFileChooser(lastChooserDirectory);
		fc.setAcceptAllFileFilterUsed(false);
		fc.addChoosableFileFilter(new AssemblerFileFilter());
		if (fc.showDialog(this, "Open file") == JFileChooser.APPROVE_OPTION)
		{
			File f = fc.getSelectedFile();
			lastChooserDirectory = f.getAbsolutePath();
			return f;
		}
		return null;
	}

	private final void initMenu()
	{
		menuBar = new JMenuBar();
		JMenu mnuFile = new JMenu("File");
		JMenuItem itmNew = new JMenuItem("New");
		itmNew.addActionListener(new ActionListener()
		{

			@Override
			public void actionPerformed(ActionEvent e)
			{
				openFile(null);
			}
		});
		mnuFile.add(itmNew);
		JMenuItem itmOpen = new JMenuItem("Open");
		itmOpen.addActionListener(new ActionListener()
		{

			@Override
			public void actionPerformed(ActionEvent e)
			{
				File f = openFileChooser();
				if (f != null)
				{
					openFile(f);
				}
			}
		});
		mnuFile.add(itmOpen);
		JMenuItem itmSave = new JMenuItem("Save");
		itmSave.addActionListener(new ActionListener()
		{

			@Override
			public void actionPerformed(ActionEvent e)
			{
				EditorPanel panel = getActiveEditorPanel();
				if (panel != null) panel.getEditor().save();
			}
		});
		mnuFile.add(itmSave);
		JMenuItem itmSaveAs = new JMenuItem("Save as ...");
		itmSaveAs.addActionListener(new ActionListener()
		{

			@Override
			public void actionPerformed(ActionEvent e)
			{
				EditorPanel panel = getActiveEditorPanel();
				if (panel != null) panel.getEditor().saveAs();
			}
		});
		mnuFile.add(itmSaveAs);
		JMenuItem itmClose = new JMenuItem("Close");
		itmClose.addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				closeFile();
			}
		});
		mnuFile.add(itmClose);
		menuBar.add(mnuFile);
		JMenu mnuAssembler = new JMenu("Assembler");
		JMenuItem itmCompile = new JMenuItem("Compile");
		itmCompile.addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				compile();
			}
		});
		mnuAssembler.add(itmCompile);

		JMenuItem itmRun = new JMenuItem("Run");
		itmRun.addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				execute();
			}
		});
		mnuAssembler.add(itmRun);
		JMenuItem itmStep = new JMenuItem("Step");
		itmStep.addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				step();
			}
		});
		mnuAssembler.add(itmStep);
		JMenuItem itmStop = new JMenuItem("Stop");
		itmStop.addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				stopExecute();
			}
		});
		mnuAssembler.add(itmStop);
		JMenuItem itmReset = new JMenuItem("Reset Mips");
		itmReset.addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				MIPS.reset();
				memRegPanel.getMem().onMemoryChange(MIPS.getMemory());
				memRegPanel.getReg().onRegisterChange(MIPS.getProcessor().getRegisters());
			}
		});
		mnuAssembler.add(itmReset);
		menuBar.add(mnuAssembler);
		JMenu mnuConsole = new JMenu("Console");
		JMenuItem itmClear = new JMenuItem("Clear");
		itmClear.addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				console.clear();
				tabConsoleInfo.setSelectedIndex(0);
			}
		});
		mnuConsole.add(itmClear);
		menuBar.add(mnuConsole);

		JMenu mnuCode = new JMenu("Code");
		JMenuItem itmFormat = new JMenuItem("Format");
		itmFormat.addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				EditorPanel panel = getActiveEditorPanel();
				if (panel != null)
				{
					String text = panel.getEditor().getText();
					Assembler a = new Assembler(text);
					getActiveEditorPanel().getEditor().setText(a.format());
				}
			}
		});
		mnuCode.add(itmFormat);
		menuBar.add(mnuCode);
		final Window owner = this;
		JMenu mnuOptions = new JMenu("Options");
		JMenuItem mnuSettings = new JMenuItem("Settings");
		mnuSettings.addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				new SettingsDialog(owner).showDialog();
			}
		});
		mnuOptions.add(mnuSettings);
		menuBar.add(mnuOptions);

		setJMenuBar(menuBar);
	}

	public void center()
	{
		Dimension screen = getToolkit().getScreenSize();
		Dimension size = getSize();
		setLocation((screen.width - size.width) / 2, (screen.height - size.height) / 2);
	}

	@Override
	public void onFileNameChange(String name)
	{
		setTabTitle(filetabs.getSelectedIndex(), name);
	}

	@Override
	public void onFocusRequested()
	{
		tabConsoleInfo.setSelectedIndex(1);
	}
}
