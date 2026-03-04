package de.headshotharp.spim.operation;

import de.headshotharp.spim.Binary;

public interface ArgumentParser
{
	public Binary[] parseArguments(Binary code);

	public Binary createWord(Binary... codes);
}
