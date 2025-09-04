import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.RenderingHints;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Image;

import java.util.HashMap;
import java.util.Map;

import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

public class Consumable {
    public int x;
    public int y;
    Color fillColor = new Color(219, 213, 164);
    Color strokeColor = Color.BLACK;
    BasicStroke strokeStyle = new BasicStroke(1);
    public int id;
    RenderingHints rh = new RenderingHints(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    String displayName;
    String description;
    boolean flipped;
    boolean selected;
    int width = 60;
    int height = 120;
    int price = 4;
    Image image;
    Map<Integer, String> imageMap = new HashMap<>();
    Map<Integer, String> displayMap = new HashMap<>();
    {
        displayMap.put(1, "Stars Tarot");
        displayMap.put(2, "Earth Tarot");
        displayMap.put(3, "Moon Tarot");
        displayMap.put(4, "Diamond Tarot");
    }

    Map<Integer, String> descriptionMap = new HashMap<>();
    {
        descriptionMap.put(1, "Turn up to 3 selected cards to Spades");
        descriptionMap.put(2, "Turn up to 3 selected cards to Hearts");
        descriptionMap.put(3, "Turn up to 3 selected cards to Clubs");
        descriptionMap.put(4, "Turn up to 3 selected cards to Diamonds");
    }

    public Consumable(int id) {
        this.id = id;

        imageMap.put(3, "TarotClub.png");
        imageMap.put(4, "TarotDiamond.png");
        imageMap.put(2, "TarotHeart.png");
        imageMap.put(1, "TarotSpade.png");

        this.description = descriptionMap.get(id);
        this.displayName = displayMap.get(id);

        try {
            File pathToFile = new File("tarots/" + imageMap.get(id));
            image = ImageIO.read(pathToFile);
        } catch (IOException e) {
            System.out.println(e);
            try {
                image = ImageIO.read(new File("cardBack.png"));// placeholder image
            } catch (IOException ex) {
                System.out.println(ex);
            }
        }
    }

    public void setCoords(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void drawConsumable(Graphics2D g2D) {
        g2D.setRenderingHints(rh);
        g2D.setColor(new Color(0f, 0f, 0f, 0.5f));
        g2D.fillRoundRect(x + 5, y + 5, width, height, 10, 10);
        g2D.setColor(fillColor);
        g2D.fillRoundRect(x, y, width, height, 10, 10);
        g2D.drawImage(image.getScaledInstance(width, height, Image.SCALE_FAST), x, y, null);
    }

    public void useConsumable(int[] indexes, Deck cards) {
        cards.setSuit(indexes, id);
    }

    public void flip() {
        this.flipped = !this.flipped;
    }

    public void toggleSelected() {
        selected = !selected;
    }

    public boolean contains(Point point) {

        double px = point.x;
        double py = point.y;

        return px >= x && px <= x + width &&
                py >= y && py <= y + height;
    }
}