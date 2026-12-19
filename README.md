# Babble

Babble is a RuneLite plugin that masks words and phrases anywhere they show up, replacing them with text you pick. `Gielinor` can become `RuneScape`, `Abyssal whip` can become `Sausage Link`, and you can add as many pairs as you want.

Open the plugin settings and add one pair per line:

```
Gielinor = RuneScape
Abyssal whip = Sausage Link
gold => dirt
```

`=`, `=>`, and `|` all work as separators. Lines starting with `#` are comments. Matching is case-insensitive and uses the longest pair first, so `Abyssal whip` wins over `whip`. Each match is replaced once: `Lumbridge = Gielinor` plus `Gielinor = RuneScape` turns Lumbridge into Gielinor, not RuneScape. A/an in front of a match is rewritten for the new sound (`an Abyssal whip` → `a Sausage Link`); it is dropped when the replacement is plural and added when a plural becomes singular.

## Where it translates

Each of these can be turned on or off:

- **Player chat** — public, private, friends, and clan chat
- **Game messages** — server chat (loot broadcasts, skill messages, and similar)
- **NPC chat** — NPC speech in the chat box
- **NPC / player dialog** — chathead dialog and option menus
- **Overhead text** — speech bubbles above players and NPCs
- **Drops** — ground item names, take/examine menus on drops, and loot chat lines. Translated drop names are drawn in the highlight color; if the Ground Items plugin is also showing names you will see both.
- **Examine text** — item, NPC, and object examines
- **Menus** — right-click and left-click names for items, NPCs, and objects

## Chat highlighting and sound

Enable **Highlight masked words** to color replacements in the chat box. Enable **Play sound** to hear a game sound effect when a translated word appears in chat, dialog, overhead text, or a drop at your feet. Pick a preset sound or a custom sound ID. Sounds do not play in boss regions (Inferno, ToB, ToA, and the same list Watchdog uses).

## Run locally

RuneLite plugins need **JDK 11**. Gradle 8.10 will not start on JDK 25 (`Unsupported class file major version 69`). Leave system `JAVA_HOME` on 25 if you want; point this shell at 11 instead:

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\jdk-11.0.33.1+1"
$env:Path = "$env:JAVA_HOME\bin;" + $env:Path
.\gradlew run
```

Log in with a [Jagex account](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts), enable **Babble** in the plugin sidebar, then:

- Add a replacement such as `Gielinor = RuneScape` and look for it in game chat
- Toggle **Highlight masked words** and confirm the replacement is colored
- Enable **Play sound** and trigger a translated chat line
- Drop or pick up a renamed item and check the ground name plus the Take menu
- Talk to an NPC and confirm dialog text is rewritten
- Turn off individual areas under **Where to translate** and confirm those stay original
