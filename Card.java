import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Point;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class Card {
    public int x;
    public int y;
    public Color fillColor = Color.WHITE;
    public Color strokeColor = Color.BLACK;
    public BasicStroke strokeStyle = new BasicStroke(1);
    public Font cardFont = new Font("Card font", Font.BOLD, 20);
    public Font symbolFont = new Font("Symbol font", 1, 30);
    public int id;
    public int value;
    RenderingHints rh = new RenderingHints(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    String displayName;
    String symbolString;
    boolean inDeck;
    boolean flipped;
    public int suit;
    boolean selected;
    boolean counted = false;
    int width = 60;
    int height = 120;

    public Card(int id, int suit, int ace, boolean deck) {
        this.id = id;
        this.inDeck = deck;
        this.flipped = deck;
        setSuit(suit);
        this.value = 10;
        // Set value based on id, the ace value is 14 by default but can be changed
        // ex. if you selected a faceless deck, the ace id would be 11
        if (id == ace) {
            this.displayName = "A";
            this.value = 11;
        } else if (id == 13) {
            this.displayName = "K";
        } else if (id == 12) {
            this.displayName = "Q";
        } else if (id == 11) {
            this.displayName = "J";
        } else {
            this.value = id;
            this.displayName = String.valueOf(id);
        }
    }

    public void setCoords(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void setSuit(int suit) {
        this.suit = suit;
        switch (suit) {
            // 1 = Spades, 2 = Hearts, 3 = Clubs, 4 = Diamonds
            // Suits are stored as numbers so they can be sorted
            case 1:
                this.symbolString = "♠";
                this.strokeColor = Color.BLACK;
                break;
            case 2:
                this.symbolString = "♥";
                this.strokeColor = Color.RED;
                break;
            case 3:
                this.symbolString = "♣";
                this.strokeColor = Color.BLUE;
                break;
            default:
                this.symbolString = "♦";
                this.strokeColor = Color.ORANGE;
                break;
        }
    }

    public void drawCard(Graphics2D g2D) {
        g2D.setRenderingHints(new RenderingHints(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON));
        g2D.setStroke(this.strokeStyle);
        g2D.setColor(new Color(0f, 0f, 0f, 0.5f));
        g2D.fillRoundRect(x + 5, y + 5, width, height, 10, 10);
        g2D.setColor(this.fillColor);
        if (flipped) {
            g2D.drawImage(java.awt.Toolkit.getDefaultToolkit().getImage("cardBack.png"), x, y, 30, 60, null);
            g2D.drawRoundRect(x, y, width, height, 10, 10);
        } else {
            g2D.fillRoundRect(x, y, width, height, 10, 10);
            g2D.setColor(Color.BLACK);
            g2D.setFont(cardFont);
            g2D.drawString(displayName, x + 6, y + 24);
            g2D.setColor(this.strokeColor);
            g2D.setFont(symbolFont);
            g2D.drawString(symbolString, x + 15, y + 70);
        }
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
