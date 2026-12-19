package com.babble;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ArticleFixerTest
{
	@Test
	public void vowelSoundUsesAn()
	{
		assertTrue(ArticleFixer.startsWithVowelSound("Abyssal"));
		assertTrue(ArticleFixer.startsWithVowelSound("hourglass"));
		assertTrue(ArticleFixer.startsWithVowelSound("NPC"));
		assertTrue(ArticleFixer.startsWithVowelSound("umbrella"));
	}

	@Test
	public void consonantSoundUsesA()
	{
		assertFalse(ArticleFixer.startsWithVowelSound("Sausage Link"));
		assertFalse(ArticleFixer.startsWithVowelSound("RuneScape"));
		assertFalse(ArticleFixer.startsWithVowelSound("university"));
		assertFalse(ArticleFixer.startsWithVowelSound("one"));
	}

	@Test
	public void numberOfDetectsPluralS()
	{
		assertEquals(ArticleFixer.Number.SINGULAR, ArticleFixer.numberOf("Abyssal whip"));
		assertEquals(ArticleFixer.Number.SINGULAR, ArticleFixer.numberOf("Sausage Link"));
		assertEquals(ArticleFixer.Number.PLURAL, ArticleFixer.numberOf("Sausage Links"));
		assertEquals(ArticleFixer.Number.PLURAL, ArticleFixer.numberOf("cows"));
		assertEquals(ArticleFixer.Number.PLURAL, ArticleFixer.numberOf("wolves"));
		assertEquals(ArticleFixer.Number.SINGULAR, ArticleFixer.numberOf("wolf"));
	}

	@Test
	public void aAnPreservesCase()
	{
		assertEquals("a", ArticleFixer.aAn(false, "an"));
		assertEquals("An", ArticleFixer.aAn(true, "A"));
		assertEquals("AN", ArticleFixer.aAn(true, "AN"));
		assertEquals("A", ArticleFixer.aAn(false, "An"));
	}
}
