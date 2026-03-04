package de.headshotharp.spim.gui.editor;

import java.awt.Color;
import java.util.ArrayList;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultStyledDocument;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;

import de.headshotharp.spim.Registers;
import de.headshotharp.spim.interpreter.Assembler;
import de.headshotharp.spim.interpreter.TextType;
import de.headshotharp.spim.operation.Operations;
import de.headshotharp.utils.DataUtils;

public class AssemblerStyleDocument extends DefaultStyledDocument
{
	private static final long serialVersionUID = 1L;
	private static SimpleAttributeSet LABEL = new SimpleAttributeSet();
	private static SimpleAttributeSet LABELCALL = new SimpleAttributeSet();
	private static SimpleAttributeSet TEXT = new SimpleAttributeSet();
	private static SimpleAttributeSet COMMENT = new SimpleAttributeSet();
	private static SimpleAttributeSet DEFAULT = new SimpleAttributeSet();
	private static SimpleAttributeSet NUMBER = new SimpleAttributeSet();
	private static SimpleAttributeSet OPERATION = new SimpleAttributeSet();
	private static SimpleAttributeSet REGISTER = new SimpleAttributeSet();
	private static SimpleAttributeSet DATATYPE = new SimpleAttributeSet();
	private static SimpleAttributeSet SEGMENT = new SimpleAttributeSet();
	static
	{
		StyleConstants.setForeground(COMMENT, new Color(63, 197, 95));
		StyleConstants.setItalic(COMMENT, true);
		StyleConstants.setBold(NUMBER, true);
		StyleConstants.setForeground(TEXT, Color.BLUE);
		StyleConstants.setBold(TEXT, true);
		StyleConstants.setForeground(LABEL, Color.ORANGE);
		StyleConstants.setBold(LABEL, true);
		StyleConstants.setForeground(LABELCALL, Color.ORANGE);
		StyleConstants.setItalic(LABELCALL, true);
		StyleConstants.setBold(REGISTER, true);
		StyleConstants.setForeground(REGISTER, Color.BLUE);
		StyleConstants.setBold(OPERATION, true);
		StyleConstants.setForeground(OPERATION, new Color(240, 120, 0));
		StyleConstants.setForeground(SEGMENT, Color.BLUE);
		StyleConstants.setBold(SEGMENT, true);
		StyleConstants.setForeground(DATATYPE, Color.DARK_GRAY);
		StyleConstants.setItalic(DATATYPE, true);
	}
	private JAssemblerEditor editor;
	private ArrayList<String> labels;
	private boolean update = false;

	public AssemblerStyleDocument(JAssemblerEditor editor)
	{
		this.editor = editor;
	}

	public void setUpdate(boolean update)
	{
		this.update = update;
		if (update)
		{
			int caret = editor.getCaretPosition();
			update();
			editor.setCaretPosition(caret);
		}
	}

	@Override
	public void insertString(int offs, String str, AttributeSet a) throws BadLocationException
	{
		super.insertString(offs, str, a);
		if (update)
		{
			int caret = editor.getCaretPosition();
			update();
			editor.setCaretPosition(caret);
		}
	}

	public void update()
	{
		processText(editor.getText());
	}

	public void processWord(String word, int pos)
	{
		SimpleAttributeSet as;
		if (Operations.exists(word.trim()))
		{
			as = OPERATION;
		}
		else if (labels.contains(word.trim()))
		{
			as = LABELCALL;
		}
		else if (Registers.exists(word.trim()))
		{
			as = REGISTER;
		}
		else if (word.trim().equals(".data") || word.trim().equals(".text"))
		{
			as = SEGMENT;
		}
		else if (word.trim().equals(".asciiz") || word.trim().equals(".ascii") || word.trim().equals(".word") || word.trim().equals(".half") || word.trim().equals(".byte"))
		{
			as = DATATYPE;
		}
		else if (DataUtils.isInteger(word.trim()))
		{
			as = NUMBER;
		}
		else
		{
			as = DEFAULT;
		}
		insertKeyword(word, pos, as);
	}

	private void processText(String text)
	{
		text = text.replace("\r", "");
		labels = new Assembler(text).getLabels();
		TextType type = TextType.CODE;
		String temp = "";
		for (int i = 0; i < text.length(); i++)
		{
			char c = text.charAt(i);
			if (type == TextType.CODE && c == ':')
			{
				temp += c;
				insertKeyword(temp, i + 1, LABEL);
				temp = "";
			}
			else if (type == TextType.CODE && c == ' ')
			{
				processWord(temp, i);
				temp = "";
				insertKeyword(" ", i + 1, DEFAULT);
			}
			else if (c == '"')
			{
				if (type == TextType.CODE)
				{
					type = TextType.TEXT;
					processWord(temp, i);
					temp = "";
					insertKeyword("\"", i + 1, TEXT);
				}
				else if (type == TextType.TEXT)
				{
					type = TextType.CODE;
					temp += c;
					insertKeyword(temp, i + 1, TEXT);
					temp = "";
				}
				else if (type == TextType.COMMENT)
				{
					temp += c;
					insertKeyword(temp, i + 1, COMMENT);
					temp = "";
				}
			}
			else if (c == '#')
			{
				if (type == TextType.CODE)
				{
					processWord(temp, i);
					temp = "";
					type = TextType.COMMENT;
				}
				else if (type == TextType.TEXT)
				{
					temp += c;
					insertKeyword(temp, i + 1, TEXT);
					temp = "";
				}
				if (type == TextType.COMMENT)
				{
					temp += c;
					insertKeyword(temp, i + 1, COMMENT);
					temp = "";
				}
			}
			else if (c == '\n')
			{
				if (type == TextType.COMMENT) insertKeyword(temp, i, COMMENT);
				else if (type == TextType.TEXT) insertKeyword(temp, i, TEXT);
				else processWord(temp, i);
				temp = "";
				type = TextType.CODE;
				insertKeyword("\n", i + 1, DEFAULT);
			}
			else
			{
				temp += c;
			}
		}
		if (temp.length() > 0)
		{
			if (type == TextType.COMMENT) insertKeyword(temp, text.length(), COMMENT);
			else if (type == TextType.TEXT) insertKeyword(temp, text.length(), TEXT);
			else processWord(temp, text.length());
		}
	}

	private void insertKeyword(String str, int pos, SimpleAttributeSet as)
	{
		if (str.length() == 0) return;
		try
		{
			this.remove(pos - str.length(), str.length());
			super.insertString(pos - str.length(), str, as);
		}
		catch (Exception e)
		{
			System.out.println("word: " + str.replace("\n", "[NL]") + ", pos: " + pos);
			e.printStackTrace();
		}
	}
}
