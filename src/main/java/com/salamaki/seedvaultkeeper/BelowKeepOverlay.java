package com.salamaki.seedvaultkeeper;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

/** Lists every tracked item below its keep amount while the seed vault is open. */
class BelowKeepOverlay extends OverlayPanel
{
	private final SeedVaultKeeperPlugin plugin;
	private final SeedVaultKeeperConfig config;

	@Inject
	BelowKeepOverlay(SeedVaultKeeperPlugin plugin, SeedVaultKeeperConfig config)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.TOP_LEFT);
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		WithdrawalPlan plan = plugin.getPlan();
		if (!config.showBelowKeepBox() || plan.getShortfalls().isEmpty() || !plugin.isVaultOpen())
		{
			return null;
		}
		panelComponent.getChildren().add(TitleComponent.builder().text("Below keep").color(Color.RED).build());
		for (WithdrawalPlan.Shortfall s : plan.getShortfalls())
		{
			panelComponent.getChildren().add(LineComponent.builder()
				.left(s.getName())
				.right(s.getHave() + "/" + s.getKeep())
				.build());
		}
		return super.render(g);
	}
}
