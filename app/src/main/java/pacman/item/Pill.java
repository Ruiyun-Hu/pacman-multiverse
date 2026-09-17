package pacman.item;

import ch.aplu.jgamegrid.Location;
import pacman.GameController;

public class Pill extends Item {

    public Pill() {
        super();
    }

    @Override
    public int getScoreValue() {
        return 1;
    }

    @Override
    public boolean countsTowardsGoal() {
        return true;
    }

    @Override
    public String getLogName() {
        return "pills";
    }

    @Override
    protected void applyEffect(
            GameController gameController,
            Location location) {

        // Pill has no special monster effect.
    }
}