package fr.nistro.mariokart.listeners;
import fr.nistro.mariokart.MarioKartPlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
public class ChatInputListener implements Listener {
    private final MarioKartPlugin plugin;
    public ChatInputListener(MarioKartPlugin plugin) {
        this.plugin = plugin;
    }
    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        String message = event.getMessage();
        if (plugin.getChatInputManager().hasPendingInput(player)) {
            event.setCancelled(true); 
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                plugin.getChatInputManager().handleChatInput(player, message);
            });
        }
    }
}
