package pacman.monsters;

import ch.aplu.jgamegrid.Location;
import pacman.GameController;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class Orion extends Monster {

    private final List<Location> goldLocations;

    private int currentTargetIndex = 0;

    public Orion(
            GameController gameController,
            int id,
            List<String> scriptedMoves,
            List<Location> goldLocations) {

        super(
                gameController,
                MonsterType.Orion,
                id,
                scriptedMoves);

        /*
         * Important:
         *
         * Make a copy of the ORIGINAL gold locations.
         *
         * PacMan removing a gold item later must not remove
         * that location from Orion's patrol.
         */
        this.goldLocations =
                new ArrayList<>(goldLocations);
    }

    @Override
    protected Location determineNextLocation() {

        /*
         * No gold available:
         * fall back to ordinary random movement.
         */
        if (goldLocations.isEmpty()) {
            return getNextRandomLocation();
        }

        /*
         * If Orion has just reached the current target,
         * select the next one.
         */
        advanceTargetIfReached();

        Location target =
                goldLocations.get(
                        currentTargetIndex);

        Location next =
                findNextStepToward(target);

        /*
         * This should normally only happen if the target
         * is unreachable.
         */
        if (next == null) {
            return getNextRandomLocation();
        }

        /*
         * Face the direction Orion is about to travel.
         */
        setDirection(
                getLocation()
                        .get4CompassDirectionTo(next));

        return next;
    }

    private void advanceTargetIfReached() {

        Location target =
                goldLocations.get(
                        currentTargetIndex);

        if (getLocation().equals(target)) {

            currentTargetIndex =
                    (currentTargetIndex + 1)
                            % goldLocations.size();
        }
    }

    /**
     * Returns ONE step on a shortest legal path
     * toward the current gold target.
     */
    private Location findNextStepToward(
            Location target) {

        Location start = getLocation();

        if (start.equals(target)) {
            return start;
        }

        int width =
                gameController.getNumHorzCells();

        int height =
                gameController.getNumVertCells();

        boolean[][] visited =
                new boolean[height][width];

        int[][] parentX =
                new int[height][width];

        int[][] parentY =
                new int[height][width];

        /*
         * Initialise parent arrays.
         */
        for (int y = 0; y < height; y++) {

            for (int x = 0; x < width; x++) {

                parentX[y][x] = -1;
                parentY[y][x] = -1;
            }
        }

        Queue<Location> queue =
                new ArrayDeque<>();

        queue.add(
                new Location(start));

        visited[start.getY()]
                [start.getX()] = true;

        Location.CompassDirection[] directions = {
                Location.NORTH,
                Location.EAST,
                Location.SOUTH,
                Location.WEST
        };

        boolean found = false;

        /*
         * Breadth-first search.
         */
        while (!queue.isEmpty()
                && !found) {

            Location current =
                    queue.remove();

            for (Location.CompassDirection direction
                    : directions) {

                Location neighbour =
                        current
                                .getNeighbourLocation(
                                        direction);

                int nx = neighbour.getX();
                int ny = neighbour.getY();

                if (nx < 0
                        || nx >= width
                        || ny < 0
                        || ny >= height) {

                    continue;
                }

                if (visited[ny][nx]
                        || !canMove(neighbour)) {

                    continue;
                }

                visited[ny][nx] = true;

                parentX[ny][nx] =
                        current.getX();

                parentY[ny][nx] =
                        current.getY();

                if (neighbour.equals(target)) {

                    found = true;
                    break;
                }

                queue.add(neighbour);
            }
        }

        if (!found) {
            return null;
        }

        /*
         * Reconstruct only far enough to find
         * the first step from Orion's current cell.
         */
        int stepX = target.getX();
        int stepY = target.getY();

        while (!(parentX[stepY][stepX]
                == start.getX()
                && parentY[stepY][stepX]
                == start.getY())) {

            int px =
                    parentX[stepY][stepX];

            int py =
                    parentY[stepY][stepX];

            if (px < 0 || py < 0) {
                return null;
            }

            stepX = px;
            stepY = py;
        }

        return new Location(
                stepX,
                stepY);
    }
}