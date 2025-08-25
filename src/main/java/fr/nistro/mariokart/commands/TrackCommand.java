package fr.nistro.mariokart.commands;
import fr.nistro.mariokart.MarioKartPlugin;
import fr.nistro.mariokart.managers.TrackManager;
import fr.nistro.mariokart.models.Track;
import fr.nistro.mariokart.models.TrackPoint;
import fr.nistro.mariokart.utils.MessageUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
public class TrackCommand implements CommandExecutor {
    private final MarioKartPlugin plugin;
    private final TrackManager trackManager;
    public TrackCommand(MarioKartPlugin plugin, TrackManager trackManager) {
        this.plugin = plugin;
        this.trackManager = trackManager;
    }
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            MessageUtils.sendError(sender, "❌ Cette commande ne peut être utilisée que par un joueur !");
            return true;
        }
        Player player = (Player) sender;
        if (args.length == 0) {
            sendHelp(player);
            return true;
        }
        String subCommand = args[0].toLowerCase();
        switch (subCommand) {
            case "admin":
                if (!player.hasPermission("mariokart.admin")) {
                    MessageUtils.sendError(player, "❌ Vous n'avez pas la permission d'utiliser cette commande !");
                    return true;
                }
                handleAdmin(player, args);
                break;
            case "list":
                handleList(player);
                break;
            case "info":
                handleInfo(player, args);
                break;
            case "gui":
                handleGUI(player);
                break;
            default:
                sendHelp(player);
                break;
        }
        return true;
    }
    private void handleAdmin(Player player, String[] args) {
        if (args.length < 2) {
            sendAdminHelp(player);
            return;
        }
        String adminSubCommand = args[1].toLowerCase();
        switch (adminSubCommand) {
            case "create":
                handleCreate(player, args);
                break;
            case "save":
                handleSave(player);
                break;
            case "cancel":
                handleCancel(player);
                break;
            case "delete":
                handleDelete(player, args);
                break;
            case "status":
                handleStatus(player);
                break;
            case "edit":
                handleEdit(player, args);
                break;
            case "gui":
                handleAdminGUI(player);
                break;
            case "cleanup":
                handleCleanup(player);
                break;
            case "cleanupall":
                handleCleanupAll(player);
                break;
            default:
                sendAdminHelp(player);
                break;
        }
    }
    private void handleCreate(Player player, String[] args) {
        if (trackManager.isEditingTrack(player)) {
            MessageUtils.sendError(player, "❌ Vous êtes déjà en train de créer une piste !");
            return;
        }
        if (args.length < 3) {
            MessageUtils.sendError(player, "❌ Usage : /track admin create <nom>");
            return;
        }
        String trackName = args[2];
        trackManager.startTrackCreation(player, trackName);
    }
    private void handleSave(Player player) {
        if (!trackManager.isEditingTrack(player)) {
            MessageUtils.sendError(player, "❌ Vous n'êtes pas en train de créer une piste !");
            return;
        }
        trackManager.saveTrack(player);
    }
    private void handleCancel(Player player) {
        if (!trackManager.isEditingTrack(player)) {
            MessageUtils.sendError(player, "❌ Vous ne créez pas de piste actuellement !");
            return;
        }
        trackManager.cancelTrackCreation(player);
    }
    private void handleStatus(Player player) {
        if (!trackManager.isEditingTrack(player)) {
            MessageUtils.sendError(player, "❌ Vous n'êtes pas en train de créer une piste !");
            return;
        }
        Track track = trackManager.getEditingTrack(player);
        showTrackStatus(player, track);
    }
    private void handleList(Player player) {
        List<Track> tracks = loadTracksFromDatabase();
        if (tracks.isEmpty()) {
            MessageUtils.sendInfo(player, "📋 Aucune piste créée pour le moment.");
            return;
        }
        MessageUtils.sendInfo(player, "📋 Pistes disponibles :");
        tracks.forEach(track -> {
            String status = track.isPublic() ? "§aPublic" : "§cPrivé";
            MessageUtils.sendInfo(player, String.format("§7- §e%s §7(%s) §7- %d slots départ, %d arrivées, %d checkpoints §7- Créé par %s", 
                track.getName(), status, track.getStartPointCount(), track.getFinishPointCount(), track.getCheckpointCount(), track.getCreatorName()));
        });
    }
    private void handleInfo(Player player, String[] args) {
        if (args.length < 2) {
            MessageUtils.sendError(player, "❌ Usage : /track info <nom>");
            return;
        }
        String trackName = args[1];
        Track track = findTrackByName(trackName);
        if (track == null) {
            MessageUtils.sendError(player, "❌ Piste '" + trackName + "' non trouvée !");
            return;
        }
        MessageUtils.sendInfo(player, "🏁 Informations sur la piste :");
        MessageUtils.sendInfo(player, "§7Nom : §e" + track.getName());
        MessageUtils.sendInfo(player, "§7Créateur : §e" + track.getCreatorName());
        MessageUtils.sendInfo(player, "§7Monde : §e" + track.getWorldName());
        MessageUtils.sendInfo(player, "§7Slots de départ : §e" + track.getStartPointCount());
        MessageUtils.sendInfo(player, "§7Points d'arrivée : §e" + track.getFinishPointCount());
        MessageUtils.sendInfo(player, "§7Checkpoints : §e" + track.getCheckpointCount());
        MessageUtils.sendInfo(player, "§7Tours : §e" + track.getLaps());
        MessageUtils.sendInfo(player, "§7Statut : §e" + (track.isPublic() ? "Public" : "Privé"));
        MessageUtils.sendInfo(player, "§7Créée le : §e" + new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(new java.util.Date(track.getCreatedAt())));
    }
    private void handleDelete(Player player, String[] args) {
        if (args.length < 3) {
            MessageUtils.sendError(player, "❌ Usage : /track admin delete <nom>");
            return;
        }
        String trackName = args[2];
        Track track = findTrackByName(trackName);
        if (track == null) {
            MessageUtils.sendError(player, "❌ Piste '" + trackName + "' non trouvée !");
            return;
        }
        if (!track.getCreatorUuid().equals(player.getUniqueId().toString()) && !player.hasPermission("mariokart.admin")) {
            MessageUtils.sendError(player, "❌ Vous ne pouvez supprimer que vos propres pistes !");
            return;
        }
        if (deleteTrackFromDatabase(track.getId())) {
            MessageUtils.sendSuccess(player, "✅ Piste '" + trackName + "' supprimée !");
        } else {
            MessageUtils.sendError(player, "❌ Erreur lors de la suppression de la piste !");
        }
    }
    private void showTrackStatus(Player player, Track track) {
        MessageUtils.sendInfo(player, "§6=== Statut de la piste ===");
        MessageUtils.sendInfo(player, "§7Départ : " + (track.getStartPoint() != null ? "§a✓" : "§c✗"));
        MessageUtils.sendInfo(player, "§7Arrivée : " + (track.getFinishPoint() != null ? "§a✓" : "§c✗"));
        MessageUtils.sendInfo(player, "§7Checkpoints : §e" + track.getCheckpointCount());
        MessageUtils.sendInfo(player, "§7Valide : " + (track.isValid() ? "§a✓" : "§c✗"));
    }
    private List<Track> loadTracksFromDatabase() {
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
                    rs.getLong("created_at"),
                    rs.getLong("updated_at")
                );
                track.setTimeLimit(rs.getInt("time_limit"));
                track.setBonusEnabled(rs.getBoolean("bonus_enabled"));
                tracks.add(track);
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Erreur lors du chargement des pistes : " + e.getMessage());
        }
        return tracks;
    }
    private Track findTrackByName(String name) {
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
                    rs.getLong("created_at"),
                    rs.getLong("updated_at")
                );
                track.setTimeLimit(rs.getInt("time_limit"));
                track.setBonusEnabled(rs.getBoolean("bonus_enabled"));
                return track;
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Erreur lors de la recherche de piste : " + e.getMessage());
        }
        return null;
    }
    private boolean deleteTrackFromDatabase(String trackId) {
        try (Connection connection = plugin.getDatabaseManager().getConnection()) {
            String sql = "DELETE FROM tracks WHERE id = ?";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, trackId);
            int result = stmt.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            plugin.getLogger().severe("Erreur lors de la suppression de piste : " + e.getMessage());
            return false;
        }
    }
    private void handleGUI(Player player) {
        fr.nistro.mariokart.gui.TrackPlayerGUI gui = new fr.nistro.mariokart.gui.TrackPlayerGUI(plugin);
        gui.openTrackList(player);
    }
    private void handleAdminGUI(Player player) {
        if (!player.hasPermission("mariokart.admin")) {
            MessageUtils.sendError(player, "❌ Vous n'avez pas la permission d'utiliser cette commande !");
            return;
        }
        fr.nistro.mariokart.gui.TrackManagementGUI gui = new fr.nistro.mariokart.gui.TrackManagementGUI(plugin);
        gui.openTrackList(player);
    }
    private void handleCleanup(Player player) {
        if (!player.hasPermission("mariokart.admin")) {
            MessageUtils.sendError(player, "❌ Vous n'avez pas la permission d'utiliser cette commande !");
            return;
        }
        plugin.getVisualEffects().cleanupHolograms();
        MessageUtils.sendSuccess(player, "✅ Hologrammes nettoyés avec succès !");
    }
    private void handleCleanupAll(Player player) {
        if (!player.hasPermission("mariokart.admin")) {
            MessageUtils.sendError(player, "❌ Vous n'avez pas la permission d'utiliser cette commande !");
            return;
        }
        plugin.getVisualEffects().cleanupAllHolograms();
        MessageUtils.sendSuccess(player, "✅ Nettoyage complet des hologrammes effectué !");
    }
    private void handleEdit(Player player, String[] args) {
        if (trackManager.isEditingTrack(player)) {
            MessageUtils.sendError(player, "❌ Vous êtes déjà en train d'éditer une piste !");
            return;
        }
        if (args.length < 3) {
            MessageUtils.sendError(player, "❌ Usage : /track admin edit <nom>");
            return;
        }
        String trackName = args[2];
        Track track = findTrackByName(trackName);
        if (track == null) {
            MessageUtils.sendError(player, "❌ Piste '" + trackName + "' non trouvée !");
            return;
        }
        if (!track.getCreatorUuid().equals(player.getUniqueId().toString()) && !player.hasPermission("mariokart.admin")) {
            MessageUtils.sendError(player, "❌ Vous ne pouvez éditer que vos propres pistes !");
            return;
        }
        if (loadTrackPoints(track)) {
            trackManager.startTrackEditing(player, track);
            MessageUtils.sendSuccess(player, "✅ Mode édition activé pour la piste '" + trackName + "' !");
            MessageUtils.sendInfo(player, "§7Utilisez les outils d'édition pour modifier la piste.");
        } else {
            MessageUtils.sendError(player, "❌ Erreur lors du chargement des points de la piste !");
        }
    }
    private boolean loadTrackPoints(Track track) {
        try (Connection connection = plugin.getDatabaseManager().getConnection()) {
            String sql = "SELECT point_type, point_index, world_name, x, y, z FROM track_points WHERE track_id = ? ORDER BY point_type, point_index";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, track.getId());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String pointTypeStr = rs.getString("point_type");
                int pointIndex = rs.getInt("point_index");
                String worldName = rs.getString("world_name");
                double x = rs.getDouble("x");
                double y = rs.getDouble("y");
                double z = rs.getDouble("z");
                TrackPoint.PointType pointType = TrackPoint.PointType.valueOf(pointTypeStr);
                org.bukkit.Location location = new org.bukkit.Location(
                    plugin.getServer().getWorld(worldName), x, y, z
                );
                TrackPoint point = new TrackPoint(track.getId(), pointType, pointIndex, location);
                track.addPoint(point);
            }
            return true;
        } catch (SQLException e) {
            plugin.getLogger().severe("Erreur lors du chargement des points de la piste : " + e.getMessage());
            return false;
        }
    }
    private void sendHelp(Player player) {
        MessageUtils.sendInfo(player, "🏁 Commandes de pistes :");
        MessageUtils.sendInfo(player, "§7/track list §e- Lister toutes les pistes");
        MessageUtils.sendInfo(player, "§7/track info <nom> §e- Voir les infos d'une piste");
        MessageUtils.sendInfo(player, "§7/track gui §e- Interface de consultation des pistes");
        if (player.hasPermission("mariokart.admin")) {
            MessageUtils.sendInfo(player, "§7/track admin §e- Commandes d'administration");
        }
    }
    private void sendAdminHelp(Player player) {
        MessageUtils.sendInfo(player, "🏁 Commandes de pistes (Admin) :");
        MessageUtils.sendInfo(player, "§7/track admin create <nom> §e- Créer une nouvelle piste");
        MessageUtils.sendInfo(player, "§7/track admin save §e- Sauvegarder la piste en cours");
        MessageUtils.sendInfo(player, "§7/track admin cancel §e- Annuler la création en cours");
        MessageUtils.sendInfo(player, "§7/track admin status §e- Voir le statut de la piste en cours");
        MessageUtils.sendInfo(player, "§7/track admin delete <nom> §e- Supprimer une piste");
        MessageUtils.sendInfo(player, "§7/track admin edit <nom> §e- Éditer une piste existante");
        MessageUtils.sendInfo(player, "§7/track admin gui §e- Interface de gestion des pistes (Admin)");
        MessageUtils.sendInfo(player, "§7/track admin cleanup §e- Nettoyer les hologrammes (Admin)");
        MessageUtils.sendInfo(player, "§7/track admin cleanupall §e- Nettoyer TOUS les hologrammes (Admin)");
    }
}
