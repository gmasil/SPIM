package de.headshotharp.spim.operation;

import de.headshotharp.spim.Binary;

public enum ArgumentType
{
	R(true, new ArgumentParser()
	{
		@Override
		public Binary[] parseArguments(Binary code)
		{
			Binary[] codes = new Binary[6];
			codes[0] = code.getBinarySubvalueUnsigned(0, 6);
			codes[1] = code.getBinarySubvalueUnsigned(6, 5);
			codes[2] = code.getBinarySubvalueUnsigned(11, 5);
			codes[3] = code.getBinarySubvalueUnsigned(16, 5);
			codes[4] = code.getBinarySubvalue(21, 5);
			codes[5] = code.getBinarySubvalueUnsigned(26, 6);
			return codes;
		}

		@Override
		public Binary createWord(Binary... codes)
		{
			String s_word = "";
			s_word += codes[0].toBinaryString(6);
			s_word += codes[1].toBinaryString(5);
			s_word += codes[2].toBinaryString(5);
			s_word += codes[3].toBinaryString(5);
			s_word += codes[4].toBinaryString(5);
			s_word += codes[5].toBinaryString(6);
			return new Binary(s_word);
		}
	}), I(false, new ArgumentParser()
	{
		@Override
		public Binary[] parseArguments(Binary code)
		{
			Binary[] codes = new Binary[6];
			codes[0] = code.getBinarySubvalueUnsigned(0, 6);
			codes[1] = code.getBinarySubvalueUnsigned(6, 5);
			codes[2] = code.getBinarySubvalueUnsigned(11, 5);
			codes[3] = code.getBinarySubvalue(16, 16);
			return codes;
		}

		@Override
		public Binary createWord(Binary... codes)
		{
			String s_word = "";
			s_word += codes[0].toBinaryString(6);
			s_word += codes[1].toBinaryString(5);
			s_word += codes[2].toBinaryString(5);
			s_word += codes[3].toBinaryString(16);
			return new Binary(s_word);
		}
	}), J(false, new ArgumentParser()
	{
		@Override
		public Binary[] parseArguments(Binary code)
		{
			Binary[] codes = new Binary[6];
			codes[0] = code.getBinarySubvalueUnsigned(0, 6);
			codes[1] = code.getBinarySubvalueUnsigned(6, 26);
			return codes;
		}

		@Override
		public Binary createWord(Binary... codes)
		{
			String s_word = "";
			s_word += codes[0].toBinaryString(6);
			s_word += codes[1].toBinaryString(26);
			return new Binary(s_word);
		}
	});
	private boolean hasFunction;
	private ArgumentParser parser;

	private ArgumentType(boolean hasFunction, ArgumentParser parser)
	{
		this.hasFunction = hasFunction;
		this.parser = parser;
	}

	public boolean hasFunction()
	{
		return hasFunction;
	}

	public Binary createWord(Binary... codes)
	{
		return parser.createWord(codes);
	}

	public Binary[] parseArguments(Binary code)
	{
		return parser.parseArguments(code);
	}
}
