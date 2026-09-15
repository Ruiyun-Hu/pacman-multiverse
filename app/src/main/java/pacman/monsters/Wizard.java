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