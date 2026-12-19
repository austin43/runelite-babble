package com.babble;

public enum BabbleSound
{
	UI_BOOP("UI boop", 2266),
	ITEM_DROP("Item drop", 2739),
	ITEM_PICKUP("Item pickup", 2582),
	GE_COIN("Coin tinkle", 3924),
	TOWN_CRIER("Town crier bell", 3813),
	TELEPORT("Teleport", 200),
	CUSTOM("Custom ID", -1);

	private final String label;
	private final int id;

	BabbleSound(String label, int id)
	{
		this.label = label;
		this.id = id;
	}

	int getId()
	{
		return id;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
