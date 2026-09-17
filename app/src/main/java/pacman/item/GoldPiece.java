package pacman.item;

import ch.aplu.jgamegrid.Location;
import pacman.GameController;

public class GoldPiece extends Item {

    public GoldPiece() {
        super("sprites/gold.png");
    }

    @Override
    public int getScoreValue() {
        return 5;
    }

    @Override
    public boolean countsTowardsGoal() {
        return true;
    }

    @Override
    public String getLogName() {
        return "gold";
    }

    @Override
    protected void applyEffect(GameController gameController, Location location) {
        gameController.applyGoldEffect(location);
    }
}