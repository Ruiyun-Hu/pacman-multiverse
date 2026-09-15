package pacman.monsters;

public enum MonsterType {
    Troll("m_troll.gif"),
    Orion("ghost_0.gif"),
    Wizard("ghost_1.gif");

    private final String imageName;

    MonsterType(String imageName) {
        this.imageName = imageName;
    }

    public String getImageName() {
        return imageName;
    }
}