package edu.uob;


import edu.uob.Actions.GameAction;
import edu.uob.Entities.Player;
import edu.uob.LoaderParser.ActionLoader;
import edu.uob.LoaderParser.BuiltInCommandHandler;
import edu.uob.LoaderParser.CommandParser;
import edu.uob.LoaderParser.CustomActionHandler;
import edu.uob.LoaderParser.EntityLoader;
import edu.uob.helper.PlayerHandler;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Paths;
import java.util.List;

public final class GameServer {

    private static final char END_OF_TRANSMISSION = 4;

    private final CommandParser commandParser;
    private final PlayerHandler playerHandler;
    private final BuiltInCommandHandler builtInCommandHandler;
    private final CustomActionHandler customActionHandler;

    public static void main(String[] args) throws IOException {
        File entitiesFile = Paths.get("config" + File.separator + "extended-entities.dot").toAbsolutePath().toFile();
        File actionsFile = Paths.get("config" + File.separator + "extended-actions.xml").toAbsolutePath().toFile();
        GameServer server = new GameServer(entitiesFile, actionsFile);
        server.blockingListenOn(8888);
    }

    /**
    * Do not change the following method signature or we won't be able to mark your submission
    * Instanciates a new server instance, specifying a game with some configuration files
    *
    * @param entitiesFile The game configuration file containing all game entities to use in your game
    * @param actionsFile The game configuration file containing all game actions to use in your game
    */
    public GameServer(File entitiesFile, File actionsFile) {
        // TODO implement your server logic here
        //load entity
        EntityLoader entityLoader = new EntityLoader();
        GameWorld gameWorld= entityLoader.loadEntity(entitiesFile);
        //load action
        ActionLoader actionLoader = new ActionLoader();
        List<GameAction> gameActions = actionLoader.loadActions(actionsFile);
        //load helpers
        this.commandParser = new CommandParser();
        this.playerHandler = new PlayerHandler(gameWorld);
        this.builtInCommandHandler = new BuiltInCommandHandler(gameWorld, playerHandler);
        this.customActionHandler = new CustomActionHandler(gameWorld, gameActions, playerHandler);
    }

    /**
    * Do not change the following method signature or we won't be able to mark your submission
    * This method handles all incoming game commands and carries out the corresponding actions.</p>
    *
    * @param command The incoming command to be processed
    */
    public String handleCommand(String command) {
        // TODO implement your server logic here;
        CommandParser.ParsedCommand parsedCommand = commandParser.parseCommand(command);
        if (!parsedCommand.isValid() ){
            return parsedCommand.getErrorMessage();
        }
        Player player = playerHandler.findOrCreatePlayer(parsedCommand.getPlayerName());
        String actionCommand = parsedCommand.getActionCommand();

        String builtInReturnMessage = builtInCommandHandler.handleBuiltInCommand(player, actionCommand);
        if (builtInReturnMessage != null) {
            return builtInReturnMessage;
        }
        return customActionHandler.handleCustomAction(player, actionCommand);
    }


    /**
    * Do not change the following method signature or we won't be able to mark your submission
    * Starts a *blocking* socket server listening for new connections.
    *
    * @param portNumber The port to listen on.
    * @throws IOException If any IO related operation fails.
    */
    public void blockingListenOn(int portNumber) throws IOException {
        try (ServerSocket s = new ServerSocket(portNumber)) {
            System.out.println("Server listening on port " + portNumber);
            while (!Thread.interrupted()) {
                try {
                    blockingHandleConnection(s);
                } catch (IOException e) {
                    System.out.println("Connection closed");
                }
            }
        }
    }

    /**
    * Do not change the following method signature or we won't be able to mark your submission
    * Handles an incoming connection from the socket server.
    *
    * @param serverSocket The client socket to read/write from.
    * @throws IOException If any IO related operation fails.
    */
    private void blockingHandleConnection(ServerSocket serverSocket) throws IOException {
        try (Socket s = serverSocket.accept();
             BufferedReader reader = new BufferedReader(new InputStreamReader(s.getInputStream()));
             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(s.getOutputStream()))) {
            System.out.println("Connection established");
            String incomingCommand = reader.readLine();
            if(incomingCommand != null) {
                System.out.println("Received message from " + incomingCommand);
                String result = handleCommand(incomingCommand);
                writer.write(result);
                writer.write("\n" + END_OF_TRANSMISSION + "\n");
                writer.flush();
            }
        }
    }
}
