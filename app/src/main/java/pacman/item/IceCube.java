package pacman.item;

import ch.aplu.jgamegrid.Location;
import pacman.GameController;

public class IceCube extends Item {

    public IceCube() {
        super("sprites/ice.png");
    }

    @Override
    public int getScoreValue() {
        return 0;
    }

    @Override
    public boolean countsTowardsGoal() {
        return false;
    }

    @Override
    public String getLogName() {
        return "ice";
    }

    @Override
    protected void applyEffect(GameController gameController, Location location) {
        gameController.applyIceEffect(location);
    }
}