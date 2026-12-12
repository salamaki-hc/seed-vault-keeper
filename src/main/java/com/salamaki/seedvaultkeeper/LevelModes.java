package com.salamaki.seedvaultkeeper;

import java.util.EnumMap;
import java.util.Map;

/**
 * Picks each item's mode from the player's real Farming level, for the side panel's "Pick modes by
 * Farming level" toggle. The measure is ironman usefulness: Farming XP, or a herb or secondary that goes
 * into a potion ironmen make. The fruit tree window grows with level, because high levels take far
 * longer and a short list would run dry. Keep amounts are never changed here.
 */
final class LevelModes
{
	private LevelModes()
	{
	}

	/** The level-picked mode. The caller only asks with a known level, above 0. */
	static ItemMode modeFor(TrackedItem item, int farmingLevel)
	{
		return toBank(item, farmingLevel) ? ItemMode.WITHDRAWABLE : ItemMode.CONTRACT_ONLY;
	}

	/**
	 * A copy of the settings with every item's mode picked from the level and its keep amount left as set.
	 * An unknown level (0 or less) returns the settings as they are.
	 */
	static Map<TrackedItem, ItemSetting> apply(Map<TrackedItem, ItemSetting> settings, int farmingLevel)
	{
		if (farmingLevel <= 0)
		{
			return settings;
		}
		Map<TrackedItem, ItemSetting> result = new EnumMap<>(TrackedItem.class);
		for (TrackedItem item : TrackedItem.values())
		{
			ItemSetting setting = settings.get(item);
			int keep = setting != null ? setting.getKeep() : item.defaultKeep();
			result.put(item, new ItemSetting(modeFor(item, farmingLevel), keep));
		}
		return result;
	}

	private static boolean toBank(TrackedItem item, int level)
	{
		switch (item)
		{
			case ORANGE:
				return level <= 50;
			case CURRY:
				return level <= 67;
			case PINEAPPLE:
				return level >= 51;
			case PAPAYA:
				return level >= 57;
			case PALM:
				return level >= 68;
			case DRAGONFRUIT:
				return level >= 81;
			case TEAK:
				return level <= 54;
			case RANARR: case TOADFLAX: case IRIT: case AVANTOE: case KWUARM:
			case SNAPDRAGON: case CADANTINE: case LANTADYME: case DWARF_WEED: case TORSTOL:
			case MAHOGANY: case CALQUAT:
			case SNAPE_GRASS: case LIMPWURT: case WHITEBERRY: case POTATO_CACTUS:
				return true;
			default:
				return false;
		}
	}
}
