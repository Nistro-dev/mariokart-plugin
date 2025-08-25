package fr.nistro.mariokart.gui;
import fr.nistro.mariokart.MarioKartPlugin;
import fr.nistro.mariokart.managers.ChatInputManager;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
public class TrackManagementGUI {
    private final MarioKartPlugin plugin;
    private static final int GUI_SIZE = 54; 
    private static final String GUI_TITLE = "§8Gestion des Pistes";
    private final Map<String, Track> editingTracks = new HashMap<>();
    public TrackManagementGUI(MarioKartPlugin plugin) {
        this.plugin = plugin;
    }
    public void openTrackList(Player player) {
        Inventory gui = Bukkit.createInventory(null, GUI_SIZE, GUI_TITLE);
        List<Track> tracks = loadAllTracksFromDatabase();
        if (tracks.isEmpty()) {
            ItemStack noTracksItem = createItem(Material.BARRIER, "§cAucune piste", 
                "§7Aucune piste n'a été créée pour le moment.");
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
        Inventory gui = Bukkit.createInventory(null, 27, "§8Infos: " + track.getName());
        gui.setItem(4, createItem(Material.PAPER, "§e" + track.getName(), 
            "§7Créateur: §f" + track.getCreatorName(),
            "§7Monde: §f" + track.getWorldName(),
            "§7Statut: §f" + (track.isPublic() ? "Public" : "Privé"),
            "§7Tours: §f" + track.getLaps(),
            "§7Créée le: §f" + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(track.getCreatedAt())));
        gui.setItem(10, createItem(Material.GREEN_STAINED_GLASS, "§aSlots de Départ", 
            "§7Nombre: §f" + track.getStartPointCount()));
        gui.setItem(12, createItem(Material.RED_STAINED_GLASS, "§cPoints d'Arrivée", 
            "§7Nombre: §f" + track.getFinishPointCount()));
        gui.setItem(14, createItem(Material.YELLOW_STAINED_GLASS, "§eCheckpoints", 
            "§7Nombre: §f" + track.getCheckpointCount()));
        gui.setItem(16, createItem(Material.EMERALD, "§aStatut", 
            "§7Valide: " + (track.isValid() ? "§a✓" : "§c✗")));
        gui.setItem(20, createItem(Material.COMPASS, "§bSe Téléporter", 
            "§7Clic pour aller au slot 1 de départ"));
        if (player.hasPermission("mariokart.admin")) {
            gui.setItem(22, createItem(Material.ANVIL, "§6Modifier les Paramètres", 
                "§7Clic pour éditer les paramètres",
                "§7(Admin uniquement)"));
        } else {
            gui.setItem(22, createItem(Material.BARRIER, "§cFermer", 
                "§7Fermer cette fenêtre"));
        }
        gui.setItem(24, createItem(Material.ARROW, "§eRetour", 
            "§7Retour à la liste des pistes"));
        player.openInventory(gui);
    }
    public void openTrackEditGUI(Player player, Track track) {
        editingTracks.put(track.getName(), track);
        Inventory gui = Bukkit.createInventory(null, 36, "§8Édition: " + track.getName());
        gui.setItem(4, createItem(Material.PAPER, "§e" + track.getName(), 
            "§7Modification des paramètres",
            "§7Clic sur les items pour changer"));
        gui.setItem(10, createItem(Material.REPEATER, "§aNombre de Tours", 
            "§7Actuel: §f" + track.getLaps() + " tours",
            "§7Clic pour modifier"));
        gui.setItem(12, createItem(Material.GLOBE_BANNER_PATTERN, "§bVisibilité", 
            "§7Actuel: " + (track.isPublic() ? "§aPublic" : "§cPrivé"),
            "§7Clic pour basculer"));
        gui.setItem(14, createItem(Material.BOOK, "§eDescription", 
            "§7Actuel: §f" + (track.getDescription() != null ? track.getDescription() : "Aucune"),
            "§7Clic pour modifier"));
        gui.setItem(19, createItem(Material.CLOCK, "§6Temps Limite", 
            "§7Actuel: §f" + (track.getTimeLimit() > 0 ? track.getTimeLimit() + " min" : "Illimité"),
            "§7Clic pour modifier"));
        gui.setItem(21, createItem(Material.PLAYER_HEAD, "§dJoueurs Max", 
            "§7Actuel: §f" + track.getMaxPlayers() + " joueurs",
            "§7(Basé sur les points de départ)"));
        gui.setItem(23, createItem(Material.GOLDEN_APPLE, "§6Bonus Activés", 
            "§7Actuel: " + (track.isBonusEnabled() ? "§aOui" : "§cNon"),
            "§7Clic pour basculer"));
        gui.setItem(30, createItem(Material.LIME_CONCRETE, "§aSauvegarder", 
            "§7Sauvegarder les modifications"));
        gui.setItem(32, createItem(Material.RED_CONCRETE, "§cAnnuler", 
            "§7Annuler les modifications"));
        gui.setItem(34, createItem(Material.ARROW, "§eRetour", 
            "§7Retour aux infos de la piste"));
        player.openInventory(gui);
    }
    private ItemStack createTrackItem(Track track) {
        List<String> lore = new ArrayList<>();
        lore.add("§7Créateur: §f" + track.getCreatorName());
        lore.add("§7Monde: §f" + track.getWorldName());
        lore.add("§7Slots départ: §a" + track.getStartPointCount());
        lore.add("§7Points arrivée: §c" + track.getFinishPointCount());
        lore.add("§7Checkpoints: §e" + track.getCheckpointCount());
        lore.add("§7Statut: " + (track.isValid() ? "§a✓ Valide" : "§c✗ Invalide"));
        lore.add("§7Créée le: §f" + new SimpleDateFormat("dd/MM/yyyy").format(track.getCreatedAt()));
        lore.add("");
        lore.add("§eClic gauche: §7Voir les détails");
        lore.add("§eClic droit: §7Se téléporter");
        Material material = track.isValid() ? Material.GREEN_CONCRETE : Material.RED_CONCRETE;
        return createItem(material, "§e" + track.getName(), lore.toArray(new String[0]));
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
        gui.setItem(49, createItem(Material.BARRIER, "§cFermer", "§7Fermer cette fenêtre"));
        gui.setItem(49, createItem(Material.EMERALD, "§aRafraîchir", "§7Actualiser la liste"));
    }
    public void handleClick(Player player, int slot, ItemStack clickedItem) {
        if (clickedItem == null || !clickedItem.hasItemMeta() || !clickedItem.getItemMeta().hasDisplayName()) {
            return;
        }
        String displayName = clickedItem.getItemMeta().getDisplayName();
        if (displayName.equals("§cFermer")) {
            player.closeInventory();
            return;
        }
        if (displayName.equals("§aRafraîchir")) {
            openTrackList(player);
            return;
        }
        if (displayName.equals("§eRetour")) {
            openTrackList(player);
            return;
        }
        if (displayName.equals("§bSe Téléporter")) {
            // La téléportation est gérée par le listener qui a accès au titre de l'inventaire
            return;
        }
        if (displayName.equals("§6Modifier les Paramètres")) {
            // Le nom de la piste doit être extrait depuis le titre de l'inventaire
            // Cette méthode est appelée depuis le listener qui a déjà extrait le nom
            return;
        }
        if (displayName.startsWith("§e") && !displayName.equals("§eRetour")) {
            String trackName = displayName.substring(2); 
            Track track = findTrackByName(trackName);
            if (track != null) {
                openTrackInfo(player, track);
            }
        }
    }
    public void handleEditClick(Player player, int slot, ItemStack clickedItem, Track track) {
        if (clickedItem == null || !clickedItem.hasItemMeta() || !clickedItem.getItemMeta().hasDisplayName()) {
            return;
        }
        String displayName = clickedItem.getItemMeta().getDisplayName();
        if (displayName.equals("§eRetour")) {
            openTrackInfo(player, track);
            return;
        }
        if (displayName.equals("§cAnnuler")) {
            openTrackInfo(player, track);
            return;
        }
        if (displayName.equals("§aSauvegarder")) {
            track.setUpdatedAt(System.currentTimeMillis());
            boolean success = plugin.getDatabaseManager().updateTrackParameters(
                track.getId(),
                track.getLaps(),
                track.isPublic(),
                track.getTimeLimit(),
                track.isBonusEnabled(),
                track.getDescription()
            );
            if (success) {
                MessageUtils.sendSuccess(player, "✅ Paramètres sauvegardés avec succès !");
                clearEditingTrack(track.getName());
            } else {
                MessageUtils.sendError(player, "❌ Erreur lors de la sauvegarde des paramètres !");
            }
            openTrackInfo(player, track);
            return;
        }
        if (displayName.equals("§aNombre de Tours")) {
            plugin.getChatInputManager().startInput(player, track, ChatInputManager.InputType.LAPS);
            return;
        }
        if (displayName.equals("§bVisibilité")) {
            track.setPublic(!track.isPublic());
            MessageUtils.sendSuccess(player, "✅ Visibilité changée : " + (track.isPublic() ? "§aPublic" : "§cPrivé"));
            openTrackEditGUI(player, track);
            return;
        }
        if (displayName.equals("§eDescription")) {
            plugin.getChatInputManager().startInput(player, track, ChatInputManager.InputType.DESCRIPTION);
            return;
        }
        if (displayName.equals("§6Temps Limite")) {
            plugin.getChatInputManager().startInput(player, track, ChatInputManager.InputType.TIME_LIMIT);
            return;
        }
        if (displayName.equals("§6Bonus Activés")) {
            track.setBonusEnabled(!track.isBonusEnabled());
            MessageUtils.sendSuccess(player, "✅ Bonus " + (track.isBonusEnabled() ? "§aactivés" : "§cdésactivés"));
            openTrackEditGUI(player, track);
            return;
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
        org.bukkit.Location teleportLocation = firstStartPoint.getLocation().clone().add(0, 2, 0);
        // Vérifier que la position est sûre
        while (teleportLocation.getBlock().getType().isSolid()) {
            teleportLocation.add(0, 1, 0);
        }
        player.teleport(teleportLocation);
        MessageUtils.sendSuccess(player, "✅ Téléporté au slot 1 de départ de la piste '" + trackName + "' !");
    }
    private List<Track> loadAllTracksFromDatabase() {
        List<Track> tracks = new ArrayList<>();
        try (Connection connection = plugin.getDatabaseManager().getConnection()) {
            String sql = "SELECT id, name, description, world_name, creator_uuid, creator_name, is_public, laps, time_limit, bonus_enabled, created_at, updated_at FROM tracks ORDER BY created_at DESC";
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
            String sql = "SELECT id, name, description, world_name, creator_uuid, creator_name, is_public, laps, time_limit, bonus_enabled, created_at, updated_at FROM tracks WHERE name = ?";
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
    /**
     * Récupère une piste depuis le cache d'édition
     */
    public Track getEditingTrack(String trackName) {
        return editingTracks.get(trackName);
    }
    /**
     * Nettoie le cache d'édition après sauvegarde
     */
    public void clearEditingTrack(String trackName) {
        editingTracks.remove(trackName);
    }
}
