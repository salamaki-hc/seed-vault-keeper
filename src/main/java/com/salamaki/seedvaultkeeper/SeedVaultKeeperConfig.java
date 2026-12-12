package com.salamaki.seedvaultkeeper;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(SeedVaultKeeperConfig.GROUP)
public interface SeedVaultKeeperConfig extends Config
{
	String GROUP = "seedvaultkeeper";
	String KEEP_AMOUNTS = "keepAmounts";
	String SHOW_SIDEBAR_BUTTON = "showSidebarButton";
	String CONTRACT_EASY = "contractEasy";
	String CONTRACT_MEDIUM = "contractMedium";
	String CONTRACT_HARD = "contractHard";
	String LEVEL_MODES = "levelModes";

	@ConfigItem(
		position = 0,
		keyName = KEEP_AMOUNTS,
		name = "Keep amounts",
		description = "Edited from the side panel. One line per item: name = keep, or name = contract keep",
		hidden = true
	)
	default String keepAmounts()
	{
		return KeepSettings.defaultText();
	}

	@ConfigItem(
		position = 1,
		keyName = "showSpareBadges",
		name = "Show spare badges",
		description = "Show a green +N on vault slots with spare seeds that can go to the bank"
	)
	default boolean showSpareBadges()
	{
		return true;
	}

	@ConfigItem(
		position = 2,
		keyName = "showMissingBadges",
		name = "Show missing badges",
		description = "Show a red -N on vault slots with fewer seeds than the keep amount"
	)
	default boolean showMissingBadges()
	{
		return true;
	}

	@ConfigItem(
		position = 3,
		keyName = "showBelowKeepBox",
		name = "Show below-keep list",
		description = "List every item below its keep amount while the seed vault is open"
	)
	default boolean showBelowKeepBox()
	{
		return true;
	}

	@ConfigItem(
		position = 4,
		keyName = SHOW_SIDEBAR_BUTTON,
		name = "Show sidebar button",
		description = "Show the side panel button for editing keep amounts and modes"
	)
	default boolean showSidebarButton()
	{
		return true;
	}

	@ConfigItem(
		position = 10,
		keyName = CONTRACT_EASY,
		name = "Easy contracts",
		description = "Set from the side panel: keep a reserve for easy contracts",
		hidden = true
	)
	default boolean contractEasy()
	{
		return true;
	}

	@ConfigItem(
		position = 11,
		keyName = CONTRACT_MEDIUM,
		name = "Medium contracts",
		description = "Set from the side panel: keep a reserve for medium contracts",
		hidden = true
	)
	default boolean contractMedium()
	{
		return true;
	}

	@ConfigItem(
		position = 12,
		keyName = CONTRACT_HARD,
		name = "Hard contracts",
		description = "Set from the side panel: keep a reserve for hard contracts",
		hidden = true
	)
	default boolean contractHard()
	{
		return true;
	}

	@ConfigItem(
		position = 13,
		keyName = LEVEL_MODES,
		name = "Pick modes by level",
		description = "Set from the side panel: choose Vault or To bank from your Farming level",
		hidden = true
	)
	default boolean levelModes()
	{
		return false;
	}
}
