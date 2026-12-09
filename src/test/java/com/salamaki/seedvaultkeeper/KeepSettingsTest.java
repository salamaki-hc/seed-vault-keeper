package com.salamaki.seedvaultkeeper;

import static com.salamaki.seedvaultkeeper.ContractTier.HARD;
import static com.salamaki.seedvaultkeeper.ContractTier.MEDIUM;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import org.junit.Test;

public class KeepSettingsTest
{
	@Test
	public void defaultTextRoundTripsToDefaults()
	{
		Map<TrackedItem, ItemSetting> s = KeepSettings.parse(KeepSettings.defaultText());
		for (TrackedItem i : TrackedItem.values())
		{
			assertEquals(i.name(), new ItemSetting(i.getDefaultMode(), i.defaultKeep()), s.get(i));
		}
	}

	@Test
	public void defaultTextLines()
	{
		List<String> lines = Arrays.asList(KeepSettings.defaultText().split("\n"));
		assertEquals(54, lines.size());
		assertTrue(lines.contains("Calquat = 0"));
		assertTrue(lines.contains("Guam seed = 10"));
		assertTrue(lines.contains("Oak = contract 10"));
		assertEquals("Calquat = 0", lines.get(0));
	}

	@Test
	public void editsApplyAndMissingItemsKeepDefaults()
	{
		Map<TrackedItem, ItemSetting> s = KeepSettings.parse("guam SEED=12\nOak = 3");
		assertEquals(new ItemSetting(ItemMode.WITHDRAWABLE, 12), s.get(TrackedItem.GUAM));
		assertEquals(new ItemSetting(ItemMode.WITHDRAWABLE, 3), s.get(TrackedItem.OAK));
		assertEquals(new ItemSetting(ItemMode.WITHDRAWABLE, 10), s.get(TrackedItem.MARRENTILL));
		assertEquals(54, s.size());
	}

	@Test
	public void contractKeywordIsCaseInsensitive()
	{
		assertEquals(new ItemSetting(ItemMode.CONTRACT_ONLY, 4), KeepSettings.parse("Guam seed = CONTRACT 4").get(TrackedItem.GUAM));
	}

	@Test
	public void badLinesAreSkipped()
	{
		Map<TrackedItem, ItemSetting> s = KeepSettings.parse(
			"# note\n\nGuam seed = -3\nMarrentill seed = lots\nBarley seed = 5\nnonsense\nTarromin seed = contract\n");
		assertEquals(10, s.get(TrackedItem.GUAM).getKeep());
		assertEquals(10, s.get(TrackedItem.MARRENTILL).getKeep());
		assertEquals(new ItemSetting(ItemMode.WITHDRAWABLE, 10), s.get(TrackedItem.TARROMIN));
	}

	@Test
	public void lastDuplicateWins()
	{
		assertEquals(7, KeepSettings.parse("Guam seed = 5\nGuam seed = 7").get(TrackedItem.GUAM).getKeep());
	}

	@Test
	public void windowsLineEndingsWork()
	{
		assertEquals(12, KeepSettings.parse("Guam seed = 12\r\nOak = 3\r\n").get(TrackedItem.GUAM).getKeep());
	}

	@Test
	public void nullOrEmptyTextGivesDefaults()
	{
		assertEquals(10, KeepSettings.parse(null).get(TrackedItem.GUAM).getKeep());
		assertEquals(10, KeepSettings.parse("").get(TrackedItem.GUAM).getKeep());
	}

	@Test
	public void formatRoundTripsEdits()
	{
		Map<TrackedItem, ItemSetting> edited = KeepSettings.parse("Guam seed = contract 4\nOak = 7");
		assertEquals(edited, KeepSettings.parse(KeepSettings.format(edited)));
		assertTrue(KeepSettings.format(edited).contains("Guam seed = contract 4"));
	}

	@Test
	public void formatOfDefaultsIsTheDefaultText()
	{
		assertEquals(KeepSettings.defaultText(), KeepSettings.format(KeepSettings.defaults()));
	}

	@Test
	public void noTiersSendsEverythingToBank()
	{
		KeepSettings.defaults(EnumSet.noneOf(ContractTier.class)).values()
			.forEach(s -> assertEquals(new ItemSetting(ItemMode.WITHDRAWABLE, 0), s));
	}

	@Test
	public void missingLinesFallBackToTickedTierDefaults()
	{
		Map<TrackedItem, ItemSetting> s = KeepSettings.parse("Oak = 3", EnumSet.of(MEDIUM, HARD));
		assertEquals(new ItemSetting(ItemMode.WITHDRAWABLE, 3), s.get(TrackedItem.OAK));
		assertEquals(20, s.get(TrackedItem.MAPLE).getKeep());
	}
}
