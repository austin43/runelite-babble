package com.babble;

import org.junit.Test;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BossRegionTest
{
	@Test
	public void bansVorkathAndInferno()
	{
		assertTrue(BossRegion.isBanned(9023, false, 0));
		assertTrue(BossRegion.isBanned(9043, true, 0));
		assertTrue(BossRegion.isBanned(9551, false, 0));
	}

	@Test
	public void hydraOnlyWhenInstanced()
	{
		assertTrue(BossRegion.isBanned(5536, true, 0));
		assertFalse(BossRegion.isBanned(5536, false, 0));
	}

	@Test
	public void kalphiteQueenOnlyOnPlaneZero()
	{
		assertTrue(BossRegion.isBanned(13972, false, 0));
		assertFalse(BossRegion.isBanned(13972, false, 1));
	}

	@Test
	public void allowsOverworld()
	{
		assertFalse(BossRegion.isBanned(12850, false, 0));
		assertFalse(BossRegion.isBanned(12597, false, 0));
	}
}
