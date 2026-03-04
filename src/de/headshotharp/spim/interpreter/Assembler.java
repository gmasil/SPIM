package de.headshotharp.spim.interpreter;

import java.util.ArrayList;

import de.headshotharp.spim.Binary;
import de.headshotharp.spim.MIPS;
import de.headshotharp.spim.operation.MipsOperation;
import de.headshotharp.spim.operation.Operations;

public class Assembler
{
	private String[] lines;
	private ArrayList<Label> labels;
	private ArrayList<String> memory;
	private ArrayList<AssemblerLine> assemblerLines;

	public Assembler(String text) throws RuntimeException
	{
		lines = text.split("\n");
	}

	public String format()
	{
		format(true);
		String s = "";
		for (AssemblerLine line : assemblerLines)
		{
			s += line.getContent() + "\n";
		}
		return s;
	}

	public ArrayList<String> getLabels()
	{
		format(false);
		ArrayList<String> labels = new ArrayList<String>();
		for (AssemblerLine line : assemblerLines)
		{
			if (line.getType() == CodeType.LABEL) labels.add(line.getContent().split(":")[0].trim());
		}
		return labels;
	}

	private ArrayList<String> parseAsciiz(String line)
	{
		ArrayList<String> asciiz = new ArrayList<String>();
		boolean string = false;
		String text = "";
		for (int i = 0; i < line.length(); i++)
		{
			char c = line.charAt(i);
			if (c == '"')
			{
				if (string)
				{
					asciiz.add(text);
					text = "";
				}
				string = !string;
			}
			else
			{
				if (string)
				{
					text += c;
				}
			}
		}
		return asciiz;
	}

	public void createMemory()
	{
		format(false);
		seperateSegment();
		labels = new ArrayList<Label>();
		memory = new ArrayList<String>();
		int addr = 0;
		int textaddr = -1;
		Label lastLabel = null;
		Segment segment = Segment.DATA;
		for (int i = 0; i < assemblerLines.size(); i++)
		{
			AssemblerLine line = assemblerLines.get(i);
			String content = line.getContent();
			if (line.getType() == CodeType.SEGMENT)
			{
				if (line.getContent().equals(".text"))
				{
					segment = Segment.TEXT;
					addr += 3;
					addr /= 4;
					addr *= 4;
					textaddr = addr;
				}
				else if (line.getContent().equals(".data"))
				{
					segment = Segment.DATA;
				}
			}
			else
			{
				if (segment == Segment.DATA)
				{
					if (line.getType() == CodeType.LABEL)
					{
						lastLabel = new Label(content.split(":")[0].trim(), addr);
						labels.add(lastLabel);
					}
					else
					{
						if (content.startsWith(".word"))
						{
							int mod = addr % 4;
							int offset = 0;
							if (mod != 0)
							{
								offset = 4 - mod;
							}
							addr += offset;
							if (lastLabel != null)
							{
								lastLabel.addr += offset;
							}
							String[] parts = assemblerLines.get(i).getContent().split(" ");
							for (int v = 1; v < parts.length; v++)
							{
								try
								{
									int val = Integer.parseInt(parts[v]);
									MIPS.getMemory().setWord(addr, new Binary(val));
								}
								catch (Exception e)
								{
									throw new RuntimeException("THE NUMBER '" + parts[v] + "' COULD NOT BE PARSED");
								}
								addr += 4;
							}
						}
						else if (content.startsWith(".half"))
						{
							int mod = addr % 2;
							int offset = 0;
							if (mod != 0)
							{
								offset = 2 - mod;
							}
							addr += offset;
							if (lastLabel != null)
							{
								lastLabel.addr += offset;
							}
							String[] parts = content.split(" ");
							for (int v = 1; v < parts.length; v++)
							{
								try
								{
									int val = Integer.parseInt(parts[v]);
									MIPS.getMemory().setHalf(addr, new Binary(val));
								}
								catch (Exception e)
								{
									throw new RuntimeException("THE NUMBER '" + parts[v] + "' COULD NOT BE PARSED");
								}
								addr += 2;
							}
						}
						else if (content.startsWith(".byte"))
						{
							String[] parts = content.split(" ");
							for (int v = 1; v < parts.length; v++)
							{
								try
								{
									int val = Integer.parseInt(parts[v]);
									MIPS.getMemory().setByte(addr, new Binary(val));
								}
								catch (Exception e)
								{
									throw new RuntimeException("THE NUMBER '" + parts[v] + "' COULD NOT BE PARSED");
								}
								addr++;
							}
						}
						else if (content.startsWith(".ascii"))
						{
							int mod = addr % 2;
							int offset = 0;
							if (mod != 0)
							{
								offset = 2 - mod;
							}
							addr += offset;
							if (lastLabel != null)
							{
								lastLabel.addr += offset;
							}
							ArrayList<String> strings = parseAsciiz(content);
							for (String ascii : strings)
							{
								ascii = ascii.replace("\\n", "\n");
								for (char c : ascii.toCharArray())
								{
									MIPS.getMemory().setHalf(addr, new Binary((int) c));
									addr += 2;
								}
								if (content.startsWith(".asciiz"))
								{
									MIPS.getMemory().setHalf(addr, new Binary(0));
									addr += 2;
								}
							}
						}
						else
						{
							throw new RuntimeException("Datatype not recognized in: " + content);
						}
						lastLabel = null;
					}
				}
				else if (segment == Segment.TEXT)
				{
					if (line.getType() == CodeType.LABEL)
					{
						labels.add(new Label(content.split(":")[0].trim(), addr));
					}
					else
					{
						memory.add(convertPseudoOperation(trimCodeLine(content)));
						addr += 4;
					}
				}
			}
		}
		if (textaddr >= 0)
		{
			addr = textaddr;
		}
		else
		{
			textaddr = addr;
		}
		for (String s_code : memory)
		{
			String[] parts = s_code.split(" ");
			MipsOperation operation = Operations.getOperation(parts[0]);
			if (operation != null)
			{
				MIPS.getMemory().setWord(addr, operation.createWord(labels, parts));
			}
			else
			{
				throw new RuntimeException("There is no command like '" + parts[0] + "'");
			}
			addr += 4;
		}
		MIPS.getProcessor().getRegisters().setPC(textaddr);
		MIPS.getProcessor().getRegisters().getRegisterData("$sp").set(addr);
	}

	private String convertPseudoOperation(String line)
	{
		String ret = Operations.convertPseudo(line);
		if (ret != null) line = ret;
		return line;
	}

	private void format(boolean user)
	{
		trimLines();
		deleteEmptyLines();
		assemblerLines = new ArrayList<AssemblerLine>();
		for (String line : this.lines)
		{
			ArrayList<AssemblerLine> alines = splitLine(line, !user);
			for (AssemblerLine al : alines)
			{
				if (user)
				{
					String s = "";
					if (al.getType() == CodeType.CODE || al.getType() == CodeType.DATA)
					{
						s += "\t\t";
					}
					else if (al.getType() == CodeType.LABEL)
					{
						s += "\t";
					}
					s += al.getContent();
					al.setContent(s);
				}
				assemblerLines.add(al);
			}
		}
	}

	private ArrayList<AssemblerLine> splitLine(String line, boolean removeComments)
	{
		ArrayList<AssemblerLine> lines = new ArrayList<AssemblerLine>();
		TextType type = TextType.CODE;
		String text = "";
		for (int i = 0; i < line.length(); i++)
		{
			char c = line.charAt(i);
			if (type == TextType.CODE && c == ':')
			{
				// label
				lines.add(new AssemblerLine(CodeType.LABEL, text.trim() + ":"));
				text = "";
			}
			else if (c == '"')
			{
				text += c;
				if (type == TextType.CODE)
				{
					type = TextType.TEXT;
				}
				else if (type == TextType.TEXT)
				{
					type = TextType.CODE;
				}
			}
			else if (c == '#')
			{
				if (removeComments && type != TextType.TEXT)
				{
					break;
				}
				else
				{
					text += c;
				}
			}
			else
			{
				text += c;
			}
		}
		if (text.length() > 0) lines.add(imagineLineType(text.trim()));
		return lines;
	}

	private AssemblerLine imagineLineType(String text)
	{
		if (text.equals(".data")) return new AssemblerLine(CodeType.SEGMENT, text);
		else if (text.equals(".text")) return new AssemblerLine(CodeType.SEGMENT, text);
		else if (text.trim().startsWith("#")) return new AssemblerLine(CodeType.COMMENT, text);
		else return new AssemblerLine(CodeType.CODE, text);
	}

	private void seperateSegment()
	{
		ArrayList<AssemblerLine> newlines = new ArrayList<AssemblerLine>();
		ArrayList<AssemblerLine> data = new ArrayList<AssemblerLine>();
		ArrayList<AssemblerLine> text = new ArrayList<AssemblerLine>();
		Segment segment = Segment.NONE;
		for (AssemblerLine al : assemblerLines)
		{
			if (al.getType() == CodeType.SEGMENT)
			{
				if (al.getContent().equals(".data"))
				{
					segment = Segment.DATA;
				}
				else if (al.getContent().equals(".text"))
				{
					segment = Segment.TEXT;
				}
			}
			else
			{
				if (segment == Segment.NONE)
				{
					newlines.add(al);
				}
				else if (segment == Segment.DATA)
				{
					data.add(al);
				}
				else if (segment == Segment.TEXT)
				{
					text.add(al);
				}
			}
		}
		if (data.size() > 0)
		{
			newlines.add(new AssemblerLine(CodeType.SEGMENT, ".data"));
			for (AssemblerLine al : data)
			{
				newlines.add(al);
			}
		}
		if (text.size() > 0)
		{
			newlines.add(new AssemblerLine(CodeType.SEGMENT, ".text"));
			for (AssemblerLine al : text)
			{
				newlines.add(al);
			}
		}
		assemblerLines = newlines;
	}

	private void trimLines()
	{
		for (int i = 0; i < lines.length; i++)
		{
			lines[i] = lines[i].trim();
		}
	}

	private String trimCodeLine(String line)
	{
		line = line.trim().replace(",", " ");
		while (line.contains("  "))
		{
			line = line.replace("  ", " ");
		}
		return line.trim();
	}

	private void deleteEmptyLines()
	{
		ArrayList<String> al = new ArrayList<String>();
		for (int i = 0; i < lines.length; i++)
		{
			if (lines[i].trim().length() > 0) al.add(lines[i]);
		}
		lines = new String[al.size()];
		for (int i = 0; i < lines.length; i++)
		{
			lines[i] = al.get(i);
		}
	}
}
