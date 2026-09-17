package pacman.monsters;

import ch.aplu.jgamegrid.Location;
import pacman.GameController;

import java.util.List;

public class Wizard extends Monster {

    private boolean moveOnFrozenTick = true;

    public Wizard(
            GameController gameController,
            int id,
            List<String> scriptedMoves) {

        super(
                gameController,
                MonsterType.Wizard,
                id,
                scriptedMoves);
    }

    @Override
    protected Location determineNextLocation() {
        return getNextRandomLocation();
    }

    /**
     * Wizard's special wall-phasing behaviour.
     *
     * blockedLocation is the wall directly in front.
     *
     * If the cell immediately after the wall is legal,
     * Wizard moves directly there.
     */
    @Override
    protected Location tryWallPhase(
            Location blockedLocation) {

        if (blockedLocation == null) {
            return null;
        }

        Location beyondWall =
                blockedLocation
                        .getNeighbourLocation(
                                getDirection());

        if (canMove(beyondWall)) {
            return beyondWall;
        }

        return null;
    }

    /**
     * Furious Wizard movement.
     *
     * A furious monster may move up to two cells in its chosen direction.
     * Unlike other monsters, Wizard keeps its ability to pass through a
     * one-cell-thick wall. If the first cell is a wall and the cell beyond
     * it is free, the Wizard moves directly to the cell beyond the wall.
     */
    @Override
    protected void moveTwoCellsIfPossible() {
        Location start = getLocation();
        Location first = getNextMoveLocation();
        Location destination;

        if (canMove(first)) {
            destination = first;

            Location second =
                    first.getNeighbourLocation(getDirection());

            if (canMove(second)) {
                destination = second;
            }
        } else {
            destination = tryWallPhase(first);
        }

        if (destination == null
                || destination.equals(start)) {
            return;
        }

        setLocation(destination);
        addVisitedList(destination);
    }

    /**
     * Every new Freeze starts with Wizard allowed
     * to move on the first frozen tick.
     */
    @Override
    protected void onFreezeStarted() {
        moveOnFrozenTick = true;
    }

    /**
     * Wizard moves on alternating frozen ticks.
     *
     * tick 1 -> move
     * tick 2 -> stop
     * tick 3 -> move
     */
    @Override
    protected void onFrozenTick() {

        if (moveOnFrozenTick) {
            moveOneStepUsingBehaviour();
        }

        moveOnFrozenTick =
                !moveOnFrozenTick;
    }
}