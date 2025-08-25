package fr.nistro.mariokart.models;
import org.bukkit.Location;
import org.bukkit.World;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
public class Track {
    public enum RaceMode {
        TIME_TRIAL("Course contre la montre"),
        VERSUS("Course en duel"),
        TOURNAMENT("Tournoi"),
        GRAND_PRIX("Grand Prix");
        private final String displayName;
        RaceMode(String displayName) {
            this.displayName = displayName;
        }
        public String getDisplayName() { return displayName; }
    }
    public enum Difficulty {
        EASY("Facile"),
        NORMAL("Normal"),
        HARD("Difficile"),
        EXPERT("Expert");
        private final String displayName;
        Difficulty(String displayName) {
            this.displayName = displayName;
        }
        public String getDisplayName() { return displayName; }
    }
    private String id;
    private String name;
    private String description;
    private String worldName;
    private String creatorUuid;
    private String creatorName;
    private boolean isPublic;
    private int laps;
    private long createdAt;
    private long updatedAt;
    private int timeLimit; 
    private boolean bonusEnabled;
    private List<TrackPoint> points;
    public Track(String name, String creatorUuid, String creatorName, String worldName) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.creatorUuid = creatorUuid;
        this.creatorName = creatorName;
        this.worldName = worldName;
        this.points = new ArrayList<>();
        this.laps = 3;
        this.isPublic = false;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.timeLimit = 0; 
        this.bonusEnabled = true;
    }
    public Track(String id, String name, String description, String worldName, 
                String creatorUuid, String creatorName, boolean isPublic, int laps, 
                long createdAt, long updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.worldName = worldName;
        this.creatorUuid = creatorUuid;
        this.creatorName = creatorName;
        this.isPublic = isPublic;
        this.laps = laps;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.points = new ArrayList<>();
        this.timeLimit = 0;
        this.bonusEnabled = true;
    }
    public Track(String id, String name, String description, String worldName, 
                String creatorUuid, String creatorName, boolean isPublic, int laps, 
                int timeLimit, boolean bonusEnabled, long createdAt, long updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.worldName = worldName;
        this.creatorUuid = creatorUuid;
        this.creatorName = creatorName;
        this.isPublic = isPublic;
        this.laps = laps;
        this.timeLimit = timeLimit;
        this.bonusEnabled = bonusEnabled;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.points = new ArrayList<>();
    }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getWorldName() { return worldName; }
    public void setWorldName(String worldName) { this.worldName = worldName; }
    public String getCreatorUuid() { return creatorUuid; }
    public void setCreatorUuid(String creatorUuid) { this.creatorUuid = creatorUuid; }
    public String getCreatorName() { return creatorName; }
    public void setCreatorName(String creatorName) { this.creatorName = creatorName; }
    public boolean isPublic() { return isPublic; }
    public void setPublic(boolean isPublic) { this.isPublic = isPublic; }
    public int getLaps() { return laps; }
    public void setLaps(int laps) { this.laps = laps; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
    public List<TrackPoint> getPoints() { return points; }
    public void setPoints(List<TrackPoint> points) { this.points = points; }
    public int getTimeLimit() { return timeLimit; }
    public void setTimeLimit(int timeLimit) { this.timeLimit = timeLimit; }
    public boolean isBonusEnabled() { return bonusEnabled; }
    public void setBonusEnabled(boolean bonusEnabled) { this.bonusEnabled = bonusEnabled; }
    public int getMaxPlayers() { return getStartPointCount(); }
    public void addPoint(TrackPoint point) {
        points.add(point);
    }
    public void removePoint(TrackPoint point) {
        points.remove(point);
    }
    public List<TrackPoint> getStartPoints() {
        return points.stream()
            .filter(p -> p.getPointType() == TrackPoint.PointType.START)
            .sorted((p1, p2) -> Integer.compare(p1.getPointIndex(), p2.getPointIndex()))
            .collect(java.util.stream.Collectors.toList());
    }
    public TrackPoint getStartPoint() {
        return getStartPoints().stream().findFirst().orElse(null);
    }
    public List<TrackPoint> getFinishPoints() {
        return points.stream()
            .filter(p -> p.getPointType() == TrackPoint.PointType.FINISH)
            .sorted((p1, p2) -> Integer.compare(p1.getPointIndex(), p2.getPointIndex()))
            .collect(java.util.stream.Collectors.toList());
    }
    public TrackPoint getFinishPoint() {
        return getFinishPoints().stream().findFirst().orElse(null);
    }
    public List<TrackPoint> getCheckpoints() {
        return points.stream()
            .filter(p -> p.getPointType() == TrackPoint.PointType.CHECKPOINT)
            .sorted((p1, p2) -> Integer.compare(p1.getPointIndex(), p2.getPointIndex()))
            .collect(java.util.stream.Collectors.toList());
    }
    public int getCheckpointCount() {
        return (int) points.stream()
            .filter(p -> p.getPointType() == TrackPoint.PointType.CHECKPOINT)
            .count();
    }
    public int getUniqueCheckpointCount() {
        return (int) points.stream()
            .filter(p -> p.getPointType() == TrackPoint.PointType.CHECKPOINT)
            .mapToInt(p -> p.getPointIndex())
            .distinct()
            .count();
    }
    public int getStartPointCount() {
        return (int) points.stream()
            .filter(p -> p.getPointType() == TrackPoint.PointType.START)
            .count();
    }
    public int getFinishPointCount() {
        return (int) points.stream()
            .filter(p -> p.getPointType() == TrackPoint.PointType.FINISH)
            .count();
    }
    public int getBonusCount() {
        return (int) points.stream()
            .filter(p -> p.getPointType() == TrackPoint.PointType.BONUS)
            .count();
    }
    public boolean isValid() {
        return getStartPointCount() > 0 && getFinishPointCount() > 0 && getUniqueCheckpointCount() > 0;
    }
    public boolean isComplete() {
        return isValid() && !name.isEmpty() && !worldName.isEmpty();
    }
    @Override
    public String toString() {
        return String.format("Track{id='%s', name='%s', creator='%s', world='%s', checkpoints=%d, laps=%d}", 
                           id, name, creatorName, worldName, getCheckpointCount(), laps);
    }
}
