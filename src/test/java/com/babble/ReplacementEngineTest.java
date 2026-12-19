package com.babble;

import java.awt.Color;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ReplacementEngineTest
{
	private ReplacementEngine engine;

	@Before
	public void setUp()
	{
		engine = new ReplacementEngine();
		engine.update("Gielinor = RuneScape\nAbyssal whip = Sausage Link");
	}

	@Test
	public void replacesConfiguredWords()
	{
		ApplyResult result = engine.apply("Welcome to Gielinor");
		assertTrue(result.isChanged());
		assertEquals("Welcome to RuneScape", visible(result));
	}

	@Test
	public void replacesPhrasesCaseInsensitively()
	{
		ApplyResult result = engine.apply("I just got an ABYSSAL WHIP!");
		assertEquals("I just got a Sausage Link!", visible(result));
	}

	@Test
	public void prefersLongestMatch()
	{
		engine.update("whip = noodle\nAbyssal whip = Sausage Link");
		ApplyResult result = engine.apply("Abyssal whip");
		assertEquals("Sausage Link", visible(result));
	}

	@Test
	public void ignoresWordsInsideColorTags()
	{
		ApplyResult result = engine.apply("<col=ff9040>hello</col> Gielinor");
		assertEquals("<col=ff9040>hello</col> RuneScape", visible(result));
	}

	@Test
	public void wrapsHighlightedReplacements()
	{
		ApplyResult result = engine.apply("Gielinor", true, new Color(255, 0, 0));
		assertEquals("<col=ff0000>RuneScape</col>", visible(result));
	}

	@Test
	public void respectsWordBoundaries()
	{
		engine.update("cat = dog");
		assertEquals("catch", visible(engine.apply("catch")));
		assertEquals("dog", visible(engine.apply("cat")));
	}

	@Test
	public void parsesEqualsPipeAndArrow()
	{
		Map<String, String> parsed = ReplacementEngine.parse(
			"Gielinor = RuneScape\nAbyssal whip => Sausage Link\ngold | dirt");
		assertEquals("RuneScape", parsed.get("gielinor"));
		assertEquals("Sausage Link", parsed.get("abyssal whip"));
		assertEquals("dirt", parsed.get("gold"));
	}

	@Test
	public void skipsCommentsAndBlankLines()
	{
		engine.update("# ignore me\n\nGielinor = RuneScape");
		assertTrue(engine.matches("Gielinor"));
		assertFalse(engine.matches("ignore"));
	}

	@Test
	public void laterLinesOverrideEarlierOnes()
	{
		engine.update("whip = first\nwhip = second");
		assertEquals("second", visible(engine.apply("whip")));
	}

	@Test
	public void replacesMultipleWordsInOneString()
	{
		ApplyResult result = engine.apply("Gielinor has an Abyssal whip");
		assertEquals("RuneScape has a Sausage Link", visible(result));
		assertEquals(2, result.getMatchCount());
	}

	@Test
	public void doesNotApplyReplacementsTransitively()
	{
		engine.update(
			"Gielinor=Runescape\nAbyssal whip = Sausage Link\nLumbridge=Gielinor");

		assertEquals("Gielinor", visible(engine.apply("Lumbridge")));
		assertEquals("Runescape", visible(engine.apply("Gielinor")));
		assertEquals("Gielinor and Runescape", visible(engine.apply("Lumbridge and Gielinor")));
		assertEquals("Sausage Link", visible(engine.apply("Abyssal whip")));
	}

	@Test
	public void doesNotRetranslateItsOwnOutput()
	{
		engine.update("Gielinor=Runescape\nLumbridge=Gielinor");

		String once = engine.apply("Lumbridge").getText();
		assertEquals("Gielinor", visible(once));
		assertEquals("Gielinor", visible(engine.apply(once)));
	}

	@Test
	public void emptyConfigDoesNothing()
	{
		engine.update("");
		assertTrue(engine.isEmpty());
		assertFalse(engine.matches("Gielinor"));
		assertEquals("Gielinor", visible(engine.apply("Gielinor")));
	}

	@Test
	public void switchesAAndAnToMatchReplacementSound()
	{
		engine.update("Abyssal whip = Sausage Link\nsword = Abyssal dagger");
		assertEquals("a Sausage Link", visible(engine.apply("an Abyssal whip")));
		assertEquals("A Sausage Link", visible(engine.apply("An Abyssal whip")));
		assertEquals("an Abyssal dagger", visible(engine.apply("a sword")));
	}

	@Test
	public void dropsArticleWhenReplacementIsPlural()
	{
		engine.update("cow = cows");
		assertEquals("cows", visible(engine.apply("a cow")));
		assertEquals("Cows", visible(engine.apply("A cow")));
		assertEquals("the cows", visible(engine.apply("the cow")));
	}

	@Test
	public void insertsArticleWhenReplacementIsSingular()
	{
		engine.update("cows = cow");
		assertEquals("a cow", visible(engine.apply("cows")));
		assertEquals("A cow", visible(engine.apply("Cows")));
		assertEquals("the cow", visible(engine.apply("the cows")));
		assertEquals("a cow", visible(engine.apply("some cows")));
	}

	private static String visible(ApplyResult result)
	{
		return visible(result.getText());
	}

	private static String visible(String text)
	{
		return ReplacementEngine.stripMarker(text);
	}
}
