package fr.nistro.mariokart.models;
import org.bukkit.Location;
public class TrackPoint {
    public enum PointType {
        START("Slot de Départ"),
        FINISH("Ligne d'Arrivée"),
        CHECKPOINT("Checkpoint"),
        BONUS("Bonus");
        private final String displayName;
        PointType(String displayName) {
            this.displayName = displayName;
        }
        public String getDisplayName() {
            return displayName;
        }
    }
    private int id;
    private String trackId;
    private PointType pointType;
    private int pointIndex;
    private Location location;
    public TrackPoint(String trackId, PointType pointType, int pointIndex, Location location) {
        this.trackId = trackId;
        this.pointType = pointType;
        this.pointIndex = pointIndex;
        this.location = location;
    }
    public TrackPoint(int id, String trackId, PointType pointType, int pointIndex, Location location) {
        this.id = id;
        this.trackId = trackId;
        this.pointType = pointType;
        this.pointIndex = pointIndex;
        this.location = location;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTrackId() { return trackId; }
    public void setTrackId(String trackId) { this.trackId = trackId; }
    public PointType getPointType() { return pointType; }
    public void setPointType(PointType pointType) { this.pointType = pointType; }
    public int getPointIndex() { return pointIndex; }
    public void setPointIndex(int pointIndex) { this.pointIndex = pointIndex; }
    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }
    @Override
    public String toString() {
        return String.format("TrackPoint{type=%s, index=%d, location=%s}", 
                           pointType.getDisplayName(), pointIndex, location);
    }
}
