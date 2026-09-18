package pacman.monsters;

public enum MonsterType {
    Troll("m_troll.gif"),
    Orion("m_orion.gif"),
    Wizard("m_wizard.gif");

    private final String imageName;

    MonsterType(String imageName) {
        this.imageName = imageName;
    }

    public String getImageName() {
        return imageName;
    }
}