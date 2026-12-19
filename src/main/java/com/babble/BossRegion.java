package com.babble;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import net.runelite.api.WorldView;

/**
 * Boss areas where NPC-triggered sounds must not fire. Region IDs match
 * Watchdog's {@code Region} list (plugin-hub review requirement).
 */
enum BossRegion
{
	ALCHEMICAL_HYDRA(true, planes(), 5536),
	VARDORVIS(false, planes(), 4405),
	LEVIATHAN(false, planes(), 8291),
	WHISPERER(false, planes(), 10595),
	SUCELLUS(false, planes(), 12132),
	VORKATH(false, planes(), 9023),
	INFERNO(false, planes(), 9043),
	FIGHT_CAVE(false, planes(), 9551),
	COLOSSEUM(false, planes(), 7216),
	KALPHITE_QUEEN(false, planes(0), 13972),
	COX(false, planes(),
		13136, 13137, 13393, 13138, 13394, 13139, 13395, 13140, 13396,
		13141, 13397, 13145, 13401, 12889),
	TOB(false, planes(), 12613, 13125, 13122, 13123, 13379, 12612, 12611),
	TOA(false, planes(),
		14160, 15698, 15700, 14162, 14164, 15186, 15188, 14674, 14676, 15184, 15696),
	YAMA(false, planes(), 6045),
	DOOM_OF_MOKHAIOTL(false, planes(), 5269, 13668, 14180),
	NIGHTMARE(false, planes(), 15515),
	MUSPAH(false, planes(), 11330),
	MAGGOT_KING(false, planes(), 11645, 11901),
	TFA(false, planes(), 16214, 16726, 16215, 16727, 16216, 16728, 16472, 16471);

	private final boolean onlyInInstance;
	private final Set<Integer> planes;
	private final Set<Integer> regionIds;

	BossRegion(boolean onlyInInstance, Set<Integer> planes, int... regionIds)
	{
		this.onlyInInstance = onlyInInstance;
		this.planes = planes;
		Set<Integer> ids = new HashSet<>();
		for (int id : regionIds)
		{
			ids.add(id);
		}
		this.regionIds = Collections.unmodifiableSet(ids);
	}

	static boolean isBanned(WorldView worldView, int regionId)
	{
		if (worldView == null)
		{
			return false;
		}
		return isBanned(regionId, worldView.isInstance(), worldView.getPlane());
	}

	static boolean isBanned(int regionId, boolean instance, int plane)
	{
		for (BossRegion region : values())
		{
			if (region.onlyInInstance && !instance)
			{
				continue;
			}
			if (!region.planes.isEmpty() && !region.planes.contains(plane))
			{
				continue;
			}
			if (region.regionIds.contains(regionId))
			{
				return true;
			}
		}
		return false;
	}

	private static Set<Integer> planes(int... values)
	{
		if (values.length == 0)
		{
			return Collections.emptySet();
		}
		Set<Integer> planes = new HashSet<>();
		for (int value : values)
		{
			planes.add(value);
		}
		return Collections.unmodifiableSet(planes);
	}
}
