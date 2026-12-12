package com.salamaki.seedvaultkeeper;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import net.runelite.api.Constants;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.util.ImageUtil;
import net.runelite.client.util.SwingUtil;

/** Sidebar panel: one row per tracked item with its keep amount, mode and current result. */
class SeedVaultKeeperPanel extends PluginPanel
{
	private static final Color GREEN = new Color(0, 200, 83);
	private static final Color RED = new Color(239, 83, 80);
	private static final Color MUTED = ColorScheme.LIGHT_GRAY_COLOR.darker();
	private static final String TO_BANK = "To bank";
	private static final String VAULT_ONLY = "Vault";
	private static final ImageIcon RESET_ICON;
	private static final ImageIcon RESET_HOVER_ICON;

	static
	{
		BufferedImage reset = ImageUtil.loadImageResource(SeedVaultKeeperPanel.class, "reset.png");
		RESET_ICON = new ImageIcon(ImageUtil.fillImage(reset, ColorScheme.LIGHT_GRAY_COLOR));
		RESET_HOVER_ICON = new ImageIcon(ImageUtil.fillImage(reset, Color.WHITE));
	}

	private final SeedVaultKeeperPlugin plugin;
	private final ItemManager itemManager;

	private final JLabel seenLabel = small(MUTED);
	private final JLabel takeLabel = small(GREEN);
	private final JLabel belowLabel = small(RED);
	private final Map<TrackedItem, Row> rows = new EnumMap<>(TrackedItem.class);
	private final Map<ContractTier, JCheckBox> tierBoxes = new EnumMap<>(ContractTier.class);
	private final JCheckBox levelModesBox = new JCheckBox("Pick modes by Farming level");

	/** True while modes come from the Farming level, so the mode buttons are locked. */
	private boolean levelModes;

	/** True while update() sets values, so the edit listeners ignore those changes. */
	private boolean updating;

	@Inject
	SeedVaultKeeperPanel(SeedVaultKeeperPlugin plugin, ItemManager itemManager)
	{
		this.plugin = plugin;
		this.itemManager = itemManager;
		this.levelModes = plugin.levelModes();

		getScrollPane().getVerticalScrollBar().setUnitIncrement(16);
		setLayout(new BorderLayout());
		setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel content = verticalPanel();
		content.add(left(header()));
		content.add(Box.createVerticalStrut(8));

		for (ItemGroup group : ItemGroup.values())
		{
			JPanel body = verticalPanel();
			int count = 0;
			for (TrackedItem item : TrackedItem.values())
			{
				if (ItemGroup.of(item) == group)
				{
					Row row = new Row(item);
					rows.put(item, row);
					body.add(left(row));
					body.add(Box.createVerticalStrut(2));
					count++;
				}
			}
			content.add(left(groupHeader(group, count, body)));
			content.add(Box.createVerticalStrut(2));
			content.add(left(body));
			content.add(Box.createVerticalStrut(6));
		}

		JButton reset = new JButton("Reset to defaults");
		reset.setFont(FontManager.getRunescapeSmallFont());
		reset.setFocusPainted(false);
		reset.addActionListener(e ->
		{
			int answer = JOptionPane.showConfirmDialog(this,
				"Reset every keep amount and mode to the defaults?", "Reset to defaults",
				JOptionPane.YES_NO_OPTION);
			if (answer == JOptionPane.YES_OPTION)
			{
				plugin.resetSettings();
			}
		});
		JPanel resetRow = new JPanel(new BorderLayout());
		resetRow.setBackground(ColorScheme.DARK_GRAY_COLOR);
		resetRow.add(reset, BorderLayout.CENTER);
		content.add(left(resetRow));

		add(content, BorderLayout.NORTH);
		update(WithdrawalPlan.EMPTY, Collections.emptyMap(), 0);
	}

	/** Refreshes every row. Must be called on the Swing thread. */
	void update(WithdrawalPlan plan, Map<Integer, Integer> vault, long vaultSeenAt)
	{
		boolean seen = vaultSeenAt > 0;
		seenLabel.setText(seen
			? "Vault as of " + new SimpleDateFormat("d MMM, HH:mm").format(new Date(vaultSeenAt))
			: "Open the seed vault once to see counts");

		int toTake = 0;
		for (WithdrawalPlan.ItemStatus status : plan.getStatusByItem().values())
		{
			if (status.getWithdraw() > 0)
			{
				toTake++;
			}
		}
		takeLabel.setText(seen ? toTake + " to take out" : "");
		belowLabel.setText(seen ? plan.getShortfalls().size() + " below keep" : "");

		Set<ContractTier> ticked = plugin.tickedTiers();
		updating = true;
		try
		{
			for (Map.Entry<TrackedItem, Row> entry : rows.entrySet())
			{
				entry.getValue().tierPips.showTicked(ticked);
				WithdrawalPlan.ItemStatus status = plan.getStatusByItem().get(entry.getKey());
				if (status != null)
				{
					entry.getValue().show(status, vault, seen, entry.getKey().defaultKeep(ticked));
				}
			}
		}
		finally
		{
			updating = false;
		}
		revalidate();
		repaint();
	}

	private JPanel header()
	{
		JPanel panel = new JPanel(new GridLayout(0, 1, 0, 2));
		panel.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		panel.setBorder(new EmptyBorder(8, 8, 8, 8));

		JLabel title = new JLabel("Seed Vault Keeper");
		title.setFont(FontManager.getRunescapeBoldFont());
		title.setForeground(Color.WHITE);

		JPanel counts = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		counts.setOpaque(false);
		counts.add(takeLabel);
		counts.add(Box.createHorizontalStrut(10));
		counts.add(belowLabel);

		JLabel tiersLabel = small(ColorScheme.LIGHT_GRAY_COLOR);
		tiersLabel.setText("Contracts I do:");
		JPanel tiers = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		tiers.setOpaque(false);
		Set<ContractTier> ticked = plugin.tickedTiers();
		for (ContractTier tier : ContractTier.values())
		{
			JCheckBox box = new JCheckBox(tierName(tier), ticked.contains(tier));
			box.setFont(FontManager.getRunescapeSmallFont());
			box.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
			box.setOpaque(false);
			box.setFocusPainted(false);
			// ActionListener fires for clicks only, so undoing a refused change with setSelected stays quiet.
			box.addActionListener(e -> confirmTierChange(box));
			tierBoxes.put(tier, box);
			tiers.add(box);
		}

		panel.add(title);
		panel.add(seenLabel);
		panel.add(counts);
		levelModesBox.setSelected(levelModes);
		levelModesBox.setFont(FontManager.getRunescapeSmallFont());
		levelModesBox.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		levelModesBox.setOpaque(false);
		levelModesBox.setFocusPainted(false);
		levelModesBox.setToolTipText("Vault or To bank is chosen from your Farming level and updates when you level up. Keep amounts stay yours.");
		levelModesBox.addActionListener(e -> plugin.setLevelModes(levelModesBox.isSelected()));

		panel.add(tiersLabel);
		panel.add(tiers);
		panel.add(levelModesBox);
		return panel;
	}

	/** Shows the saved tiers in the checkboxes. Must be called on the Swing thread; setSelected opens no dialog. */
	void showTiers(Set<ContractTier> ticked)
	{
		for (Map.Entry<ContractTier, JCheckBox> entry : tierBoxes.entrySet())
		{
			entry.getValue().setSelected(ticked.contains(entry.getKey()));
		}
		for (Row row : rows.values())
		{
			row.tierPips.showTicked(ticked);
		}
	}

	/** Shows whether modes are picked from the Farming level. Must be called on the Swing thread. */
	void showLevelModes(boolean on)
	{
		levelModes = on;
		levelModesBox.setSelected(on);
		for (Row row : rows.values())
		{
			if (row.shownMode != null)
			{
				row.paintMode(row.shownMode);
			}
		}
	}

	private void confirmTierChange(JCheckBox changed)
	{
		int answer = JOptionPane.showConfirmDialog(this,
			"This sets every keep amount and mode from the tiers you do, and replaces any changes you made by hand.",
			"Change contract tiers", JOptionPane.YES_NO_OPTION);
		if (answer != JOptionPane.YES_OPTION)
		{
			changed.setSelected(!changed.isSelected());
			return;
		}
		Set<ContractTier> ticked = EnumSet.noneOf(ContractTier.class);
		for (Map.Entry<ContractTier, JCheckBox> entry : tierBoxes.entrySet())
		{
			if (entry.getValue().isSelected())
			{
				ticked.add(entry.getKey());
			}
		}
		plugin.setTickedTiers(ticked);
	}

	private static String tierName(ContractTier tier)
	{
		switch (tier)
		{
			case EASY:
				return "Easy";
			case MEDIUM:
				return "Medium";
			default:
				return "Hard";
		}
	}

	private JComponent groupHeader(ItemGroup group, int count, JPanel body)
	{
		JPanel bar = new JPanel(new BorderLayout());
		bar.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		bar.setBorder(new EmptyBorder(5, 8, 5, 8));
		bar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

		JLabel name = new JLabel(arrow(true) + group.getDisplayName());
		name.setFont(FontManager.getRunescapeBoldFont());
		name.setForeground(ColorScheme.BRAND_ORANGE);
		JLabel size = small(MUTED);
		size.setText(Integer.toString(count));

		bar.add(name, BorderLayout.WEST);
		bar.add(size, BorderLayout.EAST);
		bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, bar.getPreferredSize().height));
		bar.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseClicked(MouseEvent e)
			{
				body.setVisible(!body.isVisible());
				name.setText(arrow(body.isVisible()) + group.getDisplayName());
				revalidate();
			}

			@Override
			public void mouseEntered(MouseEvent e)
			{
				bar.setBackground(ColorScheme.DARKER_GRAY_HOVER_COLOR);
			}

			@Override
			public void mouseExited(MouseEvent e)
			{
				bar.setBackground(ColorScheme.DARKER_GRAY_COLOR);
			}
		});
		return bar;
	}

	private static String arrow(boolean open)
	{
		return open ? "▾  " : "▸  ";
	}

	private static JPanel verticalPanel()
	{
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setBackground(ColorScheme.DARK_GRAY_COLOR);
		return panel;
	}

	private static JLabel small(Color color)
	{
		JLabel label = new JLabel();
		label.setFont(FontManager.getRunescapeSmallFont());
		label.setForeground(color);
		return label;
	}

	private static <T extends JComponent> T left(T component)
	{
		component.setAlignmentX(LEFT_ALIGNMENT);
		return component;
	}

	private class Row extends JPanel
	{
		private final TrackedItem item;
		private final JLabel icon = new JLabel();
		private final JLabel vaultCount = small(MUTED);
		private final JLabel result = small(Color.WHITE);
		private final JTextField keep = new JTextField(4);
		private final JButton mode = new JButton();
		private final JButton resetKeep = new JButton(RESET_ICON);
		private final TierPips tierPips;
		private ItemMode shownMode;
		private int shownKeep = -1;
		private int iconId = -1;

		Row(TrackedItem item)
		{
			this.item = item;
			this.tierPips = new TierPips(item.getTiers());
			setLayout(new BorderLayout(6, 0));
			setBackground(ColorScheme.DARKER_GRAY_COLOR);
			setBorder(new EmptyBorder(4, 6, 4, 6));

			icon.setPreferredSize(new Dimension(Constants.ITEM_SPRITE_WIDTH, Constants.ITEM_SPRITE_HEIGHT));
			icon.setHorizontalAlignment(SwingConstants.CENTER);

			JLabel name = new JLabel(item.getDisplayName());
			name.setFont(FontManager.getRunescapeSmallFont());
			name.setForeground(Color.WHITE);

			JPanel nameLine = new JPanel(new BorderLayout(4, 0));
			nameLine.setOpaque(false);
			nameLine.add(name, BorderLayout.CENTER);
			nameLine.add(result, BorderLayout.EAST);

			keep.setFont(FontManager.getRunescapeSmallFont());
			keep.setHorizontalAlignment(SwingConstants.CENTER);
			keep.setBackground(ColorScheme.DARK_GRAY_COLOR);
			keep.setForeground(Color.WHITE);
			keep.setCaretColor(Color.WHITE);
			keep.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(ColorScheme.MEDIUM_GRAY_COLOR), new EmptyBorder(1, 2, 1, 2)));
			keep.setPreferredSize(new Dimension(36, 18));
			keep.setToolTipText("How many to keep in the vault for contracts. Press Enter to save.");
			keep.addActionListener(e -> commitKeep());
			keep.addFocusListener(new FocusAdapter()
			{
				@Override
				public void focusLost(FocusEvent e)
				{
					commitKeep();
				}
			});

			mode.setFont(FontManager.getRunescapeSmallFont());
			mode.setPreferredSize(new Dimension(62, 18));
			mode.setFocusPainted(false);
			SwingUtil.removeButtonDecorations(mode);
			mode.setOpaque(true);
			mode.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			mode.addActionListener(e -> toggleMode());

			// Same height as the keep field, so showing the button never changes the row's height.
			resetKeep.setPreferredSize(new Dimension(16, 18));
			resetKeep.setRolloverIcon(RESET_HOVER_ICON);
			resetKeep.setFocusPainted(false);
			SwingUtil.removeButtonDecorations(resetKeep);
			resetKeep.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			resetKeep.setVisible(false);
			resetKeep.addActionListener(e ->
			{
				if (!updating)
				{
					plugin.resetKeep(item);
				}
			});

			JLabel keepLabel = small(MUTED);
			keepLabel.setText("keep");

			JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
			controls.setOpaque(false);
			controls.add(resetKeep);
			controls.add(keepLabel);
			controls.add(keep);
			controls.add(mode);

			JPanel info = new JPanel(new GridLayout(2, 1, 0, 2));
			info.setOpaque(false);
			info.add(nameLine);
			info.add(vaultCount);

			// The icon column runs the full height of the row, so the pips sit in the space under the icon.
			JPanel iconColumn = new JPanel();
			iconColumn.setLayout(new BoxLayout(iconColumn, BoxLayout.Y_AXIS));
			iconColumn.setOpaque(false);
			icon.setAlignmentX(CENTER_ALIGNMENT);
			icon.setMaximumSize(icon.getPreferredSize());
			tierPips.setAlignmentX(CENTER_ALIGNMENT);
			iconColumn.add(icon);
			iconColumn.add(Box.createVerticalStrut(2));
			iconColumn.add(tierPips);

			JPanel right = new JPanel(new BorderLayout(0, 2));
			right.setOpaque(false);
			right.add(info, BorderLayout.CENTER);
			right.add(controls, BorderLayout.SOUTH);

			add(iconColumn, BorderLayout.WEST);
			add(right, BorderLayout.CENTER);
		}

		@Override
		public Dimension getMaximumSize()
		{
			// Worked out live: a fixed maximum taken when the row was built goes stale if a control's size changes.
			return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
		}

		private void commitKeep()
		{
			if (updating)
			{
				return;
			}
			String text = keep.getText().trim();
			if (!text.matches("\\d{1,5}"))
			{
				keep.setText(Integer.toString(shownKeep));
				return;
			}
			int value = Integer.parseInt(text);
			if (value != shownKeep)
			{
				shownKeep = value;
				plugin.updateKeep(item, value);
			}
		}

		private void toggleMode()
		{
			if (updating || shownMode == null || levelModes)
			{
				return;
			}
			ItemMode next = shownMode == ItemMode.CONTRACT_ONLY ? ItemMode.WITHDRAWABLE : ItemMode.CONTRACT_ONLY;
			paintMode(next);
			plugin.updateSetting(item, new ItemSetting(next, shownKeep));
		}

		private void paintMode(ItemMode value)
		{
			shownMode = value;
			boolean contracts = value == ItemMode.CONTRACT_ONLY;
			mode.setText(contracts ? VAULT_ONLY : TO_BANK);
			mode.setBackground(ColorScheme.DARK_GRAY_COLOR);
			mode.setEnabled(!levelModes);
			mode.setCursor(Cursor.getPredefinedCursor(levelModes ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
			if (levelModes)
			{
				mode.setForeground(MUTED);
				mode.setToolTipText("Picked from your Farming level. Turn off \"Pick modes by Farming level\" to choose it yourself.");
				return;
			}
			mode.setForeground(contracts ? ColorScheme.BRAND_ORANGE : GREEN);
			mode.setToolTipText(contracts
				? "Stays in the vault for Farming Guild contracts: never offered to the bank. Click to send spares to the bank."
				: "Spares above the keep amount go to the bank. Click to keep this item for contracts only.");
		}

		void show(WithdrawalPlan.ItemStatus status, Map<Integer, Integer> vault, boolean seen, int defaultKeep)
		{
			int wantedIcon = item.getSaplingId() != -1 && vault.getOrDefault(item.getSaplingId(), 0) > 0
				? item.getSaplingId() : item.getSeedId();
			if (wantedIcon != iconId)
			{
				iconId = wantedIcon;
				itemManager.getImage(wantedIcon).addTo(icon);
			}

			vaultCount.setText(seen ? status.getHave() + " in vault" : "Not seen yet");
			if (!seen)
			{
				result.setText("");
			}
			else if (status.isBelowKeep())
			{
				result.setText("-" + (status.getKeep() - status.getHave()));
				result.setForeground(RED);
			}
			else if (status.getWithdraw() > 0)
			{
				result.setText("+" + status.getWithdraw());
				result.setForeground(GREEN);
			}
			else if (status.getMode() == ItemMode.WITHDRAWABLE && status.getHave() > status.getKeep())
			{
				result.setText("lvl " + item.getPlantLevel());
				result.setForeground(MUTED);
			}
			else
			{
				result.setText("");
			}

			if (!keep.hasFocus() && status.getKeep() != shownKeep)
			{
				shownKeep = status.getKeep();
				keep.setText(Integer.toString(shownKeep));
			}
			if (status.getMode() != shownMode)
			{
				paintMode(status.getMode());
			}

			boolean edited = status.getKeep() != defaultKeep;
			if (edited)
			{
				resetKeep.setToolTipText("Reset the keep amount to " + defaultKeep + ", the default for the contracts you do.");
			}
			resetKeep.setVisible(edited);
		}
	}
}
