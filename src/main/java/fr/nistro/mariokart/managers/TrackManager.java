package fr.nistro.mariokart.managers;
import fr.nistro.mariokart.MarioKartPlugin;
import fr.nistro.mariokart.models.Track;
import fr.nistro.mariokart.models.TrackPoint;
import fr.nistro.mariokart.utils.MessageUtils;
import fr.nistro.mariokart.utils.VisualEffects;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
public class TrackManager {
    private final MarioKartPlugin plugin;
    private final Map<UUID, Track> playersEditingTrack;
    private final Map<UUID, EditMode> playerEditModes;
    public enum EditMode {
        NONE,
        SELECTING_START,
        SELECTING_FINISH,
        ADDING_CHECKPOINTS,
        REMOVING_POINTS,
        SETTING_BOUNDS
    }
    public enum EditTool {
        START_WAND("§a🏁 Bâton de Slots de Départ", Material.GREEN_STAINED_GLASS, "Ajouter des slots de départ"),
        FINISH_WAND("§c🏁 Bâton de Ligne d'Arrivée", Material.RED_STAINED_GLASS, "Ajouter des points d'arrivée"),
        CHECKPOINT_WAND("§e🏁 Bâton de Checkpoint", Material.YELLOW_STAINED_GLASS, "Ajouter des checkpoints"),
        BONUS_WAND("§6🍎 Bâton de Bonus", Material.GOLDEN_APPLE, "Placer des bonus"),
        REMOVE_WAND("§4🗑️ Bâton de Suppression", Material.BARRIER, "Supprimer des points"),
        BOUNDS_WAND("§b📦 Bâton de Bordures", Material.BLUE_STAINED_GLASS, "Définir les bordures");
        private final String displayName;
        private final Material material;
        private final String description;
        EditTool(String displayName, Material material, String description) {
            this.displayName = displayName;
            this.material = material;
            this.description = description;
        }
        public String getDisplayName() { return displayName; }
        public Material getMaterial() { return material; }
        public String getDescription() { return description; }
    }
    public TrackManager(MarioKartPlugin plugin) {
        this.plugin = plugin;
        this.playersEditingTrack = new HashMap<>();
        this.playerEditModes = new HashMap<>();
        this.visualEffects = new VisualEffects(plugin);
    }
    private final VisualEffects visualEffects;
    public void startTrackCreation(Player player, String trackName) {
        Track track = new Track(trackName, player.getUniqueId().toString(), player.getName(), player.getWorld().getName());
        playersEditingTrack.put(player.getUniqueId(), track);
        playerEditModes.put(player.getUniqueId(), EditMode.NONE);
        giveEditTools(player);
        MessageUtils.sendSuccess(player, "🏁 Création de piste commencée : " + trackName);
        MessageUtils.sendInfo(player, "§eUtilisez les différents bâtons pour créer votre piste :");
        MessageUtils.sendInfo(player, "§a- Bâton vert : Slots de départ (ajoutez-en plusieurs)");
        MessageUtils.sendInfo(player, "§c- Bâton rouge : Ligne d'arrivée (ajoutez-en plusieurs)");
        MessageUtils.sendInfo(player, "§e- Bâton jaune : Checkpoints");
        MessageUtils.sendInfo(player, "§6- Bâton doré : Bonus");
        MessageUtils.sendInfo(player, "§4- Bâton noir : Supprimer des points");
        MessageUtils.sendInfo(player, "§7- Tapez /track save pour sauvegarder");
    }
    public void startTrackEditing(Player player, Track track) {
        playersEditingTrack.put(player.getUniqueId(), track);
        playerEditModes.put(player.getUniqueId(), EditMode.NONE);
        giveEditTools(player);
        showExistingTrackEffects(track);
        MessageUtils.sendSuccess(player, "🏁 Édition de piste activée : " + track.getName());
        MessageUtils.sendInfo(player, "§eUtilisez les différents bâtons pour modifier votre piste :");
        MessageUtils.sendInfo(player, "§a- Bâton vert : Ajouter des slots de départ");
        MessageUtils.sendInfo(player, "§c- Bâton rouge : Ajouter des points d'arrivée");
        MessageUtils.sendInfo(player, "§e- Bâton jaune : Ajouter des checkpoints");
        MessageUtils.sendInfo(player, "§6- Bâton doré : Ajouter des bonus");
        MessageUtils.sendInfo(player, "§4- Bâton noir : Supprimer des points");
        MessageUtils.sendInfo(player, "§7- Tapez /track save pour sauvegarder");
    }
    public void handleToolClick(Player player, EditTool tool, Location clickedLocation) {
        UUID playerId = player.getUniqueId();
        plugin.getLogger().info("Tool click: " + player.getName() + " using " + tool.getDisplayName() + " at " + clickedLocation.toString());
        if (!playersEditingTrack.containsKey(playerId)) {
            plugin.getLogger().warning("Player " + player.getName() + " is not editing a track!");
            return;
        }
        Track track = playersEditingTrack.get(playerId);
        plugin.getLogger().info("Processing tool click for track: " + track.getName());
        switch (tool) {
            case START_WAND:
                setStartPoint(player, track, clickedLocation);
                break;
            case FINISH_WAND:
                setFinishPoint(player, track, clickedLocation);
                break;
            case CHECKPOINT_WAND:
                addCheckpoint(player, track, clickedLocation);
                break;
            case BONUS_WAND:
                addBonus(player, track, clickedLocation);
                break;
            case REMOVE_WAND:
                removeNearestPoint(player, track, clickedLocation);
                break;
            case BOUNDS_WAND:
                MessageUtils.sendInfo(player, "§bFonctionnalité des bordures à venir !");
                break;
        }
    }
    private void setStartPoint(Player player, Track track, Location location) {
        plugin.getLogger().info("Adding start slot for track: " + track.getName());
        for (TrackPoint point : track.getStartPoints()) {
            if (point.getLocation().getBlockX() == location.getBlockX() && 
                point.getLocation().getBlockY() == location.getBlockY() && 
                point.getLocation().getBlockZ() == location.getBlockZ()) {
                visualEffects.showErrorEffect(player, "Slot déjà existant", "Un slot de départ existe déjà ici !");
                return;
            }
        }
        int nextIndex = track.getStartPointCount() + 1;
        TrackPoint startPoint = new TrackPoint(track.getId(), TrackPoint.PointType.START, nextIndex, location);
        track.addPoint(startPoint);
        plugin.getLogger().info("Start slot " + nextIndex + " added at: " + location.toString());
        visualEffects.showStartSlotEffect(player, location, nextIndex);
        showTrackStatus(player, track);
    }
    private void setFinishPoint(Player player, Track track, Location location) {
        plugin.getLogger().info("Adding finish slot for track: " + track.getName());
        for (TrackPoint point : track.getFinishPoints()) {
            if (point.getLocation().getBlockX() == location.getBlockX() && 
                point.getLocation().getBlockY() == location.getBlockY() && 
                point.getLocation().getBlockZ() == location.getBlockZ()) {
                visualEffects.showErrorEffect(player, "Point déjà existant", "Un point d'arrivée existe déjà ici !");
                return;
            }
        }
        int nextIndex = track.getFinishPointCount() + 1;
        TrackPoint finishPoint = new TrackPoint(track.getId(), TrackPoint.PointType.FINISH, nextIndex, location);
        track.addPoint(finishPoint);
        plugin.getLogger().info("Finish slot " + nextIndex + " added at: " + location.toString());
        visualEffects.showFinishSlotEffect(player, location, nextIndex);
        showTrackStatus(player, track);
    }
    private void addCheckpoint(Player player, Track track, Location location) {
        plugin.getLogger().info("Adding checkpoint for track: " + track.getName());
        for (TrackPoint point : track.getCheckpoints()) {
            if (point.getLocation().getBlockX() == location.getBlockX() && 
                point.getLocation().getBlockY() == location.getBlockY() && 
                point.getLocation().getBlockZ() == location.getBlockZ()) {
                visualEffects.showErrorEffect(player, "Checkpoint déjà existant", "Un checkpoint existe déjà ici !");
                return;
            }
        }
        TrackPoint adjacentCheckpoint = findAdjacentCheckpoint(track, location);
        if (adjacentCheckpoint != null) {
            extendCheckpoint(player, track, adjacentCheckpoint, location);
        } else {
            int nextIndex = getNextCheckpointIndex(track);
            TrackPoint checkpoint = new TrackPoint(track.getId(), TrackPoint.PointType.CHECKPOINT, nextIndex, location);
            track.addPoint(checkpoint);
            plugin.getLogger().info("Checkpoint " + nextIndex + " added at: " + location.toString());
            visualEffects.showCheckpointEffect(player, location, nextIndex);
        }
        showTrackStatus(player, track);
    }
    private TrackPoint findAdjacentCheckpoint(Track track, Location location) {
        for (TrackPoint point : track.getCheckpoints()) {
            Location pointLoc = point.getLocation();
            if (pointLoc.getBlockY() == location.getBlockY()) {
                int xDiff = Math.abs(pointLoc.getBlockX() - location.getBlockX());
                int zDiff = Math.abs(pointLoc.getBlockZ() - location.getBlockZ());
                if ((xDiff == 1 && zDiff == 0) || (xDiff == 0 && zDiff == 1)) {
                    return point;
                }
            }
        }
        return null;
    }
    private void extendCheckpoint(Player player, Track track, TrackPoint existingCheckpoint, Location newLocation) {
        TrackPoint extensionPoint = new TrackPoint(track.getId(), TrackPoint.PointType.CHECKPOINT, existingCheckpoint.getPointIndex(), newLocation);
        track.addPoint(extensionPoint);
        plugin.getLogger().info("Checkpoint " + existingCheckpoint.getPointIndex() + " extended at: " + newLocation.toString());
        visualEffects.showCheckpointExtensionEffect(player, newLocation, existingCheckpoint.getPointIndex());
    }
    private int getNextCheckpointIndex(Track track) {
        int maxIndex = 0;
        for (TrackPoint point : track.getCheckpoints()) {
            if (point.getPointIndex() > maxIndex) {
                maxIndex = point.getPointIndex();
            }
        }
        return maxIndex + 1;
    }
    private void removeNearestPoint(Player player, Track track, Location clickedLocation) {
        TrackPoint pointToRemove = null;
        for (TrackPoint point : track.getPoints()) {
            if (point.getLocation().getBlockX() == clickedLocation.getBlockX() && 
                point.getLocation().getBlockY() == clickedLocation.getBlockY() && 
                point.getLocation().getBlockZ() == clickedLocation.getBlockZ()) {
                pointToRemove = point;
                break;
            }
        }
        if (pointToRemove != null) {
            String pointTypeName = pointToRemove.getPointType().getDisplayName();
            Location pointLocation = pointToRemove.getLocation();
            if (pointToRemove.getPointType() == TrackPoint.PointType.CHECKPOINT) {
                removeEntireCheckpoint(player, track, pointToRemove);
                    } else {
            track.removePoint(pointToRemove);
            visualEffects.showRemoveEffect(player, pointLocation, pointTypeName);
            if (pointToRemove.getPointType() == TrackPoint.PointType.START) {
                visualEffects.cleanupStartHolograms(pointToRemove.getPointIndex());
            } else if (pointToRemove.getPointType() == TrackPoint.PointType.FINISH) {
                visualEffects.cleanupFinishHolograms(pointToRemove.getPointIndex());
            } else if (pointToRemove.getPointType() == TrackPoint.PointType.BONUS) {
                visualEffects.cleanupBonusHolograms(pointToRemove.getPointIndex());
            }
        }
            showTrackStatus(player, track);
        } else {
            visualEffects.showErrorEffect(player, "Aucun point trouvé", "Aucun point à cette position exacte");
        }
    }
    private void removeEntireCheckpoint(Player player, Track track, TrackPoint checkpointPoint) {
        int checkpointIndex = checkpointPoint.getPointIndex();
        int removedCount = 0;
        for (int i = track.getPoints().size() - 1; i >= 0; i--) {
            TrackPoint point = track.getPoints().get(i);
            if (point.getPointType() == TrackPoint.PointType.CHECKPOINT && 
                point.getPointIndex() == checkpointIndex) {
                track.getPoints().remove(i);
                removedCount++;
            }
        }
        plugin.getLogger().info("Removed entire checkpoint " + checkpointIndex + " (" + removedCount + " points)");
        visualEffects.showRemoveEffect(player, checkpointPoint.getLocation(), "Checkpoint " + checkpointIndex + " complet");
        visualEffects.cleanupCheckpointHolograms(checkpointIndex);
    }
    private void showTrackStatus(Player player, Track track) {
        MessageUtils.sendInfo(player, "§6=== Statut de la piste ===");
        MessageUtils.sendInfo(player, "§7Slots de départ : §e" + track.getStartPointCount() + " §7(slots)");
        MessageUtils.sendInfo(player, "§7Points d'arrivée : §e" + track.getFinishPointCount() + " §7(points)");
        int uniqueCheckpoints = track.getUniqueCheckpointCount();
        int totalCheckpointPoints = track.getCheckpointCount();
        MessageUtils.sendInfo(player, "§7Checkpoints : §e" + uniqueCheckpoints + " §7(zones) / §e" + totalCheckpointPoints + " §7(points)");
        MessageUtils.sendInfo(player, "§7Bonus : §6" + track.getBonusCount() + " §7(bonus)");
        MessageUtils.sendInfo(player, "§7Piste valide : " + (track.isValid() ? "§a✓" : "§c✗"));
        if (!track.isValid()) {
            MessageUtils.sendInfo(player, "§c❌ Piste incomplète ! Il faut :");
            if (track.getStartPointCount() == 0) {
                MessageUtils.sendInfo(player, "§7- Au moins un slot de départ");
            }
            if (track.getFinishPointCount() == 0) {
                MessageUtils.sendInfo(player, "§7- Au moins un point d'arrivée");
            }
            if (uniqueCheckpoints == 0) {
                MessageUtils.sendInfo(player, "§7- Au moins un checkpoint");
            }
        }
    }
    public void saveTrack(Player player) {
        UUID playerId = player.getUniqueId();
        if (!playersEditingTrack.containsKey(playerId)) {
            MessageUtils.sendError(player, "❌ Vous n'êtes pas en train de créer une piste !");
            return;
        }
        Track track = playersEditingTrack.get(playerId);
        if (!track.isValid()) {
            visualEffects.showErrorEffect(player, "Piste incomplète", "Vérifiez le statut avec /track status");
            showTrackStatus(player, track);
            return;
        }
        if (saveTrackToDatabase(track)) {
            visualEffects.showSaveSuccessEffect(player, track.getName());
            cleanupTrackVisualEffects(track);
            playersEditingTrack.remove(playerId);
            playerEditModes.remove(playerId);
            removeEditTools(player);
            MessageUtils.sendSuccess(player, "✅ Piste '" + track.getName() + "' sauvegardée avec succès !");
        } else {
            MessageUtils.sendError(player, "❌ Erreur de sauvegarde : Une piste avec ce nom existe déjà !");
        }
    }
    private boolean saveTrackToDatabase(Track track) {
        try (Connection connection = plugin.getDatabaseManager().getConnection()) {
            connection.setAutoCommit(false);
            try {
                String checkSql = "SELECT COUNT(*) FROM tracks WHERE id = ?";
                PreparedStatement checkStmt = connection.prepareStatement(checkSql);
                checkStmt.setString(1, track.getId());
                var resultSet = checkStmt.executeQuery();
                boolean isExistingTrack = resultSet.next() && resultSet.getInt(1) > 0;
                if (!isExistingTrack) {
                    String nameCheckSql = "SELECT COUNT(*) FROM tracks WHERE name = ?";
                    PreparedStatement nameCheckStmt = connection.prepareStatement(nameCheckSql);
                    nameCheckStmt.setString(1, track.getName());
                    var nameResultSet = nameCheckStmt.executeQuery();
                    if (nameResultSet.next() && nameResultSet.getInt(1) > 0) {
                        plugin.getLogger().warning("Tentative de sauvegarde d'une piste avec un nom déjà existant : " + track.getName());
                        return false; 
                    }
                } else {
                    String nameCheckSql = "SELECT COUNT(*) FROM tracks WHERE name = ? AND id != ?";
                    PreparedStatement nameCheckStmt = connection.prepareStatement(nameCheckSql);
                    nameCheckStmt.setString(1, track.getName());
                    nameCheckStmt.setString(2, track.getId());
                    var nameResultSet = nameCheckStmt.executeQuery();
                    if (nameResultSet.next() && nameResultSet.getInt(1) > 0) {
                        plugin.getLogger().warning("Tentative de sauvegarde d'une piste avec un nom déjà existant : " + track.getName());
                        return false; 
                    }
                }
                track.setUpdatedAt(System.currentTimeMillis());
                if (isExistingTrack) {
                    String trackSql = "UPDATE tracks SET name = ?, description = ?, world_name = ?, is_public = ?, laps = ?, time_limit = ?, bonus_enabled = ?, updated_at = ? WHERE id = ?";
                    PreparedStatement trackStmt = connection.prepareStatement(trackSql);
                    trackStmt.setString(1, track.getName());
                    trackStmt.setString(2, track.getDescription());
                    trackStmt.setString(3, track.getWorldName());
                    trackStmt.setBoolean(4, track.isPublic());
                    trackStmt.setInt(5, track.getLaps());
                    trackStmt.setInt(6, track.getTimeLimit());
                    trackStmt.setBoolean(7, track.isBonusEnabled());
                    trackStmt.setLong(8, track.getUpdatedAt());
                    trackStmt.setString(9, track.getId());
                    trackStmt.executeUpdate();
                    String deletePointsSql = "DELETE FROM track_points WHERE track_id = ?";
                    PreparedStatement deletePointsStmt = connection.prepareStatement(deletePointsSql);
                    deletePointsStmt.setString(1, track.getId());
                    deletePointsStmt.executeUpdate();
                } else {
                    String trackSql = "INSERT INTO tracks (id, name, description, world_name, creator_uuid, creator_name, is_public, laps, time_limit, bonus_enabled, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                    PreparedStatement trackStmt = connection.prepareStatement(trackSql);
                    trackStmt.setString(1, track.getId());
                    trackStmt.setString(2, track.getName());
                    trackStmt.setString(3, track.getDescription());
                    trackStmt.setString(4, track.getWorldName());
                    trackStmt.setString(5, track.getCreatorUuid());
                    trackStmt.setString(6, track.getCreatorName());
                    trackStmt.setBoolean(7, track.isPublic());
                    trackStmt.setInt(8, track.getLaps());
                    trackStmt.setInt(9, track.getTimeLimit());
                    trackStmt.setBoolean(10, track.isBonusEnabled());
                    trackStmt.setLong(11, track.getCreatedAt());
                    trackStmt.setLong(12, track.getUpdatedAt());
                    trackStmt.executeUpdate();
                }
                String pointSql = "INSERT INTO track_points (track_id, point_type, point_index, world_name, x, y, z, yaw, pitch) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement pointStmt = connection.prepareStatement(pointSql);
                for (TrackPoint point : track.getPoints()) {
                    pointStmt.setString(1, track.getId());
                    pointStmt.setString(2, point.getPointType().name());
                    pointStmt.setInt(3, point.getPointIndex());
                    pointStmt.setString(4, point.getLocation().getWorld().getName());
                    pointStmt.setDouble(5, point.getLocation().getX());
                    pointStmt.setDouble(6, point.getLocation().getY());
                    pointStmt.setDouble(7, point.getLocation().getZ());
                    pointStmt.setFloat(8, point.getLocation().getYaw());
                    pointStmt.setFloat(9, point.getLocation().getPitch());
                    pointStmt.executeUpdate();
                }
                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                plugin.getLogger().severe("Erreur lors de la sauvegarde de la piste : " + e.getMessage());
                return false;
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Erreur de connexion à la base de données : " + e.getMessage());
            return false;
        }
    }
    public void cancelTrackCreation(Player player) {
        UUID playerId = player.getUniqueId();
        if (playersEditingTrack.containsKey(playerId)) {
            Track track = playersEditingTrack.get(playerId);
            cleanupTrackVisualEffects(track);
        }
        playersEditingTrack.remove(playerId);
        playerEditModes.remove(playerId);
        removeEditTools(player);
        MessageUtils.sendError(player, "❌ Création de piste annulée");
    }
    private void giveEditTools(Player player) {
        for (EditTool tool : EditTool.values()) {
            ItemStack item = new ItemStack(tool.getMaterial());
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName(tool.getDisplayName());
            meta.setLore(java.util.Arrays.asList(
                "§7" + tool.getDescription(),
                "§7Clic pour utiliser"
            ));
            item.setItemMeta(meta);
            player.getInventory().addItem(item);
        }
    }
    private void removeEditTools(Player player) {
        for (EditTool tool : EditTool.values()) {
            for (int i = 0; i < player.getInventory().getSize(); i++) {
                ItemStack item = player.getInventory().getItem(i);
                if (item != null && 
                    item.getType() == tool.getMaterial() && 
                    item.hasItemMeta() && 
                    item.getItemMeta().hasDisplayName() && 
                    item.getItemMeta().getDisplayName().equals(tool.getDisplayName())) {
                    player.getInventory().setItem(i, null);
                    break;
                }
            }
        }
    }
    public boolean isEditingTrack(Player player) {
        return playersEditingTrack.containsKey(player.getUniqueId());
    }
    public Track getEditingTrack(Player player) {
        return playersEditingTrack.get(player.getUniqueId());
    }
    public EditTool getToolFromItem(ItemStack item) {
        if (item == null || !item.hasItemMeta() || !item.getItemMeta().hasDisplayName()) {
            return null;
        }
        String displayName = item.getItemMeta().getDisplayName();
        for (EditTool tool : EditTool.values()) {
            if (tool.getDisplayName().equals(displayName)) {
                return tool;
            }
        }
        return null;
    }
    /**
     * Nettoie tous les effets visuels d'une piste spécifique
     */
    private void cleanupTrackVisualEffects(Track track) {
        plugin.getLogger().info("Nettoyage des effets visuels pour la piste: " + track.getName());
        for (TrackPoint point : track.getPoints()) {
            switch (point.getPointType()) {
                case START:
                    visualEffects.cleanupStartHolograms(point.getPointIndex());
                    break;
                case FINISH:
                    visualEffects.cleanupFinishHolograms(point.getPointIndex());
                    break;
                case CHECKPOINT:
                    visualEffects.cleanupCheckpointHolograms(point.getPointIndex());
                    break;
            }
        }
        visualEffects.stopAllFloatingParticles();
        plugin.getLogger().info("Effets visuels nettoyés pour " + track.getPoints().size() + " points");
    }
    private void addBonus(Player player, Track track, Location location) {
        plugin.getLogger().info("Adding bonus for track: " + track.getName());
        for (TrackPoint point : track.getPoints()) {
            if (point.getPointType() == TrackPoint.PointType.BONUS &&
                point.getLocation().getBlockX() == location.getBlockX() && 
                point.getLocation().getBlockY() == location.getBlockY() && 
                point.getLocation().getBlockZ() == location.getBlockZ()) {
                visualEffects.showErrorEffect(player, "Bonus déjà existant", "Un bonus existe déjà ici !");
                return;
            }
        }
        int nextIndex = getNextBonusIndex(track);
        TrackPoint bonusPoint = new TrackPoint(track.getId(), TrackPoint.PointType.BONUS, nextIndex, location);
        track.addPoint(bonusPoint);
        plugin.getLogger().info("Bonus " + nextIndex + " added at: " + location.toString());
        visualEffects.showBonusEffect(player, location, nextIndex);
        showTrackStatus(player, track);
    }
    private int getNextBonusIndex(Track track) {
        int maxIndex = 0;
        for (TrackPoint point : track.getPoints()) {
            if (point.getPointType() == TrackPoint.PointType.BONUS && point.getPointIndex() > maxIndex) {
                maxIndex = point.getPointIndex();
            }
        }
        return maxIndex + 1;
    }
    private void showExistingTrackEffects(Track track) {
        plugin.getLogger().info("Affichage des effets visuels pour les points existants de la piste: " + track.getName());
        for (TrackPoint point : track.getPoints()) {
            switch (point.getPointType()) {
                case START:
                    visualEffects.createStartFloatingParticle(point.getLocation(), org.bukkit.Particle.HAPPY_VILLAGER, "Départ " + point.getPointIndex());
                    break;
                case FINISH:
                    visualEffects.createFinishFloatingParticle(point.getLocation(), org.bukkit.Particle.FIREWORK, "Arrivée " + point.getPointIndex());
                    break;
                case CHECKPOINT:
                    visualEffects.createCheckpointFloatingParticle(point.getLocation(), org.bukkit.Particle.ENCHANT, "CP " + point.getPointIndex());
                    break;
                case BONUS:
                    visualEffects.createBonusFloatingParticle(point.getLocation(), point.getPointIndex());
                    break;
            }
        }
        plugin.getLogger().info("Effets visuels affichés pour " + track.getPoints().size() + " points");
    }
}
