package pacman.monsters;

import ch.aplu.jgamegrid.Actor;
import ch.aplu.jgamegrid.Location;
import pacman.GameController;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public abstract class Monster extends Actor {

  private static final int FURIOUS_TICKS = 5;
  private static final int FROZEN_TICKS = 3;

  protected final GameController gameController;

  protected final ArrayList<Location> visitedList = new ArrayList<>();
  protected final int listLength = 10;

  protected final Random randomiser = new Random();

  private final MonsterType type;
  private final int id;

  private boolean stopMoving = false;
  private int idleTicksRemaining = 0;

  private List<String> scriptedMoves = Collections.emptyList();
  private int scriptedMoveIndex = 0;

  private MonsterState state = MonsterState.NORMAL;
  private int stateTicksRemaining = 0;

  protected Monster(
          GameController gameController,
          MonsterType type,
          int id,
          List<String> scriptedMoves) {

    super("sprites/" + type.getImageName());

    this.gameController = gameController;
    this.type = type;
    this.id = id;

    setScriptedMoves(scriptedMoves);
  }

  public int getId() {
    return id;
  }

  public MonsterType getType() {
    return type;
  }

  public MonsterState getState() {
    return state;
  }

  public void setSeed(int seed) {
    randomiser.setSeed(seed);
  }

  public void setStopMoving(boolean stopMoving) {
    this.stopMoving = stopMoving;
  }

  public void stopMoving(int ticks) {
    idleTicksRemaining = Math.max(0, ticks);
  }

  public void setScriptedMoves(List<String> scriptedMoves) {
    if (scriptedMoves == null) {
      this.scriptedMoves = Collections.emptyList();
    } else {
      this.scriptedMoves = new ArrayList<>(scriptedMoves);
    }

    this.scriptedMoveIndex = 0;
  }

  /**
   * Gold effect.
   *
   * Frozen monsters must not become furious.
   */
  public void angerMonster() {
    if (state == MonsterState.FROZEN) {
      return;
    }

    state = MonsterState.FURIOUS;
    stateTicksRemaining = FURIOUS_TICKS;
  }

  /**
   * Ice effect.
   *
   * Freeze overrides the current state, including Furious.
   */
  public void freezeMonster() {
    state = MonsterState.FROZEN;
    stateTicksRemaining = FROZEN_TICKS;

    onFreezeStarted();
  }

  @Override
  public void act() {
    if (stopMoving) {
      return;
    }

    if (idleTicksRemaining > 0) {
      idleTicksRemaining--;
      return;
    }

    /*
     * Frozen:
     * the scripted instruction for this tick is consumed,
     * but normally not executed.
     *
     * Wizard overrides onFrozenTick().
     */
    if (state == MonsterState.FROZEN) {
      consumeScriptedMove();

      onFrozenTick();

      finishStateTick();
      updateMirror();

      return;
    }

    String scriptedMove = consumeScriptedMove();

    if (scriptedMove != null) {
      applyScriptedMove(scriptedMove);
    } else {
      moveUsingBehaviour();
    }

    finishStateTick();
    updateMirror();
  }

  /**
   * Main polymorphic extension point.
   *
   * Troll, Orion and Wizard decide their own ordinary movement here.
   */
  protected abstract Location determineNextLocation();

  /**
   * Default monsters cannot move through walls.
   *
   * Wizard overrides this.
   */
  protected Location tryWallPhase(Location blockedLocation) {
    return null;
  }

  /**
   * Hook called whenever a new freeze starts.
   *
   * Wizard uses it to reset its frozen-movement toggle.
   */
  protected void onFreezeStarted() {
    // Default: nothing.
  }

  /**
   * Called once during every frozen tick.
   *
   * Troll and Orion stay still.
   * Wizard overrides this behaviour.
   */
  protected void onFrozenTick() {
    // Default: frozen monsters do not move.
  }

  /**
   * Allows a subclass such as Wizard to reuse normal behaviour
   * without consuming another scripted instruction.
   */
  protected final void moveOneStepUsingBehaviour() {
    Location next = determineNextLocation();
    moveToIfChanged(next);
  }

  private void moveUsingBehaviour() {

    if (state == MonsterState.FURIOUS) {

      /*
       * Let the subclass choose a direction first.
       *
       * We then move 0/1/2 ordinary cells in that direction.
       */
      determineNextLocation();

      moveTwoCellsIfPossible();

      /*
       * A furious monster records the attempted movement even when
       * a wall causes a zero-cell move.
       */
      logCurrentLocation();

    } else {

      Location next = determineNextLocation();
      moveToIfChanged(next);
    }
  }

  private void applyScriptedMove(String currentMove) {

    switch (currentMove.trim()) {

      case "R":
        turn(90);
        break;

      case "L":
        turn(-90);
        break;

      case "M":

        if (state == MonsterState.FURIOUS) {

          moveTwoCellsIfPossible();

          /*
           * Log even if the monster was blocked and remained
           * in the same cell.
           */
          logCurrentLocation();

        } else {

          Location next = getNextMoveLocation();

          if (canMove(next)) {

            moveToIfChanged(next);

          } else {

            /*
             * Troll / Orion -> null
             * Wizard -> potentially the cell after the wall
             */
            Location phasedLocation =
                    tryWallPhase(next);

            moveToIfChanged(phasedLocation);
          }
        }

        break;

      default:
        /*
         * "S", or any unknown instruction:
         * remain still for this tick.
         */
        break;
    }
  }

  /**
   * Furious movement:
   *
   * 2 cells if both are free
   * 1 cell if only the first is free
   * 0 cells if the first is blocked
   */
  private void moveTwoCellsIfPossible() {

    Location start = getLocation();

    Location first = getNextMoveLocation();

    if (!canMove(first)) {
      return;
    }

    Location destination = first;

    Location second =
            first.getNeighbourLocation(getDirection());

    if (canMove(second)) {
      destination = second;
    }

    if (!destination.equals(start)) {
      setLocation(destination);
      addVisitedList(destination);
    }
  }

  private void moveToIfChanged(Location next) {

    if (next == null) {
      return;
    }

    if (next.equals(getLocation())) {
      return;
    }

    setLocation(next);

    addVisitedList(next);

    logCurrentLocation();
  }

  protected final void logCurrentLocation() {

    gameController
            .getGameCallback()
            .monsterLocationChanged(
                    gameController.getCurrentTick(),
                    this);
  }

  /**
   * Returns the next scripted instruction.
   *
   * null means the script has finished.
   */
  private String consumeScriptedMove() {

    if (scriptedMoveIndex >= scriptedMoves.size()) {
      return null;
    }

    return scriptedMoves.get(scriptedMoveIndex++);
  }

  /**
   * Counts down Furious/Frozen state duration.
   */
  private void finishStateTick() {

    if (state == MonsterState.NORMAL) {
      return;
    }

    stateTicksRemaining--;

    if (stateTicksRemaining <= 0) {

      state = MonsterState.NORMAL;
      stateTicksRemaining = 0;
    }
  }

  private void updateMirror() {

    if (getDirection() > 150
            && getDirection() < 210) {

      setHorzMirror(false);

    } else {

      setHorzMirror(true);
    }
  }

  /**
   * Shared random movement algorithm.
   *
   * Troll uses this directly.
   * Wizard uses it with wall phasing.
   * Orion can use it as a fallback if necessary.
   */
  protected Location getNextRandomLocation() {

    double oldDirection = getDirection();

    int sign =
            randomiser.nextDouble() < 0.5
                    ? 1
                    : -1;

    /*
     * Try left/right.
     */
    setDirection(oldDirection);
    turn(sign * 90);

    Location next =
            resolveNormalDestination(
                    getNextMoveLocation());

    if (next != null) {
      return next;
    }

    /*
     * Try forward.
     */
    setDirection(oldDirection);

    next =
            resolveNormalDestination(
                    getNextMoveLocation());

    if (next != null) {
      return next;
    }

    /*
     * Try the other side.
     */
    setDirection(oldDirection);
    turn(-sign * 90);

    next =
            resolveNormalDestination(
                    getNextMoveLocation());

    if (next != null) {
      return next;
    }

    /*
     * Try backwards.
     */
    setDirection(oldDirection);
    turn(180);

    next =
            resolveNormalDestination(
                    getNextMoveLocation());

    if (next != null) {
      return next;
    }

    /*
     * Completely trapped.
     */
    setDirection(oldDirection);

    return getLocation();
  }

  private Location resolveNormalDestination(
          Location candidate) {

    if (canMove(candidate)) {
      return candidate;
    }

    return tryWallPhase(candidate);
  }

  protected void addVisitedList(
          Location location) {

    visitedList.add(location);

    if (visitedList.size() > listLength) {
      visitedList.remove(0);
    }
  }

  protected boolean isVisited(
          Location location) {

    return visitedList.contains(location);
  }

  /**
   * General collision/movement check shared by all monsters.
   */
  protected boolean canMove(Location location) {

    if (location == null
            || location.getX() < 0
            || location.getX()
            >= gameController.getNumHorzCells()
            || location.getY() < 0
            || location.getY()
            >= gameController.getNumVertCells()) {

      return false;
    }

    Color color =
            getBackground()
                    .getColor(location);

    return !color.equals(Color.gray);
  }
}