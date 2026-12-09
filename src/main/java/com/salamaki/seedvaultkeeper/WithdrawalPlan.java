package com.salamaki.seedvaultkeeper;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import lombok.Value;

/** What the overlays draw while the seed vault is open. Immutable. */
@Value
public class WithdrawalPlan
{
	public static final WithdrawalPlan EMPTY = new WithdrawalPlan(Collections.emptyMap(), Collections.emptyMap(), Collections.emptyList(), Collections.emptyMap());

	/** Vault slot item id to how many can go to the bank. Only ids with a positive amount. */
	Map<Integer, Integer> withdrawByItemId;
	/** Vault slot item id to how many the item is short of its keep amount. Only items below keep. */
	Map<Integer, Integer> missingByItemId;
	/** Every tracked item below keep, worst first. */
	List<Shortfall> shortfalls;
	/** One entry per tracked item, for the side panel. */
	Map<TrackedItem, ItemStatus> statusByItem;

	@Value
	public static class ItemStatus
	{
		/** Seeds plus saplings in the vault. */
		int have;
		int keep;
		ItemMode mode;
		/** How many can go to the bank now; 0 when none, or when the item is locked by level or mode. */
		int withdraw;
		boolean belowKeep;
	}

	@Value
	public static class Shortfall
	{
		String name;
		int have;
		int keep;
	}
}
