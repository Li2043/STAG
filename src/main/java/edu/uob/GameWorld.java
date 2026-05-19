package edu.uob;

import edu.uob.Entities.GameEntity;
import edu.uob.Entities.Location;

import java.util.*;

public class GameWorld {
    private Set<Location> locations;
    private Location startLocation;
    private Map<String, GameEntity> entityMap;

    public GameWorld() {
        this.entityMap = new HashMap<>();
        this.locations = new HashSet<>();
    }

    public Set<Location> getLocations(){
        return Collections.unmodifiableSet(locations);
    }

    public Location getLocation(String locationName){
        if (locationName == null) {
            return null;
        }
        String normalizedLocationName = locationName.trim().toLowerCase();
        if (normalizedLocationName.isEmpty()) {
            return null;
        }
        for  (Location location : locations) {
            if (location.getName().toLowerCase().equals(locationName.toLowerCase())) {
                return location;
            }
        }
        return null;
    }

    public void addEntity (GameEntity entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null");
        }
        String rawEntityName = entity.getName();
        if (rawEntityName == null) {
            throw new IllegalArgumentException("Entity name cannot be null");
        }
        String entityName = rawEntityName.trim();
        if (entityName.isEmpty()) {
            throw new IllegalArgumentException("Entity name cannot be empty");
        }
        entityMap.put(entityName.toLowerCase(), entity);
    }

    public GameEntity getEntity(String entityName){
        if (entityName == null) {
            return null;
        }
        String normalizedEntityName = entityName.trim().toLowerCase();
        if (normalizedEntityName.isEmpty()) {
            return null;
        }
        GameEntity entity = entityMap.get(normalizedEntityName.toLowerCase());
        return entity;
    }

    public boolean hasEntity(String entityName){
        if (entityName == null) {
            return false;
        }
        String normalizedName = entityName.trim().toLowerCase();
        if (normalizedName.isEmpty()) {
            return false;
        }
        return entityMap.containsKey(normalizedName.toLowerCase());
    }

    public boolean addLocation(Location location){
        addEntity(location);
        return locations.add(location);
    }

    public void setStartLocation(Location location){
        startLocation = location;
    }

    public Location getStartLocation(){
        return startLocation;
    }
}
