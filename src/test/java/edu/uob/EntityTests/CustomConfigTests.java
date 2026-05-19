package edu.uob.EntityTests;

import edu.uob.GameServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

public class CustomConfigTests {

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
        Path entitiesPath = tempDir.resolve("CustomEntities.dot");
        Files.writeString(entitiesPath, content);
        return entitiesPath.toFile();
    }

    private File writeActionsFile(String content) throws Exception {
        Path actionsPath = tempDir.resolve("CustomActions.xml");
        Files.writeString(actionsPath, content);
        return actionsPath.toFile();
    }
    @Test
    public void testCustomEntityFileWithoutStoreroomCanLoad() throws Exception {
        String entitiesFileDOT =
                "digraph layout {\n" +
                        "subgraph locations {\n" +
                        "subgraph cluster001 {\n" +
                        "room [description=\"A small test room\"];\n" +
                        "subgraph artefacts {\n" +
                        "coin [description=\"A shiny test coin\"];\n" +
                        "}\n" +
                        "}\n" +
                        "subgraph cluster002 {\n" +
                        "garden [description=\"A quiet test garden\"];\n" +
                        "}\n" +
                        "}\n" +
                        "subgraph paths {\n" +
                        "room -> garden;\n" +
                        "}\n" +
                        "}\n";

        String actionsFileXML =
                         "<actions>\n" +
                        "</actions>\n";

        File entitiesFile = writeEntitiesFile(entitiesFileDOT);
        File actionsFile = writeActionsFile(actionsFileXML);
        GameServer server = new GameServer(entitiesFile, actionsFile);
        String look = sendCommand(server, "Simon: look").toLowerCase();
        assertTrue(look.contains("room"), "room should be loaded from custom entity file");
        assertTrue(look.contains("small test room"), "room description should be loaded from custom entity file");
        assertTrue(look.contains("coin"), "coin should be loaded from custom entity file");
    }


    @Test
    public void testCustomActionFileIsUsedByServer() throws Exception {
        String entitiesFileDOT =
                "digraph layout {\n" +
                        "subgraph locations {\n" +
                        "subgraph cluster001 {\n" +
                        "room [description=\"A small test room\"];\n" +
                        "subgraph artefacts {\n" +
                        "coin [description=\"A dull coin\"];\n" +
                        "}\n" +
                        "}\n" +

                        "subgraph cluster002 {\n" +
                        "garden [description=\"A quiet test garden\"];\n" +
                        "}\n" +

                        "subgraph cluster999 {\n" +
                        "storeroom [description=\"Storage for custom entities\"];\n" +
                        "subgraph artefacts {\n" +
                        "gem [description=\"A polished gem\"];\n" +
                        "}\n" +
                        "}\n" +
                        "}\n" +

                        "subgraph paths {\n" +
                        "room -> garden;\n" +
                        "}\n" +
                        "}\n";

        String actionsFileXML =
                "<actions>\n" +
                        "<action>\n" +
                        "<triggers>\n" +
                        "<keyphrase>polish</keyphrase>\n" +
                        "</triggers>\n" +
                        "<subjects>\n" +
                        "<entity>coin</entity>\n" +
                        "</subjects>\n" +
                        "<consumed>\n" +
                        "<entity>coin</entity>\n" +
                        "</consumed>\n" +
                        "<produced>\n" +
                        "<entity>gem</entity>\n" +
                        "</produced>\n" +
                        "<narration>You polish the coin and reveal a gem</narration>\n" +
                        "</action>\n" +
                        "</actions>\n";

        File entitiesFile = writeEntitiesFile(entitiesFileDOT);
        File actionsFile = writeActionsFile(actionsFileXML);
        GameServer server = new GameServer(entitiesFile, actionsFile);

        String lookBeforeAction = sendCommand(server, "Simon: look").toLowerCase();
        assertTrue(lookBeforeAction.contains("coin"), "coin should be in room before custom action");
        assertFalse(lookBeforeAction.contains("gem"), "gem should be in storeroom before custom action");

        String actionResponse = sendCommand(server, "Simon: polish coin").toLowerCase();
        assertTrue(actionResponse.contains("polish") || actionResponse.contains("gem"),
                "custom action should return narration");

        String lookAfterAction = sendCommand(server, "Simon: look").toLowerCase();
        assertFalse(lookAfterAction.contains("coin"), "coin should be consumed by polish action");
        assertTrue(lookAfterAction.contains("gem"), "gem should be produced by polish action");
    }
}