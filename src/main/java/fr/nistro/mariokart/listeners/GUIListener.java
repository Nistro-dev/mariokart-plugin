package fr.nistro.mariokart.listeners;
import fr.nistro.mariokart.MarioKartPlugin;
import fr.nistro.mariokart.gui.TrackManagementGUI;
import fr.nistro.mariokart.models.Track;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
public class GUIListener implements Listener {
    private final MarioKartPlugin plugin;
    private final TrackManagementGUI trackManagementGUI;
    public GUIListener(MarioKartPlugin plugin) {
        this.plugin = plugin;
        this.trackManagementGUI = new TrackManagementGUI(plugin);
    }
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player) event.getWhoClicked();
        String inventoryTitle = event.getView().getTitle();
        if (inventoryTitle.equals("§8Gestion des Pistes") || 
            inventoryTitle.equals("§6🏁 Mario Kart - Pistes") ||
            inventoryTitle.startsWith("§6🏁 ") || 
            inventoryTitle.startsWith("§8Infos:") ||
            inventoryTitle.startsWith("§8Édition:") ||
            inventoryTitle.startsWith("§8Tours:") ||
            inventoryTitle.startsWith("§8Temps Limite:")) {
            event.setCancelled(true); 
            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem == null || !clickedItem.hasItemMeta() || !clickedItem.getItemMeta().hasDisplayName()) {
                return;
            }
            String displayName = clickedItem.getItemMeta().getDisplayName();
            if (inventoryTitle.equals("§8Gestion des Pistes")) {
                handleTrackListClick(player, clickedItem, event.isRightClick());
            } else if (inventoryTitle.equals("§6🏁 Mario Kart - Pistes")) {
                handlePlayerTrackListClick(player, clickedItem, event.isRightClick());
            } else if (inventoryTitle.startsWith("§6🏁 ")) {
                handleTrackInfoClick(player, clickedItem);
            } else if (inventoryTitle.startsWith("§8Infos:")) {
                handleTrackInfoClick(player, clickedItem);
            } else if (inventoryTitle.startsWith("§6🏁 ") && !inventoryTitle.equals("§6🏁 Mario Kart - Pistes")) {
                handlePlayerTrackInfoClick(player, clickedItem);
            } else if (inventoryTitle.startsWith("§8Édition:")) {
                handleTrackEditClick(player, clickedItem);
            }
        }
    }
    private void handleTrackListClick(Player player, ItemStack clickedItem, boolean isRightClick) {
        String displayName = clickedItem.getItemMeta().getDisplayName();
        if (displayName.equals("§cFermer")) {
            player.closeInventory();
            return;
        }
        if (displayName.equals("§aRafraîchir")) {
            trackManagementGUI.openTrackList(player);
            return;
        }
        if (displayName.startsWith("§e")) {
            String trackName = displayName.substring(2); 
            if (isRightClick) {
                trackManagementGUI.handleTeleport(player, trackName);
            } else {
                trackManagementGUI.handleClick(player, 0, clickedItem);
            }
        }
    }
    private void handlePlayerTrackListClick(Player player, ItemStack clickedItem, boolean isRightClick) {
        String displayName = clickedItem.getItemMeta().getDisplayName();
                if (displayName.equals("§c❌ Fermer")) {
            player.closeInventory();
            return;
        }

        // Les pistes ne sont plus cliquables, juste informatives
    }
    private void handleTrackInfoClick(Player player, ItemStack clickedItem) {
        String displayName = clickedItem.getItemMeta().getDisplayName();
        if (displayName.equals("§cFermer")) {
            player.closeInventory();
            return;
        }
                if (displayName.equals("§eRetour")) {
            trackManagementGUI.openTrackList(player);
            return;
        }
        if (displayName.equals("§bSe Téléporter")) {
            String inventoryTitle = player.getOpenInventory().getTitle();
            if (inventoryTitle.startsWith("§8Infos: ")) {
                String trackName = inventoryTitle.substring(8).trim();
                trackManagementGUI.handleTeleport(player, trackName);
            }
            return;
        }
        if (displayName.equals("§6Modifier les Paramètres")) {
            String inventoryTitle = player.getOpenInventory().getTitle();
            if (inventoryTitle.startsWith("§8Infos: ")) {
                String trackName = inventoryTitle.substring(8).trim();
                Track track = trackManagementGUI.findTrackByName(trackName);
                if (track != null) {
                    trackManagementGUI.openTrackEditGUI(player, track);
                }
            }
            return;
        }
    }
    private void handleTrackEditClick(Player player, ItemStack clickedItem) {
        String displayName = clickedItem.getItemMeta().getDisplayName();
        String inventoryTitle = player.getOpenInventory().getTitle();
        if (inventoryTitle.startsWith("§8Édition: ")) {
            String trackName = inventoryTitle.substring(10).trim(); 
            Track track = trackManagementGUI.getEditingTrack(trackName);
            if (track != null) {
                trackManagementGUI.handleEditClick(player, 0, clickedItem, track);
            } else {
                track = trackManagementGUI.findTrackByName(trackName);
                if (track != null) {
                    trackManagementGUI.handleEditClick(player, 0, clickedItem, track);
                }
            }
        }
    }
    
    private void handlePlayerTrackInfoClick(Player player, ItemStack clickedItem) {
        String displayName = clickedItem.getItemMeta().getDisplayName();
        if (displayName.equals("§e⬅️ Retour")) {
            fr.nistro.mariokart.gui.TrackPlayerGUI playerGUI = new fr.nistro.mariokart.gui.TrackPlayerGUI(plugin);
            playerGUI.openTrackList(player);
            return;
        }
        if (displayName.equals("§b🚀 Se Téléporter")) {
            String inventoryTitle = player.getOpenInventory().getTitle();
            if (inventoryTitle.startsWith("§6🏁 ")) {
                String trackName = inventoryTitle.substring(4).trim();
                fr.nistro.mariokart.gui.TrackPlayerGUI playerGUI = new fr.nistro.mariokart.gui.TrackPlayerGUI(plugin);
                playerGUI.handleTeleport(player, trackName);
            }
            return;
        }
    }
}
