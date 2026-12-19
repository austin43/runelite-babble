package com.babble;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Rewrites the article in front of a replacement when number or leading sound changes:
 * {@code an Abyssal whip} → {@code a Sausage Link}, {@code a cow} → {@code cows},
 * {@code cows} → {@code a cow}.
 */
final class ArticleFixer
{
	private static final Set<String> DETERMINERS = new HashSet<>(Arrays.asList(
		"the", "a", "an", "some", "any", "this", "that", "these", "those",
		"my", "your", "his", "her", "its", "our", "their", "one", "each",
		"every", "no", "many", "few", "several", "both", "all", "half",
		"whose", "which", "what", "another", "other"
	));

	private static final Set<String> SAME_BOTH_NUMBERS = new HashSet<>(Arrays.asList(
		"sheep", "deer", "fish", "moose", "series", "species", "aircraft", "you", "staff"
	));

	private static final Set<String> IRREGULAR_PLURALS = new HashSet<>(Arrays.asList(
		"men", "women", "children", "people", "geese", "mice", "dice", "teeth", "feet",
		"oxen", "lice", "wolves", "knives", "lives", "leaves", "elves", "calves",
		"thieves", "loaves", "potatoes", "tomatoes", "heroes", "echoes", "crises",
		"phenomena", "cacti", "fungi", "alumni"
	));

	private static final Set<String> IRREGULAR_SINGULARS = new HashSet<>(Arrays.asList(
		"man", "woman", "child", "person", "goose", "mouse", "die", "tooth", "foot",
		"ox", "louse", "wolf", "knife", "life", "leaf", "elf", "calf", "thief",
		"loaf", "potato", "tomato", "hero", "echo", "crisis", "phenomenon",
		"cactus", "fungus", "alumnus"
	));

	private static final Set<String> SINGULAR_S = new HashSet<>(Arrays.asList(
		"this", "his", "always", "perhaps", "chaos", "atlas", "gas", "bus", "plus",
		"bonus", "canvas", "lens", "news"
	));

	private static final String VOWEL_ACRONYM = "AEFHILMNORSX";

	enum Number
	{
		SINGULAR,
		PLURAL,
		UNKNOWN
	}

	private ArticleFixer()
	{
	}

	static void attach(StringBuilder out, String originalNoun, String renderedReplacement)
	{
		String visible = visibleNoun(renderedReplacement);
		Number from = numberOf(originalNoun);
		Number to = numberOf(visible);
		boolean vowel = startsWithVowelSound(visible);
		Suffix suffix = parseSuffix(out);

		if (suffix.article != null && isAOrAn(suffix.article))
		{
			if (from == Number.SINGULAR && to == Number.PLURAL)
			{
				dropArticle(out, suffix, renderedReplacement);
				return;
			}
			replaceArticle(out, suffix, aAn(vowel, suffix.article));
			out.append(renderedReplacement);
			return;
		}

		if (suffix.article != null && equalsIgnoreCase(suffix.article, "some")
			&& from == Number.PLURAL && to == Number.SINGULAR)
		{
			replaceArticle(out, suffix, aAn(vowel, suffix.article));
			out.append(renderedReplacement);
			return;
		}

		if (from == Number.PLURAL && to == Number.SINGULAR && !suffix.hasDeterminer)
		{
			insertArticle(out, suffix, vowel, originalNoun, renderedReplacement);
			return;
		}

		out.append(renderedReplacement);
	}

	static Number numberOf(String phrase)
	{
		String word = lastWord(phrase);
		if (word.isEmpty())
		{
			return Number.UNKNOWN;
		}

		String lower = word.toLowerCase(Locale.ROOT);
		if (SAME_BOTH_NUMBERS.contains(lower) || SINGULAR_S.contains(lower))
		{
			return Number.UNKNOWN;
		}
		if (IRREGULAR_PLURALS.contains(lower))
		{
			return Number.PLURAL;
		}
		if (IRREGULAR_SINGULARS.contains(lower))
		{
			return Number.SINGULAR;
		}
		if (lower.endsWith("ss") || lower.endsWith("us") || lower.endsWith("is")
			|| lower.endsWith("ous") || lower.endsWith("as"))
		{
			return Number.SINGULAR;
		}
		if (lower.endsWith("s") && lower.length() > 1)
		{
			return Number.PLURAL;
		}
		return Number.SINGULAR;
	}

	static boolean startsWithVowelSound(String phrase)
	{
		String word = firstWord(phrase);
		if (word.isEmpty())
		{
			return false;
		}

		if (isAcronym(word))
		{
			return VOWEL_ACRONYM.indexOf(Character.toUpperCase(word.charAt(0))) >= 0;
		}

		String w = word.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
		if (w.isEmpty())
		{
			return false;
		}

		if (w.startsWith("hour") || w.startsWith("honest") || w.startsWith("honour")
			|| w.startsWith("honor") || w.startsWith("heir"))
		{
			return true;
		}

		if (w.startsWith("uni") || w.startsWith("eu") || w.startsWith("one") || w.startsWith("once")
			|| w.startsWith("use") || w.startsWith("useful") || w.startsWith("user"))
		{
			return false;
		}

		char c = w.charAt(0);
		return c == 'a' || c == 'e' || c == 'i' || c == 'o' || c == 'u';
	}

	static String aAn(boolean vowel, String like)
	{
		String base = vowel ? "an" : "a";
		if (like == null || like.isEmpty())
		{
			return base;
		}
		if (like.length() > 1 && allCaps(like))
		{
			return base.toUpperCase(Locale.ROOT);
		}
		if (Character.isUpperCase(like.charAt(0)))
		{
			return Character.toUpperCase(base.charAt(0)) + base.substring(1);
		}
		return base;
	}

	private static void dropArticle(StringBuilder out, Suffix suffix, String renderedReplacement)
	{
		boolean capitalize = shouldCapitalizeAfterDrop(out, suffix);
		out.delete(suffix.articleStart, suffix.articleEnd);
		eatOneLeadingSpace(out, suffix.articleStart);
		if (capitalize)
		{
			out.append(capitalizeVisible(renderedReplacement));
			return;
		}
		out.append(renderedReplacement);
	}

	private static void replaceArticle(StringBuilder out, Suffix suffix, String neu)
	{
		out.replace(suffix.articleStart, suffix.articleEnd, neu);
	}

	private static void insertArticle(StringBuilder out, Suffix suffix, boolean vowel, String originalNoun,
		String renderedReplacement)
	{
		boolean cap = isSentenceStart(out, suffix.insertAt)
			&& !originalNoun.isEmpty()
			&& Character.isUpperCase(originalNoun.charAt(0));
		String article = aAn(vowel, cap ? "A" : "a");
		out.insert(suffix.insertAt, article + " ");
		out.append(renderedReplacement);
	}

	private static Suffix parseSuffix(StringBuilder out)
	{
		int i = out.length();
		while (i > 0)
		{
			char c = out.charAt(i - 1);
			if (Character.isWhitespace(c) || c == ReplacementEngine.MARKER)
			{
				i--;
				continue;
			}
			if (c == '>')
			{
				int open = out.lastIndexOf("<", i - 1);
				if (open < 0)
				{
					break;
				}
				i = open;
				continue;
			}
			break;
		}

		int insertAt = i;
		while (insertAt < out.length() && (Character.isWhitespace(out.charAt(insertAt))
			|| out.charAt(insertAt) == ReplacementEngine.MARKER))
		{
			insertAt++;
		}

		int wordEnd = i;
		int wordStart = i;
		while (wordStart > 0 && isWordChar(out.charAt(wordStart - 1)))
		{
			wordStart--;
		}

		String word = out.substring(wordStart, wordEnd);
		boolean determiner = DETERMINERS.contains(word.toLowerCase(Locale.ROOT));
		boolean article = isAOrAn(word) || equalsIgnoreCase(word, "some");
		return new Suffix(
			article ? wordStart : -1,
			article ? wordEnd : -1,
			article ? word : null,
			determiner,
			insertAt);
	}

	private static boolean isAOrAn(String word)
	{
		return equalsIgnoreCase(word, "a") || equalsIgnoreCase(word, "an");
	}

	private static boolean equalsIgnoreCase(String a, String b)
	{
		return a.equalsIgnoreCase(b);
	}

	private static boolean isWordChar(char c)
	{
		return Character.isLetterOrDigit(c) || c == '_';
	}

	private static boolean allCaps(String word)
	{
		boolean letter = false;
		for (int i = 0; i < word.length(); i++)
		{
			char c = word.charAt(i);
			if (Character.isLetter(c))
			{
				letter = true;
				if (!Character.isUpperCase(c))
				{
					return false;
				}
			}
		}
		return letter;
	}

	private static boolean isAcronym(String word)
	{
		return word.length() <= 6 && allCaps(word);
	}

	private static String firstWord(String phrase)
	{
		String stripped = stripDecorations(phrase).trim();
		int i = 0;
		while (i < stripped.length() && !isWordChar(stripped.charAt(i)))
		{
			i++;
		}
		int j = i;
		while (j < stripped.length() && isWordChar(stripped.charAt(j)))
		{
			j++;
		}
		return stripped.substring(i, j);
	}

	private static String lastWord(String phrase)
	{
		String stripped = stripDecorations(phrase).trim();
		int j = stripped.length();
		while (j > 0 && !isWordChar(stripped.charAt(j - 1)))
		{
			j--;
		}
		int i = j;
		while (i > 0 && isWordChar(stripped.charAt(i - 1)))
		{
			i--;
		}
		return stripped.substring(i, j);
	}

	private static String stripDecorations(String phrase)
	{
		if (phrase == null || phrase.isEmpty())
		{
			return "";
		}
		return ReplacementEngine.stripMarker(phrase).replaceAll("<[^>]+>", "");
	}

	private static String visibleNoun(String renderedReplacement)
	{
		return stripDecorations(renderedReplacement);
	}

	private static boolean shouldCapitalizeAfterDrop(StringBuilder out, Suffix suffix)
	{
		if (!allCaps(suffix.article) && !Character.isUpperCase(suffix.article.charAt(0)))
		{
			return false;
		}
		return isSentenceStart(out, suffix.articleStart);
	}

	private static boolean isSentenceStart(StringBuilder out, int index)
	{
		int i = index;
		while (i > 0)
		{
			char c = out.charAt(i - 1);
			if (Character.isWhitespace(c) || c == ReplacementEngine.MARKER)
			{
				i--;
				continue;
			}
			return c == '.' || c == '!' || c == '?' || c == '"' || c == '\'' || c == '(';
		}
		return true;
	}

	private static void eatOneLeadingSpace(StringBuilder out, int index)
	{
		if (index < out.length() && Character.isWhitespace(out.charAt(index)))
		{
			out.deleteCharAt(index);
		}
	}

	private static String capitalizeVisible(String rendered)
	{
		for (int i = 0; i < rendered.length(); i++)
		{
			char c = rendered.charAt(i);
			if (c == ReplacementEngine.MARKER)
			{
				continue;
			}
			if (c == '<')
			{
				int gt = rendered.indexOf('>', i);
				if (gt < 0)
				{
					break;
				}
				i = gt;
				continue;
			}
			if (Character.isLetter(c))
			{
				return rendered.substring(0, i) + Character.toUpperCase(c) + rendered.substring(i + 1);
			}
		}
		return rendered;
	}

	private static final class Suffix
	{
		private final int articleStart;
		private final int articleEnd;
		private final String article;
		private final boolean hasDeterminer;
		private final int insertAt;

		private Suffix(int articleStart, int articleEnd, String article, boolean hasDeterminer, int insertAt)
		{
			this.articleStart = articleStart;
			this.articleEnd = articleEnd;
			this.article = article;
			this.hasDeterminer = hasDeterminer;
			this.insertAt = insertAt;
		}
	}
}
