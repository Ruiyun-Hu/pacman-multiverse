package pacman.maze;

import ch.aplu.jgamegrid.Location;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MazeData {

    private final Maze maze;
    private final Location pacManStart;
    private final List<MonsterSpawn> monsterSpawns;

    public MazeData(
            Maze maze,
            Location pacManStart,
            List<MonsterSpawn> monsterSpawns) {

        this.maze = maze;
        this.pacManStart = pacManStart;

        this.monsterSpawns =
                new ArrayList<>(monsterSpawns);
    }

    public Maze getMaze() {
        return maze;
    }

    public Location getPacManStart() {
        return pacManStart;
    }

    public List<MonsterSpawn> getMonsterSpawns() {
        return Collections.unmodifiableList(monsterSpawns);
    }
}