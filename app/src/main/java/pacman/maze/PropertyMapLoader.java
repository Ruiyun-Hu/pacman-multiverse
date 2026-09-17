package pacman.maze;

import ch.aplu.jgamegrid.Location;
import pacman.item.GoldPiece;
import pacman.item.IceCube;
import pacman.item.Item;
import pacman.item.Pill;
import pacman.monsters.MonsterType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public class PropertyMapLoader implements MapLoader {

    private static final int MIN_WIDTH = 10;
    private static final int MAX_WIDTH = 50;

    private static final int MIN_HEIGHT = 10;
    private static final int MAX_HEIGHT = 50;

    @Override
    public MazeData load(Properties properties) {

        String layout = properties.getProperty("Map.layout");

        if (layout == null || layout.isEmpty()) {
            throw new IllegalArgumentException(
                    "Map.layout is required when Feature 3 is active.");
        }

        /*
         * Java Properties already handles line continuation '\'.
         *
         * Therefore the final value normally looks like:
         *
         * xxxxx;xxxxx;xxxxx
         */
        String[] rows = layout.split(";", -1);

        validateRectangular(rows);

        int height = rows.length;
        int width = rows[0].length();

        validateDimensions(width, height);

        Cell[][] cells = new Cell[height][width];

        Location pacManStart = null;

        List<MonsterSpawn> monsterSpawns =
                new ArrayList<>();

        /*
         * IDs must be independent for each monster type:
         *
         * Troll.0
         * Troll.1
         * Wizard.0
         * Orion.0
         */
        Map<MonsterType, Integer> nextIds =
                new EnumMap<>(MonsterType.class);

        for (MonsterType type : MonsterType.values()) {
            nextIds.put(type, 0);
        }

        /*
         * ROW-MAJOR SCAN:
         *
         * row 0:
         *   column 0 -> column width-1
         *
         * then row 1...
         *
         * This makes Troll IDs follow the order expected by
         * Feature 3 test configurations.
         */
        for (int row = 0; row < height; row++) {

            String currentRow = rows[row];

            for (int column = 0; column < width; column++) {

                char symbol = currentRow.charAt(column);

                Location location =
                        new Location(column, row);

                switch (symbol) {

                    case 'x':
                        cells[row][column] =
                                createWallCell(row, column);
                        break;

                    case '.':
                        cells[row][column] =
                                createItemCell(
                                        row,
                                        column,
                                        new Pill());
                        break;

                    case 'g':
                        cells[row][column] =
                                createItemCell(
                                        row,
                                        column,
                                        new GoldPiece());
                        break;

                    case 'i':
                        cells[row][column] =
                                createItemCell(
                                        row,
                                        column,
                                        new IceCube());
                        break;

                    case ' ':
                        cells[row][column] =
                                createEmptyCell(row, column);
                        break;

                    case 'P':

                        cells[row][column] =
                                createEmptyCell(row, column);

                        if (pacManStart != null) {
                            throw new IllegalArgumentException(
                                    "Map.layout contains more than one PacMan.");
                        }

                        pacManStart = location;
                        break;

                    case 'T':

                        cells[row][column] =
                                createEmptyCell(row, column);

                        addMonsterSpawn(
                                monsterSpawns,
                                nextIds,
                                MonsterType.Troll,
                                location);

                        break;

                    case 'O':

                        cells[row][column] =
                                createEmptyCell(row, column);

                        addMonsterSpawn(
                                monsterSpawns,
                                nextIds,
                                MonsterType.Orion,
                                location);

                        break;

                    case 'W':

                        cells[row][column] =
                                createEmptyCell(row, column);

                        addMonsterSpawn(
                                monsterSpawns,
                                nextIds,
                                MonsterType.Wizard,
                                location);

                        break;

                    default:
                        throw new IllegalArgumentException(
                                "Unsupported Map.layout symbol '"
                                        + symbol
                                        + "' at row "
                                        + row
                                        + ", column "
                                        + column);
                }
            }
        }

        if (pacManStart == null) {
            throw new IllegalArgumentException(
                    "Map.layout must contain PacMan 'P'.");
        }

        Maze maze = new Maze(cells);

        return new MazeData(
                maze,
                pacManStart,
                monsterSpawns);
    }

    private Cell createWallCell(int row, int column) {
        return new Cell(
                row,
                column,
                true,
                null);
    }

    private Cell createEmptyCell(int row, int column) {
        return new Cell(
                row,
                column,
                false,
                null);
    }

    private Cell createItemCell(
            int row,
            int column,
            Item item) {

        return new Cell(
                row,
                column,
                false,
                item);
    }

    private void addMonsterSpawn(
            List<MonsterSpawn> monsterSpawns,
            Map<MonsterType, Integer> nextIds,
            MonsterType type,
            Location location) {

        int id = nextIds.get(type);

        monsterSpawns.add(
                new MonsterSpawn(
                        type,
                        location,
                        id));

        nextIds.put(type, id + 1);
    }

    /*
     * This belongs HERE rather than Maze/GameController because
     * rectangular validation is a responsibility of parsing the
     * external Map.layout representation.
     */
    private void validateRectangular(String[] rows) {

        if (rows.length == 0) {
            throw new IllegalArgumentException(
                    "Map.layout cannot be empty.");
        }

        int expectedWidth = rows[0].length();

        if (expectedWidth == 0) {
            throw new IllegalArgumentException(
                    "Map.layout rows cannot be empty.");
        }

        for (int row = 0; row < rows.length; row++) {

            if (rows[row].length() != expectedWidth) {
                throw new IllegalArgumentException(
                        "Map.layout must be rectangular. "
                                + "Row "
                                + row
                                + " has width "
                                + rows[row].length()
                                + ", expected "
                                + expectedWidth
                                + ".");
            }
        }
    }

    private void validateDimensions(
            int width,
            int height) {

        if (width < MIN_WIDTH
                || width > MAX_WIDTH
                || height < MIN_HEIGHT
                || height > MAX_HEIGHT) {

            throw new IllegalArgumentException(
                    "Map dimensions must be between "
                            + MIN_WIDTH
                            + "x"
                            + MIN_HEIGHT
                            + " and "
                            + MAX_WIDTH
                            + "x"
                            + MAX_HEIGHT
                            + ". Current size: "
                            + width
                            + "x"
                            + height);
        }
    }
}