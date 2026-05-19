package edu.uob.Entities;

public abstract class Character extends GameEntity {
    private Location startLocation;
    private Location currentLocation;

    public Character(String name, String description, Location startLocation) {
        super(name, description);
        if (startLocation == null){
            throw new IllegalArgumentException("start location is null");
        }
        this.startLocation = startLocation;
        this.currentLocation = startLocation;
        startLocation.addCharacter(this);
    }
    //getter
    public Location getStartLocation() {
        return startLocation;
    }
    public Location getCurrentLocation() {
        return currentLocation;
    }


    //method1: move to other locations 修改
    protected boolean moveCharacter (Location destination){
        if (destination == null){
            throw new IllegalArgumentException("destination is null");
        }
        if (currentLocation == null){
            throw new IllegalArgumentException("current location is null");
        }
        if (destination.equals(currentLocation)||(!currentLocation.getPaths().contains(destination))){
            return false;
        }
        //move in Location class
        Location oldLocation = currentLocation;
        oldLocation.removeCharacter(this);
        currentLocation = destination;
        currentLocation.addCharacter(this);
        return true;
    }

    public void moveToStartLocation(){
        Location oldLocation = currentLocation;
        oldLocation.removeCharacter(this);
        currentLocation = startLocation;
        currentLocation.addCharacter(this);
    }
}