package com.salamaki.seedvaultkeeper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Test;

public class ItemGroupTest
{
	@Test
	public void everyItemHasAGroup()
	{
		for (TrackedItem item : TrackedItem.values())
		{
			assertNotNull(item.name(), ItemGroup.of(item));
		}
	}

	@Test
	public void spotChecks()
	{
		assertEquals(ItemGroup.ALLOTMENTS, ItemGroup.of(TrackedItem.SNAPE_GRASS));
		assertEquals(ItemGroup.SPECIAL_TREES, ItemGroup.of(TrackedItem.CALQUAT));
		assertEquals(ItemGroup.SPECIAL_TREES, ItemGroup.of(TrackedItem.REDWOOD));
		assertEquals(ItemGroup.FRUIT_TREES, ItemGroup.of(TrackedItem.DRAGONFRUIT));
		assertEquals(ItemGroup.HERBS, ItemGroup.of(TrackedItem.TORSTOL));
		assertEquals(ItemGroup.FLOWERS, ItemGroup.of(TrackedItem.WHITE_LILY));
		assertEquals(ItemGroup.CACTI, ItemGroup.of(TrackedItem.POTATO_CACTUS));
		assertEquals("Fruit trees", ItemGroup.FRUIT_TREES.getDisplayName());
	}
}
