package pacman.monsters;

public enum MonsterType {
    Troll;

    public String getImageName() {
        switch (this) {
            case Troll: return "m_troll.gif";
            default: {
                assert false;
            }
        }
        return null;
    }
}
