package fr.nistro.mariokart;
import fr.nistro.mariokart.commands.TrackCommand;
import fr.nistro.mariokart.commands.TrackTabCompleter;
import fr.nistro.mariokart.listeners.ChatInputListener;
import fr.nistro.mariokart.listeners.TrackListener;
import fr.nistro.mariokart.listeners.GUIListener;
import fr.nistro.mariokart.managers.ChatInputManager;
import fr.nistro.mariokart.managers.ConfigManager;
import fr.nistro.mariokart.managers.DatabaseManager;
import fr.nistro.mariokart.managers.TrackManager;
import fr.nistro.mariokart.utils.MessageUtils;
import fr.nistro.mariokart.utils.VisualEffects;
import fr.nistro.mariokart.gui.TrackManagementGUI;
import org.bukkit.plugin.java.JavaPlugin;
public class MarioKartPlugin extends JavaPlugin {
    private static MarioKartPlugin instance;
    private ConfigManager configManager;
    private DatabaseManager databaseManager;
    private TrackManager trackManager;
    private VisualEffects visualEffects;
    private ChatInputManager chatInputManager;
    private TrackManagementGUI trackManagementGUI;
    @Override
    public void onEnable() {
        instance = this;
        MessageUtils.setPlugin(this);
        initializeManagers();
        visualEffects.cleanupHolograms();
        registerCommands();
        registerListeners();
        getLogger().info("🏁 Plugin Mario Kart activé avec succès !");
        getLogger().info("🏁 Utilisez /track pour créer des pistes.");
    }
    @Override
    public void onDisable() {
        if (visualEffects != null) {
            visualEffects.cleanupHolograms();
        }
        if (databaseManager != null) {
            databaseManager.closeConnection();
        }
        getLogger().info("🏁 Plugin Mario Kart désactivé.");
    }
    private void initializeManagers() {
        configManager = new ConfigManager(this);
        configManager.loadConfig();
        databaseManager = new DatabaseManager(this);
        databaseManager.initializeDatabase();
        visualEffects = new VisualEffects(this);
        trackManager = new TrackManager(this);
        chatInputManager = new ChatInputManager(this);
        trackManagementGUI = new TrackManagementGUI(this);
    }
    private void registerCommands() {
        getCommand("track").setExecutor(new TrackCommand(this, trackManager));
        getCommand("track").setTabCompleter(new TrackTabCompleter(this));
    }
    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new TrackListener(this, trackManager), this);
        getServer().getPluginManager().registerEvents(new GUIListener(this), this);
        getServer().getPluginManager().registerEvents(new ChatInputListener(this), this);
    }
    public static MarioKartPlugin getInstance() {
        return instance;
    }
    public ConfigManager getConfigManager() {
        return configManager;
    }
    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }
    public TrackManager getTrackManager() {
        return trackManager;
    }
    public VisualEffects getVisualEffects() {
        return visualEffects;
    }
    public ChatInputManager getChatInputManager() {
        return chatInputManager;
    }
    public TrackManagementGUI getTrackManagementGUI() {
        return trackManagementGUI;
    }
}
