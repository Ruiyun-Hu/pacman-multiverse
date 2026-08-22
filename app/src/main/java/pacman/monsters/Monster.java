// Monster.java
// Used for PacMan
package pacman.monsters;

import ch.aplu.jgamegrid.*;
import pacman.ActorLocation;
import pacman.GameController;

import java.awt.Color;
import java.util.*;

public class Monster extends Actor
{
  protected GameController gameController;
  protected ArrayList<Location> visitedList = new ArrayList<Location>();
  protected final int listLength = 10;
  protected boolean stopMoving = false;
  protected int seed = 0;
  protected Random randomiser = new Random();

  private int idleTicksRemaining = 0;

  private List<String> scriptedMoves = new ArrayList<>();
  private int scriptedMoveIndex = 0;

  private int id = 0;

  public Monster(GameController gameController, Properties properties)
  {
    super("sprites/" + MonsterType.Troll.getImageName());
    setId(0);
    String moveString = properties.getProperty(MonsterType.Troll.name() + ".0.move");
    if (moveString != null && !moveString.isEmpty()) {
      setScriptedMoves(Arrays.asList(moveString.split(",")));
    }

    this.gameController = gameController;
  }

  /**
   * 0-based, scoped per type (getType()) - the Nth instance of this
   * monster's type, counted in creation order. Matches the same 0-based
   * indexing the properties file itself uses for that instance's
   * scripted-move key (e.g. "Troll.0.move"). Assigned once by
   * createMonsters() at construction time. Used by GameCallback to build
   * each log line's "[Type-Id]" tag.
   */
  public void setId(int id) {
    this.id = id;
  }

  public int getId() {
    return id;
  }

  /**
   * Hold still for the given number of ticks (act() calls). Tick-counted
   * rather than wall-clock so it stays in lockstep with the
   * deterministic auto-mode test harness.
   */
  public void stopMoving(int ticks) {
    idleTicksRemaining = ticks;
  }

  public void setSeed(int seed) {
    this.seed = seed;
    randomiser.setSeed(seed);
  }

  public void setStopMoving(boolean stopMoving) {
    this.stopMoving = stopMoving;
  }

  /**
   * Scripted movement (e.g. "Troll.0.move" in a properties file): one
   * token consumed per applicable tick, same grammar as PacMan.move
   * (R/L turn, M moves one cell, anything else stands still). The
   * monster's own startup idle doesn't advance or consult this - those
   * ticks don't use any instruction at all. Once the list that tick's
   * instruction comes from is exhausted, movement reverts to the
   * monster's own implementation logic (walkApproach()).
   */
  public void setScriptedMoves(List<String> scriptedMoves) {
    this.scriptedMoves = scriptedMoves;
  }

  public void act()
  {
    if (stopMoving) {
      return;
    }

    if (idleTicksRemaining > 0) {
      idleTicksRemaining--;
      return;
    }

    String scriptedMove = consumeScriptedMove();

    if (scriptedMove != null) {
      applyScriptedMove(scriptedMove);
    } else {
      moveNormal();
    }
    updateMirror();
  }

  private void updateMirror() {
    if (getDirection() > 150 && getDirection() < 210)
      setHorzMirror(false);
    else
      setHorzMirror(true);
  }

  /**
   * Called by GameCallback.monsterLocationChanged() to build the "State:
   * %s" part of each log line. Always "Normal" here - there's no fury/
   * freeze state machine on this branch (see project's section1.1-vs- section 1.2
   * scope) - kept as a method rather than removed since GameCallback
   * (which must not be changed) calls it.
   */
  public String getState() {
    return "Normal";
  }

  public MonsterType getType() {
    return MonsterType.Troll;
  }

  private Location walkApproach() {
    return getNextRandomLocation();
  }

  private void moveNormal() {
    Location next = walkApproach();
    setLocation(next);
    gameController.getGameCallback().monsterLocationChanged(gameController.getCurrentTick(), this);
    addVisitedList(next);
  }

  /**
   * Consumes and returns the next scripted move token, if any remain.
   * Returns null once the script is exhausted.
   */
  private String consumeScriptedMove() {
    if (scriptedMoveIndex < scriptedMoves.size()) {
      String move = scriptedMoves.get(scriptedMoveIndex);
      scriptedMoveIndex++;
      return move;
    }
    return null;
  }

  private void applyScriptedMove(String currentMove) {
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
          gameController.getGameCallback().monsterLocationChanged(gameController.getCurrentTick(), this);
          addVisitedList(next);
        }
        break;
      default:
        // "S" or any other token: stand still for this tick.
        break;
    }
  }

  protected Location getNextRandomLocation() {

    double oldDirection = getDirection();
    Location next;

    // Random walk
    int sign = randomiser.nextDouble() < 0.5 ? 1 : -1;
    setDirection(oldDirection);
    turn(sign * 90);  // Try to turn left/right
    next = getNextMoveLocation();
    if (canMove(next))
    {
      return next;
    }
    else {
      setDirection(oldDirection);
      next = getNextMoveLocation();
      if (canMove(next)) // Try to move forward
      {
        return next;
      } else {
        setDirection(oldDirection);
        turn(-sign * 90);  // Try to turn right/left
        next = getNextMoveLocation();
        if (canMove(next)) {
          return next;
        } else {

          setDirection(oldDirection);
          turn(180);  // Turn backward
          next = getNextMoveLocation();
          return next;
        }
      }
    }
  }

  protected void addVisitedList(Location location)
  {
    visitedList.add(location);
    if (visitedList.size() == listLength)
      visitedList.remove(0);
  }

  protected boolean isVisited(Location location)
  {
    for (Location loc : visitedList)
      if (loc.equals(location))
        return true;
    return false;
  }

  protected boolean canMove(Location location)
  {
    Color c = getBackground().getColor(location);
    if (c.equals(Color.gray) || location.getX() >= gameController.getNumHorzCells()
          || location.getX() < 0 || location.getY() >= gameController.getNumVertCells() || location.getY() < 0)
      return false;
    else
      return true;
  }
}
