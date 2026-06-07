package dev.gambdexter87.litecontrolpets.listeners;

import dev.gambdexter87.litecontrolpets.LiteControlPets;
import dev.gambdexter87.litecontrolpets.manager.PetManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerConnectionListener implements Listener {

    private final LiteControlPets plugin;
    private final PetManager petManager;


    public PlayerConnectionListener(LiteControlPets plugin) {
        this.plugin = plugin;
        this.petManager = plugin.getPetManager();
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        petManager.loadPetsForPlayer(player.getUniqueId());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();


        plugin.getPetGUIListener().forgetPlayer(player.getUniqueId());
        plugin.getPetListener().forgetPlayer(player.getUniqueId());
        plugin.getGuiManager().clearViewerOwnerOverride(player.getUniqueId());
        petManager.unloadPetsForPlayer(player.getUniqueId());
    }
}

