package com.cluesim;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;

public class SimulatorPanel extends PluginPanel
{
	private final CasketSimulatorPlugin plugin;
	private final ItemManager itemManager;
	private final ClientThread clientThread;

	private final JComboBox<ClueTier> tierSelector = new JComboBox<>(ClueTier.values());
	private final JLabel statsLabel = new JLabel();
	private final JTextArea logArea = new JTextArea(6, 20);
	private final JPanel grid = new JPanel();

	public SimulatorPanel(CasketSimulatorPlugin plugin, ItemManager itemManager, ClientThread clientThread)
	{
		this.plugin = plugin;
		this.itemManager = itemManager;
		this.clientThread = clientThread;

		setLayout(new BorderLayout(0, 8));

		tierSelector.addActionListener(e -> rebuild((ClueTier) tierSelector.getSelectedItem()));

		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
		JButton openOne = new JButton("Open x1");
		JButton openHundred = new JButton("Open x100");
		JButton reset = new JButton("Reset tier");

		openOne.addActionListener(e -> doOpen(1));
		openHundred.addActionListener(e -> doOpen(100));
		reset.addActionListener(e ->
		{
			plugin.resetTier((ClueTier) tierSelector.getSelectedItem());
			rebuild((ClueTier) tierSelector.getSelectedItem());
			logArea.setText("");
		});

		buttons.add(openOne);
		buttons.add(openHundred);
		buttons.add(reset);

		JPanel top = new JPanel(new BorderLayout(0, 4));
		top.add(tierSelector, BorderLayout.NORTH);
		top.add(buttons, BorderLayout.CENTER);
		top.add(statsLabel, BorderLayout.SOUTH);
		add(top, BorderLayout.NORTH);

		logArea.setEditable(false);
		logArea.setLineWrap(true);
		JScrollPane logScroll = new JScrollPane(logArea);
		logScroll.setPreferredSize(new java.awt.Dimension(0, 100));

		grid.setLayout(new GridLayout(0, 4, 4, 4));

		JPanel center = new JPanel(new BorderLayout(0, 4));
		center.add(logScroll, BorderLayout.NORTH);
		center.add(grid, BorderLayout.CENTER);
		add(center, BorderLayout.CENTER);
	}

	private void doOpen(int count)
	{
		ClueTier tier = (ClueTier) tierSelector.getSelectedItem();
		List<RewardItem> received = plugin.openCaskets(tier, count);

		StringBuilder sb = new StringBuilder();
		if (count == 1)
		{
			if (received.isEmpty())
			{
				sb.append("Nothing this open.\n");
			}
			for (RewardItem item : received)
			{
				sb.append(item.getName()).append("\n");
			}
		}
		else
		{
			sb.append("Opened ").append(count).append(" caskets, ")
				.append(received.size()).append(" total item rolls.\n");
		}

		logArea.append(sb.toString());
		logArea.setCaretPosition(logArea.getDocument().getLength());

		rebuild(tier);
	}

	public void rebuild(ClueTier tier)
	{
		tierSelector.setSelectedItem(tier);
		statsLabel.setText(String.format("<html>%.1f%% collected &middot; %d opens</html>",
			plugin.getCompletionPercent(tier), plugin.getOpenCount(tier)));

		grid.removeAll();

		List<RewardItem> table = plugin.getRewardTable(tier);
		var obtained = plugin.getObtained(tier);

		for (RewardItem reward : table)
		{
			JLabel iconLabel = new JLabel();
			iconLabel.setToolTipText(reward.getName());
			iconLabel.setBorder(BorderFactory.createLineBorder(ColorScheme.MEDIUM_GRAY_COLOR));
			iconLabel.setHorizontalAlignment(JLabel.CENTER);

			boolean has = obtained.contains(reward.getItemId());
			if (!has)
			{
				iconLabel.setText("?");
			}

			clientThread.invokeLater(() ->
			{
				BufferedImage img = itemManager.getImage(reward.getItemId());
				SwingUtilities.invokeLater(() ->
				{
					if (img != null)
					{
						iconLabel.setIcon(new javax.swing.ImageIcon(has ? img : toGrayscale(img)));
						iconLabel.setText(null);
					}
				});
			});

			grid.add(iconLabel);
		}

		grid.revalidate();
		grid.repaint();
	}

	private static BufferedImage toGrayscale(BufferedImage src)
	{
		BufferedImage gray = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
		for (int x = 0; x < src.getWidth(); x++)
		{
			for (int y = 0; y < src.getHeight(); y++)
			{
				int argb = src.getRGB(x, y);
				int alpha = (argb >> 24) & 0xff;
				int r = (argb >> 16) & 0xff;
				int g = (argb >> 8) & 0xff;
				int b = argb & 0xff;
				int avg = (r + g + b) / 3;
				Color c = new Color(avg, avg, avg, alpha);
				gray.setRGB(x, y, c.getRGB());
			}
		}
		return gray;
	}
}
