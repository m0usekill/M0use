package com.cluesim;

/**
 * Roll counts here are placeholders to get the simulator working end to
 * end - I don't trust my own recall of the exact per-tier roll counts
 * enough to bake them in as fact. Verify and correct against the wiki's
 * "Reward casket" section on each tier's clue scroll page before treating
 * simulator output as representative.
 */
public enum ClueTier
{
	EASY("easy", 1),
	MEDIUM("medium", 2),
	HARD("hard", 2),
	ELITE("elite", 3),
	MASTER("master", 3);

	private final String resourceKey;
	private final int mainTableRolls;

	ClueTier(String resourceKey, int mainTableRolls)
	{
		this.resourceKey = resourceKey;
		this.mainTableRolls = mainTableRolls;
	}

	public String getResourceKey()
	{
		return resourceKey;
	}

	public int getMainTableRolls()
	{
		return mainTableRolls;
	}
}
