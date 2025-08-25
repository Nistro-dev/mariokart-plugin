package fr.nistro.mariokart.gui;
import fr.nistro.mariokart.MarioKartPlugin;
import fr.nistro.mariokart.models.Track;
import fr.nistro.mariokart.models.TrackPoint;
import fr.nistro.mariokart.utils.MessageUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
public class TrackPlayerGUI {
    private final MarioKartPlugin plugin;
    private static final int GUI_SIZE = 54;
    private static final String GUI_TITLE = "§6🏁 Mario Kart - Pistes";
    public TrackPlayerGUI(MarioKartPlugin plugin) {
        this.plugin = plugin;
    }
    public void openTrackList(Player player) {
        Inventory gui = Bukkit.createInventory(null, GUI_SIZE, GUI_TITLE);
        List<Track> tracks = loadPublicTracksFromDatabase();
        if (tracks.isEmpty()) {
            ItemStack noTracksItem = createItem(Material.BARRIER, "§cAucune piste disponible", 
                "§7Aucune piste publique n'est disponible pour le moment.",
                "§7Revenez plus tard !");
            gui.setItem(22, noTracksItem);
        } else {
            int slot = 0;
            for (Track track : tracks) {
                if (slot >= GUI_SIZE - 9) break;
                ItemStack trackItem = createTrackItem(track);
                gui.setItem(slot, trackItem);
                slot++;
            }
        }
        addNavigationButtons(gui);
        player.openInventory(gui);
    }
    public void openTrackInfo(Player player, Track track) {
        Inventory gui = Bukkit.createInventory(null, 36, "§6🏁 " + track.getName());
        
        gui.setItem(4, createItem(Material.PAPER, "§6" + track.getName(), 
            "§7Créateur: §f" + track.getCreatorName(),
            "§7Monde: §f" + track.getWorldName(),
            "§7Créée le: §f" + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(track.getCreatedAt())));
        
        gui.setItem(10, createItem(Material.GREEN_STAINED_GLASS, "§a🏁 Départs", 
            "§7Nombre de slots: §f" + track.getStartPointCount(),
            "§7Joueurs max: §f" + track.getStartPointCount()));
        
        gui.setItem(12, createItem(Material.RED_STAINED_GLASS, "§c🏁 Arrivée", 
            "§7Points d'arrivée: §f" + track.getFinishPointCount()));
        
        gui.setItem(14, createItem(Material.YELLOW_STAINED_GLASS, "§e🏁 Checkpoints", 
            "§7Nombre: §f" + track.getCheckpointCount()));
        
        gui.setItem(16, createItem(Material.EMERALD, "§a✅ Statut", 
            "§7Piste: " + (track.isValid() ? "§a✓ Valide" : "§c✗ Invalide")));
        
        gui.setItem(19, createItem(Material.CLOCK, "§e⏱️ Tours", 
            "§7Nombre de tours: §f" + track.getLaps(),
            "§7Temps limite: " + (track.getTimeLimit() == 0 ? "§fIllimité" : "§f" + track.getTimeLimit() + " min")));
        
        gui.setItem(21, createItem(Material.GOLD_INGOT, "§6💎 Bonus", 
            "§7Bonus activés: " + (track.isBonusEnabled() ? "§a✓ Oui" : "§c✗ Non")));
        
        gui.setItem(23, createItem(Material.COMPASS, "§b🚀 Se Téléporter", 
            "§7Clic pour aller au slot 1 de départ",
            "§7Prêt à courir ?"));
        
        gui.setItem(25, createItem(Material.ARROW, "§e⬅️ Retour", 
            "§7Retour à la liste des pistes"));
        
        player.openInventory(gui);
    }
    private ItemStack createTrackItem(Track track) {
        List<String> lore = new ArrayList<>();
        lore.add("§7Créateur: §f" + track.getCreatorName());
        lore.add("§7Monde: §f" + track.getWorldName());
        lore.add("§7Tours: §e" + track.getLaps() + " tours");
        lore.add("§7Temps: " + (track.getTimeLimit() == 0 ? "§fIllimité" : "§f" + track.getTimeLimit() + " min"));
        lore.add("§7Joueurs max: §a" + track.getStartPointCount());
        lore.add("§7Checkpoints: §e" + track.getCheckpointCount());
        lore.add("§7Bonus: " + (track.isBonusEnabled() ? "§a✓" : "§c✗"));
        lore.add("§7Statut: " + (track.isValid() ? "§a✓ Valide" : "§c✗ Invalide"));
        lore.add("§7Créée le: §f" + new SimpleDateFormat("dd/MM/yyyy").format(track.getCreatedAt()));
        lore.add("");
        lore.add("§eClic gauche: §7Voir les détails");
        lore.add("§eClic droit: §7Se téléporter");
        
        Material material;
        if (track.isValid()) {
            material = Material.GREEN_CONCRETE;
        } else {
            material = Material.RED_CONCRETE;
        }
        
        return createItem(material, "§6🏁 " + track.getName(), lore.toArray(new String[0]));
    }
    private ItemStack createItem(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        if (lore.length > 0) {
            List<String> loreList = new ArrayList<>();
            for (String line : lore) {
                loreList.add(line);
            }
            meta.setLore(loreList);
        }
        item.setItemMeta(meta);
        return item;
    }
    private void addNavigationButtons(Inventory gui) {
        gui.setItem(49, createItem(Material.BARRIER, "§c❌ Fermer", "§7Fermer cette fenêtre"));
        gui.setItem(49, createItem(Material.EMERALD, "§a🔄 Rafraîchir", "§7Actualiser la liste"));
    }
    public void handleClick(Player player, int slot, ItemStack clickedItem) {
        if (clickedItem == null || !clickedItem.hasItemMeta() || !clickedItem.getItemMeta().hasDisplayName()) {
            return;
        }
        String displayName = clickedItem.getItemMeta().getDisplayName();
        if (displayName.equals("§c❌ Fermer")) {
            player.closeInventory();
            return;
        }
        if (displayName.equals("§a🔄 Rafraîchir")) {
            openTrackList(player);
            return;
        }
        if (displayName.equals("§e⬅️ Retour")) {
            openTrackList(player);
            return;
        }
        if (displayName.equals("§b🚀 Se Téléporter")) {
            player.closeInventory();
            MessageUtils.sendInfo(player, "§7Téléportation en cours...");
            return;
        }
        if (displayName.startsWith("§6🏁 ") && !displayName.equals("§e⬅️ Retour")) {
            String trackName = displayName.substring(4);
            Track track = findTrackByName(trackName);
            if (track != null) {
                openTrackInfo(player, track);
            }
        }
    }
    public void handleTeleport(Player player, String trackName) {
        Track track = findTrackByName(trackName);
        if (track == null) {
            MessageUtils.sendError(player, "❌ Piste non trouvée !");
            return;
        }
        List<TrackPoint> startPoints = track.getStartPoints();
        if (startPoints.isEmpty()) {
            MessageUtils.sendError(player, "❌ Cette piste n'a pas de point de départ !");
            return;
        }
        TrackPoint firstStartPoint = startPoints.get(0);
        org.bukkit.Location teleportLocation = firstStartPoint.getLocation().clone().add(0, 1, 0);
        player.teleport(teleportLocation);
        MessageUtils.sendSuccess(player, "✅ Téléporté au slot 1 de départ de la piste '" + trackName + "' !");
    }
    private List<Track> loadPublicTracksFromDatabase() {
        List<Track> tracks = new ArrayList<>();
        try (Connection connection = plugin.getDatabaseManager().getConnection()) {
            String sql = "SELECT id, name, description, world_name, creator_uuid, creator_name, is_public, laps, time_limit, bonus_enabled, created_at, updated_at FROM tracks WHERE is_public = true ORDER BY created_at DESC";
            PreparedStatement stmt = connection.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Track track = new Track(
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getString("world_name"),
                    rs.getString("creator_uuid"),
                    rs.getString("creator_name"),
                    rs.getBoolean("is_public"),
                    rs.getInt("laps"),
                    rs.getInt("time_limit"),
                    rs.getBoolean("bonus_enabled"),
                    rs.getLong("created_at"),
                    rs.getLong("updated_at")
                );
                loadTrackPoints(track);
                tracks.add(track);
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Erreur lors du chargement des pistes : " + e.getMessage());
        }
        return tracks;
    }
    private void loadTrackPoints(Track track) {
        try (Connection connection = plugin.getDatabaseManager().getConnection()) {
            String sql = "SELECT id, point_type, point_index, world_name, x, y, z, yaw, pitch FROM track_points WHERE track_id = ? ORDER BY point_type, point_index";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, track.getId());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                TrackPoint.PointType pointType = TrackPoint.PointType.valueOf(rs.getString("point_type"));
                int pointIndex = rs.getInt("point_index");
                org.bukkit.Location location = new org.bukkit.Location(
                    Bukkit.getWorld(rs.getString("world_name")),
                    rs.getDouble("x"),
                    rs.getDouble("y"),
                    rs.getDouble("z"),
                    rs.getFloat("yaw"),
                    rs.getFloat("pitch")
                );
                TrackPoint point = new TrackPoint(track.getId(), pointType, pointIndex, location);
                track.addPoint(point);
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Erreur lors du chargement des points de la piste : " + e.getMessage());
        }
    }
    public Track findTrackByName(String name) {
        try (Connection connection = plugin.getDatabaseManager().getConnection()) {
            String sql = "SELECT id, name, description, world_name, creator_uuid, creator_name, is_public, laps, time_limit, bonus_enabled, created_at, updated_at FROM tracks WHERE name = ? AND is_public = true";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, name);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Track track = new Track(
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getString("world_name"),
                    rs.getString("creator_uuid"),
                    rs.getString("creator_name"),
                    rs.getBoolean("is_public"),
                    rs.getInt("laps"),
                    rs.getInt("time_limit"),
                    rs.getBoolean("bonus_enabled"),
                    rs.getLong("created_at"),
                    rs.getLong("updated_at")
                );
                loadTrackPoints(track);
                return track;
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Erreur lors de la recherche de piste : " + e.getMessage());
        }
        return null;
    }
}
