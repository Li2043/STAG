package edu.uob;

import edu.uob.Entities.Artefact;
import edu.uob.Entities.Location;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class GameWorldTests {

    private GameWorld world;
    private Location cabin;
    private Location forest;
    private Artefact key;

    @BeforeEach
    public void setUp() {
        world = new GameWorld();
        cabin = new Location("cabin", "A log cabin");
        forest = new Location("forest", "A dark forest");
        key = new Artefact("key", "A brass key");
    }

    // test location

    @Test
    public void testAddLocation() {
        world.addLocation(cabin);
        assertEquals(cabin, world.getLocation("cabin"), "did not add cabin");

        world.addLocation(forest);
        assertEquals(forest, world.getLocation("forest"), "did not add forest");
    }

    @Test
    public void testGetLocations() {
        world.addLocation(cabin);
        world.addLocation(forest);

        Set<Location> allLocations = world.getLocations();

        assertEquals(2, allLocations.size(), "number of locations is wrong");
        assertTrue(allLocations.contains(cabin), "cabin missing");
        assertTrue(allLocations.contains(forest), "forest missing");
    }

    @Test
    public void testStartLocation() {
        world.setStartLocation(cabin);
        assertEquals(cabin, world.getStartLocation(), "start location wrong");
    }

    @Test
    public void testLocationsSetCannotBeChangedOutside() {
        world.addLocation(cabin);

        Set<Location> allLocations = world.getLocations();

        assertThrows(UnsupportedOperationException.class, () -> {
            allLocations.remove(cabin);
        }, "locations set should not be changed outside GameWorld");
    }

    // test entity map

    @Test
    public void testAddEntity() {
        world.addEntity(key);

        assertTrue(world.hasEntity("key"), "world should contain key");
        assertEquals(key, world.getEntity("key"), "cannot get key back");
    }

    @Test
    public void testAddLocationShouldAlsoAddEntity() {
        world.addLocation(cabin);

        assertTrue(world.hasEntity("cabin"), "adding location should also add entity");
        assertEquals(cabin, world.getEntity("cabin"), "cannot get cabin from entity map");
    }

    @Test
    public void testGetLocationWhenNotExist() {
        assertNull(world.getLocation("cellar"), "should return null when no such location");
    }

    @Test
    public void testGetEntityWhenNotExist() {
        assertNull(world.getEntity("axe"), "should return null when no such entity");
        assertFalse(world.hasEntity("axe"), "world should not contain axe yet");
    }
}