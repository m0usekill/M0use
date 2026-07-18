package com.cluesim;

import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import javax.inject.Inject;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.util.ImageUtil;

/**
 * A fully offline clue casket simulator. This plugin does not read your
 * account's game state, does not subscribe to any live game events, and
 * works identically whether you're logged in or sitting at the RuneLite
 * title screen. "Opening a casket" here means running a weighted random
 * roll against a bundled reward table, purely for practice/curiosity
 * about drop odds - it has no connection to your actual clue scrolls.
 */
@PluginDescriptor(
	name = "Clue Casket Simulator",
	description = "Offline simulator - open fake caskets per tier and build a simulated collection log against real reward odds",
	tags = {"clue", "treasure trail", "simulator", "offline"}
)
public class CasketSimulatorPlugin extends Plugin
{
	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private ConfigManager configManager;

	@Inject
	private ItemManager itemManager;

	@Inject
	private ClientThread clientThread;

	private SimulatorPanel panel;
	private NavigationButton navButton;

	private static final String CONFIG_GROUP = "cluesim";

	private final CasketOpener opener = new CasketOpener();
	private final Map<ClueTier, List<RewardItem>> rewardTables = new EnumMap<>(ClueTier.class);
	private final Map<ClueTier, Set<Integer>> obtainedItems = new EnumMap<>(ClueTier.class);
	private final Map<ClueTier, Long> opensCount = new EnumMap<>(ClueTier.class);

	@Override
	protected void startUp()
	{
		for (ClueTier tier : ClueTier.values())
		{
			rewardTables.put(tier, RewardTableLoader.load(tier));
			obtainedItems.put(tier, loadObtained(tier));
			opensCount.put(tier, loadOpenCount(tier));
		}

		panel = new SimulatorPanel(this, itemManager, clientThread);
		panel.rebuild(ClueTier.EASY);

		BufferedImage icon = ImageUtil.loadImageResource(getClass(), "/icon.png");
		navButton = NavigationButton.builder()
			.tooltip("Clue Casket Simulator")
			.icon(icon)
			.priority(7)
			.panel(panel)
			.build();

		clientToolbar.addNavigation(navButton);
	}

	@Override
	protected void shutDown()
	{
		clientToolbar.removeNavigation(navButton);
	}

	/**
	 * Simulates opening `count` caskets of the given tier and returns the
	 * combined list of items received across all opens, updating obtained
	 * state and persisted counters as it goes.
	 */
	public List<RewardItem> openCaskets(ClueTier tier, int count)
	{
		List<RewardItem> table = rewardTables.get(tier);
		Set<Integer> obtained = obtainedItems.get(tier);
		List<RewardItem> allReceived = new java.util.ArrayList<>();

		for (int i = 0; i < count; i++)
		{
			CasketOpener.OpenResult result = opener.open(tier, table);
			allReceived.addAll(result.itemsReceived);
			for (RewardItem item : result.itemsReceived)
			{
				obtained.add(item.getItemId());
			}
		}

		opensCount.merge(tier, (long) count, Long::sum);
		saveObtained(tier);
		saveOpenCount(tier);

		return allReceived;
	}

	public void resetTier(ClueTier tier)
	{
		obtainedItems.get(tier).clear();
		opensCount.put(tier, 0L);
		saveObtained(tier);
		saveOpenCount(tier);
	}

	public List<RewardItem> getRewardTable(ClueTier tier)
	{
		return rewardTables.get(tier);
	}

	public Set<Integer> getObtained(ClueTier tier)
	{
		return obtainedItems.get(tier);
	}

	public long getOpenCount(ClueTier tier)
	{
		return opensCount.get(tier);
	}

	public double getCompletionPercent(ClueTier tier)
	{
		List<RewardItem> table = rewardTables.get(tier);
		if (table == null || table.isEmpty())
		{
			return 0;
		}
		return 100.0 * obtainedItems.get(tier).size() / table.size();
	}

	private Set<Integer> loadObtained(ClueTier tier)
	{
		Set<Integer> result = new HashSet<>();
		String saved = configManager.getConfiguration(CONFIG_GROUP, tier.getResourceKey() + "_obtained");
		if (saved != null && !saved.isEmpty())
		{
			for (String part : saved.split(","))
			{
				try
				{
					result.add(Integer.parseInt(part));
				}
				catch (NumberFormatException ignored)
				{
				}
			}
		}
		return result;
	}

	private void saveObtained(ClueTier tier)
	{
		String joined = obtainedItems.get(tier).stream()
			.map(String::valueOf)
			.collect(Collectors.joining(","));
		configManager.setConfiguration(CONFIG_GROUP, tier.getResourceKey() + "_obtained", joined);
	}

	private long loadOpenCount(ClueTier tier)
	{
		String saved = configManager.getConfiguration(CONFIG_GROUP, tier.getResourceKey() + "_opens");
		if (saved == null || saved.isEmpty())
		{
			return 0L;
		}
		try
		{
			return Long.parseLong(saved);
		}
		catch (NumberFormatException e)
		{
			return 0L;
		}
	}

	private void saveOpenCount(ClueTier tier)
	{
		configManager.setConfiguration(CONFIG_GROUP, tier.getResourceKey() + "_opens", String.valueOf(opensCount.get(tier)));
	}
}
