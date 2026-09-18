//package pacman;
//
//import ch.aplu.jgamegrid.Location;
//import java.awt.Color;
//import java.awt.Graphics2D;
//import java.awt.image.BufferedImage;
//
//public class Pill extends Item{
//    Pill(GameController gameController, Location location){
//        super(gameController, location, createPillImage());
//    }
//
//    private static BufferedImage createPillImage() {
//        BufferedImage image = new BufferedImage(20, 20, BufferedImage.TYPE_INT_ARGB);
//        Graphics2D graphics = image.createGraphics();
//        graphics.setColor(Color.WHITE);
//        graphics.fillOval(5, 5, 10, 10);
//        graphics.dispose();
//        return image;
//    }
//}
