package edu.uob;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

public class GameServerTests {
    private File basicActionFile;
    private File basicEntityFile;
    private File extendedActionFile;
    private File extendedEntityFile;
    private GameServer basicGameServer;
    private GameServer extendedGameServer;
    @BeforeEach
    public void setup() {
        basicActionFile = new File("config" + File.separator + "basic-actions.xml");
        basicEntityFile = new File("config" + File.separator + "basic-entities.dot");
        extendedActionFile = new File("config" + File.separator + "extended-actions.xml");
        extendedEntityFile = new File("config" + File.separator + "extended-entities.dot");
    }

//test constructor
    @Test
    public void testBasicGameServerConstructorNotNull() {
        basicGameServer = new GameServer(basicEntityFile, basicActionFile);
        assertNotNull(basicGameServer, "Basic Game Server object should not be null");
    }
    @Test
    public void testExtendedGameServerConstructorNotNull(){
        extendedGameServer = new GameServer(extendedEntityFile, extendedActionFile);
        assertNotNull(extendedGameServer, "Extended Game Server object should not be null");
    }
    @Test
    public void testBasicGameServerConstructorThrowNoException(){
        assertDoesNotThrow(() -> new GameServer(basicEntityFile, basicActionFile), "Basic Game Server constructor should not throw exception");
    }
    @Test
    public void testExtendedGameServerConstructorThrowNoException(){
        assertDoesNotThrow(() -> new GameServer(extendedEntityFile, extendedActionFile), "Extended Game Server constructor should not throw exception");
    }

    //test error in handleCommand
    //no colon: return Invalid command: No colon
    @Test
    public void testBasicGameServerNoColonNoUsefulCommand(){
        basicGameServer = new GameServer(basicEntityFile, basicActionFile);
        checkInvalidCommandNotChangeState(basicGameServer, "Simon look", "No colon");
        checkInvalidCommandNotChangeState(basicGameServer, "  ", "Missing colon");
    }


    //no player name: return: Invalid command: No player name
    //invalid player name: return : Invalid player name  (number, ?!@#)
    @Test
    public void testBasicGameServerNoOrInvalidPlayerName(){
        basicGameServer = new GameServer(basicEntityFile, basicActionFile);

        checkInvalidCommandNotChangeState(basicGameServer, ": look", "No player name");

        checkInvalidCommandNotChangeState(basicGameServer, "S9583,n: look", "Invalid player name");

        checkInvalidCommandNotChangeState(basicGameServer, "Si!!mon: Look", "Invalid player name");

        checkInvalidCommandNotChangeState(basicGameServer, "Si123mon: Look", "Invalid player name");

        checkInvalidCommandNotChangeState(basicGameServer, "_123##: Look", "Invalid player name");
    }

    //no action name : return: Invalid command: No action name
    @Test
    public void testBasicGameServerNoOrInvalidActionNameNotChangeWorldState(){
        basicGameServer = new GameServer(basicEntityFile, basicActionFile);
        //no command
        checkInvalidCommandNotChangeState(basicGameServer, "Simon: ", "No action");
        //Invalid command
        checkInvalidCommandNotChangeState(basicGameServer, "Simon: 12.yisoa", "Invalid command");
    }

    //no action and player name: return: Invalid command: No player and action name
    @Test
    public void testBasicGameServerNoPlayerActionName(){
        basicGameServer = new GameServer(basicEntityFile, basicActionFile);
        checkInvalidCommandNotChangeState(basicGameServer, " : ", "No player and no action");
    }

    //null command : return "Command should not be null"
    @Test
    public void testBasicGameServerNullCommand(){
        basicGameServer = new GameServer(basicEntityFile, basicActionFile);
        checkInvalidCommandNotChangeState(basicGameServer, null, "Null Command");
    }

    //empty command: return: Invalid command: command is empty
    @Test
    public void testBasicGameServerEmptyCommand(){
        basicGameServer = new GameServer(basicEntityFile, basicActionFile);
        checkInvalidCommandNotChangeState(basicGameServer, "", "Empty Command");
    }

    @Test
    public void testDropArtefactNotInInventoryDoesNotChangeState() {
        GameServer server = new GameServer(basicEntityFile, basicActionFile);
        checkInvalidCommandNotChangeState(server, "Simon: drop axe", "Drop artefact not in inventory");
    }

    @Test
    public void testGetWithExtraneousEntityDoesNotChangeState() {
        GameServer server = new GameServer(basicEntityFile, basicActionFile);
        checkInvalidCommandNotChangeState(server, "Simon: get axe from forest", "Get with extraneous entity");
    }

    @Test
    public void testGetKeyFromCabinLocationIsExtraneous() {
        GameServer server = new GameServer(extendedEntityFile, extendedActionFile);
        server.handleCommand("Simon: goto forest");
        checkInvalidCommandNotChangeState(server, "Simon: get key from cabin",
                "Get with extraneous location");
    }


    @Test
    public void testGetHealthIsCompositeCommandAndDoesNotChangeState() {
        GameServer server = new GameServer(extendedEntityFile, extendedActionFile);

        String beforeLook = server.handleCommand("Simon: look").toLowerCase();
        String beforeInv = server.handleCommand("Simon: inv").toLowerCase();
        String beforeHealth = server.handleCommand("Simon: health").toLowerCase();

        String result = server.handleCommand("Simon: get health");
        assertNotNull(result, "get health should return a message");

        String afterLook = server.handleCommand("Simon: look").toLowerCase();
        assertEquals(beforeLook, afterLook, "get health should not change location state");

        String afterInv = server.handleCommand("Simon: inv").toLowerCase();
        assertEquals(beforeInv, afterInv, "get health should not change inventory");

        String afterHealth = server.handleCommand("Simon: health").toLowerCase();
        assertEquals(beforeHealth, afterHealth, "get health should not change health");
    }



    @Test
    public void testGetKeyWithHealthIsCompositeCommandNotOK() {
        GameServer server = new GameServer(extendedEntityFile, extendedActionFile);
        server.handleCommand("Simon: goto forest");
        checkInvalidCommandNotChangeState(server, "Simon: get key with health", "Get key with health");
    }


    private void checkInvalidCommandNotChangeState(GameServer server, String invalidCommand, String appendErrorMessage) {
        String beforeLook = server.handleCommand("Simon: look");
        String beforeInv = server.handleCommand("Simon: inv");
        String result = server.handleCommand(invalidCommand);
        assertNotNull(result, appendErrorMessage+" should return an error message");
        assertFalse(result.isBlank(), appendErrorMessage+" should not return a blank message");
        String afterLook = server.handleCommand("Simon: look");
        String afterInv = server.handleCommand("Simon: inv");
        assertEquals(beforeLook, afterLook, appendErrorMessage+" should not change the current location state");
        assertEquals(beforeInv, afterInv, appendErrorMessage+" should not change the player's inventory");
    }


    @Test
    public void testPlayerNameWithSpacesIsOK() {
        GameServer server = new GameServer(basicEntityFile, basicActionFile);
        String result = server.handleCommand("Max Mara: get axe");
        assertNotNull(result, "Player name with space should be accepted");
        String inv = server.handleCommand("Max Mara: inv").toLowerCase();
        assertTrue(inv.contains("axe"), "Player with space in name should have inventory");
    }

    @Test
    public void testPlayerNameWithHyphenIsOK() {
        GameServer server = new GameServer(basicEntityFile, basicActionFile);
        String result = server.handleCommand("Max-Mara: get axe");
        assertNotNull(result, "Player name with hyphen should be accepted");
        String inv = server.handleCommand("Max-Mara: inv").toLowerCase();
        assertTrue(inv.contains("axe"), "Player with hyphen in name should should have inventory");
    }

    @Test
    public void testPlayerNameWithApostropheIsValid() {
        GameServer server = new GameServer(basicEntityFile, basicActionFile);
        String result = server.handleCommand("Max'Mara: get axe");
        assertNotNull(result, "Player name with apostrophe should be accepted");
        String inv = server.handleCommand("Max'Mara: inv").toLowerCase();
        assertTrue(inv.contains("axe"), "Player with apostrophe in name should have inventory");
    }


    @Test
    public void serversRestartDoNotRememberState(){
        GameServer server1 = new GameServer(extendedEntityFile, extendedActionFile);
        server1.handleCommand("Simon: get axe");
        assertTrue(server1.handleCommand("Simon: inv").toLowerCase().contains("axe"));

        GameServer server2 = new GameServer(extendedEntityFile, extendedActionFile);
        String look = server2.handleCommand("Simon: look").toLowerCase();
        assertTrue(look.contains("axe"), "When restart server, past state should not be remembered");
        String inv = server2.handleCommand("Simon: inv").toLowerCase();
        assertFalse(inv.contains("axe"), "When restart server, past state should not be remembered");
    }

}
