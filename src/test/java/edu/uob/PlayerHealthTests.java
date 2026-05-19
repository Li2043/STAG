package edu.uob;

import java.io.File;
import java.time.Duration;

import edu.uob.Entities.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PlayerHealthTests {
    private GameServer extendedGameServer;
    private File extendedActionFile;
    private File extendedEntityFile;

    @BeforeEach
    public void setup() {
        extendedActionFile = new File("config" + File.separator + "extended-actions.xml");
        extendedEntityFile = new File("config" + File.separator + "extended-entities.dot");
        extendedGameServer = new GameServer(extendedEntityFile, extendedActionFile);
    }


    private String sendCommand(GameServer server, String command) {
        return assertTimeoutPreemptively(
                Duration.ofMillis(1000),
                () -> server.handleCommand(command),
                "Server took too long to respond"
        );
    }


    private void assertHealthValue(GameServer server, String playerName, int expectedHealth) {
        String result = sendCommand(server, playerName + ":health").toLowerCase();
        assertTrue(result.contains("health: " + expectedHealth), "Health value is wrong");
    }


    @Test
    public void testHealthStartValueEqualsThree() {
        assertHealthValue(extendedGameServer, "Simon", 3);
    }


    private void gotoCellar(String playerName) {
        sendCommand(extendedGameServer, playerName + ": goto forest");
        sendCommand(extendedGameServer, playerName + ": get key");
        sendCommand(extendedGameServer, playerName + ": goto cabin");
        sendCommand(extendedGameServer, playerName + ": unlock trapdoor with key");
        sendCommand(extendedGameServer, playerName + ": goto cellar");
    }


    @Test
    public void testDrinkPotionHealthNotExceedThree() {
        sendCommand(extendedGameServer, "Simon: get potion");
        sendCommand(extendedGameServer, "Simon: drink potion");
        assertHealthValue(extendedGameServer, "Simon", 3);
        String inv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertFalse(inv.contains("potion"), "Potion should be consumed after drinking");
    }

    @Test
    public void testFightElfLoseHealth() {
        gotoCellar("Simon");
        sendCommand(extendedGameServer, "Simon: fight elf");
        assertHealthValue(extendedGameServer, "Simon", 2);
    }

    @Test
    public void testFightElfTwiceLoseHealthNotDie() {
        gotoCellar("Simon");
        sendCommand(extendedGameServer, "Simon: fight elf");
        sendCommand(extendedGameServer, "Simon: hit elf");
        assertHealthValue(extendedGameServer, "Simon", 1);
        String lookResult = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(lookResult.contains("elf"), "Elf should still be in cellar");
        assertTrue(lookResult.contains("cellar"), "Player should still be in cellar");
        sendCommand(extendedGameServer, "Simon: goto cabin");
        String result = sendCommand(extendedGameServer, "Simon: goto cellar").toLowerCase();
        assertTrue(result.contains("moved"), "Player should still be able to move from cellar");
    }


    @Test
    public void testDrinkPotionaddHealth() {
        gotoCellar("Simon");
        sendCommand(extendedGameServer, "Simon: attack elf");
        assertHealthValue(extendedGameServer, "Simon", 2);
        sendCommand(extendedGameServer, "Simon: goto cabin");
        sendCommand(extendedGameServer, "Simon: drink potion");
        assertHealthValue(extendedGameServer, "Simon", 3);
    }

    @Test
    public void testPlayerDeath() {
        sendCommand(extendedGameServer, "Simon: get coin");
        sendCommand(extendedGameServer, "Simon: get potion");
        gotoCellar("Simon");
        sendCommand(extendedGameServer, "Simon: fight elf");
        sendCommand(extendedGameServer, "Simon: fight elf");
        assertHealthValue(extendedGameServer, "Simon", 1);
        sendCommand(extendedGameServer, "Simon: fight elf");
        //die
        assertHealthValue(extendedGameServer, "Simon", 3);
        //return to start location:
        String look = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(look.contains("cabin"), "After death,  player should return to start location");
        assertTrue(look.contains("cellar:"), "Opened cellar path should remain after death");
        // check if path exists
        String lookcellar = sendCommand(extendedGameServer, "Simon: goto cellar").toLowerCase();
        assertTrue(lookcellar.contains("cellar"), "Player should be able to move from start location after death");
        //drop all things in inv
        String inv = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertFalse(inv.contains("coin"), "Coin should not be in inventory after death");
        assertFalse(inv.contains("potion"), "Potion should not be in inventory after death");

        //drop in death location
        sendCommand(extendedGameServer, "Simon: goto cellar");
        String cellarLook = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(cellarLook.contains("coin"), "Dropped inventory should appear in the death location");
        assertTrue(cellarLook.contains("potion"), "Dropped inventory should appear in the death location");
        //artefact can be gotten
        sendCommand(extendedGameServer, "Simon: get coin");
        sendCommand(extendedGameServer, "Simon: get potion");
        String inv2 = sendCommand(extendedGameServer, "Simon: inv").toLowerCase();
        assertTrue(inv2.contains("coin"), "Coin should be recoverable after death");
        assertTrue(inv2.contains("potion"), "Potion should be recoverable after death");

        String lookForCabin = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(lookForCabin.contains("cellar"), "Opened cellar path should remain after death");
    }

    @Test
    public void testOtherPlayerCannotSeeDeadPlayer() {
        gotoCellar("Simon");
        sendCommand(extendedGameServer, "Sam: goto cellar");
        String samLookBeforeDeath = sendCommand(extendedGameServer, "Sam: look").toLowerCase();
        assertTrue(samLookBeforeDeath.contains("simon"), "Sam should see Simon");

        sendCommand(extendedGameServer, "Simon: fight elf");
        sendCommand(extendedGameServer, "Simon: fight elf");
        sendCommand(extendedGameServer, "Simon: fight elf");
        String samLookAfterDeath = sendCommand(extendedGameServer, "Sam: look").toLowerCase();
        assertFalse(samLookAfterDeath.contains("simon"), "Sam should not see Simon after Simon dies");

        String simonLook = sendCommand(extendedGameServer, "Simon: look").toLowerCase();
        assertTrue(simonLook.contains("cabin"), " After death, Simon should return to start location");
    }

}