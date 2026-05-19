package edu.uob.EntityTests;

import edu.uob.Entities.Artefact;
import edu.uob.Entities.Furniture;
import edu.uob.Entities.Location;
import edu.uob.Entities.Character;
import edu.uob.GameWorld;
import edu.uob.LoaderParser.EntityLoader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

final class EntityLoaderTests {
    private EntityLoader loader;
    private File basicEntityFile;
    private GameWorld world;

    @BeforeEach
    void setUp(){
        loader = new EntityLoader();
        basicEntityFile = Paths.get("config" + File.separator + "basic-entities.dot").toAbsolutePath().toFile();
        world = loader.loadEntity(basicEntityFile);
    }

    @Test
    void testLoadGameWorldNotNULL(){
        assertNotNull(world, "Loader should return a non-null world");
    }

    @Test
    void testLoaderCreatesLoactions(){
       GameWorld world = loader.loadEntity(basicEntityFile);
       assertNotNull(world.getLocations(), "Did not create loactions successfully");
    }

    @Test
    void testStartLocation(){
        assertEquals("cabin", world.getStartLocation().getName(), "start location should be cabin");
    }

    @Test
    void testLoadCabinArtefact(){
        Location cabin = world.getLocation("cabin");
        assertNotNull(cabin, "cabin should exist");

        boolean hasAxe = false;
        boolean hasPotion = false;

        for (Artefact artefact : cabin.getArtefacts()) {
            switch (artefact.getName()) {
                case "axe":
                    hasAxe = true;
                    break;
                case "potion":
                    hasPotion = true;
                    break;
            }
        }
        assertTrue(hasAxe, "Artefact in cabin should have axe");
        assertTrue(hasPotion, "Artefact in cabin should have potion");
    }


    @Test
    void testLoadForestArtefect(){
        Location forest = world.getLocation("forest");
        assertNotNull(forest, "forest should exist");

        boolean hasKey = false;
        for (Artefact artefect : forest.getArtefacts()) {
            if (artefect.getName().equals("key")) {
                hasKey = true;
            }
        }
        assertTrue(hasKey, "Artefact in forest should have key");
    }

    @Test
    void testLoadStoreroomArtefect(){
        Location storeroom = world.getLocation("storeroom");
        assertNotNull(storeroom, "storeroom should exist");

        boolean hasLog = false;
        for (Artefact artefect : storeroom.getArtefacts()) {
            if (artefect.getName().equals("log")) {
                hasLog = true;
            }
        }
        assertTrue(hasLog, "Artefact in storeroom should have key");
    }

    @Test
    void testLoadCabinFurniture(){
        Location cabin = world.getLocation("cabin");
        assertNotNull(cabin, "cabin should exist");

        boolean hasTrapdoor = false;
        for (Furniture furniture : cabin.getFurniture()) {
            if (furniture.getName().equals("trapdoor")) {
                hasTrapdoor = true;
            }
        }
        assertTrue(hasTrapdoor, "Furniture in cabin should have trapdoor");
    }

    @Test
    void testLoadForestFurniture(){
        Location forest = world.getLocation("forest");
        assertNotNull(forest, "forest should exist");

        boolean hasTree = false;
        for (Furniture furniture : forest.getFurniture()) {
            if (furniture.getName().equals("tree")) {
                hasTree = true;
            }
        }
        assertTrue(hasTree, "Furniture in cabin should have tree");
    }


    @Test
    void testLoadCellarCharacter(){
        Location cellar = world.getLocation("cellar");
        assertNotNull(cellar, "cellar should exist");

        boolean hasElf = false;
        for (Character character : cellar.getCharacters()) {
            if (character.getName().equals("elf")) {
                hasElf = true;
            }
        }
        assertTrue(hasElf, "Character in cellar should have elf");
    }

    @Test
    void testLoadPath() {
        Location cabin = world.getLocation("cabin");
        Location forest = world.getLocation("forest");

        assertNotNull(cabin, "cabin should exist");
        assertNotNull(forest, "forest should exist");
        assertTrue(cabin.getPaths().contains(forest), "cabin should have a path to forest");
    }


    //    testStartLocationIsCabin
//            testCabinContainsPotionAndTrapdoor
//    testCellarContainsElf
//            testPathsAreLoadedCorrectly


//    void testLoaderCreatesStartLoactionFirst(){
//
//    }
//    void testLoaderPutsEnititysInLoactions(){
//    }
//    void testLoaderCreatesPaths(){
//    }
//    void testLoaderCreatesEntities(){
//    }


}

