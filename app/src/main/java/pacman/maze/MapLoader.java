package pacman.maze;

import java.util.Properties;

public interface MapLoader {

    MazeData load(Properties properties);
}