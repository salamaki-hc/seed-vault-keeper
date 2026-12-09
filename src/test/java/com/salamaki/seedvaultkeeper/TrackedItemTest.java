package com.salamaki.seedvaultkeeper;

import static com.salamaki.seedvaultkeeper.ContractTier.EASY;
import static com.salamaki.seedvaultkeeper.ContractTier.HARD;
import static com.salamaki.seedvaultkeeper.ContractTier.MEDIUM;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class TrackedItemTest
{
	@Test
	public void defaultKeepFollowsTierRule()
	{
		assertEquals(10, TrackedItem.GUAM.defaultKeep());          // easy only
		assertEquals(15, TrackedItem.KWUARM.defaultKeep());        // medium only
		assertEquals(15, TrackedItem.DWARF_WEED.defaultKeep());    // hard only
		assertEquals(20, TrackedItem.IRIT.defaultKeep());          // easy + medium
		assertEquals(20, TrackedItem.PALM.defaultKeep());          // medium + hard
		assertEquals(25, TrackedItem.MAPLE.defaultKeep());         // all three
		assertEquals(0, TrackedItem.CALQUAT.defaultKeep());        // never a contract
		assertEquals(30, TrackedItem.CABBAGE.defaultKeep());       // allotment, 10 x 3
		assertEquals(60, TrackedItem.STRAWBERRY.defaultKeep());    // allotment, 20 x 3
		assertEquals(60, TrackedItem.SNAPE_GRASS.defaultKeep());   // 20 x 3
		assertEquals(10, TrackedItem.RANARR.defaultKeep());        // easy only, follows the formula
		assertEquals(10, TrackedItem.LIMPWURT.defaultKeep());      // easy only, follows the formula
	}

	@Test
	public void tableHas54ItemsWithUniqueIds()
	{
		assertEquals(54, TrackedItem.values().length);
		Set<Integer> seen = new HashSet<>();
		for (TrackedItem item : TrackedItem.values())
		{
			for (int id : item.itemIds())
			{
				assertTrue(item + " repeats id " + id, seen.add(id));
			}
		}
	}

	@Test
	public void lookupByNameAndId()
	{
		assertEquals(Optional.of(TrackedItem.GUAM), TrackedItem.byName("  guam SEED "));
		assertEquals(Optional.of(TrackedItem.CALQUAT), TrackedItem.byItemId(ItemID.PLANTPOT_CALQUAT_SAPLING));
		assertEquals(Optional.of(TrackedItem.CALQUAT), TrackedItem.byItemId(ItemID.CALQUAT_TREE_SEED));
		assertEquals(Optional.empty(), TrackedItem.byName("Barley seed"));
		assertEquals(Optional.empty(), TrackedItem.byItemId(ItemID.BARLEY_SEED));
	}

	@Test
	public void withdrawableItemsHavePlantLevels()
	{
		assertEquals(72, TrackedItem.CALQUAT.getPlantLevel());
		assertEquals(73, TrackedItem.LANTADYME.getPlantLevel());
		assertEquals(85, TrackedItem.TORSTOL.getPlantLevel());
	}

	@Test
	public void defaultKeepCountsOnlyTickedTiers()
	{
		Set<ContractTier> noEasy = EnumSet.of(MEDIUM, HARD);
		assertEquals(20, TrackedItem.MAPLE.defaultKeep(noEasy));
		assertEquals(45, TrackedItem.STRAWBERRY.defaultKeep(noEasy));   // medium only, 15 x 3
		assertEquals(60, TrackedItem.WATERMELON.defaultKeep(noEasy));
		assertEquals(15, TrackedItem.CURRY.defaultKeep(noEasy));
		assertEquals(0, TrackedItem.POTATO.defaultKeep(noEasy));
		assertEquals(0, TrackedItem.RANARR.defaultKeep(noEasy));
		Set<ContractTier> easyOnly = EnumSet.of(EASY);
		assertEquals(15, TrackedItem.GUAM.defaultKeep(easyOnly));       // easy is the main tier
		assertEquals(15, TrackedItem.RANARR.defaultKeep(easyOnly));
		assertEquals(15, TrackedItem.LIMPWURT.defaultKeep(easyOnly));
		assertEquals(15, TrackedItem.IRIT.defaultKeep(easyOnly));
		assertEquals(45, TrackedItem.CABBAGE.defaultKeep(easyOnly));    // 15 x 3
		assertEquals(10, TrackedItem.GUAM.defaultKeep(EnumSet.of(EASY, MEDIUM)));
		assertEquals(15, TrackedItem.KWUARM.defaultKeep(noEasy));       // medium never discounted
	}

	@Test
	public void unusedItemsGoToBank()
	{
		Set<ContractTier> noEasy = EnumSet.of(MEDIUM, HARD);
		assertEquals(new ItemSetting(ItemMode.WITHDRAWABLE, 0), TrackedItem.POTATO.defaultSetting(noEasy));
		assertEquals(new ItemSetting(ItemMode.CONTRACT_ONLY, 45), TrackedItem.STRAWBERRY.defaultSetting(noEasy));
		assertEquals(new ItemSetting(ItemMode.WITHDRAWABLE, 0), TrackedItem.CALQUAT.defaultSetting(noEasy));
	}
}
