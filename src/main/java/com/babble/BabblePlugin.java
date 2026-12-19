package com.babble;

import com.google.inject.Provides;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.Player;
import net.runelite.api.Tile;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.ClientTick;
import net.runelite.api.events.ItemSpawned;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.events.OverheadTextChanged;
import net.runelite.api.events.ScriptCallbackEvent;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.Text;

@PluginDescriptor(
	name = "Babble",
	description = "Mask words in chat, dialog, drops, and menus by replacing them with your own text",
	tags = {"chat", "replace", "mask", "translate", "text", "filter"}
)
public class BabblePlugin extends Plugin
{
	private static final int SOUND_DEBOUNCE_MS = 300;

	@Inject
	private Client client;

	@Inject
	private BabbleConfig config;

	@Inject
	private ReplacementEngine engine;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private BabbleGroundOverlay groundOverlay;

	@Inject
	private ItemManager itemManager;

	private long lastSoundMs;
	private String lastDialogSoundKey = "";
	private final Map<Integer, CachedTranslation> widgetCache = new HashMap<>();

	@Override
	protected void startUp()
	{
		engine.update(config.replacements());
		overlayManager.add(groundOverlay);
		client.refreshChat();
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(groundOverlay);
		lastDialogSoundKey = "";
		widgetCache.clear();
		client.refreshChat();
	}

	@Provides
	BabbleConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(BabbleConfig.class);
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!BabbleConfig.GROUP.equals(event.getGroup()))
		{
			return;
		}

		engine.update(config.replacements());
		client.refreshChat();
	}

	@Subscribe
	public void onScriptCallbackEvent(ScriptCallbackEvent event)
	{
		if (!"chatFilterCheck".equals(event.getEventName()) || engine.isEmpty())
		{
			return;
		}

		int[] intStack = client.getIntStack();
		int intStackSize = client.getIntStackSize();
		Object[] objectStack = client.getObjectStack();
		int objectStackSize = client.getObjectStackSize();

		final int messageType = intStack[intStackSize - 2];
		String message = (String) objectStack[objectStackSize - 1];
		ChatMessageType type = ChatMessageType.of(messageType);

		if (!shouldTranslateChat(type, message))
		{
			return;
		}

		ApplyResult result = engine.apply(message, config.highlightChat(), config.highlightColor());
		if (result.isChanged())
		{
			objectStack[objectStackSize - 1] = result.getText();
		}
	}

	@Subscribe
	public void onChatMessage(ChatMessage chatMessage)
	{
		if (engine.isEmpty() || !config.playSound())
		{
			return;
		}

		if (shouldTranslateChat(chatMessage.getType(), chatMessage.getMessage())
			&& engine.matches(chatMessage.getMessage()))
		{
			playSound();
		}
	}

	@Subscribe
	public void onOverheadTextChanged(OverheadTextChanged event)
	{
		if (!config.translateOverhead() || engine.isEmpty() || event.getOverheadText() == null)
		{
			return;
		}

		ApplyResult result = engine.apply(event.getOverheadText());
		if (result.isChanged())
		{
			event.getActor().setOverheadText(result.getText());
			playSound();
		}
	}

	@Subscribe
	public void onClientTick(ClientTick event)
	{
		if (!config.translateDialog() || engine.isEmpty())
		{
			return;
		}

		translateWidget(client.getWidget(InterfaceID.ChatLeft.TEXT), true);
		translateWidget(client.getWidget(InterfaceID.ChatLeft.NAME), false);
		translateWidget(client.getWidget(InterfaceID.ChatRight.TEXT), true);
		translateWidget(client.getWidget(InterfaceID.ChatRight.NAME), false);
		translateWidget(client.getWidget(InterfaceID.ChatBoth.TEXT), true);
		translateWidget(client.getWidget(InterfaceID.ChatBoth.NAMES), false);
		translateWidget(client.getWidget(InterfaceID.Objectbox.TEXT), true);
		translateWidget(client.getWidget(InterfaceID.ObjectboxDouble.TEXT), true);
		translateWidgetTree(client.getWidget(InterfaceID.Chatmenu.OPTIONS), true);
	}

	@Subscribe
	public void onMenuEntryAdded(MenuEntryAdded event)
	{
		if (engine.isEmpty())
		{
			return;
		}

		MenuEntry entry = event.getMenuEntry();
		boolean groundItem = isGroundItem(entry.getType());
		if (groundItem)
		{
			if (!config.translateDrops() && !config.translateMenus())
			{
				return;
			}
		}
		else if (!config.translateMenus())
		{
			return;
		}

		String target = entry.getTarget();
		if (target != null)
		{
			ApplyResult result = engine.apply(target);
			if (result.isChanged())
			{
				entry.setTarget(result.getText());
			}
		}

		if (config.translateMenus())
		{
			String option = entry.getOption();
			if (option != null)
			{
				ApplyResult result = engine.apply(option);
				if (result.isChanged())
				{
					entry.setOption(result.getText());
				}
			}
		}
	}

	@Subscribe
	public void onItemSpawned(ItemSpawned event)
	{
		if (!config.translateDrops() || !config.playSound() || engine.isEmpty())
		{
			return;
		}

		Player local = client.getLocalPlayer();
		Tile tile = event.getTile();
		if (local == null || tile == null || !local.getWorldLocation().equals(tile.getWorldLocation()))
		{
			return;
		}

		String name = itemManager.getItemComposition(event.getItem().getId()).getName();
		if (engine.matches(name))
		{
			playSound();
		}
	}

	boolean shouldTranslateChat(ChatMessageType type, String message)
	{
		switch (type)
		{
			case PUBLICCHAT:
			case MODCHAT:
			case PRIVATECHAT:
			case MODPRIVATECHAT:
			case PRIVATECHATOUT:
			case AUTOTYPER:
			case FRIENDSCHAT:
			case CLAN_CHAT:
			case CLAN_GUEST_CHAT:
			case CLAN_GIM_CHAT:
				return config.translatePlayerChat();
			case NPC_SAY:
				return config.translateNpcText();
			case DIALOG:
			case MESBOX:
				return config.translateDialog() || config.translateNpcText();
			case ITEM_EXAMINE:
			case NPC_EXAMINE:
			case OBJECT_EXAMINE:
				return config.translateExamine();
			case GAMEMESSAGE:
			case ENGINE:
			case SPAM:
			case CONSOLE:
			case BROADCAST:
			case CLAN_MESSAGE:
			case CLAN_GUEST_MESSAGE:
			case CLAN_GIM_MESSAGE:
			case FRIENDSCHATNOTIFICATION:
				return config.translateGameMessages() || (config.translateDrops() && isLootMessage(message));
			default:
				return config.translateGameMessages();
		}
	}

	private static boolean isLootMessage(String message)
	{
		if (message == null)
		{
			return false;
		}

		String plain = Text.removeTags(message).toLowerCase(Locale.ROOT);
		return plain.contains("valuable drop:")
			|| plain.contains("untradeable drop:")
			|| plain.contains("you receive a drop:")
			|| plain.contains("received a drop")
			|| plain.contains("you got a ")
			|| plain.contains("you got some ");
	}

	private static boolean isGroundItem(MenuAction type)
	{
		switch (type)
		{
			case GROUND_ITEM_FIRST_OPTION:
			case GROUND_ITEM_SECOND_OPTION:
			case GROUND_ITEM_THIRD_OPTION:
			case GROUND_ITEM_FOURTH_OPTION:
			case GROUND_ITEM_FIFTH_OPTION:
			case WIDGET_TARGET_ON_GROUND_ITEM:
			case EXAMINE_ITEM_GROUND:
				return true;
			default:
				return false;
		}
	}

	private void translateWidget(Widget widget, boolean sound)
	{
		if (widget == null || widget.isHidden())
		{
			return;
		}

		String text = widget.getText();
		if (text == null || text.isEmpty())
		{
			return;
		}

		int id = widget.getId();
		CachedTranslation cached = widgetCache.get(id);
		String source = text;
		if (cached != null && cached.isViewOf(text))
		{
			source = cached.original;
		}

		ApplyResult result = engine.apply(source);
		if (!result.isChanged())
		{
			widgetCache.remove(id);
			return;
		}

		widgetCache.put(id, new CachedTranslation(source, result.getText()));
		widget.setText(result.getText());
		if (sound && !source.equals(lastDialogSoundKey))
		{
			lastDialogSoundKey = source;
			playSound();
		}
	}

	private static final class CachedTranslation
	{
		private final String original;
		private final String translated;

		private CachedTranslation(String original, String translated)
		{
			this.original = original;
			this.translated = translated;
		}

		private boolean isViewOf(String current)
		{
			return current.equals(original) || current.equals(translated);
		}
	}

	private void translateWidgetTree(Widget widget, boolean sound)
	{
		if (widget == null || widget.isHidden())
		{
			return;
		}

		translateWidget(widget, sound);

		Widget[] children = widget.getStaticChildren();
		if (children != null)
		{
			for (Widget child : children)
			{
				translateWidgetTree(child, sound);
			}
		}

		Widget[] dynamic = widget.getDynamicChildren();
		if (dynamic != null)
		{
			for (Widget child : dynamic)
			{
				translateWidgetTree(child, sound);
			}
		}
	}

	private boolean inBossRegion()
	{
		Player local = client.getLocalPlayer();
		if (local == null)
		{
			return false;
		}

		WorldView worldView = local.getWorldView();
		if (worldView == null)
		{
			return false;
		}

		int regionId = WorldPoint.fromLocalInstance(client, local.getLocalLocation()).getRegionID();
		return BossRegion.isBanned(worldView, regionId);
	}

	private void playSound()
	{
		if (!config.playSound() || inBossRegion())
		{
			return;
		}

		long now = System.currentTimeMillis();
		if (now - lastSoundMs < SOUND_DEBOUNCE_MS)
		{
			return;
		}
		lastSoundMs = now;

		BabbleSound sound = config.sound();
		int id = sound == BabbleSound.CUSTOM ? config.customSoundId() : sound.getId();
		if (id >= 0)
		{
			client.playSoundEffect(id);
		}
	}
}
