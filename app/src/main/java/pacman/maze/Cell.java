package pacman.maze;

import pacman.item.Item;

public class Cell {
    private final int row;
    private final int column;
    private final boolean wall;
    private Item item;

    public Cell(int row, int column, boolean wall, Item item) {
        this.row = row;
        this.column = column;
        this.wall = wall;
        this.item = item;
    }

    public boolean isWall() {
        return wall;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public void removeItem() {
        this.item = null;
    }

    public boolean hasItem() {
        return item != null;
    }
}