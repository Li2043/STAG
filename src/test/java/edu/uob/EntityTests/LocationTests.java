package edu.uob.EntityTests;

import edu.uob.Entities.Artefact;
import edu.uob.Entities.Furniture;
import edu.uob.Entities.Location;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class LocationTests {

    private Location dungeon;
    private Location forest;

    @BeforeEach
    void setUp(){
        dungeon = new Location("dungeon", "a dark dungeon");
        forest = new Location("forest", "a dark forest");
    }

    //test initial state
    @Test
    void testInitialLocationIsEmpty() {
        assertTrue(dungeon.getPaths().isEmpty(), "Initial location is not empty, has path");
        assertTrue(forest.getPaths().isEmpty(), "Initial location is not empty, has path");
        assertTrue(dungeon.getArtefacts().isEmpty(), "Initial location is not empty, has artefacts");
        assertTrue(forest.getArtefacts().isEmpty(),  "Initial location is not empty, has artefacts");
        assertTrue(dungeon.getFurniture().isEmpty(), "Initial location is not empty, has Furniture");
        assertTrue(forest.getFurniture().isEmpty(), "Initial location is not empty, has Furniture");
    }

    //1.test name & description
    @Test
    void testLocationNameDescription(){
        assertEquals("dungeon", dungeon.getName(), "Location's name is wrong");
        assertEquals("a dark dungeon", dungeon.getDescription(), "Location's description is wrong");
    }
    //2. test add /remove entities
    @Test
    void testAddPath(){
        dungeon.addPath(forest);
        assertTrue(dungeon.getPaths().contains(forest), "Did not add an existing path");
        //check if path is single way
        assertFalse(forest.getPaths().contains(dungeon),"Path is not single-way");
    }

    @Test
    void testAddSamePath(){
        dungeon.addPath(forest);
        dungeon.addPath(forest);
        assertEquals(1, dungeon.getPaths().size(), "ERROR: Add the same path twice");
    }

    @Test
    void testRemovePath(){
        dungeon.addPath(forest);
        dungeon.removePath(forest);
        assertFalse(dungeon.getPaths().contains(forest),"Did not remove an existing path");
    }

    @Test
    void testAddFurniture(){
        Furniture rock = new Furniture("rock", "A Large rock");
        dungeon.addFurniture(rock);
        assertTrue(dungeon.getFurniture().contains(rock), "Did not add an existing Furniture");
    }

    @Test
    void testRemoveFurniture(){
        Furniture rock = new Furniture("rock", "A Large rock");
        dungeon.addFurniture(rock);
        dungeon.removeFurniture(rock);
        assertFalse(dungeon.getFurniture().contains(rock), "Did not remove an existing Furniture");
    }

    @Test
    void testRemoveNonExistentFurniture(){
        Furniture rock = new Furniture("rock", "A Large rock");
        dungeon.removeFurniture(rock);
        assertTrue(dungeon.getFurniture().isEmpty(), "Should do nothing when removing non-existent Furniture");
    }

    @Test
    void testAddArtefact(){
        Artefact key = new Artefact("key", "A small key");
        dungeon.addArtefact(key);
        assertTrue(dungeon.getArtefacts().contains(key), "Did not add an existing Artefact");
    }
    @Test
    void testRemoveArtefact(){
        Artefact key = new Artefact("key", "A small key");
        dungeon.addArtefact(key);
        dungeon.removeArtefact(key);
        assertFalse(dungeon.getArtefacts().contains(key),  "Did not remove an existing Artefact");
    }
}

//正常构造 + getter + 状态变化 + 非法输入
/*- 构造后 name / description 对不对

- path 能不能正确加入

- artefact / furniture / character 能不能加入 location

- 重复加入会不会出问题

- 不该出现 null 的地方会不会抛异常
 */