package com.salamaki.seedvaultkeeper;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.StringJoiner;
import lombok.extern.slf4j.Slf4j;

/**
 * Reads the "Keep amounts" config text: one line per item, {@code name = keep} or
 * {@code name = contract keep}. Lines that don't parse are skipped and the item keeps its default.
 */
@Slf4j
public final class KeepSettings
{
	private static final String CONTRACT = "contract";
	public static final Set<ContractTier> ALL_TIERS = Collections.unmodifiableSet(EnumSet.allOf(ContractTier.class));

	private KeepSettings()
	{
	}

	public static Map<TrackedItem, ItemSetting> defaults()
	{
		return defaults(ALL_TIERS);
	}

	/** Defaults for the ticked contract tiers. */
	public static Map<TrackedItem, ItemSetting> defaults(Set<ContractTier> ticked)
	{
		Map<TrackedItem, ItemSetting> settings = new EnumMap<>(TrackedItem.class);
		for (TrackedItem item : TrackedItem.values())
		{
			settings.put(item, item.defaultSetting(ticked));
		}
		return settings;
	}

	public static Map<TrackedItem, ItemSetting> parse(String text)
	{
		return parse(text, ALL_TIERS);
	}

	/** Parses the config text; items without a valid line get the defaults for the ticked tiers. */
	public static Map<TrackedItem, ItemSetting> parse(String text, Set<ContractTier> ticked)
	{
		Map<TrackedItem, ItemSetting> settings = defaults(ticked);
		if (text == null)
		{
			return settings;
		}
		for (String raw : text.split("\\r?\\n"))
		{
			String line = raw.trim();
			if (line.isEmpty() || line.startsWith("#"))
			{
				continue;
			}
			int eq = line.indexOf('=');
			if (eq < 0)
			{
				log.debug("Skipping keep line without '=': {}", line);
				continue;
			}
			Optional<TrackedItem> item = TrackedItem.byName(line.substring(0, eq));
			if (!item.isPresent())
			{
				log.debug("Skipping keep line for an unknown item: {}", line);
				continue;
			}
			ItemSetting setting = parseValue(line.substring(eq + 1).trim());
			if (setting == null)
			{
				log.debug("Skipping keep line with a bad amount: {}", line);
				continue;
			}
			settings.put(item.get(), setting);
		}
		return settings;
	}

	public static String defaultText()
	{
		return format(defaults());
	}

	/** Writes settings back as config text, one line per item in table order. */
	public static String format(Map<TrackedItem, ItemSetting> settings)
	{
		StringJoiner lines = new StringJoiner("\n");
		for (TrackedItem item : TrackedItem.values())
		{
			ItemSetting setting = settings.getOrDefault(item, item.defaultSetting(ALL_TIERS));
			String prefix = setting.getMode() == ItemMode.CONTRACT_ONLY ? CONTRACT + " " : "";
			lines.add(item.getDisplayName() + " = " + prefix + setting.getKeep());
		}
		return lines.toString();
	}

	private static ItemSetting parseValue(String value)
	{
		ItemMode mode = ItemMode.WITHDRAWABLE;
		if (value.toLowerCase(Locale.ROOT).startsWith(CONTRACT))
		{
			mode = ItemMode.CONTRACT_ONLY;
			value = value.substring(CONTRACT.length()).trim();
		}
		if (!value.matches("\\d{1,9}"))
		{
			return null;
		}
		return new ItemSetting(mode, Integer.parseInt(value));
	}
}
