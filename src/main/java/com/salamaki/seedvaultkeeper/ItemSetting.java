package com.salamaki.seedvaultkeeper;

import lombok.Value;

/** How one tracked item is treated: badged or contract only, and how many to keep in the vault. */
@Value
public class ItemSetting
{
	ItemMode mode;
	int keep;
}
