package de.headshotharp.spim.gui.general;

import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class JGridView extends JTable
{
	private static final long serialVersionUID = 1L;
	private DefaultTableModel model;

	public JGridView(Object... columns)
	{
		super(new DefaultTableModel(columns, 0)
		{
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column)
			{
				return false;
			}
		});
		getTableHeader().setReorderingAllowed(false);
		model = (DefaultTableModel) getModel();
	}

	public int getColumnCount()
	{
		return model.getColumnCount();
	}

	public String[] getColumns()
	{
		String[] columns = new String[model.getColumnCount()];
		for (int i = 0; i < model.getColumnCount(); i++)
		{
			columns[i] = model.getColumnName(i);
		}
		return columns;
	}

	public void addRow(String... row)
	{
		model.addRow(row);
	}

	public void removeRow(int row)
	{
		model.removeRow(row);
	}

	public String get(int row, int column)
	{
		return (String) model.getValueAt(row, column);
	}

	public void set(int row, int column, String s)
	{
		model.setValueAt(s, row, column);
	}
}
