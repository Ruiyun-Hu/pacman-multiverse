package pacman.monsters;

import ch.aplu.jgamegrid.Location;
import pacman.GameController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

public class MonsterFactory {

    public Monster createMonster(
            MonsterType type,
            int id,
            GameController gameController,
            Properties properties,
            List<Location> goldLocations) {

        List<String> scriptedMoves =
                readScriptedMoves(
                        properties,
                        type,
                        id);

        switch (type) {

            case Troll:

                return new Troll(
                        gameController,
                        id,
                        scriptedMoves);

            case Orion:

                return new Orion(
                        gameController,
                        id,
                        scriptedMoves,
                        goldLocations);

            case Wizard:

                return new Wizard(
                        gameController,
                        id,
                        scriptedMoves);

            default:

                throw new IllegalArgumentException(
                        "Unsupported monster type: "
                                + type);
        }
    }

    /**
     * Reads e.g.
     *
     * Troll.0.move
     * Troll.1.move
     * Orion.0.move
     * Wizard.0.move
     */
    private List<String> readScriptedMoves(
            Properties properties,
            MonsterType type,
            int id) {

        String key =
                type.name()
                        + "."
                        + id
                        + ".move";

        String moveString =
                properties.getProperty(key);

        if (moveString == null
                || moveString.trim().isEmpty()) {

            return Collections.emptyList();
        }

        List<String> moves =
                new ArrayList<>();

        for (String token
                : Arrays.asList(
                moveString.split(","))) {

            moves.add(token.trim());
        }

        return moves;
    }
}