package com.salamaki.seedvaultkeeper;

import com.google.inject.Injector;
import com.google.inject.Provides;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.Skill;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.StatChanged;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.RuneScapeProfileChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ImageUtil;

@Slf4j
@PluginDescriptor(
	name = "Seed Vault Keeper",
	description = "Keeps a seed stockpile for Farming Guild contracts and shows what to withdraw from the seed vault",
	tags = {"seed vault", "seeds", "farming", "farming guild", "contract", "jane", "stockpile", "withdraw", "ironman", "herb", "tree"}
)
public class SeedVaultKeeperPlugin extends Plugin
{
	private static final String VAULT_KEY = "vault";
	private static final String VAULT_SEEN_AT_KEY = "vaultSeenAt";
	private static final String PLANTABLE_KEY = "plantable";
	private static final String TRACKED_KEY = "tracked";
	private static final String FARMING_LEVEL_KEY = "farmingLevel";

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private SeedVaultKeeperConfig config;

	@Inject
	private ConfigManager configManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private SeedVaultSlotOverlay slotOverlay;

	@Inject
	private BelowKeepOverlay belowKeepOverlay;

	@Inject
	private Injector injector;

	/** Built fresh on every startUp, so turning the plugin off and on starts from a clean panel. */
	private SeedVaultKeeperPanel panel;

	private NavigationButton navButton;

	/** Only touched on the client thread. */
	private Map<Integer, Integer> vault = Collections.emptyMap();
	private Map<TrackedItem, ItemSetting> settings;
	/** When the vault was last seen on this account, epoch millis; 0 if never. */
	private long vaultSeenAt;
	/** Last real Farming level seen on this account, so the panel is right on the login screen too. */
	private int farmingLevel;

	@Getter
	private volatile WithdrawalPlan plan = WithdrawalPlan.EMPTY;

	@Provides
	SeedVaultKeeperConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(SeedVaultKeeperConfig.class);
	}

	@Override
	protected void startUp()
	{
		overlayManager.add(slotOverlay);
		overlayManager.add(belowKeepOverlay);

		panel = injector.getInstance(SeedVaultKeeperPanel.class);
		BufferedImage icon = ImageUtil.loadImageResource(getClass(), "icon.png");
		navButton = NavigationButton.builder()
			.tooltip("Seed Vault Keeper")
			.icon(icon)
			.priority(7)
			.panel(panel)
			.build();
		if (config.showSidebarButton())
		{
			clientToolbar.addNavigation(navButton);
		}

		clientThread.invoke(() ->
		{
			settings = KeepSettings.parse(config.keepAmounts(), tickedTiers());
			loadSnapshot();
			if (client.getRealSkillLevel(Skill.FARMING) > 1)
			{
				farmingLevel = client.getRealSkillLevel(Skill.FARMING);
			}
			ItemContainer live = client.getItemContainer(InventoryID.SEED_VAULT);
			if (live != null)
			{
				readVault(live);
			}
			recompute();
		});
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(slotOverlay);
		overlayManager.remove(belowKeepOverlay);
		clientToolbar.removeNavigation(navButton);
		navButton = null;
		panel = null;
		plan = WithdrawalPlan.EMPTY;
		clientThread.invoke(() ->
		{
			vault = Collections.emptyMap();
			vaultSeenAt = 0;
			farmingLevel = 0;
		});
	}

	/** Whether the seed vault's item list is on screen. Call from the client thread. */
	public boolean isVaultOpen()
	{
		Widget list = client.getWidget(InterfaceID.SeedVault.OBJ_LIST);
		return list != null && !list.isHidden();
	}

	/** Called by the side panel when the player changes one item's keep amount or mode. */
	void updateSetting(TrackedItem item, ItemSetting setting)
	{
		Map<TrackedItem, ItemSetting> edited = KeepSettings.parse(config.keepAmounts(), tickedTiers());
		edited.put(item, setting);
		configManager.setConfiguration(SeedVaultKeeperConfig.GROUP, SeedVaultKeeperConfig.KEEP_AMOUNTS, KeepSettings.format(edited));
	}

	/** Called by a side panel row's reset button: puts back one item's default keep and leaves its mode alone. */
	void resetKeep(TrackedItem item)
	{
		Set<ContractTier> ticked = tickedTiers();
		ItemMode mode = KeepSettings.parse(config.keepAmounts(), ticked).get(item).getMode();
		updateSetting(item, new ItemSetting(mode, item.defaultKeep(ticked)));
	}

	/** Called by the side panel when the player changes one item's keep amount: the item's mode in the text stays as it is. */
	void updateKeep(TrackedItem item, int keep)
	{
		Map<TrackedItem, ItemSetting> edited = KeepSettings.parse(config.keepAmounts(), tickedTiers());
		edited.put(item, new ItemSetting(edited.get(item).getMode(), keep));
		writeKeepAmounts(edited);
	}

	/** Whether modes are picked from the Farming level instead of the keep-amounts text. */
	boolean levelModes()
	{
		return config.levelModes();
	}

	/** Called by the side panel's toggle. Changes nothing in the keep-amounts text. */
	void setLevelModes(boolean on)
	{
		configManager.setConfiguration(SeedVaultKeeperConfig.GROUP, SeedVaultKeeperConfig.LEVEL_MODES, on);
	}

	/** Called by the side panel's reset button: restores the defaults for the ticked contract tiers. */
	void resetSettings()
	{
		writeKeepAmounts(KeepSettings.defaults(tickedTiers()));
	}

	/** The contract tiers the player does, from the side panel's checkboxes. */
	Set<ContractTier> tickedTiers()
	{
		Set<ContractTier> ticked = EnumSet.noneOf(ContractTier.class);
		if (config.contractEasy())
		{
			ticked.add(ContractTier.EASY);
		}
		if (config.contractMedium())
		{
			ticked.add(ContractTier.MEDIUM);
		}
		if (config.contractHard())
		{
			ticked.add(ContractTier.HARD);
		}
		return ticked;
	}

	/**
	 * Called by the side panel after the player confirms a tier change. Saves the tiers first, then
	 * replaces every keep amount and mode with the defaults for them, which re-parses through onConfigChanged.
	 */
	void setTickedTiers(Set<ContractTier> ticked)
	{
		configManager.setConfiguration(SeedVaultKeeperConfig.GROUP, SeedVaultKeeperConfig.CONTRACT_EASY, ticked.contains(ContractTier.EASY));
		configManager.setConfiguration(SeedVaultKeeperConfig.GROUP, SeedVaultKeeperConfig.CONTRACT_MEDIUM, ticked.contains(ContractTier.MEDIUM));
		configManager.setConfiguration(SeedVaultKeeperConfig.GROUP, SeedVaultKeeperConfig.CONTRACT_HARD, ticked.contains(ContractTier.HARD));
		writeKeepAmounts(KeepSettings.defaults(ticked));
	}

	private void writeKeepAmounts(Map<TrackedItem, ItemSetting> settings)
	{
		configManager.setConfiguration(SeedVaultKeeperConfig.GROUP, SeedVaultKeeperConfig.KEEP_AMOUNTS, KeepSettings.format(settings));
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (event.getContainerId() == InventoryID.SEED_VAULT)
		{
			readVault(event.getItemContainer());
			recompute();
		}
	}

	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		if (event.getSkill() == Skill.FARMING && event.getLevel() > 0)
		{
			farmingLevel = event.getLevel();
			configManager.setRSProfileConfiguration(SeedVaultKeeperConfig.GROUP, FARMING_LEVEL_KEY, Integer.toString(farmingLevel));
			recompute();
		}
	}

	@Subscribe
	public void onRuneScapeProfileChanged(RuneScapeProfileChanged event)
	{
		clientThread.invoke(() ->
		{
			loadSnapshot();
			recompute();
		});
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!SeedVaultKeeperConfig.GROUP.equals(event.getGroup()))
		{
			return;
		}
		if (SeedVaultKeeperConfig.KEEP_AMOUNTS.equals(event.getKey()))
		{
			clientThread.invoke(() ->
			{
				settings = KeepSettings.parse(config.keepAmounts(), tickedTiers());
				recompute();
			});
		}
		else if (SeedVaultKeeperConfig.CONTRACT_EASY.equals(event.getKey())
			|| SeedVaultKeeperConfig.CONTRACT_MEDIUM.equals(event.getKey())
			|| SeedVaultKeeperConfig.CONTRACT_HARD.equals(event.getKey()))
		{
			// Keeps the panel's checkboxes in step when the tiers change outside it, such as a config reset.
			Set<ContractTier> ticked = tickedTiers();
			SwingUtilities.invokeLater(() ->
			{
				if (panel != null)
				{
					panel.showTiers(ticked);
				}
			});
		}
		else if (SeedVaultKeeperConfig.LEVEL_MODES.equals(event.getKey()))
		{
			clientThread.invoke(this::recompute);
			boolean on = config.levelModes();
			SwingUtilities.invokeLater(() ->
			{
				if (panel != null)
				{
					panel.showLevelModes(on);
				}
			});
		}
		else if (SeedVaultKeeperConfig.SHOW_SIDEBAR_BUTTON.equals(event.getKey()))
		{
			SwingUtilities.invokeLater(() ->
			{
				if (navButton == null)
				{
					return;
				}
				clientToolbar.removeNavigation(navButton);
				if (config.showSidebarButton())
				{
					clientToolbar.addNavigation(navButton);
				}
			});
		}
	}

	private void loadSnapshot()
	{
		vault = VaultSnapshot.decode(configManager.getRSProfileConfiguration(SeedVaultKeeperConfig.GROUP, VAULT_KEY));
		String seenAt = configManager.getRSProfileConfiguration(SeedVaultKeeperConfig.GROUP, VAULT_SEEN_AT_KEY);
		vaultSeenAt = seenAt != null && seenAt.matches("\\d{1,19}") ? Long.parseLong(seenAt) : 0;
		String level = configManager.getRSProfileConfiguration(SeedVaultKeeperConfig.GROUP, FARMING_LEVEL_KEY);
		farmingLevel = level != null && level.matches("\\d{1,2}") ? Integer.parseInt(level) : 0;
	}

	private void readVault(ItemContainer container)
	{
		if (container == null)
		{
			return;
		}
		Map<Integer, Integer> quantities = new HashMap<>();
		for (Item item : container.getItems())
		{
			if (item.getId() > 0)
			{
				quantities.merge(item.getId(), item.getQuantity(), Integer::sum);
			}
		}
		vault = quantities;
		vaultSeenAt = System.currentTimeMillis();
		configManager.setRSProfileConfiguration(SeedVaultKeeperConfig.GROUP, VAULT_KEY, VaultSnapshot.encode(quantities));
		configManager.setRSProfileConfiguration(SeedVaultKeeperConfig.GROUP, VAULT_SEEN_AT_KEY, Long.toString(vaultSeenAt));
	}

	private void recompute()
	{
		if (settings == null)
		{
			return;
		}
		Map<TrackedItem, ItemSetting> effective = config.levelModes() ? LevelModes.apply(settings, farmingLevel) : settings;
		WithdrawalPlan next = WithdrawalCalculator.calculate(vault, effective, farmingLevel);
		publishPlantable(effective);
		plan = next;
		Map<Integer, Integer> vaultCopy = vault;
		long seenAt = vaultSeenAt;
		SeedVaultKeeperPanel target = panel;
		if (target != null)
		{
			SwingUtilities.invokeLater(() -> target.update(next, vaultCopy, seenAt));
		}
		log.debug("Seed vault plan: {} badges, {} below keep", next.getWithdrawByItemId().size(), next.getShortfalls().size());
	}

	/** Tells other plugins which seeds are worth planting, and which seeds that verdict covers. Written only when it changes. */
	private void publishPlantable(Map<TrackedItem, ItemSetting> effective)
	{
		publish(TRACKED_KEY, PlantableSet.encode(PlantableSet.tracked()));
		publish(PLANTABLE_KEY, PlantableSet.encode(PlantableSet.compute(effective, farmingLevel)));
	}

	private void publish(String key, String encoded)
	{
		if (!encoded.equals(configManager.getRSProfileConfiguration(SeedVaultKeeperConfig.GROUP, key)))
		{
			configManager.setRSProfileConfiguration(SeedVaultKeeperConfig.GROUP, key, encoded);
		}
	}
}
