package dev.gambdexter87.litecontrolpets;

import dev.gambdexter87.litecontrolpets.commands.PetCommand;
import dev.gambdexter87.litecontrolpets.config.ConfigManager;
import dev.gambdexter87.litecontrolpets.gui.PetGUIListener;
import dev.gambdexter87.litecontrolpets.gui.PetManagerGUI;
import dev.gambdexter87.litecontrolpets.listeners.DriedGhastListener;
import dev.gambdexter87.litecontrolpets.listeners.PetListener;
import dev.gambdexter87.litecontrolpets.listeners.PlayerChatListener;
import dev.gambdexter87.litecontrolpets.listeners.PlayerConnectionListener;
import dev.gambdexter87.litecontrolpets.manager.LanguageManager;
import dev.gambdexter87.litecontrolpets.manager.PetManager;
import dev.gambdexter87.litecontrolpets.manager.DriedGhastTracker;
import dev.gambdexter87.litecontrolpets.manager.PetStorageManager;
import dev.gambdexter87.litecontrolpets.tasks.GrowthGuardTask;
import dev.gambdexter87.litecontrolpets.tasks.PetTargetingTask;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Objects;
import java.util.logging.Level;

public final class LiteControlPets extends JavaPlugin {
    private static LiteControlPets instance;
    private ConfigManager configManager;
    private PetManager petManager;
    private PetManagerGUI guiManager;
    private PetGUIListener petGUIListener;
    private PetTargetingTask targetingTaskRunnable;
    private BukkitTask targetingTask;
    private PetStorageManager storageManager;
    private BukkitTask autosaveTask;
    private PetListener petListener;
    private BukkitTask growthGuardTask;
    private DriedGhastTracker driedGhastTracker;

    public static LiteControlPets getInstance() {
        return instance;
    }

    public void onEnable() {
        instance = this;
        this.getLogger().info("LiteControlPets is enabling...");
        this.storageManager = new PetStorageManager(this);
        this.storageManager.migrateFromConfig();
        this.configManager = new ConfigManager(this);
        this.languageManager = new LanguageManager(this);
        this.petManager = new PetManager(this);
        this.guiManager = new PetManagerGUI(this);
        this.petGUIListener = new PetGUIListener(this, this.guiManager);
        this.loadConfigurationAndData();
        PetCommand petCommandExecutor = new PetCommand(this, this.guiManager);
        Objects.requireNonNull(this.getCommand("pets")).setExecutor(petCommandExecutor);
        Objects.requireNonNull(this.getCommand("pets")).setTabCompleter(petCommandExecutor);
        Objects.requireNonNull(this.getCommand("petadmin")).setExecutor(petCommandExecutor);
        Objects.requireNonNull(this.getCommand("petadmin")).setTabCompleter(petCommandExecutor);

        this.driedGhastTracker = new DriedGhastTracker(this);
        this.petListener = new PetListener(this);

        Bukkit.getPluginManager().registerEvents(this.petListener, this);
        Bukkit.getPluginManager().registerEvents(new DriedGhastListener(this), this);
        Bukkit.getPluginManager().registerEvents(this.petGUIListener, this);
        Bukkit.getPluginManager().registerEvents(new PlayerChatListener(this, this.petManager, this.guiManager, this.petGUIListener), this);
        Bukkit.getPluginManager().registerEvents(new PlayerConnectionListener(this), this);

        if (!Bukkit.getOnlinePlayers().isEmpty()) {
            getLogger().info("Reload detected. Loading pet data for " + Bukkit.getOnlinePlayers().size() + " online players...");
            Bukkit.getOnlinePlayers().forEach(player -> petManager.loadPetsForPlayer(player.getUniqueId()));
        }

        this.startTargetingTask();
        this.startAutosaveTask();
        this.debugLog("LiteControlPets has been enabled successfully!");
    }

    public PetListener getPetListener() {
        return this.petListener;
    }

    @Override
    public void onDisable() {
        this.getLogger().info("LiteControlPets is disabling...");

        this.stopAutosaveTask();
        this.stopTargetingTask();

        if (this.petManager != null) {
            this.petManager.saveAllCachedDataImmediate();
        }

        if (this.driedGhastTracker != null) {
            this.driedGhastTracker.stopTasks();
            this.driedGhastTracker.save();
        }

        this.debugLog("LiteControlPets has been disabled.");
    }

    private void startAutosaveTask() {
        stopAutosaveTask();
        long periodTicks = 2L * 60L * 20L;
        autosaveTask = Bukkit.getScheduler().runTaskTimerAsynchronously(
                this,
                () -> {
                    if (petManager != null) {
                        petManager.saveAllCachedData();
                    }
                },
                periodTicks, periodTicks);
        getLogger().info("Autosave scheduled every 2 minutes.");
    }

    private void stopAutosaveTask() {
        if (autosaveTask != null && !autosaveTask.isCancelled()) {
            autosaveTask.cancel();
            autosaveTask = null;
            getLogger().info("Autosave task cancelled.");
        }
    }

    private void loadConfigurationAndData() {
        try {
            this.configManager.loadConfig();
        } catch (Exception var2) {
            this.getLogger().log(Level.SEVERE, "Failed during initial configuration load!", var2);
        }
    }

    public void reloadPluginConfig(CommandSender sender) {
        this.languageManager.sendMessage(sender, "command.reload_start");
        this.stopTargetingTask();

        try {
            this.configManager.loadConfig();
            this.languageManager.load();
            this.languageManager.sendMessage(sender, "command.reload_success");
            this.languageManager.sendMessage(sender, "command.reload_data_notice");
        } catch (Exception var6) {
            this.languageManager.sendMessage(sender, "command.reload_error");
            this.getLogger().log(Level.SEVERE, "Error during LiteControlPets configuration reload:", var6);
        } finally {
            this.startTargetingTask();
            this.languageManager.sendMessage(sender, "command.reload_task_restarted");
        }
    }

    public void startTargetingTask() {
        this.stopTargetingTask();
        long delayTicks = 100L;
        long periodTicks = 40L;
        if (this.petManager == null) {
            this.getLogger().severe("PetManager is null, cannot start targeting task!");
        } else {
            if (growthGuardTask != null && !growthGuardTask.isCancelled()) {
                growthGuardTask.cancel();
            }
            growthGuardTask = new GrowthGuardTask(this).runTaskTimer(this, 20L, 20L);
            this.targetingTaskRunnable = new PetTargetingTask(this, this.petManager);
            this.targetingTask = this.targetingTaskRunnable.runTaskTimer(this, delayTicks, periodTicks);
            this.debugLog("Scheduled Aggressive Pet Targeting Task (runs every 1 second).");
        }
    }

    public void stopTargetingTask() {
        if (this.targetingTask != null && !this.targetingTask.isCancelled()) {
            this.targetingTask.cancel();
            this.debugLog("Cancelled Aggressive Pet Targeting Task.");
            this.targetingTask = null;
            this.targetingTaskRunnable = null;
        }
    }

    public void debugLog(String message) {
        if (this.configManager != null && this.configManager.isDebug()) {
            getLogger().info("[DEBUG] " + message);
        }
    }

    private LanguageManager languageManager;

    public LanguageManager getLanguageManager() {
        return this.languageManager;
    }

    public ConfigManager getConfigManager() {
        return this.configManager;
    }

    public PetManager getPetManager() {
        return this.petManager;
    }

    public PetStorageManager getStorageManager() {
        return this.storageManager;
    }

    public DriedGhastTracker getDriedGhastTracker() {
        return this.driedGhastTracker;
    }

    public PetManagerGUI getGuiManager() {
        return this.guiManager;
    }

    public PetGUIListener getPetGUIListener() {
        return this.petGUIListener;
    }
}