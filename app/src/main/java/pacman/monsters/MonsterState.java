package pacman.monsters;

public enum MonsterState {
    NORMAL("Normal"),
    FURIOUS("Furious"),
    FROZEN("Frozen");

    private final String displayName;

    MonsterState(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}