package de.headshotharp.spim.operation;

import java.util.ArrayList;

import de.headshotharp.spim.Binary;
import de.headshotharp.spim.interpreter.Label;

public interface WordCreator
{
	public Binary createWord(MipsOperation o, ArrayList<Label> labels, String... args) throws RuntimeException;
}
