package com.salamaki.seedvaultkeeper;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * Draws a green "+N" badge for spares and a red "-N" badge for missing seeds on seed vault slots.
 * <p>
 * Drawn after the whole seed vault, so item sprites never cover the badges: a layer hook inside
 * the vault drew them under the sprites. That also puts them over the lock settings popup, so
 * they are skipped while its window shows.
 */
class SeedVaultSlotOverlay extends Overlay
{
	private static final Color SPARE = new Color(0, 255, 0);
	private static final Color MISSING = new Color(255, 48, 48);
	/** ASCII: the RuneScape fonts have no U+2212 minus glyph. */
	private static final String MINUS = "-";
	private static final String PLUS = "+";

	private final Client client;
	private final SeedVaultKeeperPlugin plugin;
	private final SeedVaultKeeperConfig config;

	@Inject
	SeedVaultSlotOverlay(Client client, SeedVaultKeeperPlugin plugin, SeedVaultKeeperConfig config)
	{
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.MANUAL);
		drawAfterInterface(InterfaceID.SEED_VAULT);
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		boolean showSpare = config.showSpareBadges();
		boolean showMissing = config.showMissingBadges();
		if (!showSpare && !showMissing)
		{
			return null;
		}
		Widget list = client.getWidget(InterfaceID.SeedVault.OBJ_LIST);
		if (list == null || list.isHidden() || lockPopupShowing())
		{
			return null;
		}

		WithdrawalPlan plan = plugin.getPlan();
		Shape oldClip = g.getClip();
		g.clip(visibleArea(list));
		g.setFont(FontManager.getRunescapeSmallFont());
		FontMetrics fm = g.getFontMetrics();

		drawSlots(g, fm, list.getDynamicChildren(), plan, showSpare, showMissing);
		drawSlots(g, fm, list.getChildren(), plan, showSpare, showMissing);

		g.setClip(oldClip);
		return null;
	}

	/**
	 * Whether the lock settings popup is on screen. Its window is hidden the moment Done is
	 * clicked, while the popup interface itself stays attached until the next game tick.
	 */
	private boolean lockPopupShowing()
	{
		Widget window = client.getWidget(InterfaceID.BankSideLocks.WINDOW);
		return window != null && !window.isHidden();
	}

	/**
	 * The part of the list that is on screen. Which widget is the scroll viewport isn't certain,
	 * so this intersects the list, its parent and the LIST container: the smallest one wins.
	 */
	private Rectangle visibleArea(Widget list)
	{
		Rectangle area = new Rectangle(list.getBounds());
		Widget parent = list.getParent();
		if (parent != null)
		{
			area = area.intersection(parent.getBounds());
		}
		Widget container = client.getWidget(InterfaceID.SeedVault.LIST);
		if (container != null)
		{
			area = area.intersection(container.getBounds());
		}
		return area;
	}

	/** Spare seeds that can go to the bank. */
	static String spareText(int n)
	{
		return PLUS + n;
	}

	/** Seeds short of the keep amount. */
	static String missingText(int n)
	{
		return MINUS + n;
	}

	private static void drawSlots(Graphics2D g, FontMetrics fm, Widget[] slots, WithdrawalPlan plan,
		boolean showSpare, boolean showMissing)
	{
		if (slots == null)
		{
			return;
		}
		for (Widget slot : slots)
		{
			if (slot == null || slot.isHidden() || slot.getItemId() <= 0)
			{
				continue;
			}
			int id = slot.getItemId();
			Rectangle b = slot.getBounds();
			Integer missing = plan.getMissingByItemId().get(id);
			Integer spare = plan.getWithdrawByItemId().get(id);
			if (missing != null)
			{
				if (showMissing)
				{
					drawBadge(g, fm, b, missingText(missing), MISSING);
				}
			}
			else if (spare != null && showSpare)
			{
				drawBadge(g, fm, b, spareText(spare), SPARE);
			}
		}
	}

	private static void drawBadge(Graphics2D g, FontMetrics fm, Rectangle b, String text, Color color)
	{
		int x = b.x + b.width - fm.stringWidth(text);
		int y = b.y + b.height - 1;
		g.setColor(Color.BLACK);
		g.drawString(text, x + 1, y + 1);
		g.setColor(color);
		g.drawString(text, x, y);
	}
}
