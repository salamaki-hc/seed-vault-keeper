package com.salamaki.seedvaultkeeper;

import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;
import java.util.TreeMap;

/** Stores the last-seen vault as {@code id:qty,id:qty}, sorted by id. */
public final class VaultSnapshot
{
	private VaultSnapshot()
	{
	}

	public static String encode(Map<Integer, Integer> vault)
	{
		StringJoiner joiner = new StringJoiner(",");
		new TreeMap<>(vault).forEach((id, qty) -> joiner.add(id + ":" + qty));
		return joiner.toString();
	}

	public static Map<Integer, Integer> decode(String text)
	{
		Map<Integer, Integer> vault = new HashMap<>();
		if (text == null)
		{
			return vault;
		}
		for (String pair : text.split(","))
		{
			String[] kv = pair.trim().split(":");
			if (kv.length == 2 && kv[0].matches("\\d{1,9}") && kv[1].matches("\\d{1,9}"))
			{
				vault.put(Integer.parseInt(kv[0]), Integer.parseInt(kv[1]));
			}
		}
		return vault;
	}
}
