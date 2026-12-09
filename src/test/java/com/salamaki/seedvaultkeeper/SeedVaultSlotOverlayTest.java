package com.salamaki.seedvaultkeeper;

import static org.junit.Assert.assertEquals;

import net.runelite.client.ui.FontManager;
import org.junit.Test;

public class SeedVaultSlotOverlayTest
{
	@Test
	public void badgeTextsAreDrawableInTheGameFont()
	{
		String spare = SeedVaultSlotOverlay.spareText(24);
		String missing = SeedVaultSlotOverlay.missingText(3);
		assertEquals(-1, FontManager.getRunescapeSmallFont().canDisplayUpTo(spare));
		assertEquals(-1, FontManager.getRunescapeSmallFont().canDisplayUpTo(missing));
		assertEquals("+24", spare);
		assertEquals("-3", missing);
	}
}
