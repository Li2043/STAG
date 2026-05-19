package edu.uob.LoaderParser;
import edu.uob.Entities.Artefact;
import edu.uob.Entities.Character;
import edu.uob.Entities.Furniture;
import edu.uob.Entities.Location;
import edu.uob.Entities.Player;

import java.util.Collection;
import java.util.Set;

public final class DescriptionFormatter {

    public String formatDescription(Location currentLocation, Player currentPlayer, Collection<Player> allPlayers) {
        StringBuilder description = new StringBuilder();
        appendLocation(description, currentLocation);
        appendArtefacts(description, currentLocation.getArtefacts());
        appendFurniture(description, currentLocation.getFurniture());
        appendCharacters(description, currentLocation.getCharacters(), currentPlayer, allPlayers);
        appendPaths(description, currentLocation.getPaths());
        return description.toString();
    }

    private void appendLocation(StringBuilder description, Location currentLocation) {
        description.append("Location: \n");
        description.append(currentLocation.getName()).append(": ");
        description.append(currentLocation.getDescription()).append("\n");
    }

    private void appendArtefacts(StringBuilder description, Set<Artefact> artefacts) {
        if (artefacts.isEmpty()) {
            return;
        }

        description.append("Artefacts: \n");
        for (Artefact artefact : artefacts) {
            description.append(artefact.getName()).append(": ");
            description.append(artefact.getDescription()).append("\n");
        }
    }

    private void appendFurniture(StringBuilder description, Set<Furniture> furniture) {
        if (furniture.isEmpty()) {
            return;
        }
        description.append("Furniture: \n");
        for (Furniture item : furniture) {
            description.append(item.getName()).append(": ");
            description.append(item.getDescription()).append("\n");
        }
    }

    private void appendCharacters(StringBuilder description, Set<Character> characters,
                                  Player currentPlayer, Collection<Player> allPlayers) {
        StringBuilder characterDescription = new StringBuilder();
        appendNonPlayerCharacters(characterDescription, characters);
        appendOtherPlayers(characterDescription, currentPlayer, allPlayers);
        if (characterDescription.length() > 0) {
            description.append("Characters: \n");
            description.append(characterDescription);
        }
    }

    private void appendNonPlayerCharacters(StringBuilder description, Set<Character> characters) {
        for (Character character : characters) {
            if (character instanceof Player) {
                continue;
            }
            description.append(character.getName()).append(": ");
            description.append(character.getDescription()).append("\n");
        }
    }

    private void appendOtherPlayers(StringBuilder description, Player currentPlayer, Collection<Player> allPlayers) {
        Location currentLocation = currentPlayer.getCurrentLocation();

        for (Player otherPlayer : allPlayers) {
            if (otherPlayer.equals(currentPlayer)) {
                continue;
            }
            if (currentLocation.equals(otherPlayer.getCurrentLocation())) {
                description.append(otherPlayer.getName()).append("\n");
            }
        }
    }

    private void appendPaths(StringBuilder description, Set<Location> destinationLocations) {
        if (destinationLocations.isEmpty()) {
            return;
        }
        description.append("Paths to: \n");
        for (Location destinationLocation : destinationLocations) {
            description.append(destinationLocation.getName()).append(": ");
            description.append(destinationLocation.getDescription()).append("\n");
        }
    }
}