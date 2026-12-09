package com.salamaki.seedvaultkeeper;

import static com.salamaki.seedvaultkeeper.WithdrawalCalculator.calculate;
import static java.util.stream.Collectors.toList;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class WithdrawalCalculatorTest
{
	/** A real mid-level ironman's seed vault (id=quantity). */
	private static final Map<Integer, Integer> SAMPLE_VAULT = vault(
		"5096=99, 5097=41, 5098=112, 5099=90, 5100=101, 5101=125, 5102=86, 5103=80, 5104=103, 5105=49, 5106=109, "
			+ "5280=43, 5281=5, 5282=6, 5290=22, 5291=58, 5292=50, 5293=50, 5294=35, 5295=10, 5296=23, 5297=39, "
			+ "5298=29, 5299=31, 5300=23, 5301=14, 5302=14, 5303=11, 5304=17, 5305=50, 5306=335, 5307=125, 5308=279, "
			+ "5309=133, 5310=135, 5311=103, 5316=5, 5317=2, 5318=29, 5319=28, 5320=104, 5321=92, 5322=20, 5323=103, "
			+ "5324=252, 5370=35, 5371=14, 5372=1, 5373=10, 5496=60, 5497=42, 5498=55, 5499=37, 5500=27, 5501=4, "
			+ "5502=6, 21477=18, 21480=17, 21490=2, 22869=3, 22871=1, 22873=44, 22875=3, 22877=3, 22879=84, 22881=1, "
			+ "22883=3, 22885=3");

	private static Map<Integer, Integer> vault(String pairs)
	{
		Map<Integer, Integer> map = new HashMap<>();
		for (String pair : pairs.split(",\\s*"))
		{
			String[] kv = pair.split("=");
			map.put(Integer.parseInt(kv[0]), Integer.parseInt(kv[1]));
		}
		return map;
	}

	@Test
	public void sampleVaultAtLevel72()
	{
		WithdrawalPlan p = calculate(SAMPLE_VAULT, KeepSettings.parse(""), 72);
		Map<Integer, Integer> expected = new HashMap<>();
		expected.put(ItemID.CALQUAT_TREE_SEED, 22);
		expected.put(ItemID.PLANTPOT_MAHOGANY_SAPLING, 17);
		expected.put(ItemID.PLANTPOT_TEAK_SAPLING, 18);
		expected.put(ItemID.PLANTPOT_PINEAPPLE_SAPLING, 12);
		expected.put(ItemID.PLANTPOT_CURRY_SAPLING, 17);
		expected.put(ItemID.PLANTPOT_ORANGE_SAPLING, 45);
		expected.put(ItemID.PLANTPOT_BANANA_SAPLING, 32);
		expected.put(ItemID.PLANTPOT_APPLE_SAPLING, 50);
		expected.put(ItemID.GUAM_SEED, 48);
		expected.put(ItemID.MARRENTILL_SEED, 40);
		expected.put(ItemID.TARROMIN_SEED, 40);
		expected.put(ItemID.HARRALANDER_SEED, 25);
		// Ranarr: 10 in vault, keep 10, so none to bank
		expected.put(ItemID.TOADFLAX_SEED, 13);
		expected.put(ItemID.IRIT_SEED, 19);
		expected.put(ItemID.AVANTOE_SEED, 9);
		expected.put(ItemID.KWUARM_SEED, 16);
		expected.put(ItemID.SNAPDRAGON_SEED, 3);
		expected.put(ItemID.SNAPE_GRASS_SEED, 24);
		assertEquals(expected, p.getWithdrawByItemId());

		List<String> order = p.getShortfalls().stream()
			.map(s -> s.getName() + " " + s.getHave() + "/" + s.getKeep())
			.collect(toList());
		assertEquals(Arrays.asList(
			"White lily seed 0/20", "Maple 1/25", "Redwood 1/15", "Celastrus 3/15", "Dragonfruit 3/15",
			"Magic 5/20", "Papaya 4/15", "Palm 6/20", "Yew 10/20", "Tomato seed 20/30",
			"Cadantine seed 14/20", "Lantadyme seed 14/20", "Dwarf weed seed 11/15", "Onion seed 28/30", "Potato seed 29/30"),
			order);

		assertEquals(Integer.valueOf(14), p.getMissingByItemId().get(ItemID.PLANTPOT_PALM_SAPLING));
		assertFalse(p.getMissingByItemId().containsKey(ItemID.WHITE_LILY_SEED));
		assertFalse(p.getMissingByItemId().containsKey(ItemID.GUAM_SEED));
	}

	@Test
	public void torstolUnlocksAt85()
	{
		WithdrawalPlan p = calculate(SAMPLE_VAULT, KeepSettings.parse(""), 85);
		assertEquals(Integer.valueOf(2), p.getWithdrawByItemId().get(ItemID.TORSTOL_SEED));
	}

	@Test
	public void seedAndSaplingSplitSeedFirst()
	{
		Map<Integer, Integer> vault = new HashMap<>();
		vault.put(ItemID.CALQUAT_TREE_SEED, 3);
		vault.put(ItemID.PLANTPOT_CALQUAT_SAPLING, 2);
		WithdrawalPlan p = calculate(vault, KeepSettings.parse("Calquat = 1"), 72);
		assertEquals(Integer.valueOf(3), p.getWithdrawByItemId().get(ItemID.CALQUAT_TREE_SEED));
		assertEquals(Integer.valueOf(1), p.getWithdrawByItemId().get(ItemID.PLANTPOT_CALQUAT_SAPLING));
	}

	@Test
	public void contractOnlyNeverBadged()
	{
		WithdrawalPlan p = calculate(SAMPLE_VAULT, KeepSettings.parse(""), 99);
		assertNull(p.getWithdrawByItemId().get(ItemID.PLANTPOT_OAK_SAPLING));
	}

	@Test
	public void keepZeroIsNeverAShortfall()
	{
		WithdrawalPlan p = calculate(new HashMap<>(), KeepSettings.parse("Calquat = 0"), 72);
		assertTrue(p.getShortfalls().stream().noneMatch(s -> s.getName().equals("Calquat")));
	}

	@Test
	public void exactlyAtKeepIsNeitherBadgedNorShort()
	{
		Map<Integer, Integer> vault = new HashMap<>();
		vault.put(ItemID.GUAM_SEED, 10);
		WithdrawalPlan p = calculate(vault, KeepSettings.parse(""), 72);
		assertNull(p.getWithdrawByItemId().get(ItemID.GUAM_SEED));
		assertTrue(p.getShortfalls().stream().noneMatch(s -> s.getName().equals("Guam seed")));
	}

	@Test
	public void contractItemMadeWithdrawableStillNeedsItsPlantingLevel()
	{
		Map<Integer, Integer> vault = new HashMap<>();
		vault.put(ItemID.REDWOOD_TREE_SEED, 9);
		vault.put(ItemID.MAGIC_TREE_SEED, 9);
		Map<TrackedItem, ItemSetting> settings = KeepSettings.parse("Redwood = 5\nMagic = 5");
		WithdrawalPlan at72 = calculate(vault, settings, 72);
		assertNull(at72.getWithdrawByItemId().get(ItemID.REDWOOD_TREE_SEED));
		assertNull(at72.getWithdrawByItemId().get(ItemID.MAGIC_TREE_SEED));
		WithdrawalPlan at90 = calculate(vault, settings, 90);
		assertEquals(Integer.valueOf(4), at90.getWithdrawByItemId().get(ItemID.REDWOOD_TREE_SEED));
		assertEquals(Integer.valueOf(4), at90.getWithdrawByItemId().get(ItemID.MAGIC_TREE_SEED));
	}

	@Test
	public void perItemStatus()
	{
		Map<TrackedItem, WithdrawalPlan.ItemStatus> s = calculate(SAMPLE_VAULT, KeepSettings.parse(""), 72).getStatusByItem();
		assertEquals(54, s.size());
		assertEquals(new WithdrawalPlan.ItemStatus(58, 10, ItemMode.WITHDRAWABLE, 48, false), s.get(TrackedItem.GUAM));
		assertEquals(new WithdrawalPlan.ItemStatus(14, 20, ItemMode.WITHDRAWABLE, 0, true), s.get(TrackedItem.LANTADYME));
		assertEquals(new WithdrawalPlan.ItemStatus(17, 15, ItemMode.WITHDRAWABLE, 0, false), s.get(TrackedItem.TORSTOL));
		assertEquals(new WithdrawalPlan.ItemStatus(0, 20, ItemMode.CONTRACT_ONLY, 0, true), s.get(TrackedItem.WHITE_LILY));
	}
}
