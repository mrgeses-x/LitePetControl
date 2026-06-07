package dev.gambdexter87.litecontrolpets.config;

import dev.gambdexter87.litecontrolpets.LiteControlPets;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

public class ConfigManager {

    private static final Material DEFAULT_REVIVE_ITEM = Material.NETHER_STAR;

    private final LiteControlPets plugin;
    private FileConfiguration config;
    private boolean legacyOcelotTaming;
    private boolean quickGuiShiftClick;

    private Material reviveItem = DEFAULT_REVIVE_ITEM;
    private int reviveItemAmount = 1;
    private boolean reviveItemRequireMainHand = true;
    private int healCost = 100;
    private boolean debug;

    public ConfigManager(LiteControlPets plugin) {
        this.plugin = plugin;
    }

    public void loadConfig() {
        this.plugin.saveDefaultConfig();
        this.plugin.reloadConfig();
        this.config = this.plugin.getConfig();
        this.legacyOcelotTaming = this.config.getBoolean("legacy-ocelot-taming", false);
        this.quickGuiShiftClick = this.config.getBoolean("quick-gui-shift-click", true);

        String reviveItemString = this.config.getString("revive-item-material", DEFAULT_REVIVE_ITEM.name());
        for (Material material : Material.values()) {
            if (material.name().equalsIgnoreCase(reviveItemString)) {
                this.reviveItem = material;
                break;
            }
        }

        this.reviveItemAmount = this.config.getInt("revive-item-amount", 1);
        this.reviveItemRequireMainHand = this.config.getBoolean("revive-item-require-mainhand", true);
        this.healCost = this.config.getInt("heal-cost-xp", 100);

        this.debug = this.config.getBoolean("debug", false);
    }

    public boolean isLegacyOcelotTaming() {
        return this.legacyOcelotTaming;
    }

    public boolean isQuickGuiShiftClick() {
        return this.quickGuiShiftClick;
    }

    public FileConfiguration getConfig() {
        return this.config;
    }

    public boolean isDebug() {
        return this.debug;
    }

    public Material getReviveItem() {
        return this.reviveItem;
    }

    public int getReviveItemAmount() {
        return this.reviveItemAmount;
    }

    public boolean isReviveItemRequireMainHand() {
        return this.reviveItemRequireMainHand;
    }

    public int getHealCost() {
        return this.healCost;
    }
}