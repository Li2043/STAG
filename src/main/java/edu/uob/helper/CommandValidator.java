package edu.uob.helper;

import edu.uob.Entities.GameEntity;
import edu.uob.GameWorld;

import java.util.Set;

public class CommandValidator {

    public static boolean checkExtraneousEntity(String[] tokens, GameWorld gameWorld, Set<? extends GameEntity> currentEntities) {
        if (currentEntities==null|| gameWorld == null || tokens == null  || currentEntities.size() == 0) {
            return false;
        }
        for (String token : tokens) {
            if (token == null) {
                continue;
            }
            String normalizedToken = token.trim().toLowerCase();
            if (normalizedToken.isEmpty()) {
                continue;
            }
            if (!gameWorld.hasEntity(normalizedToken)) {
                continue;
            }
            boolean isExtraneousEntity = true;
            for (GameEntity currentEntity : currentEntities) {
                if (currentEntity == null || currentEntity.getName() == null) {
                    continue;
                }
                String currentEntityName = currentEntity.getName().toLowerCase().trim();
                if (normalizedToken.equals(currentEntityName)) {
                    isExtraneousEntity = false;
                    break;
                }
            }
            if (isExtraneousEntity) {
                return true;
            }
        }
        return false;
    }






}
