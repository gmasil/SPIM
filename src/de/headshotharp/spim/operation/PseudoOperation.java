package de.headshotharp.spim.operation;

public class PseudoOperation extends Operation implements PseudoOperationConverter
{
	MipsOperation operation;
	PseudoOperationConverter converter;

	public PseudoOperation(String name, MipsOperation operation, PseudoOperationConverter converter, String desc)
	{
		super(name, desc);
		this.operation = operation;
		this.converter = converter;
	}

	@Override
	public String convertPseudoOperation(String code)
	{
		return converter.convertPseudoOperation(code);
	}
}
