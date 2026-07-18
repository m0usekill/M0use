package com.cluesim;

public class RewardItem
{
	private final int itemId;
	private final String name;
	private final long weight;
	private final boolean unique;

	public RewardItem(int itemId, String name, long weight, boolean unique)
	{
		this.itemId = itemId;
		this.name = name;
		this.weight = weight;
		this.unique = unique;
	}

	public int getItemId()
	{
		return itemId;
	}

	public String getName()
	{
		return name;
	}

	public long getWeight()
	{
		return weight;
	}

	public boolean isUnique()
	{
		return unique;
	}
}
