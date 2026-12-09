package com.salamaki.seedvaultkeeper;

import static com.salamaki.seedvaultkeeper.ContractTier.EASY;
import static com.salamaki.seedvaultkeeper.ContractTier.HARD;
import static com.salamaki.seedvaultkeeper.ContractTier.MEDIUM;
import static com.salamaki.seedvaultkeeper.ItemMode.CONTRACT_ONLY;
import static com.salamaki.seedvaultkeeper.ItemMode.WITHDRAWABLE;

import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import lombok.Getter;
import net.runelite.api.gameval.ItemID;

/**
 * Every seed vault item the plugin tracks, with its default mode and the contract tiers it appears in.
 * The order is the order of the default keep-amounts text.
 */
@Getter
public enum TrackedItem
{
	CALQUAT("Calquat", ItemID.CALQUAT_TREE_SEED, ItemID.PLANTPOT_CALQUAT_SAPLING, WITHDRAWABLE, 72, 1),
	TEAK("Teak", ItemID.TEAK_SEED, ItemID.PLANTPOT_TEAK_SAPLING, WITHDRAWABLE, 35, 1),
	MAHOGANY("Mahogany", ItemID.MAHOGANY_SEED, ItemID.PLANTPOT_MAHOGANY_SAPLING, WITHDRAWABLE, 55, 1),
	APPLE("Apple", ItemID.APPLE_TREE_SEED, ItemID.PLANTPOT_APPLE_SAPLING, WITHDRAWABLE, 27, 1, EASY),
	BANANA("Banana", ItemID.BANANA_TREE_SEED, ItemID.PLANTPOT_BANANA_SAPLING, WITHDRAWABLE, 33, 1, EASY),
	ORANGE("Orange", ItemID.ORANGE_TREE_SEED, ItemID.PLANTPOT_ORANGE_SAPLING, WITHDRAWABLE, 39, 1, EASY),
	CURRY("Curry", ItemID.CURRY_TREE_SEED, ItemID.PLANTPOT_CURRY_SAPLING, WITHDRAWABLE, 42, 1, EASY, MEDIUM),
	PINEAPPLE("Pineapple", ItemID.PINEAPPLE_TREE_SEED, ItemID.PLANTPOT_PINEAPPLE_SAPLING, WITHDRAWABLE, 51, 1, MEDIUM),
	PAPAYA("Papaya", ItemID.PAPAYA_TREE_SEED, ItemID.PLANTPOT_PAPAYA_SAPLING, WITHDRAWABLE, 57, 1, MEDIUM),
	PALM("Palm", ItemID.PALM_TREE_SEED, ItemID.PLANTPOT_PALM_SAPLING, WITHDRAWABLE, 68, 1, MEDIUM, HARD),
	GUAM("Guam seed", ItemID.GUAM_SEED, -1, WITHDRAWABLE, 9, 1, EASY),
	MARRENTILL("Marrentill seed", ItemID.MARRENTILL_SEED, -1, WITHDRAWABLE, 14, 1, EASY),
	TARROMIN("Tarromin seed", ItemID.TARROMIN_SEED, -1, WITHDRAWABLE, 19, 1, EASY),
	HARRALANDER("Harralander seed", ItemID.HARRALANDER_SEED, -1, WITHDRAWABLE, 26, 1, EASY),
	RANARR("Ranarr seed", ItemID.RANARR_SEED, -1, WITHDRAWABLE, 32, 1, EASY),
	TOADFLAX("Toadflax seed", ItemID.TOADFLAX_SEED, -1, WITHDRAWABLE, 38, 1, EASY),
	IRIT("Irit seed", ItemID.IRIT_SEED, -1, WITHDRAWABLE, 44, 1, EASY, MEDIUM),
	AVANTOE("Avantoe seed", ItemID.AVANTOE_SEED, -1, WITHDRAWABLE, 50, 1, EASY, MEDIUM),
	KWUARM("Kwuarm seed", ItemID.KWUARM_SEED, -1, WITHDRAWABLE, 56, 1, MEDIUM),
	SNAPDRAGON("Snapdragon seed", ItemID.SNAPDRAGON_SEED, -1, WITHDRAWABLE, 62, 1, MEDIUM, HARD),
	CADANTINE("Cadantine seed", ItemID.CADANTINE_SEED, -1, WITHDRAWABLE, 67, 1, MEDIUM, HARD),
	LANTADYME("Lantadyme seed", ItemID.LANTADYME_SEED, -1, WITHDRAWABLE, 73, 1, MEDIUM, HARD),
	DWARF_WEED("Dwarf weed seed", ItemID.DWARF_WEED_SEED, -1, WITHDRAWABLE, 79, 1, HARD),
	TORSTOL("Torstol seed", ItemID.TORSTOL_SEED, -1, WITHDRAWABLE, 85, 1, HARD),
	SNAPE_GRASS("Snape grass seed", ItemID.SNAPE_GRASS_SEED, -1, WITHDRAWABLE, 61, 3, MEDIUM, HARD),
	OAK("Oak", ItemID.ACORN, ItemID.PLANTPOT_OAK_SAPLING, CONTRACT_ONLY, 15, 1, EASY),
	WILLOW("Willow", ItemID.WILLOW_SEED, ItemID.PLANTPOT_WILLOW_SAPLING, CONTRACT_ONLY, 30, 1, EASY),
	MAPLE("Maple", ItemID.MAPLE_SEED, ItemID.PLANTPOT_MAPLE_SAPLING, CONTRACT_ONLY, 45, 1, EASY, MEDIUM, HARD),
	YEW("Yew", ItemID.YEW_SEED, ItemID.PLANTPOT_YEW_SAPLING, CONTRACT_ONLY, 60, 1, MEDIUM, HARD),
	MAGIC("Magic", ItemID.MAGIC_TREE_SEED, ItemID.PLANTPOT_MAGIC_TREE_SAPLING, CONTRACT_ONLY, 75, 1, MEDIUM, HARD),
	DRAGONFRUIT("Dragonfruit", ItemID.DRAGONFRUIT_TREE_SEED, ItemID.PLANTPOT_DRAGONFRUIT_SAPLING, CONTRACT_ONLY, 81, 1, HARD),
	CELASTRUS("Celastrus", ItemID.CELASTRUS_TREE_SEED, ItemID.PLANTPOT_CELASTRUS_TREE_SAPLING, CONTRACT_ONLY, 85, 1, HARD),
	REDWOOD("Redwood", ItemID.REDWOOD_TREE_SEED, ItemID.PLANTPOT_REDWOOD_TREE_SAPLING, CONTRACT_ONLY, 90, 1, HARD),
	POTATO("Potato seed", ItemID.POTATO_SEED, -1, CONTRACT_ONLY, 1, 3, EASY),
	ONION("Onion seed", ItemID.ONION_SEED, -1, CONTRACT_ONLY, 5, 3, EASY),
	CABBAGE("Cabbage seed", ItemID.CABBAGE_SEED, -1, CONTRACT_ONLY, 7, 3, EASY),
	TOMATO("Tomato seed", ItemID.TOMATO_SEED, -1, CONTRACT_ONLY, 12, 3, EASY),
	SWEETCORN("Sweetcorn seed", ItemID.SWEETCORN_SEED, -1, CONTRACT_ONLY, 20, 3, EASY),
	STRAWBERRY("Strawberry seed", ItemID.STRAWBERRY_SEED, -1, CONTRACT_ONLY, 31, 3, EASY, MEDIUM),
	WATERMELON("Watermelon seed", ItemID.WATERMELON_SEED, -1, CONTRACT_ONLY, 47, 3, MEDIUM, HARD),
	MARIGOLD("Marigold seed", ItemID.MARIGOLD_SEED, -1, CONTRACT_ONLY, 2, 1, EASY),
	ROSEMARY("Rosemary seed", ItemID.ROSEMARY_SEED, -1, CONTRACT_ONLY, 11, 1, EASY),
	NASTURTIUM("Nasturtium seed", ItemID.NASTURTIUM_SEED, -1, CONTRACT_ONLY, 24, 1, EASY),
	WOAD("Woad seed", ItemID.WOAD_SEED, -1, CONTRACT_ONLY, 25, 1, EASY),
	LIMPWURT("Limpwurt seed", ItemID.LIMPWURT_SEED, -1, CONTRACT_ONLY, 26, 1, EASY),
	WHITE_LILY("White lily seed", ItemID.WHITE_LILY_SEED, -1, CONTRACT_ONLY, 58, 1, MEDIUM, HARD),
	REDBERRY("Redberry seed", ItemID.REDBERRY_BUSH_SEED, -1, CONTRACT_ONLY, 10, 1, EASY),
	CADAVABERRY("Cadavaberry seed", ItemID.CADAVABERRY_BUSH_SEED, -1, CONTRACT_ONLY, 22, 1, EASY),
	DWELLBERRY("Dwellberry seed", ItemID.DWELLBERRY_BUSH_SEED, -1, CONTRACT_ONLY, 36, 1, EASY),
	JANGERBERRY("Jangerberry seed", ItemID.JANGERBERRY_BUSH_SEED, -1, CONTRACT_ONLY, 48, 1, EASY, MEDIUM),
	WHITEBERRY("Whiteberry seed", ItemID.WHITEBERRY_BUSH_SEED, -1, CONTRACT_ONLY, 59, 1, MEDIUM, HARD),
	POISON_IVY("Poison ivy seed", ItemID.POISONIVY_BUSH_SEED, -1, CONTRACT_ONLY, 70, 1, MEDIUM, HARD),
	CACTUS("Cactus seed", ItemID.CACTUS_SEED, -1, CONTRACT_ONLY, 55, 1, EASY, MEDIUM),
	POTATO_CACTUS("Potato cactus seed", ItemID.POTATO_CACTUS_SEED, -1, CONTRACT_ONLY, 64, 1, MEDIUM, HARD);

	private static final Map<String, TrackedItem> BY_NAME = new HashMap<>();
	private static final Map<Integer, TrackedItem> BY_ITEM_ID = new HashMap<>();

	static
	{
		for (TrackedItem item : values())
		{
			BY_NAME.put(normalize(item.displayName), item);
			for (int id : item.itemIds())
			{
				BY_ITEM_ID.put(id, item);
			}
		}
	}

	private final String displayName;
	private final int seedId;
	/** -1 when the item has no sapling form. */
	private final int saplingId;
	private final ItemMode defaultMode;
	/** Needed before an item is badged, including contract-only items a player switches to withdrawable. */
	private final int plantLevel;
	private final int seedsPerPlanting;
	private final Set<ContractTier> tiers;

	TrackedItem(String displayName, int seedId, int saplingId, ItemMode defaultMode, int plantLevel, int seedsPerPlanting, ContractTier... tiers)
	{
		this.displayName = displayName;
		this.seedId = seedId;
		this.saplingId = saplingId;
		this.defaultMode = defaultMode;
		this.plantLevel = plantLevel;
		this.seedsPerPlanting = seedsPerPlanting;
		EnumSet<ContractTier> set = EnumSet.noneOf(ContractTier.class);
		Collections.addAll(set, tiers);
		this.tiers = Collections.unmodifiableSet(set);
	}

	/** Seeds to keep for contracts with every tier ticked. */
	public int defaultKeep()
	{
		return defaultKeep(EnumSet.allOf(ContractTier.class));
	}

	/**
	 * Seeds to keep for the ticked contract tiers, times seeds per planting. An item only in Easy gets
	 * 10 plantings while Medium or Hard is also ticked, and 15 when Easy is the highest ticked tier.
	 * An item only in Medium or only in Hard gets 15. Each extra ticked tier it appears in adds 5.
	 * An item in no ticked tier gets 0.
	 */
	public int defaultKeep(Set<ContractTier> ticked)
	{
		EnumSet<ContractTier> used = EnumSet.noneOf(ContractTier.class);
		for (ContractTier tier : tiers)
		{
			if (ticked.contains(tier))
			{
				used.add(tier);
			}
		}
		if (used.isEmpty())
		{
			return 0;
		}
		int plantings;
		if (used.size() > 1)
		{
			plantings = 15 + 5 * (used.size() - 1);
		}
		else if (used.contains(EASY) && (ticked.contains(MEDIUM) || ticked.contains(HARD)))
		{
			plantings = 10;
		}
		else
		{
			plantings = 15;
		}
		return plantings * seedsPerPlanting;
	}

	/** The default keep and mode for the ticked tiers: items in no ticked tier go to the bank with a keep of 0. */
	public ItemSetting defaultSetting(Set<ContractTier> ticked)
	{
		int keep = defaultKeep(ticked);
		return keep == 0 ? new ItemSetting(ItemMode.WITHDRAWABLE, 0) : new ItemSetting(defaultMode, keep);
	}

	public int[] itemIds()
	{
		return saplingId == -1 ? new int[]{seedId} : new int[]{seedId, saplingId};
	}

	public static Optional<TrackedItem> byName(String name)
	{
		return name == null ? Optional.empty() : Optional.ofNullable(BY_NAME.get(normalize(name)));
	}

	public static Optional<TrackedItem> byItemId(int itemId)
	{
		return Optional.ofNullable(BY_ITEM_ID.get(itemId));
	}

	private static String normalize(String name)
	{
		return name.trim().toLowerCase(Locale.ROOT);
	}
}
