//package pacman;
//
//import ch.aplu.jgamegrid.Actor;
//import ch.aplu.jgamegrid.Location;
//import java.awt.image.BufferedImage;
//
//public abstract class Item extends Actor {
//    private boolean isCollected;
//    private GameController gameController;
//
//    public Item(GameController gameController, Location location, BufferedImage image){
//        super(image);
//        isCollected = false;
//        this.gameController = gameController;
//        this.setLocation(location);
//    }
//
//    public Item(GameController gameController, Location location, String imagePath){
//        super(imagePath);
//        isCollected = false;
//        this.gameController = gameController;
//        this.setLocation(location);
//    }
//
//    public void collect(){
//        isCollected = true;
//    }
//
//    public void applyEffect(){
//    }
//}
