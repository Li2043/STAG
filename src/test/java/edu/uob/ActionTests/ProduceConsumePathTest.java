package edu.uob.ActionTests;

import edu.uob.GameServer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

public class ProduceConsumePathTest {

    private GameServer server;

    @TempDir
    Path tempDir;

    private String sendCommand(GameServer server, String command) {
        return assertTimeoutPreemptively(
                Duration.ofMillis(1000),
                () -> server.handleCommand(command),
                "Server took too long to respond"
        );
    }

    private File writeEntitiesFile(String content) throws Exception {
        Path entitiesPath = tempDir.resolve("LocationEntities.dot");
        Files.writeString(entitiesPath, content);
        return entitiesPath.toFile();
    }

    private File writeActionsFile(String content) throws Exception {
        Path actionsPath = tempDir.resolve("LocationActions.xml");
        Files.writeString(actionsPath, content);
        return actionsPath.toFile();
    }

    @BeforeEach
    public void setUp() {
        try {
            String entitiesFileDOT =
                    "digraph layout {\n" +
                        "subgraph locations {\n" +
                            "subgraph cluster001 {\n" +
                            "room [description=\"A small room\"];\n" +
                                "subgraph artefacts {\n" +
                                    "key [description=\"An iron key\"];\n" +
                                "}\n" +
                            "}\n" +

                            "subgraph cluster002 {\n" +
                            "garden [description=\"A secret garden\"];\n" +
                                "subgraph artefacts {\n" +
                                    "axe [description=\"A gold axe\"];\n" +
                                "}\n" +
                                "subgraph furniture {\n" +
                                    "door [description=\"An iron door\"];\n" +
                                "}\n" +
                            "}\n" +

                            "subgraph cluster003 {\n" +
                                "yard [description=\"A green yard\"];\n" +
                            "}\n" +
                        "}\n" +

                            "subgraph paths {\n" +
                                "room -> yard;\n" +
                                "yard -> room;\n" +
                            "}\n" +
                    "}\n";

            String actionsFileXML =
                    "<actions>\n" +
                        "<action>\n" +
                            "<triggers>" +
                                "<keyphrase>open</keyphrase>" +
                            "</triggers>\n" +
                            "<subjects>" +
                                "<entity>key</entity>" +
                            "</subjects>\n" +
                            "<consumed>" +
                                "<entity>key</entity>" +
                            "</consumed>\n" +
                            "<produced>" +
                                "<entity>garden</entity>" +
                            "</produced>\n" +
                            "<narration>You open a path to the garden</narration>\n" +
                        "</action>\n" +

                        "<action>\n" +
                            "<triggers>" +
                                "<keyphrase>block</keyphrase>" +
                            "</triggers>\n" +
                            "<subjects>" +
                                "<entity>yard</entity>" +
                            "</subjects>\n" +
                            "<consumed>" +
                                "<entity>yard</entity>" +
                            "</consumed>\n" +
                            "<produced>" +
                            "</produced>\n" +
                            "<narration>The path to the yard blocked</narration>\n" +
                        "</action>\n" +

                        "<action>\n" +
                            "<triggers>" +
                                "<keyphrase>break</keyphrase>" +
                            "</triggers>\n" +
                            "<subjects>" +
                                "<entity>axe</entity>" +
                            "<entity>door</entity>" +
                            "</subjects>\n" +
                            "<consumed>" +
                                "<entity>door</entity>" +
                                "<entity>axe</entity>" +
                            "</consumed>\n" +
                            "<produced>" +
                                "<entity>yard</entity>" +
                            "</produced>\n" +
                            "<narration>You break the door and open a path to the yard</narration>\n" +
                            "</action>\n" +
                        "</actions>\n";
            File entitiesFile = writeEntitiesFile(entitiesFileDOT);
            File actionsFile = writeActionsFile(actionsFileXML);
            server = new GameServer(entitiesFile, actionsFile);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testProducedLocationAddsOneWayPath() {
        String lookBeforeAction = sendCommand(server, "Simon: look").toLowerCase();
        assertTrue(lookBeforeAction.toLowerCase().contains("key"), "Key should start in room");
        assertFalse(lookBeforeAction.toLowerCase().contains("garden"), "Garden path should not exist before open action");
        sendCommand(server, "Simon: open with key");
        String lookAfterAction = sendCommand(server, "Simon: look").toLowerCase();
        assertTrue(lookAfterAction.contains("garden"), "Garden path should be produced");
        //test if path exists
        sendCommand(server, "Simon: goto garden");
        String result = sendCommand(server, "Simon: look").toLowerCase();
        assertTrue(result.contains("secret garden"), "Player should actually reach garden");
        //test if path is one-way
        sendCommand(server, "Simon: goto garden");
        String gardenLook = sendCommand(server, "Simon: look").toLowerCase();
        assertTrue(gardenLook.contains("secret garden"), "Player should be able to move to garden");
        assertFalse(gardenLook.contains("room"), "Produced path should be one-way, garden should not get path back to room");
        sendCommand(server, "Simon: goto room");
        String result2 = sendCommand(server, "Simon: look").toLowerCase();
        assertTrue(result2.contains("garden"), "Player should not be able to go back to room");
    }

    @Test
    public void testConsumedLocationRemovesPathFromCurrentLocation() {
        String lookBeforeAction = sendCommand(server, "Simon: look").toLowerCase();
        assertTrue(lookBeforeAction.toLowerCase().contains("yard:"), "Yard path should exist before block action");

        sendCommand(server, "Simon: block yard");
        String lookAfterAction = sendCommand(server, "Simon: look").toLowerCase();
        assertFalse(lookAfterAction.toLowerCase().contains("yard"), "Yard path should be removed after block action");
        //test if remove path successful
        sendCommand(server, "Simon: goto yard");
        String lookAfterGoto = sendCommand(server, "Simon: look").toLowerCase();
        assertTrue(lookAfterGoto.toLowerCase().contains("small room"), "Player should still be in room after trying to goto removed yard path");
        assertFalse(lookAfterGoto.toLowerCase().contains("green yard"), "Player should not move to yard after path is consumed");
    }
}