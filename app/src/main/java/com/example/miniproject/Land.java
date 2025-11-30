package com.example.miniproject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.osmdroid.util.GeoPoint;

public class Land {
    public String documentId;
    public String name;
    public String area;
    public Object animals; // Changed to Object
    public List<SerializableGeoPoint> boundary;
    public String userId;

    public Land() {} // No-argument constructor required for Firestore

    public Land(String documentId, String name, String area, Object animals, List<SerializableGeoPoint> boundary, String userId) {
        this.documentId = documentId;
        this.name = name;
        this.area = area;
        this.animals = animals;
        this.boundary = boundary;
        this.userId = userId;
    }

    public Map<String, Map<String, Long>> getAnimalsMap() {
        if (animals instanceof Map) {
            try {
                @SuppressWarnings("unchecked")
                Map<String, Map<String, Long>> map = (Map<String, Map<String, Long>>) animals;
                return map;
            } catch (ClassCastException e) {
                return new HashMap<>();
            }
        }
        return new HashMap<>();
    }

    public List<GeoPoint> getBoundaryAsGeoPoints() {
        if (boundary == null) {
            return new ArrayList<>();
        }
        List<GeoPoint> geoPoints = new ArrayList<>();
        for (SerializableGeoPoint serializableGeoPoint : boundary) {
            geoPoints.add(serializableGeoPoint.toGeoPoint());
        }
        return geoPoints;
    }
}
