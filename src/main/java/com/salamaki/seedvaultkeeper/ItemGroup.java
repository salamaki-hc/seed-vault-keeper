package com.salamaki.seedvaultkeeper;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** How the side panel groups tracked items, in display order. */
@Getter
@RequiredArgsConstructor
public enum ItemGroup
{
	HERBS("Herbs"),
	FRUIT_TREES("Fruit trees"),
	SPECIAL_TREES("Special trees"),
	ALLOTMENTS("Allotments"),
	TREES("Trees"),
	FLOWERS("Flowers"),
	BUSHES("Bushes"),
	CACTI("Cacti");

	private final String displayName;

	public static ItemGroup of(TrackedItem item)
	{
		switch (item)
		{
			case GUAM: case MARRENTILL: case TARROMIN: case HARRALANDER: case RANARR: case TOADFLAX: case IRIT:
			case AVANTOE: case KWUARM: case SNAPDRAGON: case CADANTINE: case LANTADYME: case DWARF_WEED: case TORSTOL:
				return HERBS;
			case APPLE: case BANANA: case ORANGE: case CURRY: case PINEAPPLE: case PAPAYA: case PALM: case DRAGONFRUIT:
				return FRUIT_TREES;
			case CALQUAT: case TEAK: case MAHOGANY: case CELASTRUS: case REDWOOD:
				return SPECIAL_TREES;
			case POTATO: case ONION: case CABBAGE: case TOMATO: case SWEETCORN: case STRAWBERRY: case WATERMELON: case SNAPE_GRASS:
				return ALLOTMENTS;
			case OAK: case WILLOW: case MAPLE: case YEW: case MAGIC:
				return TREES;
			case MARIGOLD: case ROSEMARY: case NASTURTIUM: case WOAD: case LIMPWURT: case WHITE_LILY:
				return FLOWERS;
			case REDBERRY: case CADAVABERRY: case DWELLBERRY: case JANGERBERRY: case WHITEBERRY: case POISON_IVY:
				return BUSHES;
			case CACTUS: case POTATO_CACTUS:
				return CACTI;
			default:
				throw new IllegalArgumentException("No group for " + item);
		}
	}
}
