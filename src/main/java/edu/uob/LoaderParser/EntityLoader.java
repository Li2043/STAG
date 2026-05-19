package edu.uob.LoaderParser;

import com.alexmerz.graphviz.Parser;
import com.alexmerz.graphviz.objects.Edge;
import com.alexmerz.graphviz.objects.Graph;
import com.alexmerz.graphviz.objects.Node;
import edu.uob.Entities.*;
import edu.uob.GameWorld;

import java.io.File;
import java.io.FileReader;

import java.util.ArrayList;

public class EntityLoader {

    //load .dot file， create game world
    public GameWorld loadEntity(File entityFile) {
        try{
            GameWorld gameWorld = new GameWorld();
            Graph graph = parseDotFile(entityFile);
            //load location
            Graph locationSection = graph.getSubgraphs().get(0);
            ArrayList<Graph> locationClusters = locationSection.getSubgraphs();
            loadLocations(locationClusters, gameWorld);
            //load path
            Graph pathSection = graph.getSubgraphs().get(1);
            loadPaths(pathSection, gameWorld);
            ensureStoreroom(gameWorld);
            return gameWorld;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load entities file: " + entityFile, e);
        }
    }

    //create storeroom if storeroom is not created in entity file
    private void ensureStoreroom(GameWorld gameWorld) {
        if (gameWorld.getLocation("storeroom") != null) {
            return;
        }
        Location storeroomLocation = new Location("storeroom", "this is a storeroom");
        gameWorld.addLocation(storeroomLocation);
    }

    //parse DOT file
    private Graph parseDotFile(File entitiesFile) throws Exception {
        Parser parser = new Parser();
        try (FileReader reader = new FileReader(entitiesFile)) {
            parser.parse(reader);
            return parser.getGraphs().get(0);
        }
    }

    private void loadLocations (ArrayList<Graph> locationClusters, GameWorld gameWorld){
        boolean isStartLocation = true;

        for (Graph locationCluster : locationClusters) {
            //add location
            Location location = createLocation(locationCluster);
            gameWorld.addLocation(location);
            if (isStartLocation) {
                gameWorld.setStartLocation(location);
                isStartLocation = false;
            }
            loadLocationEntities(locationCluster, location, gameWorld);
        }
    }

    //create location by loading entities into it
    private Location createLocation(Graph locationCluster) {
        Node locationDetails = locationCluster.getNodes(false).get(0);
        String locationName = locationDetails.getId().getId();
        String locationDescription = locationDetails.getAttribute("description");
        return new Location(locationName, locationDescription);
    }

    private void loadLocationEntities(Graph locationCluster, Location location, GameWorld gameWorld) {
        for (Graph subgraph : locationCluster.getSubgraphs()) {
            ArrayList<Node> entityNodes = subgraph.getNodes(false);
            String entityGroupName = subgraph.getId().getId();
            switch (entityGroupName) {
                case "artefacts":
                    loadArtefacts(entityNodes, location, gameWorld);
                    break;
                case "furniture":
                    loadFurniture(entityNodes, location, gameWorld);
                    break;
                case "characters":
                    loadCharacters(entityNodes, location, gameWorld);
                    break;
                default:
                    break;
            }
        }
    }

    private void loadFurniture (ArrayList<Node> entityNodes, Location location, GameWorld gameWorld){
        for (Node entityNode : entityNodes) {
            String furnitureName = entityNode.getId().getId();
            String furnitureDescription = entityNode.getAttribute("description");

            Furniture furniture = new Furniture(furnitureName, furnitureDescription);
            location.addFurniture(furniture);
            gameWorld.addEntity(furniture);
        }
    }

    private void loadCharacters (ArrayList<Node> entityNodes, Location location, GameWorld gameWorld){
        for (Node entityNode : entityNodes) {
            String characterName = entityNode.getId().getId();
            String characterDescription = entityNode.getAttribute("description");

            NonPlayerCharacter nonPlayerCharacter = new NonPlayerCharacter(characterName, characterDescription, location);
            location.addCharacter(nonPlayerCharacter);
            gameWorld.addEntity(nonPlayerCharacter);
        }
    }

    private void loadArtefacts (ArrayList<Node> entityNodes, Location location, GameWorld gameWorld) {
        for (Node entityNode : entityNodes) {
            String artefactName = entityNode.getId().getId();
            String artefactDescription = entityNode.getAttribute("description");
            Artefact  artefact = new Artefact(artefactName, artefactDescription);
            location.addArtefact(artefact);
            gameWorld.addEntity(artefact);
        }
    }

    private void loadPaths(Graph pathSection, GameWorld gameWorld) {
        for (Edge edge : pathSection.getEdges()) {
            String originName = edge.getSource().getNode().getId().getId();
            String destinationName = edge.getTarget().getNode().getId().getId();
            Location origin = gameWorld.getLocation(originName);
            Location destination = gameWorld.getLocation(destinationName);
            if (origin != null && destination != null) {
                origin.addPath(destination);
            }
        }
    }
}