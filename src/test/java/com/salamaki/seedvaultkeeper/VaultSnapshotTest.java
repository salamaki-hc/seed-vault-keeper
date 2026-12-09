package com.salamaki.seedvaultkeeper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import java.util.Map;
import org.junit.Test;

public class VaultSnapshotTest
{
	@Test
	public void roundTrip()
	{
		Map<Integer, Integer> vault = new HashMap<>();
		vault.put(5291, 58);
		vault.put(5100, 101);
		assertEquals("5100:101,5291:58", VaultSnapshot.encode(vault));
		assertEquals(vault, VaultSnapshot.decode(VaultSnapshot.encode(vault)));
	}

	@Test
	public void emptyAndJunk()
	{
		assertTrue(VaultSnapshot.decode(null).isEmpty());
		assertTrue(VaultSnapshot.decode("").isEmpty());
		Map<Integer, Integer> partial = VaultSnapshot.decode("5291:58,junk,5100:x,:3");
		assertEquals(1, partial.size());
		assertEquals(Integer.valueOf(58), partial.get(5291));
	}
}
