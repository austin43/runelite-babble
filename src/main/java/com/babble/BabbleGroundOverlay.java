package com.babble;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.List;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.ItemLayer;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.Tile;
import net.runelite.api.TileItem;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.TextComponent;

class BabbleGroundOverlay extends Overlay
{
	private final Client client;
	private final BabbleConfig config;
	private final ReplacementEngine engine;
	private final ItemManager itemManager;
	private final TextComponent textComponent = new TextComponent();

	@Inject
	BabbleGroundOverlay(BabblePlugin plugin, Client client, BabbleConfig config,
		ReplacementEngine engine, ItemManager itemManager)
	{
		super(plugin);
		this.client = client;
		this.config = config;
		this.engine = engine;
		this.itemManager = itemManager;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
		setPriority(PRIORITY_MED);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.translateDrops() || engine.isEmpty() || client.getGameState() != GameState.LOGGED_IN)
		{
			return null;
		}

		WorldView worldView = client.getTopLevelWorldView();
		if (worldView == null)
		{
			return null;
		}

		Tile[][][] tiles = worldView.getScene().getTiles();
		if (tiles == null)
		{
			return null;
		}

		int plane = worldView.getPlane();
		if (plane < 0 || plane >= tiles.length || tiles[plane] == null)
		{
			return null;
		}

		Tile[][] planeTiles = tiles[plane];
		Color color = config.highlightChat() ? config.highlightColor() : Color.WHITE;

		for (int x = 0; x < planeTiles.length; x++)
		{
			Tile[] column = planeTiles[x];
			if (column == null)
			{
				continue;
			}

			for (int y = 0; y < column.length; y++)
			{
				Tile tile = column[y];
				if (tile == null)
				{
					continue;
				}

				List<TileItem> items = tile.getGroundItems();
				if (items == null || items.isEmpty())
				{
					continue;
				}

				int offset = 0;
				for (TileItem item : items)
				{
					String name = itemManager.getItemComposition(item.getId()).getName();
					if (name == null || name.isEmpty() || "null".equalsIgnoreCase(name))
					{
						continue;
					}

					ApplyResult result = engine.apply(name);
					if (!result.isChanged())
					{
						continue;
					}

					LocalPoint localPoint = tile.getLocalLocation();
					if (localPoint == null)
					{
						continue;
					}

					ItemLayer layer = tile.getItemLayer();
					int height = (layer == null ? 0 : layer.getHeight()) + offset;
					Point canvas = Perspective.getCanvasTextLocation(client, graphics, localPoint, result.getText(), height);
					if (canvas == null)
					{
						continue;
					}

					textComponent.setText(result.getText());
					textComponent.setColor(color);
					textComponent.setPosition(new java.awt.Point(canvas.getX(), canvas.getY()));
					textComponent.render(graphics);
					offset += graphics.getFontMetrics().getHeight();
				}
			}
		}

		return null;
	}
}
