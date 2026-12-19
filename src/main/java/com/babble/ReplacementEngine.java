package com.babble;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.inject.Singleton;

/**
 * Parses {@code original = replacement} lines and rewrites strings, longest match first.
 * Color tags ({@code <col=...>}) are left untouched so existing chat/menu colors stay intact.
 * Replacements are simultaneous: output text is never fed back through the rules, so
 * {@code Lumbridge = Gielinor} plus {@code Gielinor = RuneScape} does not turn Lumbridge into RuneScape.
 */
@Singleton
class ReplacementEngine
{
	static final char MARKER = '\u200B';

	private static final Pattern LINE_SEPARATOR = Pattern.compile("\\r?\\n");
	private static final Pattern PAIR = Pattern.compile("\\s*(?:=>|=|\\|)\\s*");

	private volatile Pattern pattern;
	private volatile Map<String, String> lookup = Collections.emptyMap();

	synchronized void update(String configText)
	{
		Map<String, String> parsed = parse(configText);
		if (parsed.isEmpty())
		{
			this.lookup = Collections.emptyMap();
			this.pattern = null;
			return;
		}

		List<String> finds = new ArrayList<>(parsed.keySet());
		finds.sort((a, b) -> Integer.compare(b.length(), a.length()));

		StringBuilder alternation = new StringBuilder();
		for (String find : finds)
		{
			if (alternation.length() > 0)
			{
				alternation.append('|');
			}
			alternation.append(Pattern.quote(find));
		}

		this.lookup = parsed;
		this.pattern = Pattern.compile(
			"(<[^>]+>)|(?<!" + MARKER + ")(?<!\\w)(" + alternation + ")(?!\\w)",
			Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
	}

	static String stripMarker(String text)
	{
		if (text == null || text.indexOf(MARKER) < 0)
		{
			return text;
		}
		return text.replace(String.valueOf(MARKER), "");
	}

	boolean isEmpty()
	{
		return pattern == null;
	}

	boolean matches(String input)
	{
		if (isEmpty() || input == null || input.isEmpty())
		{
			return false;
		}

		Matcher matcher = pattern.matcher(input);
		while (matcher.find())
		{
			if (matcher.group(2) != null)
			{
				return true;
			}
		}
		return false;
	}

	ApplyResult apply(String input)
	{
		return apply(input, false, null);
	}

	ApplyResult apply(String input, boolean highlight, Color highlightColor)
	{
		if (isEmpty() || input == null || input.isEmpty())
		{
			return ApplyResult.unchanged(input);
		}

		Matcher matcher = pattern.matcher(input);
		if (!matcher.find())
		{
			return ApplyResult.unchanged(input);
		}

		matcher.reset();
		StringBuilder out = new StringBuilder(input.length());
		int last = 0;
		int count = 0;
		while (matcher.find())
		{
			String tag = matcher.group(1);
			if (tag != null)
			{
				out.append(input, last, matcher.start());
				out.append(tag);
				last = matcher.end();
				continue;
			}

			String found = matcher.group(2);
			String replacement = lookup.get(found.toLowerCase(Locale.ROOT));
			if (replacement == null)
			{
				out.append(input, last, matcher.end());
				last = matcher.end();
				continue;
			}

			out.append(input, last, matcher.start());
			// Marker sits immediately before the replacement so a later pass will not
			// treat that output as a new input (Lumbridge -> Gielinor stays Gielinor).
			String rendered = highlight
				? wrap(MARKER + replacement, highlightColor)
				: (MARKER + replacement);
			ArticleFixer.attach(out, found, rendered);
			last = matcher.end();
			count++;
		}
		out.append(input, last, input.length());
		return count == 0 ? ApplyResult.unchanged(input) : new ApplyResult(out.toString(), count);
	}

	static Map<String, String> parse(String configText)
	{
		if (configText == null || configText.isEmpty())
		{
			return Collections.emptyMap();
		}

		Map<String, String> map = new LinkedHashMap<>();
		for (String rawLine : LINE_SEPARATOR.split(configText))
		{
			String line = rawLine.trim();
			if (line.isEmpty() || line.startsWith("#"))
			{
				continue;
			}

			String[] parts = PAIR.split(line, 2);
			if (parts.length != 2)
			{
				continue;
			}

			String find = parts[0].trim();
			String replace = parts[1].trim();
			if (find.isEmpty() || find.equalsIgnoreCase(replace))
			{
				continue;
			}

			map.put(find.toLowerCase(Locale.ROOT), replace);
		}
		return map;
	}

	private static String wrap(String text, Color color)
	{
		if (color == null)
		{
			return text;
		}
		int rgb = color.getRGB() & 0xFFFFFF;
		return "<col=" + String.format("%06x", rgb) + ">" + text + "</col>";
	}
}
