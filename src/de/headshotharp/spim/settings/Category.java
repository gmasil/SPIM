package de.headshotharp.spim.settings;

import java.util.ArrayList;

public class Category extends Set
{
	private ArrayList<Category> cats;
	private ArrayList<Setting<?>> sets;

	public Category(String name, String desc)
	{
		super(name, desc);
		cats = new ArrayList<Category>();
		sets = new ArrayList<Setting<?>>();
	}

	public Category getCategory(String s)
	{
		for (Category cat : cats)
		{
			if (cat.getName().equalsIgnoreCase(s)) return cat;
		}
		return null;
	}

	@Override
	public Set getSet(String s)
	{
		Category c = getCategory(s);
		if (c != null) return c;
		Setting<?> set = getSetting(s);
		if (s != null) return set;
		return null;
	}

	public Setting<?> getSetting(String s)
	{
		for (Setting<?> set : sets)
		{
			if (set.getName().equalsIgnoreCase(s)) return set;
		}
		return null;
	}

	public ArrayList<Category> getCategorys()
	{
		return cats;
	}

	public ArrayList<Setting<?>> getSettings()
	{
		return sets;
	}
}
