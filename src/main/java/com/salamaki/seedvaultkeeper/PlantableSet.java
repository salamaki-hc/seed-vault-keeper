package com.salamaki.seedvaultkeeper;

import java.util.Map;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * The seed and sapling ids worth planting now: items in "To bank" mode that the player's Farming level can plant.
 * Published for other plugins (Guided Farm Runs) as RS profile config {@code seedvaultkeeper.plantable}, next to
 * {@code seedvaultkeeper.tracked}: every id this plugin has an opinion on. A seed missing from {@code tracked} is one
 * this plugin knows nothing about (hops, say), not one it wants kept in the vault.
 */
final class PlantableSet
{
	private PlantableSet()
	{
	}

	/** An unknown level (0) does not filter by level. */
	static SortedSet<Integer> compute(Map<TrackedItem, ItemSetting> effective, int farmingLevel)
	{
		SortedSet<Integer> ids = new TreeSet<>();
		effective.forEach((item, setting) ->
		{
			if (setting.getMode() == ItemMode.WITHDRAWABLE && (farmingLevel <= 0 || item.getPlantLevel() <= farmingLevel))
			{
				for (int id : item.itemIds())
				{
					ids.add(id);
				}
			}
		});
		return ids;
	}

	/** Every seed and sapling id this plugin tracks, whatever its mode. */
	static SortedSet<Integer> tracked()
	{
		SortedSet<Integer> ids = new TreeSet<>();
		for (TrackedItem item : TrackedItem.values())
		{
			for (int id : item.itemIds())
			{
				ids.add(id);
			}
		}
		return ids;
	}

	static String encode(SortedSet<Integer> ids)
	{
		return ids.stream().map(String::valueOf).collect(Collectors.joining(","));
	}
}
