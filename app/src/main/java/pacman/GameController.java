package pacman;

import ch.aplu.jgamegrid.Actor;
import ch.aplu.jgamegrid.Location;
import pacman.item.GoldPiece;
import pacman.item.Item;
import pacman.item.Pill;
import pacman.maze.Maze;
import pacman.maze.MazeData;
import pacman.maze.MonsterSpawn;
import pacman.monsters.Monster;
import pacman.monsters.MonsterFactory;
import pacman.monsters.MonsterType;
import pacman.utility.GameCallback;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Coordinates the main gameplay subsystems.
 * Maze is responsible for map data, Monster/MonsterFactory for monster
 * behaviour/creation, and Item for item behaviour.
 * GameController coordinates interactions between those subsystems.
 */
public class GameController {
    private final Properties properties;
    private final GameCallback gameCallback;

    private final MazeData mazeData;
    private final Maze maze;

    private final MonsterFactory monsterFactory = new MonsterFactory();

    private final List<Monster> monsters = new ArrayList<>();
    private final List<ActorLocation> monstersLocation = new ArrayList<>();

    /*
     * Gold and ice are still drawn as JGameGrid actors by Game. Keeping
     * these references allows the visual actor to be hidden when collected.
     * The authoritative item state, however, is stored in Maze/Cell.
     */
    private final List<Actor> iceCubes = new ArrayList<>();
    private final List<Actor> goldPieces = new ArrayList<>();

    /*
     * Used by PacActor's automatic navigation. This list is kept in sync
     * with Maze when an item is collected.
     */
    private final ArrayList<Location> pillAndItemLocations = new ArrayList<>();

    private final boolean feature1Active;
    private final boolean feature2Active;

    private boolean hasPacmanBeenHit = false;
    private boolean hasPacmanEatAllPills = false;

    private int currentTick = 0;
    private final int totalCollectibleCount;

    protected final PacActor pacActor;

    public GameController(MazeData mazeData, Properties properties, GameCallback gameCallback) {
        if (mazeData == null || mazeData.getMaze() == null) {
            throw new IllegalArgumentException("MazeData and Maze cannot be null.");
        }
        this.mazeData = mazeData;
        this.maze = mazeData.getMaze();
        this.properties = properties;
        this.gameCallback = gameCallback;
        this.feature1Active = Boolean.parseBoolean(
                properties.getProperty("feature1.active", "false"));
        this.feature2Active = Boolean.parseBoolean(
                properties.getProperty("feature2.active", "false"));

        this.pillAndItemLocations.addAll(maze.getPillAndItemLocations());
        this.totalCollectibleCount = countInitialCollectibles();

        pacActor = new PacActor(this);
        pacActor.setPropertyMoves(properties.getProperty("PacMan.move"));
        pacActor.setAuto(Boolean.parseBoolean(properties.getProperty("PacMan.isAuto", "false")));

        createMonsters();
        configureRandomSeed();
    }

    public PacActor getPacActor() {
        return pacActor;
    }

    public Maze getMaze() {
        return maze;
    }

    /**
     * Advanced once per simulation frame by Game.
     */
    public void incrementTick() {
        currentTick++;
    }

    public int getCurrentTick() {
        return currentTick;
    }

    public void stopMonsters() {
        for (Monster monster : monsters) {
            monster.setStopMoving(true);
        }
    }

    public boolean isPill(Location location) {
        return maze.hasPill(location);
    }

    public boolean isGold(Location location) {
        return maze.hasGold(location);
    }

    public boolean isIce(Location location) {
        return maze.hasIce(location);
    }

    public boolean isWall(Location location) {
        return maze.isWall(location);
    }

    public GameCallback getGameCallback() {
        return gameCallback;
    }

    public boolean isHasPacmanBeenHit() {
        return hasPacmanBeenHit;
    }

    public boolean hasEndGame() {
        return hasPacmanBeenHit || hasPacmanEatAllPills;
    }

    public void checkEndGame() {
        for (Monster monster : monsters) {
            if (monster.getLocation().equals(pacActor.getLocation())) {
                hasPacmanBeenHit = true;
                break;
            }
        }
        hasPacmanEatAllPills = pacActor.getNbPills() >= totalCollectibleCount;
    }

    /**
     * Feature 2: Gold triggers Fury for all monsters.
     *
     * The effect event is logged even if a particular monster is currently
     * Frozen. Monster.angerMonster() itself decides that Frozen monsters do
     * not become Furious.
     */
    public void applyGoldEffect(Location location) {
        if (!feature2Active) {
            return;
        }

        gameCallback.effectTriggered(currentTick, "Fury", "gold", location);
        for (Monster monster : monsters) {
            monster.angerMonster();
        }
    }

    /**
     * Feature 2: Ice triggers Freeze for all monsters.
     */
    public void applyIceEffect(Location location) {
        if (!feature2Active) {
            return;
        }
        gameCallback.effectTriggered(currentTick, "Freeze", "ice", location);
        for (Monster monster : monsters) {
            monster.freezeMonster();
        }
    }

    /**
     * Creates monsters from MazeData rather than parsing spawn properties in
     * the controller. This supports both the legacy property-based map and
     * Feature 3 map markers through one path.
     */
    private void createMonsters() {
        for (MonsterSpawn spawn : mazeData.getMonsterSpawns()) {
            /*
             * Feature 1 introduces Orion and Wizard. Troll remains available
             * regardless of the Feature 1 flag.
             */
            if (!feature1Active && spawn.getType() != MonsterType.Troll) {
                continue;
            }
            Monster monster = monsterFactory.createMonster(spawn.getType(), spawn.getId(), this,
                    properties, maze.getOriginalGoldLocations());
            monsters.add(monster);
            monstersLocation.add(new ActorLocation(monster, spawn.getLocation(), Location.NORTH));
        }
    }

    private void configureRandomSeed() {
        String seedProperty = properties.getProperty("seed");
        if (seedProperty == null || seedProperty.trim().isEmpty()) {
            return;
        }
        int seed = Integer.parseInt(seedProperty.trim());
        pacActor.setSeed(seed);
        for (Monster monster : monsters) {
            monster.setSeed(seed);
        }
    }

    private int countInitialCollectibles() {
        int count = 0;
        for (int y = 0; y < maze.getHeight(); y++) {
            for (int x = 0; x < maze.getWidth(); x++) {
                Item item = maze.getItemAt(new Location(x, y));
                if (item instanceof Pill
                        || item instanceof GoldPiece) {
                    count++;
                }
            }
        }
        return count;
    }

    public ArrayList<Location> getPillAndItemLocations() {
        return pillAndItemLocations;
    }

    public List<ActorLocation> getActorLocations() {
        Location pacManStart = mazeData.getPacManStart();
        if (pacManStart == null) {
            throw new IllegalArgumentException("PacMan start location is missing from the selected map configuration.");
        }
        List<ActorLocation> actorLocations = new ArrayList<>();
        actorLocations.add(new ActorLocation(pacActor, pacManStart, Location.EAST));
        actorLocations.addAll(monstersLocation);
        return actorLocations;
    }

    /**
     * Removes the authoritative item from Maze and hides any separate visual
     * actor used for gold/ice rendering.
     */
    public void removeItem(String type, Location location) {
        maze.removeItem(location);
        pillAndItemLocations.remove(location);
        if ("gold".equals(type)) {
            hideVisualActorAt(goldPieces, location);
        } else if ("ice".equals(type)) {
            hideVisualActorAt(iceCubes, location);
        }
    }

    private void hideVisualActorAt(List<Actor> actors, Location location) {
        for (Actor actor : actors) {
            if (actor.getLocation() != null && actor.getLocation().equals(location)) {
                actor.hide();
            }
        }
    }

    public void putGold(Actor gold) {
        goldPieces.add(gold);
    }

    public void putIce(Actor ice) {
        iceCubes.add(ice);
    }

    public int getNumHorzCells() {
        return maze.getWidth();
    }

    public int getNumVertCells() {
        return maze.getHeight();
    }
}
