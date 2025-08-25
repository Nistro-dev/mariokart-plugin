package fr.nistro.mariokart.utils;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import fr.nistro.mariokart.MarioKartPlugin;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
public class VisualEffects {
    private final MarioKartPlugin plugin;
    private final Map<String, BukkitRunnable> floatingParticleTasks;
    public VisualEffects(MarioKartPlugin plugin) {
        this.plugin = plugin;
        this.floatingParticleTasks = new HashMap<>();
    }
    /**
     * Affiche un titre avec animation pour confirmer une action
     */
    public void showSuccessTitle(Player player, String title, String subtitle) {
        player.sendTitle(
            "§a" + title,
            "§7" + subtitle,
            10, 40, 10
        );
    }
    /**
     * Affiche un titre d'erreur
     */
    public void showErrorTitle(Player player, String title, String subtitle) {
        player.sendTitle(
            "§c" + title,
            "§7" + subtitle,
            10, 40, 10
        );
    }
    /**
     * Joue un son de succès
     */
    public void playSuccessSound(Player player) {
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 1.0f);
    }
    /**
     * Joue un son d'erreur
     */
    public void playErrorSound(Player player) {
        player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, SoundCategory.PLAYERS, 1.0f, 0.8f);
    }
    /**
     * Joue un son de sélection
     */
    public void playSelectSound(Player player) {
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, SoundCategory.PLAYERS, 1.0f, 2.0f);
    }
    /**
     * Crée un effet de particules en spirale au-dessus d'un bloc
     */
    public void createSpiralEffect(Location location, Particle particle, int duration) {
        new BukkitRunnable() {
            double angle = 0;
            double radius = 0.5;
            double height = 0;
            int ticks = 0;
            @Override
            public void run() {
                if (ticks >= duration) {
                    this.cancel();
                    return;
                }
                double x = location.getX() + radius * Math.cos(angle);
                double z = location.getZ() + radius * Math.sin(angle);
                double y = location.getY() + 1 + height;
                location.getWorld().spawnParticle(particle, x, y, z, 1, 0, 0, 0, 0);
                angle += 0.3;
                height += 0.05;
                radius += 0.02;
                ticks++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }
    /**
     * Crée un effet de particules en cercle
     */
    public void createCircleEffect(Location location, Particle particle, int duration) {
        new BukkitRunnable() {
            double angle = 0;
            int ticks = 0;
            @Override
            public void run() {
                if (ticks >= duration) {
                    this.cancel();
                    return;
                }
                double x = location.getX() + 0.5 * Math.cos(angle);
                double z = location.getZ() + 0.5 * Math.sin(angle);
                double y = location.getY() + 1;
                location.getWorld().spawnParticle(particle, x, y, z, 1, 0, 0, 0, 0);
                angle += 0.2;
                ticks++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }
    /**
     * Crée une particule flottante permanente au-dessus d'un point avec texte hologramme
     */
    public void createFloatingParticle(Location location, Particle particle, String text) {
        String taskKey = getTaskKey(location, text);
        stopFloatingParticle(location, text);
        BukkitRunnable task = new BukkitRunnable() {
            @Override
            public void run() {
                if (location.getWorld() == null) {
                    this.cancel();
                    floatingParticleTasks.remove(taskKey);
                    return;
                }
                location.getWorld().spawnParticle(
                    particle,
                    location.getX() + 0.5,
                    location.getY() + 1.5,
                    location.getZ() + 0.5,
                    1, 0, 0, 0, 0
                );
                createHologramText(location, text, "§a");
            }
        };
        task.runTaskTimer(plugin, 0L, 20L); 
        floatingParticleTasks.put(taskKey, task);
    }
    /**
     * Crée une particule flottante permanente au-dessus d'un checkpoint avec texte hologramme jaune
     */
    public void createCheckpointFloatingParticle(Location location, Particle particle, String text) {
        String taskKey = getTaskKey(location, text);
        stopFloatingParticle(location, text);
        BukkitRunnable task = new BukkitRunnable() {
            @Override
            public void run() {
                if (location.getWorld() == null) {
                    this.cancel();
                    floatingParticleTasks.remove(taskKey);
                    return;
                }
                location.getWorld().spawnParticle(
                    particle,
                    location.getX() + 0.5,
                    location.getY() + 1.5,
                    location.getZ() + 0.5,
                    1, 0, 0, 0, 0
                );
                createHologramText(location, text, "§e");
            }
        };
        task.runTaskTimer(plugin, 0L, 20L); 
        floatingParticleTasks.put(taskKey, task);
    }
    /**
     * Crée une particule flottante permanente au-dessus d'un bonus avec texte hologramme doré
     */
    public void createBonusFloatingParticle(Location location, int bonusNumber) {
        String taskKey = getTaskKey(location, "Bonus " + bonusNumber);
        stopFloatingParticle(location, "Bonus " + bonusNumber);
        BukkitRunnable task = new BukkitRunnable() {
            @Override
            public void run() {
                if (location.getWorld() == null) {
                    this.cancel();
                    floatingParticleTasks.remove(taskKey);
                    return;
                }
                location.getWorld().spawnParticle(
                    Particle.FIREWORK,
                    location.getX() + 0.5,
                    location.getY() + 1.5,
                    location.getZ() + 0.5,
                    1, 0, 0, 0, 0
                );
                createHologramText(location, "Bonus " + bonusNumber, "§6");
            }
        };
        task.runTaskTimer(plugin, 0L, 20L); 
        floatingParticleTasks.put(taskKey, task);
    }
    /**
     * Crée une particule flottante permanente au-dessus d'un point d'arrivée avec texte hologramme
     */
    public void createFinishFloatingParticle(Location location, Particle particle, String text) {
        String taskKey = getTaskKey(location, text);
        stopFloatingParticle(location, text);
        BukkitRunnable task = new BukkitRunnable() {
            @Override
            public void run() {
                if (location.getWorld() == null) {
                    this.cancel();
                    floatingParticleTasks.remove(taskKey);
                    return;
                }
                location.getWorld().spawnParticle(
                    particle,
                    location.getX() + 0.5,
                    location.getY() + 1.5,
                    location.getZ() + 0.5,
                    1, 0, 0, 0, 0
                );
                createHologramText(location, text, "§c");
            }
        };
        task.runTaskTimer(plugin, 0L, 20L); 
        floatingParticleTasks.put(taskKey, task);
    }
    /**
     * Crée un hologramme de texte flottant
     */
    private void createHologramText(Location location, String text, String color) {
        Location textLocation = location.clone().add(0.5, 2.2, 0.5);
        createTextHologram(textLocation, text, color);
    }
    /**
     * Crée un hologramme de texte
     */
    private void createTextHologram(Location location, String text, String color) {
        org.bukkit.entity.ArmorStand hologram = location.getWorld().spawn(location, org.bukkit.entity.ArmorStand.class);
        hologram.setVisible(false);
        hologram.setGravity(false);
        hologram.setCanPickupItems(false);
        hologram.setCustomName(color + text);
        hologram.setCustomNameVisible(true);
        hologram.setMarker(true);
        hologram.setSmall(true);
        hologram.addScoreboardTag("mariokart_hologram");
        new BukkitRunnable() {
            @Override
            public void run() {
                if (hologram.isValid()) {
                    hologram.remove();
                }
            }
        }.runTaskLater(plugin, 40L); 
    }
    /**
     * Nettoie tous les hologrammes du plugin
     */
    public void cleanupHolograms() {
        for (org.bukkit.World world : plugin.getServer().getWorlds()) {
            for (org.bukkit.entity.Entity entity : world.getEntities()) {
                if (entity instanceof org.bukkit.entity.ArmorStand) {
                    org.bukkit.entity.ArmorStand armorStand = (org.bukkit.entity.ArmorStand) entity;
                    if (armorStand.getScoreboardTags().contains("mariokart_hologram")) {
                        armorStand.remove();
                    }
                }
            }
        }
        plugin.getLogger().info("Hologrammes MarioKart nettoyés !");
    }
    /**
     * Génère une clé unique pour identifier une tâche de particule flottante
     */
    private String getTaskKey(Location location, String text) {
        return location.getWorld().getName() + "_" + 
               location.getBlockX() + "_" + 
               location.getBlockY() + "_" + 
               location.getBlockZ() + "_" + 
               text;
    }
    /**
     * Arrête une particule flottante spécifique
     */
    public void stopFloatingParticle(Location location, String text) {
        String taskKey = getTaskKey(location, text);
        BukkitRunnable task = floatingParticleTasks.get(taskKey);
        if (task != null) {
            task.cancel();
            floatingParticleTasks.remove(taskKey);
            plugin.getLogger().info("Particule flottante arrêtée: " + taskKey);
        }
    }
    /**
     * Arrête toutes les particules flottantes
     */
    public void stopAllFloatingParticles() {
        for (BukkitRunnable task : floatingParticleTasks.values()) {
            task.cancel();
        }
        floatingParticleTasks.clear();
        plugin.getLogger().info("Toutes les particules flottantes arrêtées !");
    }
    /**
     * Nettoie TOUS les ArmorStands (pour les anciens hologrammes sans tag)
     */
    public void cleanupAllHolograms() {
        int count = 0;
        for (org.bukkit.World world : plugin.getServer().getWorlds()) {
            for (org.bukkit.entity.Entity entity : world.getEntities()) {
                if (entity instanceof org.bukkit.entity.ArmorStand) {
                    org.bukkit.entity.ArmorStand armorStand = (org.bukkit.entity.ArmorStand) entity;
                    if (armorStand.isVisible() == false && 
                        armorStand.getCustomName() != null && 
                        (armorStand.getCustomName().contains("Slot") || 
                        armorStand.getCustomName().contains("Départ") || 
                        armorStand.getCustomName().contains("CP") ||
                        armorStand.getCustomName().contains("Arrivée"))) {
                        armorStand.remove();
                        count++;
                    }
                }
            }
        }
        plugin.getLogger().info("Nettoyage complet : " + count + " hologrammes supprimés !");
    }
    /**
     * Nettoie les hologrammes d'un checkpoint spécifique
     */
    public void cleanupCheckpointHolograms(int checkpointIndex) {
        int count = 0;
        String searchText = "CP " + checkpointIndex;
        for (String taskKey : new ArrayList<>(floatingParticleTasks.keySet())) {
            if (taskKey.contains(searchText)) {
                BukkitRunnable task = floatingParticleTasks.get(taskKey);
                if (task != null) {
                    task.cancel();
                    floatingParticleTasks.remove(taskKey);
                }
            }
        }
        for (org.bukkit.World world : plugin.getServer().getWorlds()) {
            for (org.bukkit.entity.Entity entity : world.getEntities()) {
                if (entity instanceof org.bukkit.entity.ArmorStand) {
                    org.bukkit.entity.ArmorStand armorStand = (org.bukkit.entity.ArmorStand) entity;
                    if (armorStand.isVisible() == false && 
                        armorStand.getCustomName() != null && 
                        armorStand.getCustomName().contains(searchText)) {
                        armorStand.remove();
                        count++;
                    }
                }
            }
        }
        plugin.getLogger().info("Nettoyage checkpoint " + checkpointIndex + " : " + count + " hologrammes supprimés !");
    }
    /**
     * Nettoie les hologrammes d'un slot de départ spécifique
     */
    public void cleanupStartHolograms(int startIndex) {
        int count = 0;
        String searchText = "Départ " + startIndex;
        for (String taskKey : new ArrayList<>(floatingParticleTasks.keySet())) {
            if (taskKey.contains(searchText)) {
                BukkitRunnable task = floatingParticleTasks.get(taskKey);
                if (task != null) {
                    task.cancel();
                    floatingParticleTasks.remove(taskKey);
                }
            }
        }
        for (org.bukkit.World world : plugin.getServer().getWorlds()) {
            for (org.bukkit.entity.Entity entity : world.getEntities()) {
                if (entity instanceof org.bukkit.entity.ArmorStand) {
                    org.bukkit.entity.ArmorStand armorStand = (org.bukkit.entity.ArmorStand) entity;
                    if (armorStand.isVisible() == false && 
                        armorStand.getCustomName() != null && 
                        armorStand.getCustomName().contains(searchText)) {
                        armorStand.remove();
                        count++;
                    }
                }
            }
        }
        plugin.getLogger().info("Nettoyage départ " + startIndex + " : " + count + " hologrammes supprimés !");
    }
    /**
     * Nettoie les hologrammes d'un point d'arrivée spécifique
     */
    public void cleanupFinishHolograms(int finishIndex) {
        int count = 0;
        String searchText = "Arrivée " + finishIndex;
        for (String taskKey : new ArrayList<>(floatingParticleTasks.keySet())) {
            if (taskKey.contains(searchText)) {
                BukkitRunnable task = floatingParticleTasks.get(taskKey);
                if (task != null) {
                    task.cancel();
                    floatingParticleTasks.remove(taskKey);
                }
            }
        }
        for (org.bukkit.World world : plugin.getServer().getWorlds()) {
            for (org.bukkit.entity.Entity entity : world.getEntities()) {
                if (entity instanceof org.bukkit.entity.ArmorStand) {
                    org.bukkit.entity.ArmorStand armorStand = (org.bukkit.entity.ArmorStand) entity;
                    if (armorStand.isVisible() == false && 
                        armorStand.getCustomName() != null && 
                        armorStand.getCustomName().contains(searchText)) {
                        armorStand.remove();
                        count++;
                    }
                }
            }
        }
        plugin.getLogger().info("Nettoyage arrivée " + finishIndex + " : " + count + " hologrammes supprimés !");
    }
    /**
     * Nettoie les hologrammes d'un bonus spécifique
     */
    public void cleanupBonusHolograms(int bonusIndex) {
        int count = 0;
        String searchText = "Bonus " + bonusIndex;
        for (String taskKey : new ArrayList<>(floatingParticleTasks.keySet())) {
            if (taskKey.contains(searchText)) {
                BukkitRunnable task = floatingParticleTasks.get(taskKey);
                if (task != null) {
                    task.cancel();
                    floatingParticleTasks.remove(taskKey);
                }
            }
        }
        for (org.bukkit.World world : plugin.getServer().getWorlds()) {
            for (org.bukkit.entity.Entity entity : world.getEntities()) {
                if (entity instanceof org.bukkit.entity.ArmorStand) {
                    org.bukkit.entity.ArmorStand armorStand = (org.bukkit.entity.ArmorStand) entity;
                    if (armorStand.isVisible() == false && 
                        armorStand.getCustomName() != null && 
                        armorStand.getCustomName().contains(searchText)) {
                        armorStand.remove();
                        count++;
                    }
                }
            }
        }
        plugin.getLogger().info("Nettoyage bonus " + bonusIndex + " : " + count + " hologrammes supprimés !");
    }
    /**
     * Crée un effet de "ping" avec des particules qui s'étendent
     */
    public void createPingEffect(Location location, Particle particle) {
        new BukkitRunnable() {
            double radius = 0;
            int ticks = 0;
            @Override
            public void run() {
                if (ticks >= 20) {
                    this.cancel();
                    return;
                }
                for (double angle = 0; angle < 2 * Math.PI; angle += 0.2) {
                    double x = location.getX() + radius * Math.cos(angle);
                    double z = location.getZ() + radius * Math.sin(angle);
                    double y = location.getY() + 1;
                    location.getWorld().spawnParticle(particle, x, y, z, 1, 0, 0, 0, 0);
                }
                radius += 0.1;
                ticks++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }
    /**
     * Crée un effet de "explosion" de particules
     */
    public void createExplosionEffect(Location location, Particle particle) {
        for (int i = 0; i < 20; i++) {
            Vector direction = new Vector(
                (Math.random() - 0.5) * 2,
                Math.random() * 2,
                (Math.random() - 0.5) * 2
            );
            location.getWorld().spawnParticle(
                particle,
                location.getX() + 0.5,
                location.getY() + 1,
                location.getZ() + 0.5,
                1,
                direction.getX(),
                direction.getY(),
                direction.getZ(),
                0.1
            );
        }
    }
    /**
     * Affiche un numéro flottant au-dessus d'un bloc
     */
    public void showFloatingNumber(Location location, int number, String color) {
        Location textLocation = location.clone().add(0.5, 2.5, 0.5);
        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks >= 60) {
                    this.cancel();
                    return;
                }
                for (int i = 0; i < 8; i++) {
                    double angle = (i * Math.PI * 2) / 8;
                    double x = textLocation.getX() + 0.3 * Math.cos(angle);
                    double z = textLocation.getZ() + 0.3 * Math.sin(angle);
                    double y = textLocation.getY() + Math.sin(ticks * 0.1) * 0.1;
                    textLocation.getWorld().spawnParticle(
                        Particle.HAPPY_VILLAGER,
                        x, y, z,
                        1, 0, 0, 0, 0
                    );
                }
                ticks++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }
    /**
     * Effet complet pour un slot de départ
     */
    public void showStartSlotEffect(Player player, Location location, int slotNumber) {
        playSelectSound(player);
        showSuccessTitle(player, "Départ " + slotNumber, "Point de départ défini !");
        createFloatingParticle(location, Particle.HAPPY_VILLAGER, "Départ " + slotNumber);
    }
    /**
     * Crée une particule flottante permanente au-dessus d'un slot de départ avec texte hologramme
     */
    public void createStartFloatingParticle(Location location, Particle particle, String text) {
        String taskKey = getTaskKey(location, text);
        stopFloatingParticle(location, text);
        BukkitRunnable task = new BukkitRunnable() {
            @Override
            public void run() {
                if (location.getWorld() == null) {
                    this.cancel();
                    floatingParticleTasks.remove(taskKey);
                    return;
                }
                location.getWorld().spawnParticle(
                    particle,
                    location.getX() + 0.5,
                    location.getY() + 1.5,
                    location.getZ() + 0.5,
                    1, 0, 0, 0, 0
                );
                createHologramText(location, text, "§a");
            }
        };
        task.runTaskTimer(plugin, 0L, 20L); 
        floatingParticleTasks.put(taskKey, task);
    }
    /**
     * Effet complet pour un point d'arrivée
     */
    public void showFinishSlotEffect(Player player, Location location, int slotNumber) {
        playSelectSound(player);
        showSuccessTitle(player, "Arrivée " + slotNumber, "Point d'arrivée défini !");
        createFinishFloatingParticle(location, Particle.FIREWORK, "Arrivée " + slotNumber);
    }
    /**
     * Effet complet pour un checkpoint
     */
    public void showCheckpointEffect(Player player, Location location, int checkpointNumber) {
        playSelectSound(player);
        showSuccessTitle(player, "Checkpoint " + checkpointNumber, "Point de passage défini !");
        createCheckpointFloatingParticle(location, Particle.ENCHANT, "CP " + checkpointNumber);
    }
    /**
     * Effet complet pour un bonus
     */
    public void showBonusEffect(Player player, Location location, int bonusNumber) {
        playSelectSound(player);
        showSuccessTitle(player, "Bonus " + bonusNumber, "Bonus placé !");
        createBonusFloatingParticle(location, bonusNumber);
    }
    /**
     * Effet pour l'extension d'un checkpoint
     */
    public void showCheckpointExtensionEffect(Player player, Location location, int checkpointNumber) {
        playSelectSound(player);
        showSuccessTitle(player, "Checkpoint " + checkpointNumber, "Zone étendue !");
        createCheckpointFloatingParticle(location, Particle.ENCHANT, "CP " + checkpointNumber);
    }
    /**
     * Effet de suppression
     */
    public void showRemoveEffect(Player player, Location location, String pointType) {
        playErrorSound(player);
        showSuccessTitle(player, "Supprimé", pointType + " retiré !");
        createExplosionEffect(location, Particle.SMOKE);
        createPingEffect(location, Particle.SMOKE);
    }
    /**
     * Effet d'erreur
     */
    public void showErrorEffect(Player player, String title, String subtitle) {
        playErrorSound(player);
        showErrorTitle(player, title, subtitle);
        createPingEffect(player.getLocation(), Particle.SMOKE);
    }
    /**
     * Effet de sauvegarde réussie avec gamefeel
     */
    public void showSaveSuccessEffect(Player player, String trackName) {
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 1.5f);
        player.sendTitle(
            "§a§l🏁 SAUVEGARDE RÉUSSIE !",
            "§7Piste '" + trackName + "' sauvegardée",
            10, 60, 20
        );
        createSaveSuccessParticles(player.getLocation());
        player.sendMessage("§a§l✓ Piste '" + trackName + "' sauvegardée avec succès !");
    }
    /**
     * Crée des particules spéciales pour la sauvegarde réussie
     */
    private void createSaveSuccessParticles(Location location) {
        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks >= 40) {
                    this.cancel();
                    return;
                }
                for (int i = 0; i < 12; i++) {
                    double angle = (i * Math.PI * 2) / 12;
                    double radius = 2.0 + (ticks * 0.1);
                    double x = location.getX() + radius * Math.cos(angle);
                    double z = location.getZ() + radius * Math.sin(angle);
                    double y = location.getY() + 1 + Math.sin(ticks * 0.2) * 0.5;
                    location.getWorld().spawnParticle(
                        Particle.FIREWORK,
                        x, y, z,
                        1, 0, 0, 0, 0
                    );
                }
                for (int i = 0; i < 5; i++) {
                    double x = location.getX() + (Math.random() - 0.5) * 4;
                    double z = location.getZ() + (Math.random() - 0.5) * 4;
                    double y = location.getY() + 3 + Math.random() * 2;
                    location.getWorld().spawnParticle(
                        Particle.ENCHANT,
                        x, y, z,
                        1, 0, 0, 0, 0
                    );
                }
                ticks++;
            }
        }.runTaskTimer(plugin, 0L, 2L);
    }
}
