package com.example.miniproject;

import org.osmdroid.util.GeoPoint;

import java.util.ArrayList;
import java.util.List;

public class SerializableGeoPoint {
    private double latitude;
    private double longitude;

    public SerializableGeoPoint() {
        // No-argument constructor required for Firestore deserialization
    }

    public SerializableGeoPoint(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public static SerializableGeoPoint fromGeoPoint(GeoPoint geoPoint) {
        return new SerializableGeoPoint(geoPoint.getLatitude(), geoPoint.getLongitude());
    }

    public static List<SerializableGeoPoint> fromGeoPointList(List<GeoPoint> geoPoints) {
        if (geoPoints == null) {
            return null;
        }
        List<SerializableGeoPoint> serializableGeoPoints = new ArrayList<>();
        for (GeoPoint geoPoint : geoPoints) {
            serializableGeoPoints.add(fromGeoPoint(geoPoint));
        }
        return serializableGeoPoints;
    }

    public GeoPoint toGeoPoint() {
        return new GeoPoint(latitude, longitude);
    }
}
