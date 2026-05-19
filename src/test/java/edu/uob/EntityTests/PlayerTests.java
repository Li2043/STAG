package edu.uob.EntityTests;

import edu.uob.Entities.Artefact;
import edu.uob.Entities.Location;
import edu.uob.Entities.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PlayerTests {
    /*

- 新玩家是不是在 start location


- inventory 初始是不是空

- move 之后 location 有没有变

- get/drop 会不会正确影响 inventory
     */
    private Player player;
    private Location forest;
    private Location dungeon;
    private Artefact key;

    @BeforeEach
    void setUp() {
        forest = new Location("forest", "A dark forest");
        dungeon = new Location("dungeon", "A dark dungeon");
        player = new Player("Simon", "Player1", forest);
        key = new Artefact("key", "A small key");
        forest.addPath(dungeon);
    }
    //1. player starts in start location
    @Test
    void testPlayerStartsInStartLocation(){
        assertEquals(player.getStartLocation(), player.getCurrentLocation(),"Player did not start in start location");
    }
    @Test
    //2. inventory is empty when start
    void testPlayerInventoryEmptyAtStart(){
        assertTrue(player.getInventory().isEmpty(), "Player inventory is not empty when start");
    }
    //3. when player moves current location changes
    @Test
    void testPlayerMoveWithPath(){
        player.movePlayer(dungeon);
        assertTrue(player.getCurrentLocation().equals(dungeon),"current location of player didn't change");
        assertFalse(forest.getCharacters().contains(player),"the player in old location still exists");
        assertTrue(dungeon.getCharacters().contains(player),"the player in new location doesn't exist");
    }
    @Test
    void testPlayerMoveWithoutPath(){
        forest.removePath(dungeon);
        player.movePlayer(dungeon);
        assertFalse(player.getCurrentLocation().equals(dungeon),"Player shouldn't move without path");
    }

    @Test
    //4. get artefact
    void testPlayerGetArtefact(){
        player.addArtefact(key);
        assertTrue(player.getInventory().contains(key), "Player did not get artefact");
    }

    @Test
    //5. drop artefact
    void testPlayerDropArtefact(){
        player.addArtefact(key);
        player.removeArtefact(key);
        assertTrue(player.getInventory().isEmpty(), "Player did not drop artefact");
    }

}
