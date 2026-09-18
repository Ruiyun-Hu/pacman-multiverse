package pacman.monsters;

import ch.aplu.jgamegrid.Location;
import pacman.GameController;

import java.util.List;

public class Wizard extends Monster {

    private boolean moveOnFrozenTick = true;

    public Wizard(GameController gameController, int id, List<String> scriptedMoves) {
        super(gameController, MonsterType.Wizard, id, scriptedMoves);
    }

    @Override
    protected Location determineNextLocation() {
        return getNextRandomLocation();
    }

    /**
     * Wizard's special wall-phasing behaviour.
     */
    @Override
    protected Location tryWallPhase(Location blockedLocation) {
        if (blockedLocation == null) {
            return null;
        }
        Location beyondWall = blockedLocation.getNeighbourLocation(getDirection());
        if (canMove(beyondWall)) {
            return beyondWall;
        }
        return null;
    }

    /**
     * Furious Wizard movement.
     */
    @Override
    protected void moveTwoCellsIfPossible() {
        Location start = getLocation();
        Location first = getNextMoveLocation();
        Location destination;

        if (canMove(first)) {
            destination = first;
            Location second = first.getNeighbourLocation(getDirection());
            if (canMove(second)) {
                destination = second;
            }
        } else {
            destination = tryWallPhase(first);
        }

        if (destination == null || destination.equals(start)) {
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
     */
    @Override
    protected void onFrozenTick() {
        if (moveOnFrozenTick) {
            moveOneStepUsingBehaviour();
        }
        moveOnFrozenTick = !moveOnFrozenTick;
    }
}