package pacman.item;

import ch.aplu.jgamegrid.Actor;
import ch.aplu.jgamegrid.Location;
import pacman.GameController;

public abstract class Item extends Actor {
    private boolean collected;
    /**
     * Used by items that do not need their own sprite,
     * for example Pill.
     */
    protected Item() {
        super();
        this.collected = false;
    }

    /**
     * Used by items that have their own sprite,
     * for example GoldPiece and IceCube.
     */
    protected Item(String spritePath) {
        super(spritePath);
        this.collected = false;
    }


    public final boolean collect(
            GameController gameController,
            Location location) {
        if (collected) {
            return false;
        }
        collected = true;
        applyEffect(gameController, location);
        return true;
    }



    public abstract int getScoreValue();

    /**
     * Whether this item counts towards the number of
     * pills/items PacMan must collect to finish the game.
     */
    public abstract boolean countsTowardsGoal();

    /**
     * Name used by GameCallback.
     */
    public abstract String getLogName();

    /**
     * Special gameplay effect.
     *
     * Pill has no special effect.
     * GoldPiece triggers Fury.
     * IceCube triggers Freeze.
     */
    protected abstract void applyEffect(
            GameController gameController,
            Location location);
}