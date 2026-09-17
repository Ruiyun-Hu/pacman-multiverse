// PacActor.java
// Used for PacMan
package pacman;

import ch.aplu.jgamegrid.Actor;
import ch.aplu.jgamegrid.Location;
import pacman.item.Item;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class PacActor extends Actor {
  private static final int nbSprites = 4;
  private int idSprite = 0;
  private int nbPills = 0;
  private int score = 0;
  private final ArrayList<Location> visitedList = new ArrayList<>();
  private List<String> propertyMoves = new ArrayList<>();
  private int propertyMoveIndex = 0;
  private final GameController gameController;
  private final int listLength = 10;
  private final Random randomiser = new Random();
  private final PacmanController pacmanController = new PacmanController(this);

  private boolean isAuto = false;

  public PacActor(GameController gameController) {
    super(true, "sprites/pacpix.gif", nbSprites);  // Rotatable
    this.gameController = gameController;
  }

  public void setAuto(boolean auto) {
    isAuto = auto;
  }

  public PacmanController getPacmanController() {
    return pacmanController;
  }

  public void setSeed(int seed) {
    randomiser.setSeed(seed);
  }

  public void setPropertyMoves(String propertyMoveString) {
    if (propertyMoveString != null && !propertyMoveString.trim().isEmpty()) {
      this.propertyMoves = Arrays.asList(propertyMoveString.split(","));
    }
  }

  public boolean isAuto() {
    return isAuto;
  }

  @Override
  public void act() {
    show(idSprite);
    idSprite++;
    if (idSprite == nbSprites) {
      idSprite = 0;
    }

    if (isAuto) {
      moveInAutoMode();
    }

    gameController.getGameCallback().pacManLocationChanged(
            gameController.getCurrentTick(),
            getLocation(),
            score,
            nbPills);
  }

  private Location closestPillLocation() {
    int currentDistance = Integer.MAX_VALUE;
    Location currentLocation = null;

    for (Location location : gameController.getPillAndItemLocations()) {
      int distanceToPill = location.getDistanceTo(getLocation());

      if (distanceToPill < currentDistance) {
        currentLocation = location;
        currentDistance = distanceToPill;
      }
    }

    return currentLocation;
  }

  private void followPropertyMoves() {
    String currentMove = propertyMoves.get(propertyMoveIndex).trim();

    switch (currentMove) {
      case "R":
        turn(90);
        break;

      case "L":
        turn(-90);
        break;

      case "M":
        Location next = getNextMoveLocation();

        if (canMove(next)) {
          setLocation(next);
          eatPill(next);
        }
        break;

      default:
        // "S" (and unknown instructions) deliberately means stay still.
        break;
    }

    propertyMoveIndex++;
  }

  private void moveInAutoMode() {
    if (propertyMoves.size() > propertyMoveIndex) {
      followPropertyMoves();
      return;
    }

    Location closestPill = closestPillLocation();

    // No item remains. The game loop will finish the run shortly.
    if (closestPill == null) {
      return;
    }

    double oldDirection = getDirection();

    Location.CompassDirection compassDir =
            getLocation().get4CompassDirectionTo(closestPill);
    Location next = getLocation().getNeighbourLocation(compassDir);
    setDirection(compassDir);

    if (!isVisited(next) && canMove(next)) {
      setLocation(next);
    } else {
      int sign = randomiser.nextDouble() < 0.5 ? 1 : -1;

      setDirection(oldDirection);
      turn(sign * 90);  // Try left/right
      next = getNextMoveLocation();

      if (canMove(next)) {
        setLocation(next);
      } else {
        setDirection(oldDirection);
        next = getNextMoveLocation();

        if (canMove(next)) { // Try forward
          setLocation(next);
        } else {
          setDirection(oldDirection);
          turn(-sign * 90);  // Try the other side
          next = getNextMoveLocation();

          if (canMove(next)) {
            setLocation(next);
          } else {
            setDirection(oldDirection);
            turn(180);  // Try backward
            next = getNextMoveLocation();

            if (canMove(next)) {
              setLocation(next);
            } else {
              next = getLocation();
            }
          }
        }
      }
    }

    eatPill(next);
    addVisitedList(next);
  }

  private void addVisitedList(Location location) {
    if (location == null) {
      return;
    }

    visitedList.add(location);

    if (visitedList.size() > listLength) {
      visitedList.remove(0);
    }
  }

  private boolean isVisited(Location location) {
    return visitedList.contains(location);
  }

  /**
   * Movement rules now come from Maze instead of background pixel colours.
   */
  public boolean canMove(Location location) {
    return location != null && !gameController.getMaze().isWall(location);
  }

  public int getNbPills() {
    return nbPills;
  }

  public int getScore() {
    return score;
  }

  /**
   * Collects whatever item the Maze says is at the supplied location.
   * The method name is retained for compatibility with the original code.
   */
  public void eatPill(Location location) {
    Item item = gameController.getMaze().getItemAt(location);

    if (item == null) {
      return;
    }

    /*
     * Preserve the original event ordering: log the pickup first, then
     * apply the item's special effect (which may add an [Effect] log line).
     */
    gameController.getGameCallback().pacManEatPillsAndItems(
            gameController.getCurrentTick(),
            location,
            item.getLogName());

    if (!item.collect(gameController, location)) {
      return;
    }

    score += item.getScoreValue();

    if (item.countsTowardsGoal()) {
      nbPills++;
    }

    // Clear the pill/gold/ice circle from the background.
    getBackground().fillCell(location, Color.lightGray);

    gameController.removeItem(item.getLogName(), location);
  }
}
