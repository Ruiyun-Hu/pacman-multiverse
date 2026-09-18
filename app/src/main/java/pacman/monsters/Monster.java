package pacman.monsters;

import ch.aplu.jgamegrid.Actor;
import ch.aplu.jgamegrid.Location;
import pacman.GameController;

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

  protected Monster(GameController gameController, MonsterType type, int id, List<String> scriptedMoves) {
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


  public void angerMonster() {
    if (state == MonsterState.FROZEN) {
      return;
    }
    state = MonsterState.FURIOUS;
    stateTicksRemaining = FURIOUS_TICKS;
  }

  /**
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
   * Troll, Orion and Wizard decide their own ordinary movement.
   */
  protected abstract Location determineNextLocation();

  /**
   * Default monsters cannot move through walls.
   * Wizard overrides this.
   */
  protected Location tryWallPhase(Location blockedLocation) {
    return null;
  }

  /**
   * Hook called whenever a new freeze starts.
   * Wizard uses it to reset its frozen-movement toggle.
   */
  protected void onFreezeStarted() {}

  /**
   * Called once during every frozen tick.
   * Troll and Orion stay still.
   * Wizard overrides this behaviour.
   */
  protected void onFrozenTick() {}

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
      determineNextLocation();
      moveTwoCellsIfPossible();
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
          logCurrentLocation();
        } else {
          Location next = getNextMoveLocation();
          if (canMove(next)) {
            moveToIfChanged(next);
          } else {
            Location phasedLocation = tryWallPhase(next);
            moveToIfChanged(phasedLocation);
          }
        }
        break;
      default:
        break;
    }
  }

  /**
   * Default Furious movement for monsters that cannot pass through walls.
   * Wizard overrides this to preserve its wall-phasing ability.
   */
  protected void moveTwoCellsIfPossible() {
    Location start = getLocation();
    Location first = getNextMoveLocation();
    if (!canMove(first)) {
      return;
    }
    Location destination = first;
    Location second = first.getNeighbourLocation(getDirection());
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
    gameController.getGameCallback().monsterLocationChanged(gameController.getCurrentTick(), this);
  }

  /**
   * Returns the next scripted instruction.
   */
  private String consumeScriptedMove() {
    if (scriptedMoveIndex >= scriptedMoves.size()) {
      return null;
    }
    return scriptedMoves.get(scriptedMoveIndex++);
  }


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
    if (getDirection() > 150 && getDirection() < 210) {
      setHorzMirror(false);
    } else {
      setHorzMirror(true);
    }
  }

  /**
   * Shared random movement algorithm.
   */
  protected Location getNextRandomLocation() {
    double oldDirection = getDirection();
    int sign = randomiser.nextDouble() < 0.5 ? 1 : -1;

    setDirection(oldDirection);
    turn(sign * 90);
    Location next = resolveNormalDestination(getNextMoveLocation());
    if (next != null) {
      return next;
    }

    setDirection(oldDirection);
    next = resolveNormalDestination(getNextMoveLocation());
    if (next != null) {
      return next;
    }

    setDirection(oldDirection);
    turn(-sign * 90);
    next = resolveNormalDestination(getNextMoveLocation());
    if (next != null) {
      return next;
    }

    setDirection(oldDirection);
    turn(180);
    next = resolveNormalDestination(getNextMoveLocation());
    if (next != null) {
      return next;
    }

    setDirection(oldDirection);

    return getLocation();
  }

  private Location resolveNormalDestination(Location candidate) {
    if (canMove(candidate)) {
      return candidate;
    }
    return tryWallPhase(candidate);
  }

  protected void addVisitedList(Location location) {
    visitedList.add(location);
    if (visitedList.size() > listLength) {
      visitedList.remove(0);
    }
  }

  /**
   * General collision/movement check shared by all monsters.
   */
  protected boolean canMove(Location location) {
    return location != null
            && !gameController.getMaze().isWall(location);
  }
}