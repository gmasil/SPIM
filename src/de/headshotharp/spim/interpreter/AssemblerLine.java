package de.headshotharp.spim.interpreter;

public class AssemblerLine
{
	private CodeType type;
	private String content;

	public CodeType getType()
	{
		return type;
	}

	public void setType(CodeType type)
	{
		this.type = type;
	}

	public String getContent()
	{
		return content;
	}

	public void setContent(String content)
	{
		this.content = content;
	}

	public AssemblerLine(CodeType type, String content)
	{
		this.type = type;
		this.content = content;
	}
}
