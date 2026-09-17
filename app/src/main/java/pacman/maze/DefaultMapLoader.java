package pacman.maze;

import ch.aplu.jgamegrid.Location;
import pacman.item.GoldPiece;
import pacman.item.IceCube;
import pacman.item.Pill;
import pacman.monsters.MonsterType;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class DefaultMapLoader implements MapLoader {
    private static final String[] DEFAULT_MAZE = {
            "xxxxxxxxxxxxxxxxxxxx", // 0
            "x   .x        x    x", // 1
            "x xx.x xxxxxx x xx x", // 2
            "x x .            x x", // 3
            "x x xx xx  xx xx x x", // 4
            "x   i  x    x      x", // 5
            "x x xx xxxxxx xx x x", // 6
            "x x g            x x", // 7
            "x xx.x xxxxxx x xx x", // 8
            "x   .x        x    x", // 9
            "xxxxxxxxxxxxxxxxxxxx"  // 10
    };

    @Override
    public MazeData load(Properties properties) {
        Cell[][] cells = parseDefaultMaze();
        String goldProperty =
                properties.getProperty("Gold.location", "").trim();
        if (!goldProperty.isEmpty()) {
            removeAllGold(cells);
            for (Location goldLocation :
                    parseLocationList(goldProperty)) {
                validateLocation(goldLocation, cells);
                Cell cell =
                        cells[goldLocation.y][goldLocation.x];
                if (cell.isWall()) {
                    throw new IllegalArgumentException(
                            "Gold cannot be placed inside a wall: "
                                    + goldLocation);
                }
                cell.setItem(new GoldPiece());
            }
        }

        String pillProperty = properties.getProperty("Pills.location", "").trim();

        if (!pillProperty.isEmpty()) {
            removeAllPills(cells);
            for (Location pillLocation :
                    parseLocationList(pillProperty)) {
                validateLocation(pillLocation, cells);
                Cell cell =
                        cells[pillLocation.y][pillLocation.x];
                if (!cell.isWall()) {
                    cell.setItem(new Pill());
                }
            }
        }

        Location pacManStart = parseSingleLocation(properties.getProperty("PacMan.location"));

        List<MonsterSpawn> monsterSpawns = new ArrayList<>();

        addLegacyMonster(monsterSpawns, properties, "Troll.location", MonsterType.Troll);


        addLegacyMonster(monsterSpawns, properties, "Orion.location", MonsterType.Orion);

        addLegacyMonster(monsterSpawns, properties, "Wizard.location", MonsterType.Wizard);

        Maze maze = new Maze(cells);

        return new MazeData(maze, pacManStart, monsterSpawns);
    }

    private Cell[][] parseDefaultMaze() {
        int height = DEFAULT_MAZE.length;
        int width = DEFAULT_MAZE[0].length();
        Cell[][] cells =
                new Cell[height][width];
        for (int row = 0; row < height; row++) {
            if (DEFAULT_MAZE[row].length() != width) {
                throw new IllegalStateException(
                        "Default maze must be rectangular.");
            }
            for (int column = 0; column < width; column++) {
                char symbol = DEFAULT_MAZE[row].charAt(column);
                cells[row][column] = createDefaultCell(row, column, symbol);
            }
        }
        return cells;
    }

    private Cell createDefaultCell(int row, int column, char symbol) {
        switch (symbol) {
            case 'x':
                return new Cell(row, column, true, null);
            case '.':
                return new Cell(row, column, false, new Pill());
            case 'g':
                return new Cell(row, column, false, new GoldPiece());
            case 'i':
                return new Cell(row, column, false, new IceCube());
            case ' ':
                return new Cell(row, column, false, null);
            default:
                throw new IllegalStateException("Unsupported symbol in DEFAULT_MAZE: " + symbol);
        }
    }

    private void removeAllGold(Cell[][] cells) {
        for (Cell[] row : cells) {
            for (Cell cell : row) {
                if (cell.getItem() instanceof GoldPiece) {
                    cell.removeItem();
                }
            }
        }
    }

    private void removeAllPills(Cell[][] cells) {
        for (Cell[] row : cells) {
            for (Cell cell : row) {
                if (cell.getItem() instanceof Pill) {
                    cell.removeItem();
                }
            }
        }
    }

    private void addLegacyMonster(List<MonsterSpawn> spawns, Properties properties,
                                  String propertyName, MonsterType type) {
        String value = properties.getProperty(propertyName, "").trim();
        if (value.isEmpty()) {
            return;
        }
        Location location = parseSingleLocation(value);
        if (location == null || location.getX() <= 0 || location.getY() <= 0) {
            return;
        }
        spawns.add(new MonsterSpawn(type, location, 0));
    }

    private Location parseSingleLocation(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String[] parts = value.trim().split(",");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid location: " + value);
        }

        int x = Integer.parseInt(parts[0].trim());
        int y = Integer.parseInt(parts[1].trim());
        return new Location(x, y);
    }

    private List<Location> parseLocationList(String value) {
        List<Location> result = new ArrayList<>();
        if (value == null || value.trim().isEmpty()) {
            return result;
        }
        String[] locations = value.split(";");
        for (String location : locations) {
            result.add(parseSingleLocation(location));
        }
        return result;
    }

    private void validateLocation(Location location, Cell[][] cells) {
        if (location == null || location.y < 0 || location.y >= cells.length
                || location.x < 0 || location.x >= cells[0].length) {
            throw new IllegalArgumentException("Location outside maze: " + location);
        }
    }
}