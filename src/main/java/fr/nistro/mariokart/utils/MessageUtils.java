package fr.nistro.mariokart.utils;
import fr.nistro.mariokart.MarioKartPlugin;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
public class MessageUtils {
    private static MarioKartPlugin plugin;
    public static void setPlugin(MarioKartPlugin pluginInstance) {
        plugin = pluginInstance;
    }
    public static void sendMessage(CommandSender sender, String message) {
        String prefix = plugin.getConfigManager().getMessagePrefix();
        sender.sendMessage(ChatColor.translateAlternateColorCodes('&', prefix + message));
    }
    public static void sendMessage(Player player, String message) {
        sendMessage((CommandSender) player, message);
    }
    public static void sendSuccess(CommandSender sender, String message) {
        sendMessage(sender, "&a✅ " + message);
    }
    public static void sendError(CommandSender sender, String message) {
        sendMessage(sender, "&c❌ " + message);
    }
    public static void sendInfo(CommandSender sender, String message) {
        sendMessage(sender, "&eℹ " + message);
    }
    public static void sendWarning(CommandSender sender, String message) {
        sendMessage(sender, "&6⚠ " + message);
    }
    public static void sendRaceMessage(CommandSender sender, String message) {
        sendMessage(sender, "&b🏁 " + message);
    }
    public static void sendKartMessage(CommandSender sender, String message) {
        sendMessage(sender, "&d🏎 " + message);
    }
    public static void sendPowerUpMessage(CommandSender sender, String message) {
        sendMessage(sender, "&a⚡ " + message);
    }
    public static void broadcastMessage(String message) {
        String prefix = plugin.getConfigManager().getMessagePrefix();
        String formattedMessage = ChatColor.translateAlternateColorCodes('&', prefix + message);
        plugin.getServer().broadcastMessage(formattedMessage);
    }
    public static void broadcastRaceMessage(String message) {
        broadcastMessage("&b🏁 " + message);
    }
    public static void sendTitle(Player player, String title, String subtitle) {
        player.sendTitle(
            ChatColor.translateAlternateColorCodes('&', title),
            ChatColor.translateAlternateColorCodes('&', subtitle),
            10, 40, 10
        );
    }
    public static void sendRaceStartTitle(Player player, int countdown) {
        sendTitle(player, "&a🏁 Course commence dans", "&e" + countdown + " secondes");
    }
    public static void sendRaceFinishTitle(Player player, int position) {
        String positionText = getPositionText(position);
        sendTitle(player, "&e🏆 Course terminée !", "&6Vous arrivez " + positionText);
    }
    private static String getPositionText(int position) {
        switch (position) {
            case 1: return "&6&l1er !";
            case 2: return "&7&l2ème !";
            case 3: return "&c&l3ème !";
            default: return "&e" + position + "ème !";
        }
    }
    public static void sendActionBar(Player player, String message) {
    }
    public static void sendRaceProgress(Player player, int currentLap, int totalLaps, int currentCheckpoint, int totalCheckpoints) {
        String progress = String.format("&eTour %d/%d &7- &aCheckpoint %d/%d", 
            currentLap, totalLaps, currentCheckpoint + 1, totalCheckpoints);
        sendActionBar(player, progress);
    }
}
