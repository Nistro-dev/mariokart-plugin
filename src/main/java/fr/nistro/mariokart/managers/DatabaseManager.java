package fr.nistro.mariokart.managers;
import fr.nistro.mariokart.MarioKartPlugin;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
public class DatabaseManager {
    private final MarioKartPlugin plugin;
    private HikariDataSource dataSource;
    public DatabaseManager(MarioKartPlugin plugin) {
        this.plugin = plugin;
    }
    public void initializeDatabase() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://localhost:3306/mc_mariokart");
        config.setUsername("mc_mariokart");
        config.setPassword("F9sNCl79T1KzriYV");
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(5);
        config.setConnectionTimeout(30000);
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);
        dataSource = new HikariDataSource(config);
        createTables();
        plugin.getLogger().info("Base de données initialisée avec succès !");
    }
    private void createTables() {
        try (Connection connection = getConnection()) {
            boolean tracksExists = tableExists(connection, "tracks");
            boolean trackPointsExists = tableExists(connection, "track_points");
            if (!tracksExists) {
                connection.createStatement().execute(
                    "CREATE TABLE tracks (" +
                    "id VARCHAR(36) PRIMARY KEY, " +
                    "name VARCHAR(100) NOT NULL, " +
                    "description TEXT, " +
                    "world_name VARCHAR(100) NOT NULL, " +
                    "creator_uuid VARCHAR(36) NOT NULL, " +
                    "creator_name VARCHAR(16) NOT NULL, " +
                    "is_public BOOLEAN DEFAULT FALSE, " +
                    "laps INT DEFAULT 3, " +
                    "time_limit INT DEFAULT 0, " +
                    "bonus_enabled BOOLEAN DEFAULT TRUE, " +
                    "created_at BIGINT NOT NULL, " +
                    "updated_at BIGINT NOT NULL" +
                    ")"
                );
                plugin.getLogger().info("Table 'tracks' créée avec succès !");
            }
            if (!trackPointsExists) {
                connection.createStatement().execute(
                    "CREATE TABLE track_points (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "track_id VARCHAR(36) NOT NULL, " +
                    "point_type ENUM('START', 'FINISH', 'CHECKPOINT') NOT NULL, " +
                    "point_index INT NOT NULL, " +
                    "world_name VARCHAR(100) NOT NULL, " +
                    "x DOUBLE NOT NULL, " +
                    "y DOUBLE NOT NULL, " +
                    "z DOUBLE NOT NULL, " +
                    "yaw FLOAT NOT NULL, " +
                    "pitch FLOAT NOT NULL, " +
                    "FOREIGN KEY (track_id) REFERENCES tracks(id) ON DELETE CASCADE" +
                    ")"
                );
                plugin.getLogger().info("Table 'track_points' créée avec succès !");
            }
            if (tracksExists && trackPointsExists) {
                plugin.getLogger().info("Tables existantes détectées, vérification des colonnes...");
                updateExistingTables(connection);
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Erreur lors de la création des tables : " + e.getMessage());
            e.printStackTrace();
        }
    }
    private boolean tableExists(Connection connection, String tableName) {
        try {
            var resultSet = connection.getMetaData().getTables(null, null, tableName, null);
            return resultSet.next();
        } catch (SQLException e) {
            plugin.getLogger().warning("Erreur lors de la vérification de l'existence de la table " + tableName + ": " + e.getMessage());
            return false;
        }
    }
    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
    public void closeConnection() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }
    private void updateExistingTables(Connection connection) {
        try {
            if (!columnExists(connection, "tracks", "time_limit")) {
                connection.createStatement().execute("ALTER TABLE tracks ADD COLUMN time_limit INT DEFAULT 0");
                plugin.getLogger().info("Colonne 'time_limit' ajoutée à la table 'tracks'");
            }
            if (!columnExists(connection, "tracks", "bonus_enabled")) {
                connection.createStatement().execute("ALTER TABLE tracks ADD COLUMN bonus_enabled BOOLEAN DEFAULT TRUE");
                plugin.getLogger().info("Colonne 'bonus_enabled' ajoutée à la table 'tracks'");
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Erreur lors de la mise à jour des tables existantes : " + e.getMessage());
        }
    }
    private boolean columnExists(Connection connection, String tableName, String columnName) {
        try {
            var resultSet = connection.getMetaData().getColumns(null, null, tableName, columnName);
            return resultSet.next();
        } catch (SQLException e) {
            plugin.getLogger().warning("Erreur lors de la vérification de l'existence de la colonne " + columnName + " dans " + tableName + ": " + e.getMessage());
            return false;
        }
    }
    public boolean updateTrackParameters(String trackId, int laps, boolean isPublic, int timeLimit, boolean bonusEnabled, String description) {
        try (Connection connection = getConnection()) {
            String sql = "UPDATE tracks SET laps = ?, is_public = ?, time_limit = ?, bonus_enabled = ?, description = ?, updated_at = ? WHERE id = ?";
            PreparedStatement stmt = connection.prepareStatement(sql);
            long currentTime = System.currentTimeMillis();
            stmt.setInt(1, laps);
            stmt.setBoolean(2, isPublic);
            stmt.setInt(3, timeLimit);
            stmt.setBoolean(4, bonusEnabled);
            stmt.setString(5, description);
            stmt.setLong(6, currentTime);
            stmt.setString(7, trackId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            plugin.getLogger().severe("Erreur lors de la mise à jour des paramètres de la piste : " + e.getMessage());
            return false;
        }
    }
}
