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

public class Joker {
    public int x;
    public int y;
    Color fillColor = Color.WHITE;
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
    int chips = 0;
    int mult = 0;
    int price = 4;
    Image image;
    Map<Integer, Integer> multMap = new HashMap<>();
    Map<Integer, Integer> handMap = new HashMap<>();
    Map<Integer, String> imageMap = new HashMap<>();
    Map<Integer, String> displayMap = new HashMap<>();
    {
        displayMap.put(1, "Spade Joker");
        displayMap.put(2, "Heart Joker");
        displayMap.put(3, "Club Joker");
        displayMap.put(4, "Diamond Joker");
        displayMap.put(5, "Straight Joker");
        displayMap.put(6, "House Joker");
        displayMap.put(7, "Triplet Joker");
        displayMap.put(8, "Pair Joker");
        displayMap.put(9, "Small Joker");
        displayMap.put(10, "Double Pair Joker");
    }

    Map<Integer, String> descriptionMap = new HashMap<>();
    {
        descriptionMap.put(1, "+3 mult on counted Spades");
        descriptionMap.put(2, "+3 mult on counted Hearts");
        descriptionMap.put(3, "+3 mult on counted Clubs");
        descriptionMap.put(4, "+3 mult on counted Diamonds");
        descriptionMap.put(5, "+14 mult if hand contains Straight");
        descriptionMap.put(6, "+16 mult if hand contains Full House");
        descriptionMap.put(7, "+12 mult if hand contains Three of a Kind");
        descriptionMap.put(8, "+8 mult if hand contains Pair");
        descriptionMap.put(9, "+" + chips + " chips, gains +4 chips on counted 2s");
        descriptionMap.put(10, "+" + mult + " mult, gains +4 mult if played hand contains Two Pair");
    }

    Map<Integer, Integer> priceMap = new HashMap<>();
    {
        priceMap.put(9, 6);
        priceMap.put(10, 6);
    }

    public Joker(int id) {
        this.id = id;

        imageMap.put(5, "JokerStraight.png");
        imageMap.put(6, "JokerHouse.png");
        imageMap.put(7, "JokerTriplet.png");
        imageMap.put(8, "JokerPair.png");
        imageMap.put(9, "JokerSmall.png");
        imageMap.put(10, "JokerTwoPair.png");
        imageMap.put(3, "JokerClub.png");
        imageMap.put(4, "JokerDiamond.png");
        imageMap.put(2, "JokerHeart.png");
        imageMap.put(1, "JokerSpade.png");

        handMap.put(5, 3);// Straight
        handMap.put(6, 6);// Full house
        handMap.put(7, 7);// 3OAK
        handMap.put(8, 9);// Pair

        multMap.put(6, 16);
        multMap.put(7, 12);
        multMap.put(9, 8);
        multMap.put(3, 14);

        if (priceMap.containsKey(id)) {
            price = priceMap.get(id);
        }

        updateName();
        updateDesc();

        try {
            File pathToFile = new File("jokers/" + imageMap.get(id));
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

    public void updateDesc() {
        descriptionMap.put(9, "+" + chips + " chips, gains +4 chips on counted 2s");
        descriptionMap.put(10, "+" + mult + " mult, gains +4 mult if played hand contains Two Pair");

        description = descriptionMap.get(id);
    }

    public void updateName() {
        displayName = displayMap.get(id);
    }

    public void drawJoker(Graphics2D g2D) {
        g2D.setRenderingHints(rh);
        g2D.setColor(new Color(0f, 0f, 0f, 0.5f));
        g2D.fillRoundRect(x + 5, y + 5, width, height, 10, 10);
        g2D.setColor(fillColor);
        g2D.fillRoundRect(x, y, width, height, 10, 10);
        g2D.drawImage(image.getScaledInstance(width, height, Image.SCALE_FAST), x, y, null);
    }

    public int[] callJoker(Card card) {
        if (card.suit == id) {
            return new int[] { 3, 0 };
        } else if (id == 9) {
            if (card.value == 2) {
                chips += 4;
                updateDesc();
            }
            return new int[] { 0, chips };
        }
        return new int[] { 0, chips };
    }

    public int[] callJoker(int[] handTypes) {
        if (handMap.containsKey(id)) {
            int index = handMap.get(id);
            for (int i : handTypes) {
                if (index == i) {
                    return new int[] { multMap.get(index), 0 };
                }
            }
        } else if (id == 10) {
            for (int i : handTypes) {
                if (i == 7) {
                    mult += 4;
                    updateDesc();
                }
            }
        }
        return new int[] { mult, chips };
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