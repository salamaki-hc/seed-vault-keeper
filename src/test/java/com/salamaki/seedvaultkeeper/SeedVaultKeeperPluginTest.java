package com.salamaki.seedvaultkeeper;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class SeedVaultKeeperPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(SeedVaultKeeperPlugin.class);
		RuneLite.main(args);
	}
}
