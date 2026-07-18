package com.cluesim;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Pure simulation logic, no game state involved anywhere in this class.
 *
 * Mechanic implemented (simplified, verify against wiki before trusting):
 *  - Each casket makes ClueTier.getMainTableRolls() independent weighted
 *    rolls against the non-unique reward pool (weighted random pick,
 *    duplicates allowed within one casket - this matches how most reward
 *    tables in the game actually work).
 *  - Separately, each unique-flagged item gets its own independent
 *    1-in-weight chance to drop per casket open, on top of the main
 *    table rolls (treating "weight" for unique items as a straight
 *    denominator, e.g. weight=5000 means 1/5000 per casket).
 *
 * This is a reasonable approximation of how OSRS reward tables generally
 * behave, but I'm not asserting it's an exact match to clue scroll
 * mechanics specifically - the wiki reward pages document the real rules
 * per tier if you want to correct this.
 */
public class CasketOpener
{
	private final Random random = new Random();

	public static class OpenResult
	{
		public final List<RewardItem> itemsReceived = new ArrayList<>();
	}

	public OpenResult open(ClueTier tier, List<RewardItem> table)
	{
		OpenResult result = new OpenResult();

		List<RewardItem> mainTable = new ArrayList<>();
		List<RewardItem> uniques = new ArrayList<>();
		for (RewardItem item : table)
		{
			if (item.isUnique())
			{
				uniques.add(item);
			}
			else
			{
				mainTable.add(item);
			}
		}

		long totalWeight = mainTable.stream().mapToLong(RewardItem::getWeight).sum();

		if (totalWeight > 0)
		{
			for (int i = 0; i < tier.getMainTableRolls(); i++)
			{
				long roll = (long) (random.nextDouble() * totalWeight);
				long cumulative = 0;
				for (RewardItem item : mainTable)
				{
					cumulative += item.getWeight();
					if (roll < cumulative)
					{
						result.itemsReceived.add(item);
						break;
					}
				}
			}
		}

		for (RewardItem unique : uniques)
		{
			if (unique.getWeight() <= 0)
			{
				continue;
			}
			if (random.nextDouble() < 1.0 / unique.getWeight())
			{
				result.itemsReceived.add(unique);
			}
		}

		return result;
	}
}
