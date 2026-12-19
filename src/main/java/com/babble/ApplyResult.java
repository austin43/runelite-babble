package com.babble;

final class ApplyResult
{
	private final String text;
	private final int matchCount;

	ApplyResult(String text, int matchCount)
	{
		this.text = text;
		this.matchCount = matchCount;
	}

	static ApplyResult unchanged(String text)
	{
		return new ApplyResult(text == null ? "" : text, 0);
	}

	String getText()
	{
		return text;
	}

	int getMatchCount()
	{
		return matchCount;
	}

	boolean isChanged()
	{
		return matchCount > 0;
	}
}
