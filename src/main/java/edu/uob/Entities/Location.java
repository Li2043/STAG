package edu.uob.Entities;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class Location extends GameEntity {
    private Set<Location> paths;
    private Set<Furniture> furniture;
    private Set<edu.uob.Entities.Character> characters;
    private Set<Artefact> artefacts;

    public Location(String name, String description) {
        super(name, description);
        this.paths = new HashSet<Location>();
        this.furniture = new HashSet<>();
        this.characters = new HashSet<>();
        this.artefacts = new HashSet<>();
    }

    //getters (return unmodified version of the original set)
    public Set<Location> getPaths() {
        return Collections.unmodifiableSet(paths);
    }

    public Set<Furniture> getFurniture() {
        return Collections.unmodifiableSet(furniture);
    }

    public Set<edu.uob.Entities.Character> getCharacters() {
        return Collections.unmodifiableSet(characters);
    }

    public Set<Artefact> getArtefacts() {
        return Collections.unmodifiableSet(artefacts);
    }


    //add / remove elements
    public boolean addPath(Location location) {
        if (location == null) {
            throw new IllegalArgumentException("Location cannot be null");
        }
        if (location == this) {
            return false;
        }
        return this.paths.add(location);
    }

    public boolean addFurniture(Furniture furniture) {
        if (furniture == null) {
            throw new IllegalArgumentException("Furniture cannot be null");
        }
        return this.furniture.add(furniture);
    }

    public boolean addCharacter(edu.uob.Entities.Character character) {
        if  (character == null) {
            throw new IllegalArgumentException("Character cannot be null");
        }
        return this.characters.add(character);
    }

    public boolean addArtefact(Artefact artefact) {
        if (artefact == null) {
            throw new IllegalArgumentException("Artefact cannot be null");
        }
        return this.artefacts.add(artefact);
    }

    public boolean removePath(Location location) {
        if (location == null) {
            throw new IllegalArgumentException("Location cannot be null");
        }
        if (location == this){
            return false;
        }
        return this.paths.remove(location);
    }

    public boolean removeFurniture(Furniture furniture) {
        if (furniture == null) {
            throw new IllegalArgumentException("Furniture cannot be null");
        }
        return this.furniture.remove(furniture);
    }

    public boolean removeCharacter(Character character){
        if (character == null) {
            throw new IllegalArgumentException("Character cannot be null");
        }
        return this.characters.remove(character);
    }

    public boolean removeArtefact(Artefact artefact){
        if (artefact == null) {
            throw new IllegalArgumentException("Artefact cannot be null");
        }
        return this.artefacts.remove(artefact);
    }

    /*某 location 是否有某个 artefact
    某 location 是否有某条 path
    某 location 是否为空
    某地点描述输出时，怎么统一拿到里面所有内容*/
}