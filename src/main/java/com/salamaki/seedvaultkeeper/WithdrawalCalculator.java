package com.salamaki.seedvaultkeeper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Works out the withdraw and missing badges and the shortfall list from the vault contents. */
public final class WithdrawalCalculator
{
	/** Lowest have/keep first, compared without floating point; then by name. */
	private static final Comparator<WithdrawalPlan.Shortfall> WORST_FIRST =
		((Comparator<WithdrawalPlan.Shortfall>) (a, b) -> Long.compare((long) a.getHave() * b.getKeep(), (long) b.getHave() * a.getKeep()))
			.thenComparing(WithdrawalPlan.Shortfall::getName);

	private WithdrawalCalculator()
	{
	}

	public static WithdrawalPlan calculate(Map<Integer, Integer> vaultQuantityByItemId, Map<TrackedItem, ItemSetting> settings, int farmingLevel)
	{
		Map<Integer, Integer> withdraw = new HashMap<>();
		Map<Integer, Integer> missing = new HashMap<>();
		List<WithdrawalPlan.Shortfall> shortfalls = new ArrayList<>();
		Map<TrackedItem, WithdrawalPlan.ItemStatus> status = new EnumMap<>(TrackedItem.class);

		for (TrackedItem item : TrackedItem.values())
		{
			ItemSetting setting = settings.get(item);
			if (setting == null)
			{
				setting = new ItemSetting(item.getDefaultMode(), item.defaultKeep());
			}
			int seedQty = vaultQuantityByItemId.getOrDefault(item.getSeedId(), 0);
			int saplingQty = item.getSaplingId() == -1 ? 0 : vaultQuantityByItemId.getOrDefault(item.getSaplingId(), 0);
			int total = seedQty + saplingQty;
			int keep = setting.getKeep();
			int withdrawn = 0;

			if (total < keep)
			{
				for (int id : item.itemIds())
				{
					if (vaultQuantityByItemId.getOrDefault(id, 0) > 0)
					{
						missing.put(id, keep - total);
					}
				}
				shortfalls.add(new WithdrawalPlan.Shortfall(item.getDisplayName(), total, keep));
			}
			else if (setting.getMode() == ItemMode.WITHDRAWABLE && farmingLevel >= item.getPlantLevel() && total > keep)
			{
				int n = total - keep;
				withdrawn = n;
				int fromSeed = Math.min(seedQty, n);
				if (fromSeed > 0)
				{
					withdraw.put(item.getSeedId(), fromSeed);
				}
				if (n - fromSeed > 0)
				{
					withdraw.put(item.getSaplingId(), n - fromSeed);
				}
			}
			status.put(item, new WithdrawalPlan.ItemStatus(total, keep, setting.getMode(), withdrawn, total < keep));
		}

		shortfalls.sort(WORST_FIRST);
		return new WithdrawalPlan(
			Collections.unmodifiableMap(withdraw),
			Collections.unmodifiableMap(missing),
			Collections.unmodifiableList(shortfalls),
			Collections.unmodifiableMap(status));
	}
}
