package com.salamaki.seedvaultkeeper;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import javax.swing.JComponent;
import net.runelite.client.ui.FontManager;

/**
 * Three small E, M and H boxes showing which contract tiers an item is used in. A filled box is a
 * ticked tier, a dark tinted box an unticked one, and a faint empty box a tier the item is not in.
 */
class TierPips extends JComponent
{
	private static final int SIZE = 11;
	private static final int GAP = 2;
	private static final Color ABSENT = new Color(58, 58, 58);

	private final Set<ContractTier> used;
	private Set<ContractTier> ticked = Collections.emptySet();

	TierPips(Set<ContractTier> used)
	{
		this.used = used;
		setFont(FontManager.getRunescapeSmallFont());
		Dimension size = new Dimension(3 * SIZE + 2 * GAP, SIZE);
		setPreferredSize(size);
		setMinimumSize(size);
		setMaximumSize(size);
		setOpaque(false);
		showTicked(ticked);
	}

	/** Re-styles the boxes for the tiers the player does. Must be called on the Swing thread. */
	void showTicked(Set<ContractTier> ticked)
	{
		this.ticked = ticked.isEmpty() ? Collections.emptySet() : EnumSet.copyOf(ticked);
		setToolTipText(tooltip());
		repaint();
	}

	private String tooltip()
	{
		if (used.isEmpty())
		{
			return "Not used in Farming Guild contracts";
		}
		List<String> names = new ArrayList<>();
		List<String> unticked = new ArrayList<>();
		for (ContractTier tier : used)
		{
			names.add(name(tier));
			if (!ticked.contains(tier))
			{
				unticked.add(name(tier));
			}
		}
		String text = "Used in " + join(names) + " contracts";
		return unticked.isEmpty() ? text : text + ". You don't do " + join(unticked) + ".";
	}

	@Override
	protected void paintComponent(Graphics g)
	{
		int x = 0;
		for (ContractTier tier : ContractTier.values())
		{
			if (!used.contains(tier))
			{
				g.setColor(ABSENT);
				g.drawRect(x, 0, SIZE - 1, SIZE - 1);
			}
			else
			{
				String letter = name(tier).substring(0, 1);
				if (ticked.contains(tier))
				{
					g.setColor(fill(tier));
					g.fillRect(x, 0, SIZE, SIZE);
					g.setColor(ink(tier));
				}
				else
				{
					// A dark tint, not an outline: an outline runs into the letter at this size.
					g.setColor(ink(tier));
					g.fillRect(x, 0, SIZE, SIZE);
					g.setColor(fill(tier));
				}
				// Centre on the glyph's own bounds: the font's ascent is taller than a capital letter.
				// Visual bounds are in user space; pixel bounds are in device pixels, doubled on a HiDPI screen.
				Graphics2D g2 = (Graphics2D) g;
				Rectangle2D glyph = getFont().createGlyphVector(g2.getFontRenderContext(), letter).getVisualBounds();
				g2.setFont(getFont());
				g2.drawString(letter,
					(float) Math.round(x + (SIZE - glyph.getWidth()) / 2 - glyph.getX()),
					(float) Math.round((SIZE - glyph.getHeight()) / 2 - glyph.getY()));
			}
			x += SIZE + GAP;
		}
	}

	private static Color fill(ContractTier tier)
	{
		switch (tier)
		{
			case EASY:
				return new Color(0, 200, 83);
			case MEDIUM:
				return new Color(240, 196, 25);
			default:
				return new Color(239, 83, 80);
		}
	}

	/** The same hue, dark: the letter on a ticked box and the box of an unticked one. */
	private static Color ink(ContractTier tier)
	{
		switch (tier)
		{
			case EASY:
				return new Color(11, 46, 22);
			case MEDIUM:
				return new Color(61, 48, 0);
			default:
				return new Color(61, 15, 15);
		}
	}

	private static String name(ContractTier tier)
	{
		switch (tier)
		{
			case EASY:
				return "Easy";
			case MEDIUM:
				return "Medium";
			default:
				return "Hard";
		}
	}

	private static String join(List<String> names)
	{
		if (names.size() == 1)
		{
			return names.get(0);
		}
		return String.join(", ", names.subList(0, names.size() - 1)) + " and " + names.get(names.size() - 1);
	}
}
