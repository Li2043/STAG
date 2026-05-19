package edu.uob.Entities;

import java.util.*;

public class Player extends Character {
    private Set<Artefact> inventory;
    private int health = 3;

    public Player(String name, String description, Location startLocation) {
        super(name, description, startLocation);
        this.inventory = new HashSet<>();
    }

    //getter setter
    public Set<Artefact> getInventory() {
        return Collections.unmodifiableSet(inventory);
    }
    public int getHealth() {
        return health;
    }

    public void dropInventoryToLocation(Location location) {
        Location locationToDrop = location;
        while (inventory.size() > 0) {
            Artefact artefact = inventory.iterator().next();
            locationToDrop.addArtefact(artefact);
            removeArtefact(artefact);
        }
    }

    public boolean addArtefact(Artefact artefact) {
        if (artefact == null) {
            throw new IllegalArgumentException("Artefact cannot be null");
        }
        return inventory.add(artefact);
    }

    public boolean removeArtefact(Artefact artefact) {
        if (artefact == null) {
            throw new IllegalArgumentException("Artefact cannot be null");
        }
        return inventory.remove(artefact);
    }

//    public void setHealth(int health) {
//        if  (health > 3) {
//            return;
//        }
//        this.health = health;
//        if  (health <= 0) {
//            this.dead = true;
//        }
//    }

    public void addHealth() {
        if (this.health + 1> 3) {
            return;
        }
        this.health ++;
    }

    public boolean loseHealth() {
        this.health --;
        if (this.health <= 0) {
            return false;
        }
        return true;
    }

    public void resetHealth() {
        this.health = 3;
    }

    //player move
    public boolean movePlayer(Location destination) {
        return moveCharacter(destination);
    }

}