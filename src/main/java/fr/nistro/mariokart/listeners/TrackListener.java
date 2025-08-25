package fr.nistro.mariokart.listeners;
import fr.nistro.mariokart.MarioKartPlugin;
import fr.nistro.mariokart.managers.TrackManager;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
public class TrackListener implements Listener {
    private final MarioKartPlugin plugin;
    private final TrackManager trackManager;
    public TrackListener(MarioKartPlugin plugin, TrackManager trackManager) {
        this.plugin = plugin;
        this.trackManager = trackManager;
    }
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        if (item != null && trackManager.isEditingTrack(player)) {
            TrackManager.EditTool tool = trackManager.getToolFromItem(item);
            if (tool != null) {
                event.setCancelled(true);
                Location clickedLocation = null;
                if (event.getAction() == Action.LEFT_CLICK_BLOCK || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
                    clickedLocation = event.getClickedBlock().getLocation();
                } else if (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_AIR) {
                    clickedLocation = player.getLocation();
                }
                if (clickedLocation != null) {
                    trackManager.handleToolClick(player, tool, clickedLocation);
                }
            }
        }
    }
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (trackManager.isEditingTrack(player)) {
            trackManager.cancelTrackCreation(player);
        }
    }
    @EventHandler
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItemDrop().getItemStack();
        if (trackManager.isEditingTrack(player) && trackManager.getToolFromItem(item) != null) {
            event.setCancelled(true);
        }
    }
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player) event.getWhoClicked();
        ItemStack clickedItem = event.getCurrentItem();
        if (trackManager.isEditingTrack(player) && clickedItem != null && trackManager.getToolFromItem(clickedItem) != null) {
            event.setCancelled(true);
        }
    }
}
