package pacman.maze;

import ch.aplu.jgamegrid.Location;
import pacman.item.GoldPiece;
import pacman.item.IceCube;
import pacman.item.Item;
import pacman.item.Pill;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Maze {

    private final int width;
    private final int height;
    private final Cell[][] cells;

    /*
     * Orion must patrol the ORIGINAL gold locations even after PacMan
     * collects the gold, so this snapshot is created once with the Maze.
     */
    private final List<Location> originalGoldLocations;

    public Maze(Cell[][] cells) {
        if (cells == null || cells.length == 0 || cells[0].length == 0) {
            throw new IllegalArgumentException("Maze cells cannot be empty.");
        }

        this.height = cells.length;
        this.width = cells[0].length;
        this.cells = cells;
        this.originalGoldLocations = findInitialGoldLocations();
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean isInside(Location location) {
        if (location == null) {
            return false;
        }

        return location.x >= 0
                && location.x < width
                && location.y >= 0
                && location.y < height;
    }

    public Cell getCell(Location location) {
        if (!isInside(location)) {
            return null;
        }
        return cells[location.y][location.x];
    }

    public boolean isWall(Location location) {
        if (!isInside(location)) {
            return true;
        }
        return getCell(location).isWall();
    }

    /** Returns the actual Item stored by the Cell, or null for no item. */
    public Item getItemAt(Location location) {
        Cell cell = getCell(location);
        return cell == null ? null : cell.getItem();
    }

    public boolean hasPill(Location location) {
        return getItemAt(location) instanceof Pill;
    }

    public boolean hasGold(Location location) {
        return getItemAt(location) instanceof GoldPiece;
    }

    public boolean hasIce(Location location) {
        return getItemAt(location) instanceof IceCube;
    }

    public void removeItem(Location location) {
        Cell cell = getCell(location);
        if (cell != null) {
            cell.removeItem();
        }
    }

    public List<Location> getPillAndItemLocations() {
        List<Location> locations = new ArrayList<>();

        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                Cell cell = cells[row][column];
                if (!cell.isWall() && cell.hasItem()) {
                    locations.add(new Location(column, row));
                }
            }
        }
        return locations;
    }

    public List<Location> getOriginalGoldLocations() {
        return Collections.unmodifiableList(originalGoldLocations);
    }

    private List<Location> findInitialGoldLocations() {
        List<Location> result = new ArrayList<>();

        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                if (cells[row][column].getItem() instanceof GoldPiece) {
                    result.add(new Location(column, row));
                }
            }
        }
        return result;
    }
}
