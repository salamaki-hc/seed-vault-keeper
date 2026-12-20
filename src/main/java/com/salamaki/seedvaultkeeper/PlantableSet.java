package com.salamaki.seedvaultkeeper;

import java.util.Map;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * The seed and sapling ids worth planting now: items in "To bank" mode that the player's Farming level can plant.
 * Published for other plugins (Farming Run Guide) as RS profile config {@code seedvaultkeeper.plantable}.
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

	static String encode(SortedSet<Integer> ids)
	{
		return ids.stream().map(String::valueOf).collect(Collectors.joining(","));
	}
}
