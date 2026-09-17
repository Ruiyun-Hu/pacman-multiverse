package pacman.maze;

import ch.aplu.jgamegrid.Location;
import pacman.monsters.MonsterType;

public class MonsterSpawn {

    private final MonsterType type;
    private final Location location;
    private final int id;

    public MonsterSpawn(MonsterType type, Location location, int id) {
        this.type = type;
        this.location = location;
        this.id = id;
    }

    public MonsterType getType() {
        return type;
    }

    public Location getLocation() {
        return location;
    }

    public int getId() {
        return id;
    }
}