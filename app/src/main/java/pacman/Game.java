// Game.java
// Simple PacMan implementation
package pacman;

import ch.aplu.jgamegrid.Actor;
import ch.aplu.jgamegrid.GGBackground;
import ch.aplu.jgamegrid.GameGrid;
import ch.aplu.jgamegrid.Location;
import pacman.maze.DefaultMapLoader;
import pacman.maze.MapLoader;
import pacman.maze.MazeData;
import pacman.maze.PropertyMapLoader;
import pacman.utility.GameCallback;

import java.awt.Color;
import java.util.List;
import java.util.Properties;

public class Game extends GameGrid {
  private static final int DEFAULT_SIMULATION_PERIOD_MS = 300;

  private final int nbHorzCells;
  private final int nbVertCells;
  private final GameController gameController;
  private final GameCallback gameCallback;

  /**
   * Constructor chaining lets the map be loaded before the GameGrid size is
   * fixed by super(...), which is necessary for Feature 3 variable map sizes.
   */
  public Game(GameCallback gameCallback, Properties properties) {
    this(gameCallback, properties, loadMazeData(properties));
  }

  private Game(GameCallback gameCallback, Properties properties, MazeData mazeData) {
    super(mazeData.getMaze().getWidth(), mazeData.getMaze().getHeight(), 20, false);
    this.nbHorzCells = mazeData.getMaze().getWidth();
    this.nbVertCells = mazeData.getMaze().getHeight();
    this.gameCallback = gameCallback;
    this.gameController = new GameController(mazeData, properties, gameCallback);

    setSimulationPeriod(resolveSimulationPeriod(properties));
    setTitle("[PacMan in the Multiverse]");

    GGBackground bg = getBg();
    drawGrid(bg);

    addKeyRepeatListener(gameController.getPacActor().getPacmanController());
    setKeyRepeatPeriod(150);
    setupActorLocations();
  }

  private static MazeData loadMazeData(Properties properties) {
    boolean feature3Active = Boolean.parseBoolean(properties.getProperty("feature3.active", "false"));
    MapLoader mapLoader = feature3Active ? new PropertyMapLoader() : new DefaultMapLoader();
    return mapLoader.load(properties);
  }

  /**
   * GameGrid's world-level tick counter.
   */
  @Override
  public void act() {
    super.act();
    gameController.incrementTick();
    updateTitle();
  }

  private void updateTitle() {
    setTitle("[PacMan in the Multiverse] Tick: " + gameController.getCurrentTick() + " Score: " + gameController.getPacActor().getScore());
  }

  private static int resolveSimulationPeriod(Properties properties) {
    String period = properties.getProperty("Simulation.period");
    if (period == null || period.trim().isEmpty()) {
      return DEFAULT_SIMULATION_PERIOD_MS;
    }
    return Integer.parseInt(period.trim());
  }

  /**
   * Run the game to completion (win/loss) and return the event log.
   */
  public String runApp() {
    doRun();
    show();
    do {gameController.checkEndGame();
      delay(10);
    } while (!gameController.hasEndGame());

    delay(120);

    Location loc = gameController.getPacActor().getLocation();
    gameController.stopMonsters();
    gameController.getPacActor().removeSelf();

    String title;

    if (gameController.isHasPacmanBeenHit()) {
      getBg().setPaintColor(Color.red);
      title = "GAME OVER";
      addActor(new Actor("sprites/explosion3.gif"), loc);
    } else {
      getBg().setPaintColor(Color.yellow);
      title = "YOU WIN";
    }

    setTitle(title);
    gameCallback.endOfGame(title);
    doPause();

    return gameCallback.getAllLog();
  }

  private void setupActorLocations() {
    List<ActorLocation> actorLocations = gameController.getActorLocations();
    for (ActorLocation actorLocation : actorLocations) {
      addActor(actorLocation.getActor(), actorLocation.getLocation(), actorLocation.getDirection());
    }
  }

  /**
   * Renders the current Maze model. Walls remain gray; every other cell is
   * walkable light gray, with the relevant item drawn on top.
   */
  private void drawGrid(GGBackground bg) {
    bg.clear(Color.gray);
    for (int y = 0; y < nbVertCells; y++) {
      for (int x = 0; x < nbHorzCells; x++) {
        Location location = new Location(x, y);
        if (gameController.isWall(location)) {
          continue;
        }
        bg.fillCell(location, Color.lightGray);
        if (gameController.isPill(location)) {
          putPill(bg, location);
        } else if (gameController.isGold(location)) {
          putGold(bg, location);
        } else if (gameController.isIce(location)) {
          putIce(bg, location);
        }
      }
    }
  }

  private void putPill(GGBackground bg, Location location) {
    bg.setPaintColor(Color.white);
    bg.fillCircle(toPoint(location), 5);
  }

  private void putGold(GGBackground bg, Location location) {
    Actor gold = new Actor("sprites/gold.png");
    gameController.putGold(gold);
    addActor(gold, location);
  }

  private void putIce(GGBackground bg, Location location) {
    Actor ice = new Actor("sprites/ice.png");
    gameController.putIce(ice);
    addActor(ice, location);
  }
}
