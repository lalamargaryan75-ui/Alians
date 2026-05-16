package lala.margaryan.alians;

public class Place {

    private String name;
    private String type;
    private String status;
    private int distanceMeters;
    private String confidence;
    private String updated;
    private double latitude;
    private double longitude;

    public Place(String name, String type, String status, int distanceMeters,
                 String confidence, String updated, double latitude, double longitude) {
        this.name = name;
        this.type = type;
        this.status = status;
        this.distanceMeters = distanceMeters;
        this.confidence = confidence;
        this.updated = updated;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public String getStatus() {
        return status;
    }

    public int getDistanceMeters() {
        return distanceMeters;
    }

    public String getConfidence() {
        return confidence;
    }

    public String getUpdated() {
        return updated;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setDistanceMeters(int distanceMeters) {
        this.distanceMeters = distanceMeters;
    }

    public void setConfidence(String confidence) {
        this.confidence = confidence;
    }

    public void setUpdated(String updated) {
        this.updated = updated;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
}