package fr.nistro.mariokart.managers;
import fr.nistro.mariokart.MarioKartPlugin;
import org.bukkit.configuration.file.FileConfiguration;
public class ConfigManager {
    private final MarioKartPlugin plugin;
    private FileConfiguration config;
    private int maxPlayersPerRace;
    private int countdownDuration;
    private int maxRaceDuration;
    private double checkpointDetectionRange;
    private double baseSpeed;
    private double maxSpeedMultiplier;
    private double decelerationRate;
    private double accelerationRate;
    private double powerUpSpawnChance;
    private int powerUpRespawnTime;
    private double powerUpCollectionRange;
    private int pointsFirst;
    private int pointsSecond;
    private int pointsThird;
    private int pointsOther;
    private int finishBonus;
    private String messagePrefix;
    public ConfigManager(MarioKartPlugin plugin) {
        this.plugin = plugin;
    }
    public void loadConfig() {
        plugin.saveDefaultConfig();
        config = plugin.getConfig();
        maxPlayersPerRace = config.getInt("general.max_players_per_race", 12);
        countdownDuration = config.getInt("general.countdown_duration", 10);
        maxRaceDuration = config.getInt("general.max_race_duration", 600);
        checkpointDetectionRange = config.getDouble("general.checkpoint_detection_range", 3.0);
        baseSpeed = config.getDouble("karts.base_speed", 0.4);
        maxSpeedMultiplier = config.getDouble("karts.max_speed_multiplier", 2.0);
        decelerationRate = config.getDouble("karts.deceleration_rate", 0.02);
        accelerationRate = config.getDouble("karts.acceleration_rate", 0.05);
        powerUpSpawnChance = config.getDouble("power_ups.spawn_chance", 0.3);
        powerUpRespawnTime = config.getInt("power_ups.respawn_time", 30);
        powerUpCollectionRange = config.getDouble("power_ups.collection_range", 2.0);
        pointsFirst = config.getInt("races.points_first", 15);
        pointsSecond = config.getInt("races.points_second", 12);
        pointsThird = config.getInt("races.points_third", 10);
        pointsOther = config.getInt("races.points_other", 5);
        finishBonus = config.getInt("races.finish_bonus", 3);
        messagePrefix = config.getString("messages.prefix", "&b[&6Mario Kart&b] &r");
        plugin.getLogger().info("Configuration chargée avec succès !");
    }
    public void reloadConfig() {
        plugin.reloadConfig();
        loadConfig();
    }
    public int getMaxPlayersPerRace() {
        return maxPlayersPerRace;
    }
    public int getCountdownDuration() {
        return countdownDuration;
    }
    public int getMaxRaceDuration() {
        return maxRaceDuration;
    }
    public double getCheckpointDetectionRange() {
        return checkpointDetectionRange;
    }
    public double getBaseSpeed() {
        return baseSpeed;
    }
    public double getMaxSpeedMultiplier() {
        return maxSpeedMultiplier;
    }
    public double getDecelerationRate() {
        return decelerationRate;
    }
    public double getAccelerationRate() {
        return accelerationRate;
    }
    public double getPowerUpSpawnChance() {
        return powerUpSpawnChance;
    }
    public int getPowerUpRespawnTime() {
        return powerUpRespawnTime;
    }
    public double getPowerUpCollectionRange() {
        return powerUpCollectionRange;
    }
    public int getPointsFirst() {
        return pointsFirst;
    }
    public int getPointsSecond() {
        return pointsSecond;
    }
    public int getPointsThird() {
        return pointsThird;
    }
    public int getPointsOther() {
        return pointsOther;
    }
    public int getFinishBonus() {
        return finishBonus;
    }
    public String getMessagePrefix() {
        return messagePrefix;
    }
    public String getMessage(String key, String defaultValue) {
        return config.getString("messages." + key, defaultValue);
    }
    public String getMessage(String key) {
        return config.getString("messages." + key, "Message non trouvé");
    }
}
