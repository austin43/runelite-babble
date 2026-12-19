package com.babble;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;

@ConfigGroup(BabbleConfig.GROUP)
public interface BabbleConfig extends Config
{
	String GROUP = "babble";

	@ConfigSection(
		name = "Replacements",
		description = "Words and phrases to mask",
		position = 0
	)
	String replacementsSection = "replacementsSection";

	@ConfigSection(
		name = "Where to translate",
		description = "Which parts of the game Babble should rewrite",
		position = 1
	)
	String areasSection = "areasSection";

	@ConfigSection(
		name = "Chat highlighting",
		description = "Color masked words in the chat box",
		position = 2
	)
	String highlightSection = "highlightSection";

	@ConfigSection(
		name = "Sound",
		description = "Play a sound when a translated word appears",
		position = 3
	)
	String soundSection = "soundSection";

	@ConfigItem(
		keyName = "replacements",
		name = "Word replacements",
		description = "One pair per line: original = replacement. Also accepts original => replacement or original | replacement. Lines starting with # are comments.",
		position = 0,
		section = replacementsSection
	)
	default String replacements()
	{
		return "Gielinor = RuneScape\nAbyssal whip = Sausage Link";
	}

	@ConfigItem(
		keyName = "translatePlayerChat",
		name = "Player chat",
		description = "Public, private, friends, and clan chat",
		position = 0,
		section = areasSection
	)
	default boolean translatePlayerChat()
	{
		return true;
	}

	@ConfigItem(
		keyName = "translateGameMessages",
		name = "Game messages",
		description = "Server messages in the chat box (loot broadcasts, skill messages, and similar)",
		position = 1,
		section = areasSection
	)
	default boolean translateGameMessages()
	{
		return true;
	}

	@ConfigItem(
		keyName = "translateNpcText",
		name = "NPC chat",
		description = "NPC speech that appears in the chat box",
		position = 2,
		section = areasSection
	)
	default boolean translateNpcText()
	{
		return true;
	}

	@ConfigItem(
		keyName = "translateDialog",
		name = "NPC / player dialog",
		description = "Chathead dialog, continue-text, and dialog option menus",
		position = 3,
		section = areasSection
	)
	default boolean translateDialog()
	{
		return true;
	}

	@ConfigItem(
		keyName = "translateOverhead",
		name = "Overhead text",
		description = "Speech bubbles above players and NPCs",
		position = 4,
		section = areasSection
	)
	default boolean translateOverhead()
	{
		return true;
	}

	@ConfigItem(
		keyName = "translateDrops",
		name = "Drops",
		description = "Ground item names, take/examine menus on drops, and loot chat lines",
		position = 5,
		section = areasSection
	)
	default boolean translateDrops()
	{
		return true;
	}

	@ConfigItem(
		keyName = "translateExamine",
		name = "Examine text",
		description = "Item, NPC, and object examine messages",
		position = 6,
		section = areasSection
	)
	default boolean translateExamine()
	{
		return true;
	}

	@ConfigItem(
		keyName = "translateMenus",
		name = "Menus",
		description = "Right-click and left-click menu names for items, NPCs, and objects",
		position = 7,
		section = areasSection
	)
	default boolean translateMenus()
	{
		return true;
	}

	@ConfigItem(
		keyName = "highlightChat",
		name = "Highlight masked words",
		description = "Color replacements in the chat box so you can see what was translated",
		position = 0,
		section = highlightSection
	)
	default boolean highlightChat()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "highlightColor",
		name = "Highlight color",
		description = "Color used for masked words in chat",
		position = 1,
		section = highlightSection
	)
	default Color highlightColor()
	{
		return new Color(255, 200, 0);
	}

	@ConfigItem(
		keyName = "playSound",
		name = "Play sound",
		description = "Play a sound effect when a translated word appears in chat, dialog, overhead text, or a drop at your feet. Disabled in boss regions.",
		position = 0,
		section = soundSection
	)
	default boolean playSound()
	{
		return false;
	}

	@ConfigItem(
		keyName = "sound",
		name = "Sound effect",
		description = "Which game sound to play",
		position = 1,
		section = soundSection
	)
	default BabbleSound sound()
	{
		return BabbleSound.UI_BOOP;
	}

	@Range(min = 0, max = 20000)
	@ConfigItem(
		keyName = "customSoundId",
		name = "Custom sound ID",
		description = "Used when Sound effect is set to Custom ID",
		position = 2,
		section = soundSection
	)
	default int customSoundId()
	{
		return 2266;
	}
}
