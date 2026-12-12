package com.salamaki.seedvaultkeeper;

import static com.salamaki.seedvaultkeeper.ItemMode.CONTRACT_ONLY;
import static com.salamaki.seedvaultkeeper.ItemMode.WITHDRAWABLE;
import static com.salamaki.seedvaultkeeper.LevelModes.modeFor;
import static com.salamaki.seedvaultkeeper.TrackedItem.*;
import static org.junit.Assert.assertEquals;

import java.util.EnumMap;
import java.util.Map;
import org.junit.Test;

public class LevelModesTest
{
	private static void assertModes(ItemMode expected, int level, TrackedItem... items)
	{
		for (TrackedItem item : items)
		{
			assertEquals(item + " at " + level, expected, modeFor(item, level));
		}
	}

	@Test
	public void fruitAt50()
	{
		assertModes(WITHDRAWABLE, 50, ORANGE, CURRY);
		assertModes(CONTRACT_ONLY, 50, APPLE, BANANA, PINEAPPLE, PAPAYA, PALM, DRAGONFRUIT);
	}

	@Test
	public void fruitAt51()
	{
		assertModes(WITHDRAWABLE, 51, CURRY, PINEAPPLE);
		assertModes(CONTRACT_ONLY, 51, ORANGE);
	}

	@Test
	public void fruitAt56And57()
	{
		assertModes(CONTRACT_ONLY, 56, PAPAYA);
		assertModes(WITHDRAWABLE, 57, PAPAYA);
		assertModes(WITHDRAWABLE, 56, CURRY);
		assertModes(WITHDRAWABLE, 57, CURRY);
	}

	@Test
	public void fruitAt67And68()
	{
		assertModes(WITHDRAWABLE, 67, CURRY);
		assertModes(CONTRACT_ONLY, 68, CURRY);
		assertModes(CONTRACT_ONLY, 67, PALM);
		assertModes(WITHDRAWABLE, 68, PALM);
	}

	@Test
	public void fruitAt80And81()
	{
		assertModes(CONTRACT_ONLY, 80, DRAGONFRUIT);
		assertModes(WITHDRAWABLE, 81, DRAGONFRUIT, PINEAPPLE, PAPAYA, PALM);
		assertModes(CONTRACT_ONLY, 81, CURRY, ORANGE, APPLE);
	}

	@Test
	public void lowHerbsStayInVault()
	{
		assertModes(CONTRACT_ONLY, 1, GUAM, MARRENTILL, TARROMIN, HARRALANDER);
		assertModes(CONTRACT_ONLY, 99, GUAM, MARRENTILL, TARROMIN, HARRALANDER);
	}

	@Test
	public void usefulHerbsGoToBank()
	{
		TrackedItem[] herbs = {RANARR, TOADFLAX, IRIT, AVANTOE, KWUARM, SNAPDRAGON, CADANTINE, LANTADYME, DWARF_WEED, TORSTOL};
		assertModes(WITHDRAWABLE, 45, herbs);
		assertModes(WITHDRAWABLE, 99, herbs);
	}

	@Test
	public void teakSwitchesAt55()
	{
		assertModes(WITHDRAWABLE, 54, TEAK);
		assertModes(CONTRACT_ONLY, 55, TEAK);
		assertModes(WITHDRAWABLE, 99, MAHOGANY, CALQUAT);
		assertModes(CONTRACT_ONLY, 99, CELASTRUS, REDWOOD);
	}

	@Test
	public void secondariesGoToBank()
	{
		assertModes(WITHDRAWABLE, 99, SNAPE_GRASS, LIMPWURT, WHITEBERRY, POTATO_CACTUS);
	}

	@Test
	public void othersStayInVault()
	{
		assertModes(CONTRACT_ONLY, 99, JANGERBERRY, CACTUS, MAGIC, WATERMELON, WHITE_LILY);
	}

	private static Map<TrackedItem, ItemSetting> sampleSettings()
	{
		Map<TrackedItem, ItemSetting> settings = new EnumMap<>(TrackedItem.class);
		settings.put(APPLE, new ItemSetting(WITHDRAWABLE, 7));
		settings.put(PALM, new ItemSetting(CONTRACT_ONLY, 0));
		return settings;
	}

	@Test
	public void applyKeepsKeepAmounts()
	{
		Map<TrackedItem, ItemSetting> result = LevelModes.apply(sampleSettings(), 99);
		assertEquals(new ItemSetting(CONTRACT_ONLY, 7), result.get(APPLE));
		assertEquals(new ItemSetting(WITHDRAWABLE, 0), result.get(PALM));
		assertEquals(TrackedItem.values().length, result.size());
	}

	@Test
	public void applyDoesNotChangeInput()
	{
		Map<TrackedItem, ItemSetting> settings = sampleSettings();
		LevelModes.apply(settings, 99);
		assertEquals(new ItemSetting(WITHDRAWABLE, 7), settings.get(APPLE));
	}

	@Test
	public void unknownLevelKeepsTextModes()
	{
		Map<TrackedItem, ItemSetting> settings = sampleSettings();
		assertEquals(settings, LevelModes.apply(settings, 0));
	}
}
