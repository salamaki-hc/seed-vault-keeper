package com.salamaki.seedvaultkeeper;

import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeSet;
import net.runelite.api.gameval.ItemID;
import static com.salamaki.seedvaultkeeper.ItemMode.CONTRACT_ONLY;
import static com.salamaki.seedvaultkeeper.ItemMode.WITHDRAWABLE;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class PlantableSetTest
{
	@Test
	public void withdrawableAtLevelIncludesSeedAndSapling()
	{
		SortedSet<Integer> set = PlantableSet.compute(Map.of(TrackedItem.PINEAPPLE, new ItemSetting(WITHDRAWABLE, 15)), 75);

		assertEquals(new TreeSet<>(List.of(ItemID.PINEAPPLE_TREE_SEED, ItemID.PLANTPOT_PINEAPPLE_SAPLING)), set);
	}

	@Test
	public void trackedCoversEveryModeButNotHops()
	{
		SortedSet<Integer> tracked = PlantableSet.tracked();

		// Contract-only and to-bank seeds alike, seeds and saplings both.
		assertTrue(tracked.contains(ItemID.IRIT_SEED));
		assertTrue(tracked.contains(ItemID.RANARR_SEED));
		assertTrue(tracked.contains(ItemID.PLANTPOT_PINEAPPLE_SAPLING));
		// Hops are not contract seeds, so this plugin has no say over them.
		assertFalse(tracked.contains(ItemID.BARLEY_SEED));
		assertFalse(tracked.contains(ItemID.HAMMERSTONE_HOP_SEED));
	}

	@Test
	public void contractOnlyExcluded()
	{
		Map<TrackedItem, ItemSetting> settings = Map.of(
			TrackedItem.RANARR, new ItemSetting(WITHDRAWABLE, 15),
			TrackedItem.IRIT, new ItemSetting(CONTRACT_ONLY, 15));

		assertEquals(new TreeSet<>(List.of(ItemID.RANARR_SEED)), PlantableSet.compute(settings, 75));
	}

	@Test
	public void aboveLevelExcluded()
	{
		Map<TrackedItem, ItemSetting> settings = Map.of(TrackedItem.TORSTOL, new ItemSetting(WITHDRAWABLE, 15));

		assertTrue(PlantableSet.compute(settings, 84).isEmpty());
		assertEquals(new TreeSet<>(List.of(ItemID.TORSTOL_SEED)), PlantableSet.compute(settings, 85));
	}

	@Test
	public void unknownLevelDoesNotFilter()
	{
		Map<TrackedItem, ItemSetting> settings = Map.of(TrackedItem.TORSTOL, new ItemSetting(WITHDRAWABLE, 15));

		assertEquals(new TreeSet<>(List.of(ItemID.TORSTOL_SEED)), PlantableSet.compute(settings, 0));
	}

	@Test
	public void encodeIsAscendingCommaJoined()
	{
		assertEquals("5288,5290,22879", PlantableSet.encode(new TreeSet<>(List.of(22879, 5290, 5288))));
		assertEquals("", PlantableSet.encode(new TreeSet<>()));
	}
}
