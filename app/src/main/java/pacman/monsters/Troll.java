package pacman.monsters;

import ch.aplu.jgamegrid.Location;
import pacman.GameController;

import java.util.List;

public class Troll extends Monster {

    public Troll(
            GameController gameController,
            int id,
            List<String> scriptedMoves) {

        super(
                gameController,
                MonsterType.Troll,
                id,
                scriptedMoves);
    }

    @Override
    protected Location determineNextLocation() {
        return getNextRandomLocation();
    }
}