package de.headshotharp.spim.gui.dialog;

public enum DialogButton
{
	YES("Yes"), NO("No"), OK("OK"), CANCEL("Cancel"), SAVE("Save"), DONT_SAVE("Don't save"), DONT_EXIT("Don't exit"), NONE("NONE");

	private String name;

	private DialogButton(String name)
	{
		this.name = name;
	}

	public String getName()
	{
		return name;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
