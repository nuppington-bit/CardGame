import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

public class CardGame {
    final int PANEL_WIDTH = 1920;
    final int PANEL_HEIGHT = 1080;
    final int FRAME_WIDTH = PANEL_WIDTH + 16;
    final int FRAME_HEIGHT = PANEL_HEIGHT + 38;

    int[] chipValues = { 100, 140, 35, 30, 120, 60, 40, 30, 20, 10, 5, 0 }; // Base chip values for each hand
    int[] multValues = { 8, 14, 4, 4, 12, 7, 4, 3, 2, 2, 1, 0 }; // Base multiplier for each hand
    String[] handNames = { "Straight Flush", "Flush House", "Flush", "Straight", "Five of a Kind",
            "Four of a Kind", "Full House", "Three of a Kind", "Two Pair", "Pair", "High Card", "" }; // Hand names

    Deck cards;
    Deck drawnCards;
    Deck discardPile = new Deck();
    Deck selected;

    int selectCount;
    int jokersSelected;
    int shopJokersSelected;
    int consumablesSelected;
    int shopConsumablesSelected;
    int[] selectedIndex;
    int base = 300;
    int round = 1;
    double scoreMult = 1.0;
    int scoreGoal = 300;
    int score = 0;
    int chips = 0;
    int mult = 0;
    int discards = 3;
    int hands = 4;
    int money = 4;

    Card[] temp;
    Card[] playedCards = new Card[5];
    Card[] exampleCards = { new Card(14, 2, 14, false), new Card(13, 2, 14, false), new Card(12, 2, 14, false),
            new Card(11, 2, 14, false), new Card(10, 2, 14, false) };

    String handString = "";
    String scoreString = "";
    String handScoreString = "";
    String handsDiscardsString = "";
    String moneyString = "";

    WinPanel winPanel = new WinPanel();
    MainMenuPanel menuPanel = new MainMenuPanel();
    JPanel infoPanel = new JPanel();

    Font labelFont = new Font("Label", Font.PLAIN, 20);

    JLabel handLabel = new JLabel(handString, SwingConstants.CENTER);
    JLabel handScoreLabel = new JLabel(handScoreString, SwingConstants.CENTER);
    JLabel scoreLabel = new JLabel(scoreString, SwingConstants.CENTER);
    JLabel handsDiscardsLabel = new JLabel(handsDiscardsString, SwingConstants.CENTER);
    JLabel moneyLabel = new JLabel(moneyString, SwingConstants.CENTER);
    JLabel titleLabel = new JLabel("Card Game", SwingConstants.CENTER);

    JLabel jokerDescLabel = new JLabel("", SwingConstants.CENTER);
    JLabel jokerNameLabel = new JLabel("", SwingConstants.CENTER);
    JButton jokerSellButton = new JButton("$");

    JLabel shopJokerDescLabel = new JLabel("", SwingConstants.CENTER);
    JLabel shopJokerNameLabel = new JLabel("", SwingConstants.CENTER);
    JButton shopJokerBuyButton = new JButton("$");

    JLabel shopConsumableDescLabel = new JLabel("", SwingConstants.CENTER);
    JLabel shopConsumableNameLabel = new JLabel("", SwingConstants.CENTER);
    JButton shopConsumableBuyButton = new JButton("$");

    JLabel consumableDescLabel = new JLabel("", SwingConstants.CENTER);
    JLabel consumableNameLabel = new JLabel("", SwingConstants.CENTER);
    JButton consumableSellButton = new JButton("$");
    JButton consumableUseButton = new JButton("Use");

    JButton continueButton = new JButton("<html><u>C</u>ontinue</html>");
    JButton discardButton = new JButton("<html><u>D</u>iscard</html>");
    JButton playButton = new JButton("<html><u>P</u>lay</html>");
    JButton suitSortButton = new JButton("<html><u>S</u></html>");
    JButton sortButton = new JButton("<html><u>V</u></html>");
    JButton startButton = new JButton("Play");

    JFrame theWindow = new JFrame("Card Game");

    int hand[][] = { { 10 }, { 0 } };
    boolean gameOver = false;
    boolean darkMode = true;
    boolean suitSort = false;
    boolean inGame = false;

    Joker[] jokers = new Joker[0];
    Joker[] shopJokers = new Joker[2];

    Consumable[] consumableCards = new Consumable[0];
    Consumable[] shopConsumables = new Consumable[2];

    class MainMenuPanel extends JPanel {
        public MainMenuPanel() {
            super();
        }

        @Override
        public void paintComponent(Graphics g) {
            super.paintComponent(g);

            for (int i = 0; i < exampleCards.length; i++) {
                exampleCards[i].setCoords(
                        ((PANEL_WIDTH / 2) - (exampleCards.length * 40)) + ((i) * 80),
                        (PANEL_HEIGHT / 2) - 30 + (Math.abs((exampleCards.length / -2) + i) * 2));
                exampleCards[i].drawCard((Graphics2D) g);
            }

            g.setColor(new Color(50, 50, 50, 255 / 2));
            g.fillRoundRect(PANEL_WIDTH / 2 - (560 / 2), 20, 560, 120, 25, 25);
            g.fillRoundRect(PANEL_WIDTH / 2 - (560 / 2), (int) (PANEL_HEIGHT * (3.0 / 4.0)), 560,
                    PANEL_HEIGHT - (int) (PANEL_HEIGHT * (3.0 / 4.0)), 25,
                    25);

        }
    }

    class GamePanel extends JPanel {
        public GamePanel() {
            super();
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    for (Card card : drawnCards.cards) {
                        // Calls card.contains() to check if the mouse click is within the cards bounds
                        if (card.contains(e.getPoint()) && (selectCount < 5 || card.selected)) {
                            card.toggleSelected();
                            repaint();
                            break;
                        }
                    }
                    for (int i = 0; i < jokers.length; i++) {
                        final int idx = i;
                        if (jokers[idx].contains(e.getPoint()) && (jokersSelected < 1 || jokers[idx].selected)) {
                            jokers[idx].toggleSelected();
                            if (jokers[idx].selected) {
                                jokersSelected++;
                                jokerNameLabel.setText(jokers[idx].displayName);
                                jokerNameLabel.setBounds(jokers[idx].x - 120, jokers[idx].y + 90, 300, 50);
                                jokerNameLabel.setVisible(true);
                                jokerDescLabel.setText(jokers[idx].description);
                                jokerDescLabel.setBounds(jokers[idx].x - 120, jokers[idx].y + 105, 300, 50);
                                jokerDescLabel.setVisible(true);
                                jokerSellButton.setText("$" + (int) (jokers[idx].price * 0.5));
                                jokerSellButton.setBounds(jokers[idx].x + 90, jokers[idx].y + 40, 60, 60);
                                for (ActionListener al : jokerSellButton.getActionListeners()) {
                                    jokerSellButton.removeActionListener(al);
                                }
                                jokerSellButton.addActionListener(evt -> {
                                    money += (int) (jokers[idx].price * 0.5);
                                    jokers[idx].toggleSelected();
                                    jokersSelected = 0;
                                    jokers = removeJoker(jokers, idx);
                                    repaint();
                                    moneyString = "$" + money;
                                    moneyLabel.setText(moneyString);
                                    jokerSellButton.setVisible(false);
                                    jokerDescLabel.setVisible(false);
                                    jokerNameLabel.setVisible(false);
                                });
                                jokerSellButton.setVisible(true);
                            } else {
                                jokersSelected--;
                                jokerDescLabel.setVisible(false);
                                jokerNameLabel.setVisible(false);
                                jokerSellButton.setVisible(false);
                            }
                            repaint();
                            break;
                        }
                    }
                    for (int i = 0; i < consumableCards.length; i++) {
                        final int idx = i;
                        if (consumableCards[idx].contains(e.getPoint())
                                && (consumablesSelected < 1 || consumableCards[idx].selected)) {
                            consumableCards[idx].toggleSelected();
                            if (consumableCards[idx].selected) {
                                consumablesSelected++;
                                consumableNameLabel.setText(consumableCards[idx].displayName);
                                consumableNameLabel.setBounds(consumableCards[idx].x - 120, consumableCards[idx].y + 90,
                                        300,
                                        50);
                                consumableNameLabel.setVisible(true);
                                consumableDescLabel.setText(consumableCards[idx].description);
                                consumableDescLabel.setBounds(consumableCards[idx].x - 120,
                                        consumableCards[idx].y + 105,
                                        300,
                                        50);
                                consumableDescLabel.setVisible(true);
                                consumableSellButton.setText("$" + (int) (consumableCards[idx].price * 0.5));
                                consumableSellButton.setBounds(consumableCards[idx].x + 90, consumableCards[idx].y + 40,
                                        60,
                                        60);
                                consumableUseButton.setText("Use");
                                consumableUseButton.setBounds(consumableCards[idx].x + 90, consumableCards[idx].y - 20,
                                        60,
                                        60);
                                for (ActionListener al : consumableUseButton.getActionListeners()) {
                                    consumableUseButton.removeActionListener(al);
                                }
                                consumableUseButton.addActionListener(evt -> {
                                    consumableCards[idx].toggleSelected();
                                    consumablesSelected = 0;
                                    consumableCards[idx].useConsumable(selectedIndex, drawnCards);
                                    consumableCards = removeConsumable(consumableCards, idx);
                                    repaint();
                                    moneyString = "$" + money;
                                    moneyLabel.setText(moneyString);
                                    consumableSellButton.setVisible(false);
                                    consumableUseButton.setVisible(false);
                                    consumableDescLabel.setVisible(false);
                                    consumableNameLabel.setVisible(false);
                                });
                                for (ActionListener al : consumableSellButton.getActionListeners()) {
                                    consumableSellButton.removeActionListener(al);
                                }
                                consumableSellButton.addActionListener(evt -> {
                                    money += (int) (consumableCards[idx].price * 0.5);
                                    consumableCards[idx].toggleSelected();
                                    consumablesSelected = 0;
                                    consumableCards = removeConsumable(consumableCards, idx);
                                    repaint();
                                    moneyString = "$" + money;
                                    moneyLabel.setText(moneyString);
                                    consumableSellButton.setVisible(false);
                                    consumableUseButton.setVisible(false);
                                    consumableDescLabel.setVisible(false);
                                    consumableNameLabel.setVisible(false);
                                });
                                consumableSellButton.setVisible(true);
                                consumableUseButton.setVisible(true);
                            } else {
                                consumablesSelected--;
                                consumableDescLabel.setVisible(false);
                                consumableNameLabel.setVisible(false);
                                consumableSellButton.setVisible(false);
                                consumableUseButton.setVisible(false);
                            }
                            repaint();
                            break;
                        }
                    }
                }
            });
        }

        @Override
        public void paintComponent(Graphics g) {
            super.paintComponent(g);
            // if (inGame) {
            jokersSelected = 0;
            for (int i = 0; i < jokers.length; i++) {
                if (jokers[i].selected) {
                    jokersSelected++;
                    jokers[i].setCoords((PANEL_WIDTH / 2) - (jokers.length * 40) + ((i) * 80), 50);
                } else {
                    jokers[i].setCoords((PANEL_WIDTH / 2) - (jokers.length * 40) + ((i) * 80), 70);
                }
                jokers[i].drawJoker((Graphics2D) g);
            }

            consumablesSelected = 0;
            for (int i = 0; i < consumableCards.length; i++) {
                if (consumableCards[i].selected) {
                    consumablesSelected++;
                    consumableCards[i]
                            .setCoords(((PANEL_WIDTH / 2) - (consumableCards.length * 40) + ((i) * 80)) + 300, 50);
                } else {
                    consumableCards[i]
                            .setCoords(((PANEL_WIDTH / 2) - (consumableCards.length * 40) + ((i) * 80)) + 300, 70);
                }
                consumableCards[i].drawConsumable((Graphics2D) g);
            }

            selected = new Deck(5);
            selectedIndex = new int[5];
            selectCount = 0;
            for (int i = 0; i < drawnCards.cards.length; i++) {
                if (drawnCards.cards[i].selected) {
                    selected.cards[selectCount] = drawnCards.cards[i];
                    selectedIndex[selectCount] = i;
                    selectCount++;
                    drawnCards.cards[i].setCoords((PANEL_WIDTH / 2) - (drawnCards.cards.length * 32) + ((i) * 64),
                            PANEL_HEIGHT / 2);
                } else {
                    drawnCards.cards[i].setCoords((PANEL_WIDTH / 2) - (drawnCards.cards.length * 32) + ((i) * 64),
                            (PANEL_HEIGHT / 2) + 20 + (Math.abs((drawnCards.cards.length / -2) + i) * 2));
                }
                drawnCards.cards[i].drawCard((Graphics2D) g);
            }
            temp = new Card[selectCount];
            int[] tempIndex = new int[selectCount];
            for (int i = 0; i < tempIndex.length; i++) {
                tempIndex[i] = selectedIndex[i];
            }
            selectedIndex = tempIndex;
            System.arraycopy(selected.cards, 0, temp, 0, selectCount);
            selected.cards = temp;
            selected.sortHand(false);
            if (selectCount > 0) {
                hand = PokerHandChecker.checkHand(selected);
                // for (int i: hand[1]){
                // System.out.print(i+ " ");
                // }
                // System.out.println("");
            }
            if (score >= scoreGoal) {
                // Win condition
                scoreString = score + "/" + scoreGoal + "  You Win!";
                handLabel.setVisible(false);
                handScoreLabel.setVisible(false);
                inGame = false;
            } else if (hands == 0 && score < scoreGoal) {
                scoreString = score + "/" + scoreGoal + "  You Lose!";
                handLabel.setVisible(false);
                handScoreLabel.setVisible(false);
                inGame = false;
                gameOver = true;
            } else {
                scoreString = score + "/" + scoreGoal;
            }
            scoreLabel.setText(scoreString);
            if (!inGame) {
                if (!gameOver) {
                    // Round over, show win panel
                    Timer delay = new Timer(1000, e -> {
                        int randomJoker = (int) ((Math.random() * 9) + 1);
                        for (Joker j : jokers) {
                            if (j != null) {
                                while (j.id == randomJoker) {
                                    randomJoker = (int) ((Math.random() * 9) + 1);
                                }
                            }
                        }
                        shopJokers[0] = new Joker(randomJoker);
                        randomJoker = (int) ((Math.random() * 9) + 1);
                        while (randomJoker == shopJokers[0].id) {
                            randomJoker = (int) ((Math.random() * 9) + 1);
                        }
                        shopJokers[1] = new Joker(randomJoker);

                        int randomConsumable = (int) ((Math.random() * 3) + 1);
                        for (Consumable c : consumableCards) {
                            if (c != null) {
                                while (c.id == randomConsumable) {
                                    randomConsumable = (int) ((Math.random() * 3) + 1);
                                }
                            }
                        }
                        shopConsumables[0] = new Consumable(randomConsumable);
                        randomConsumable = (int) ((Math.random() * 3) + 1);
                        while (randomConsumable == shopConsumables[0].id) {
                            randomConsumable = (int) ((Math.random() * 3) + 1);
                        }
                        shopConsumables[1] = new Consumable(randomConsumable);

                        hands = 4;
                        discards = 3;
                        scoreLabel.setVisible(false);
                        handLabel.setVisible(false);
                        handScoreLabel.setVisible(false);
                        winPanel.add(jokerDescLabel);
                        winPanel.add(jokerNameLabel);
                        winPanel.add(jokerSellButton);
                        winPanel.add(consumableUseButton);
                        winPanel.add(consumableSellButton);
                        winPanel.add(consumableDescLabel);
                        winPanel.add(consumableNameLabel);
                        winPanel.add(shopConsumableBuyButton);
                        winPanel.add(shopConsumableDescLabel);
                        winPanel.add(shopConsumableNameLabel);
                        winPanel.add(shopJokerBuyButton);
                        winPanel.add(shopJokerDescLabel);
                        winPanel.add(shopJokerNameLabel);
                        continueButton.setVisible(true);
                        winPanel.setVisible(true);
                        theWindow.setContentPane(winPanel);
                        theWindow.add(infoPanel);
                    });
                    delay.setRepeats(false);
                    delay.start();
                } else {
                    Timer delay = new Timer(1000, e -> {
                        // menuPanel.setVisible(true);
                        // playButton.setVisible(true);
                        // theWindow.setContentPane(menuPanel);
                        // startButton.setVisible(true);
                        // drawnCards = new Deck();
                        // cards = new Deck(new int[] { 5, 3, 4, 5, 2, 8 });
                        // hands = 4;
                        // discards = 3;
                        // money = 0;
                        // round = 0;
                        // gameOver = false;
                        // inGame = false;
                        theWindow.dispose();
                        main(new String[] { "" });
                        return;
                    });
                    delay.setRepeats(false);
                    delay.start();
                }
            }
            playButton.setVisible(inGame);
            discardButton.setVisible(inGame);
            suitSortButton.setVisible(inGame);
            sortButton.setVisible(inGame);
            handString = handNames[hand[0][0]];
            handScoreString = chipValues[hand[0][0]] + " x " + multValues[hand[0][0]];
            handLabel.setText(handString);
            handScoreLabel.setText(handScoreString);
            moneyString = "$" + money;
            moneyLabel.setText(moneyString);
            scoreLabel.setText(scoreString);
            String handsDiscardsString = hands + " Hands " + discards + " Discards";
            handsDiscardsLabel.setText(handsDiscardsString);
        }
    }

    class WinPanel extends JPanel {
        public WinPanel() {
            super();
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    for (int i = 0; i < shopJokers.length; i++) {
                        final int idx = i;
                        if (shopJokers[idx] != null) {
                            if (shopJokers[idx].contains(e.getPoint())
                                    && (shopJokersSelected < 1 || shopJokers[idx].selected)) {
                                shopJokers[idx].toggleSelected();
                                if (shopJokers[idx].selected) {
                                    shopJokersSelected++;
                                    shopJokerNameLabel.setText(shopJokers[idx].displayName);
                                    shopJokerNameLabel.setBounds(shopJokers[idx].x - 120, shopJokers[idx].y + 90, 300,
                                            50);
                                    shopJokerNameLabel.setVisible(true);
                                    shopJokerDescLabel.setText(shopJokers[idx].description);
                                    shopJokerDescLabel.setBounds(shopJokers[idx].x - 120, shopJokers[idx].y + 105, 300,
                                            50);
                                    shopJokerDescLabel.setVisible(true);
                                    shopJokerBuyButton.setText("$" + shopJokers[idx].price);
                                    shopJokerBuyButton.setBounds(shopJokers[idx].x + 70, shopJokers[idx].y + 40, 60,
                                            60);
                                    for (ActionListener al : shopJokerBuyButton.getActionListeners()) {
                                        shopJokerBuyButton.removeActionListener(al);
                                    }
                                    shopJokerBuyButton.addActionListener(evt -> {
                                        if (money >= shopJokers[idx].price && jokers.length < 5) {
                                            money -= shopJokers[idx].price;
                                            shopJokers[idx].toggleSelected();
                                            shopJokersSelected = 0;
                                            jokers = addJoker(jokers, shopJokers[idx], jokers.length);
                                            shopJokers = removeJoker(shopJokers, idx);
                                            shopJokers = addJoker(shopJokers, null, shopJokers.length);
                                            repaint();
                                            moneyString = "$" + money;
                                            moneyLabel.setText(moneyString);
                                            shopJokerBuyButton.setVisible(false);
                                            shopJokerDescLabel.setVisible(false);
                                            shopJokerNameLabel.setVisible(false);
                                        }

                                    });
                                    shopJokerBuyButton.setVisible(true);
                                } else {
                                    shopJokersSelected--;
                                    shopJokerBuyButton.setVisible(false);
                                    shopJokerDescLabel.setVisible(false);
                                    shopJokerNameLabel.setVisible(false);
                                }
                                repaint();
                                break;
                            }

                        }
                    }
                    for (int i = 0; i < shopConsumables.length; i++) {
                        final int idx = i;
                        if (shopConsumables[idx] != null) {
                            if (shopConsumables[idx].contains(e.getPoint())
                                    && (shopConsumablesSelected < 1 || shopConsumables[idx].selected)) {
                                shopConsumables[idx].toggleSelected();
                                if (shopConsumables[idx].selected) {
                                    shopConsumablesSelected++;
                                    shopConsumableNameLabel.setText(shopConsumables[idx].displayName);
                                    shopConsumableNameLabel.setBounds(shopConsumables[idx].x - 120,
                                            shopConsumables[idx].y + 90,
                                            300, 50);
                                    shopConsumableNameLabel.setVisible(true);
                                    shopConsumableDescLabel.setText(shopConsumables[idx].description);
                                    shopConsumableDescLabel.setBounds(shopConsumables[idx].x - 120,
                                            shopConsumables[idx].y + 105,
                                            300, 50);
                                    shopConsumableDescLabel.setVisible(true);
                                    shopConsumableBuyButton.setText("$" + shopConsumables[idx].price);
                                    shopConsumableBuyButton.setBounds(shopConsumables[idx].x + 70,
                                            shopConsumables[idx].y + 40,
                                            60, 60);
                                    for (ActionListener al : shopConsumableBuyButton.getActionListeners()) {
                                        shopConsumableBuyButton.removeActionListener(al);
                                    }
                                    shopConsumableBuyButton.addActionListener(evt -> {
                                        if (money >= shopConsumables[idx].price && consumableCards.length < 2) {
                                            money -= shopConsumables[idx].price;
                                            shopConsumables[idx].toggleSelected();
                                            shopConsumablesSelected = 0;
                                            consumableCards = addConsumable(consumableCards, shopConsumables[idx],
                                                    consumableCards.length);
                                            shopConsumables = removeConsumable(shopConsumables, idx);
                                            shopConsumables = addConsumable(shopConsumables, null,
                                                    shopConsumables.length);
                                            repaint();
                                            moneyString = "$" + money;
                                            moneyLabel.setText(moneyString);
                                            shopConsumableBuyButton.setVisible(false);
                                            shopConsumableDescLabel.setVisible(false);
                                            shopConsumableNameLabel.setVisible(false);
                                        }

                                    });
                                    shopConsumableBuyButton.setVisible(true);
                                } else {
                                    shopConsumablesSelected--;
                                    shopConsumableBuyButton.setVisible(false);
                                    shopConsumableDescLabel.setVisible(false);
                                    shopConsumableNameLabel.setVisible(false);
                                }
                                repaint();
                                break;
                            }

                        }
                    }
                    for (int i = 0; i < jokers.length; i++) {
                        final int idx = i;
                        if (jokers[idx].contains(e.getPoint()) && (jokersSelected < 1 || jokers[idx].selected)) {
                            jokers[idx].toggleSelected();
                            if (jokers[idx].selected) {
                                jokersSelected++;
                                jokerNameLabel.setText(jokers[idx].displayName);
                                jokerNameLabel.setBounds(jokers[idx].x - 120, jokers[idx].y + 90, 300, 50);
                                jokerNameLabel.setVisible(true);
                                jokerDescLabel.setText(jokers[idx].description);
                                jokerDescLabel.setBounds(jokers[idx].x - 120, jokers[idx].y + 105, 300, 50);
                                jokerDescLabel.setVisible(true);
                                jokerSellButton.setText("$" + (int) (jokers[idx].price * 0.5));
                                jokerSellButton.setBounds(jokers[idx].x + 70, jokers[idx].y + 40, 60, 60);
                                for (ActionListener al : jokerSellButton.getActionListeners()) {
                                    jokerSellButton.removeActionListener(al);
                                }
                                jokerSellButton.addActionListener(evt -> {
                                    money += (int) (jokers[idx].price * 0.5);
                                    jokers[idx].toggleSelected();
                                    jokersSelected = 0;
                                    jokers = removeJoker(jokers, idx);
                                    repaint();
                                    moneyString = "$" + money;
                                    moneyLabel.setText(moneyString);
                                    jokerSellButton.setVisible(false);
                                    jokerDescLabel.setVisible(false);
                                    jokerNameLabel.setVisible(false);
                                });
                                jokerSellButton.setVisible(true);
                            } else {
                                jokersSelected--;
                                jokerSellButton.setVisible(false);
                                jokerDescLabel.setVisible(false);
                                jokerNameLabel.setVisible(false);
                            }
                            repaint();
                            break;
                        }
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (!inGame) {
                shopJokersSelected = 0;
                for (int i = 0; i < shopJokers.length; i++) {
                    if (shopJokers[i] != null) {
                        if (shopJokers[i].selected) {
                            shopJokersSelected++;
                            shopJokers[i].setCoords((PANEL_WIDTH / 2) - (shopJokers.length * 40) + ((i) * 80) - 100,
                                    PANEL_HEIGHT - 180);
                        } else {
                            shopJokers[i].setCoords((PANEL_WIDTH / 2) - (shopJokers.length * 40) + ((i) * 80) - 100,
                                    PANEL_HEIGHT - 160);
                        }
                        shopJokers[i].drawJoker((Graphics2D) g);
                    }
                }
                jokersSelected = 0;
                for (int i = 0; i < jokers.length; i++) {
                    if (jokers[i].selected) {
                        jokersSelected++;
                        jokers[i].setCoords((PANEL_WIDTH / 2) - (jokers.length * 40) + ((i) * 80), 50);
                    } else {
                        jokers[i].setCoords((PANEL_WIDTH / 2) - (jokers.length * 40) + ((i) * 80), 70);
                    }
                    jokers[i].drawJoker((Graphics2D) g);
                }
                shopConsumablesSelected = 0;
                for (int i = 0; i < shopConsumables.length; i++) {
                    if (shopConsumables[i] != null) {
                        if (shopConsumables[i].selected) {
                            shopConsumablesSelected++;
                            shopConsumables[i].setCoords(
                                    ((PANEL_WIDTH / 2) - (shopConsumables.length * 40) + ((i) * 80)) + 100,
                                    PANEL_HEIGHT - 180);
                        } else {
                            shopConsumables[i].setCoords(
                                    ((PANEL_WIDTH / 2) - (shopConsumables.length * 40) + ((i) * 80)) + 100,
                                    PANEL_HEIGHT - 160);
                        }
                        shopConsumables[i].drawConsumable((Graphics2D) g);
                    }
                }
                consumablesSelected = 0;
                for (int i = 0; i < consumableCards.length; i++) {
                    if (consumableCards[i].selected) {
                        consumablesSelected++;
                        consumableCards[i]
                                .setCoords(((PANEL_WIDTH / 2) - (consumableCards.length * 20) + ((i) * 40)) + 300, 50);
                    } else {
                        consumableCards[i]
                                .setCoords(((PANEL_WIDTH / 2) - (consumableCards.length * 20) + ((i) * 40)) + 300, 70);
                    }
                    consumableCards[i].drawConsumable((Graphics2D) g);
                }
            }
        }
    }

    public CardGame(Deck cards) {
        this.cards = cards; // Initialize the deck, in the future you will be able to select the deck type
        drawnCards = new Deck();

        drawCards(this.cards, drawnCards, 9);
        drawnCards.sortHand(suitSort);

        Color backgroundColor = new Color(50, 80, 50);
        theWindow.setSize(FRAME_WIDTH, FRAME_HEIGHT);
        theWindow.setResizable(false);
        theWindow.setLayout(null);
        theWindow.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        startButton.setBounds((PANEL_WIDTH / 2) - 100, PANEL_HEIGHT - 100, 200, 50);
        startButton.setFont(new Font("Arial", Font.BOLD, 20));
        startButton.setBackground(Color.WHITE);
        startButton.setForeground(Color.BLACK);

        handLabel.setFont(labelFont);
        handScoreLabel.setFont(labelFont);
        scoreLabel.setFont(labelFont);
        handsDiscardsLabel.setFont(labelFont);
        moneyLabel.setFont(labelFont);

        menuPanel = new MainMenuPanel();
        menuPanel.setOpaque(true);
        menuPanel.setBackground(backgroundColor);

        GamePanel thePanel = new GamePanel();
        thePanel.setOpaque(true);
        thePanel.setBackground(backgroundColor);

        infoPanel.setBackground(backgroundColor.darker());
        infoPanel.setOpaque(true);

        winPanel.setOpaque(true);
        winPanel.setBackground(backgroundColor.darker());
        winPanel.setBounds(0, 0, PANEL_WIDTH, PANEL_HEIGHT);
        winPanel.setLayout(null);

        jokerSellButton.setBackground(backgroundColor.darker());
        consumableUseButton.setBackground(backgroundColor.darker());
        consumableSellButton.setBackground(backgroundColor.darker());
        shopJokerBuyButton.setBackground(backgroundColor.darker());
        shopConsumableBuyButton.setBackground(backgroundColor.darker());

        jokerSellButton.setForeground(new Color(246, 242, 238));
        consumableUseButton.setForeground(new Color(246, 242, 238));
        consumableSellButton.setForeground(new Color(246, 242, 238));
        shopJokerBuyButton.setForeground(new Color(246, 242, 238));
        shopConsumableBuyButton.setForeground(new Color(246, 242, 238));

        continueButton.setBounds((PANEL_WIDTH / 2) - 50, (PANEL_HEIGHT - 260), 100, 50);
        continueButton.setBackground(backgroundColor.darker());
        continueButton.setForeground(new Color(246, 242, 238));
        continueButton.addActionListener(e -> {
            // Next round
            for (int i = 0; i < drawnCards.cards.length; i++) {
                drawnCards.transferCard(i, this.cards);
                i--;
            }
            for (int i = 0; i < discardPile.cards.length; i++) {
                discardPile.transferCard(i, this.cards);
                i--;
            }
            drawCards(this.cards, drawnCards, 9);
            drawnCards.sortHand(suitSort);
            score = 0;
            round++;
            if (scoreMult <= 2.0) {
                scoreMult += 0.5;
            } else {
                scoreMult = 1.0;
                base += 500;
            }
            scoreGoal = (int) ((double) base * scoreMult);
            inGame = true;
            playButton.setEnabled(true);
            discardButton.setEnabled(true);
            winPanel.setVisible(false);
            continueButton.setVisible(false);
            scoreLabel.setVisible(true);
            handLabel.setVisible(true);
            handScoreLabel.setVisible(true);
            shopJokerBuyButton.setVisible(false);
            shopJokerDescLabel.setVisible(false);
            shopJokerNameLabel.setVisible(false);
            shopConsumableBuyButton.setVisible(false);
            shopConsumableDescLabel.setVisible(false);
            shopConsumableNameLabel.setVisible(false);
            theWindow.setContentPane(thePanel);
            theWindow.add(infoPanel);
            thePanel.add(jokerDescLabel);
            thePanel.add(jokerNameLabel);
            thePanel.add(jokerSellButton);
            thePanel.add(consumableUseButton);
            thePanel.add(consumableSellButton);
            thePanel.add(consumableDescLabel);
            thePanel.add(consumableNameLabel);
            thePanel.repaint();
        });

        startButton.addActionListener(e -> {
            inGame = true;

            playButton.setEnabled(true);
            discardButton.setEnabled(true);
            menuPanel.setVisible(false);
            startButton.setVisible(false);
            theWindow.setContentPane(thePanel);
            theWindow.add(infoPanel);

            thePanel.repaint();
        });

        discardButton.setMnemonic(KeyEvent.VK_D);
        discardButton.addActionListener(e -> {
            if (selectCount == 0) {
                return;
            }
            int discardCount = 0;
            for (int i = 0; i < drawnCards.cards.length; i++) {
                if (drawnCards.cards[i].selected) {
                    // Transfer selected cards to discard pile
                    discardCount++;
                    drawnCards.cards[i].selected = false;
                    drawnCards.transferCard(i, discardPile);
                    i--;
                }
            }
            drawCards(this.cards, drawnCards, discardCount);
            drawnCards.sortHand(suitSort);
            discards--;
            thePanel.repaint();
            if (discards == 0) {
                discardButton.setEnabled(false);
                return;
            }
        });

        playButton.setMnemonic(KeyEvent.VK_P);
        playButton.addActionListener(e -> {
            thePanel.repaint();
            if (selectCount == 0) {
                return;
            }
            playButton.setEnabled(false);
            int handBackup = hand[0][0];

            // Same functionality as discard button but with score calculation
            int discardCount = 0;
            chips = chipValues[handBackup];
            mult = multValues[handBackup];

            // // Map selected card indexes to drawn cards
            // int[] drawnToSelected = new int[drawnCards.cards.length];
            // for (int idx = 0; idx < drawnCards.cards.length; idx++) {
            // drawnToSelected[idx] = -1;
            // for (int j = 0; j < selected.cards.length; j++) {
            // if (drawnCards.cards[idx] == selected.cards[j]) {
            // drawnToSelected[idx] = j;
            // }
            // }
            // }
            int selIndex = 0;
            for (int i = 0; i < drawnCards.cards.length; i++) {
                if (drawnCards.cards[i].selected) {
                    for (int j = 0; j < hand[1].length; j++) {
                        if (hand[1][j] == selIndex) {
                            // If the card is part of the poker hand, count it
                            // WIP animation, not working yet
                            drawnCards.cards[i].counted = true;
                            drawnCards.cards[i].setCoords(drawnCards.cards[i].x, 200);
                            // final int cardIndex = i;
                            // final int[] step = { 0 };
                            // delay = new Timer(1000, evt -> {
                            // if (step[0] < 15) {
                            // drawnCards.cards[cardIndex].setRotation(-45 + (step[0] * 3));
                            // thePanel.repaint();
                            // step[0]++;
                            // } else {
                            // delay.stop();
                            // thePanel.repaint();
                            // }
                            // });
                            // delay.setRepeats(false);
                            // delay.start();
                            for (Joker joker : jokers) {
                                if (joker != null) {
                                    int[] result = joker.callJoker(drawnCards.cards[i]);
                                    mult += result[0];
                                    chips += result[1];
                                }
                            }
                            chips += drawnCards.cards[i].value;
                            break;
                        }
                    }
                    selIndex++;
                    discardCount++;
                    drawnCards.cards[i].selected = false;
                    drawnCards.transferCard(i, discardPile);
                    i--;
                }
            }
            for (Joker j : jokers) {
                int[] result = j.callJoker(hand[0]);
                mult += result[0];
                chips += result[1];
            }
            handScoreLabel.setText(chips + " x " + mult);
            final int discardCountFinal = discardCount;
            Timer scoreTimer = new Timer(1000, evt -> {
                handLabel.setText("");
                handScoreLabel.setText("0 x 0");
                hand = new int[][] { { 10 }, { 0 } };
            });
            score += (chips * mult);
            handScoreString = chips + " x " + mult;
            handScoreLabel.setText(handScoreString);
            // Replace discarded cards
            scoreTimer.setRepeats(false);
            scoreTimer.start();

            drawCards(this.cards, drawnCards, discardCountFinal);
            drawnCards.sortHand(suitSort);
            hands--;
            playButton.setEnabled(true);
            thePanel.repaint();
        });
        suitSortButton.setMnemonic(KeyEvent.VK_S);
        suitSortButton.addActionListener(e -> {
            // Sort by suit
            drawnCards.sortHand(true);
            suitSort = true;
            thePanel.repaint();
        });
        sortButton.setMnemonic(KeyEvent.VK_V);
        sortButton.addActionListener(e -> {
            // Sort by value
            drawnCards.sortHand(false);
            suitSort = false;
            thePanel.repaint();
        });
        JButton darkModeButton = new JButton(".");
        darkModeButton.addActionListener(e -> {
            Color bgColor;
            Color fgColor;
            if (!darkMode) {
                // Set dark mode colors
                bgColor = new Color(50, 80, 50);
                fgColor = new Color(246, 242, 238);
                darkMode = true;
            } else {
                // Set light mode colors
                bgColor = new Color(246, 242, 208);
                fgColor = new Color(50, 80, 50);
                darkMode = false;
            }
            // Set foreground colors
            playButton.setForeground(fgColor);
            discardButton.setForeground(fgColor);
            darkModeButton.setForeground(fgColor);
            jokerNameLabel.setForeground(fgColor);
            jokerDescLabel.setForeground(fgColor);
            jokerSellButton.setForeground(fgColor);
            consumableNameLabel.setForeground(fgColor);
            consumableUseButton.setForeground(fgColor);
            consumableSellButton.setForeground(fgColor);
            suitSortButton.setForeground(fgColor);
            sortButton.setForeground(fgColor);
            handLabel.setForeground(fgColor);
            handScoreLabel.setForeground(fgColor);
            scoreLabel.setForeground(fgColor);
            handsDiscardsLabel.setForeground(fgColor);
            moneyLabel.setForeground(fgColor);
            // Set background colors
            thePanel.setBackground(bgColor);
            infoPanel.setBackground(bgColor.darker());
            playButton.setBackground(bgColor.darker());
            discardButton.setBackground(bgColor.darker());
            darkModeButton.setBackground(bgColor.darker());
            suitSortButton.setBackground(bgColor.darker());
            sortButton.setBackground(bgColor.darker());
            jokerSellButton.setBackground(bgColor.darker());
            consumableUseButton.setBackground(bgColor.darker());
            consumableSellButton.setBackground(bgColor.darker());
            thePanel.repaint();
            infoPanel.repaint();
        });

        thePanel.setLayout(null); // null layout so I can use setBounds()
        infoPanel.setLayout(null);

        infoPanel.setBounds(0, 0, PANEL_WIDTH / 4, PANEL_HEIGHT);

        playButton.setBounds((PANEL_WIDTH / 2) - 145, (int) (PANEL_HEIGHT * (3.0 / 4.0)), 100, 50); // Set bounds for
                                                                                                    // buttons
        discardButton.setBounds((PANEL_WIDTH / 2) + 45, (int) (PANEL_HEIGHT * (3.0 / 4.0)), 100, 50);
        darkModeButton.setBounds(PANEL_WIDTH - 40, 20, 20, 20);
        darkModeButton.setFont(new Font("font", Font.PLAIN, 2));
        suitSortButton.setBounds((PANEL_WIDTH / 2) - 39, (int) (PANEL_HEIGHT * (3.0 / 4.0)), 78, 22);
        sortButton.setBounds((PANEL_WIDTH / 2) - 39, (int) (PANEL_HEIGHT * (3.0 / 4.0)) + 28, 78, 22);

        playButton.setBackground(backgroundColor.darker()); // Set button colors using .darker()
        discardButton.setBackground(backgroundColor.darker());
        darkModeButton.setBackground(backgroundColor.darker());
        suitSortButton.setBackground(backgroundColor.darker());
        sortButton.setBackground(backgroundColor.darker());

        playButton.setForeground(new Color(246, 242, 238)); // Set button and label text colors
        discardButton.setForeground(new Color(246, 242, 238));
        darkModeButton.setForeground(new Color(246, 242, 238));
        suitSortButton.setForeground(new Color(246, 242, 238));
        sortButton.setForeground(new Color(246, 242, 238));
        handLabel.setForeground(new Color(246, 242, 238));
        handScoreLabel.setForeground(new Color(246, 242, 238));
        scoreLabel.setForeground(new Color(246, 242, 238));
        handsDiscardsLabel.setForeground(new Color(246, 242, 238));
        moneyLabel.setForeground(new Color(246, 242, 238));
        titleLabel.setForeground(new Color(246, 242, 238));
        jokerNameLabel.setForeground(new Color(246, 242, 238));
        jokerDescLabel.setForeground(new Color(246, 242, 238));
        jokerSellButton.setForeground(new Color(246, 242, 238));
        shopJokerBuyButton.setForeground(new Color(246, 242, 238));
        shopJokerNameLabel.setForeground(new Color(246, 242, 238));
        shopJokerDescLabel.setForeground(new Color(246, 242, 238));
        shopConsumableBuyButton.setForeground(new Color(246, 242, 238));
        shopConsumableNameLabel.setForeground(new Color(246, 242, 238));
        shopConsumableDescLabel.setForeground(new Color(246, 242, 238));
        consumableNameLabel.setForeground(new Color(246, 242, 238));
        consumableUseButton.setForeground(new Color(246, 242, 238));
        consumableDescLabel.setForeground(new Color(246, 242, 238));
        consumableSellButton.setForeground(new Color(246, 242, 238));
        titleLabel.setFont(new Font("font", Font.PLAIN, 50));

        handLabel.setBounds((PANEL_WIDTH / 8) - 150, 50, 300, 50);// Set bounds for labels
        handScoreLabel.setBounds((PANEL_WIDTH / 8) - 150, 100, 300, 50);
        scoreLabel.setBounds((PANEL_WIDTH / 8) - 150, 150, 300, 50);
        handsDiscardsLabel.setBounds((PANEL_WIDTH / 8) - 150, 300, 300, 50);
        moneyLabel.setBounds((PANEL_WIDTH / 8) - 150, 350, 300, 50);
        titleLabel.setBounds(0, 30, (PANEL_WIDTH), 100);

        // thePanel.add(darkModeButton);
        thePanel.add(discardButton);
        thePanel.add(playButton);
        thePanel.add(suitSortButton);
        thePanel.add(sortButton);
        thePanel.add(jokerDescLabel);
        thePanel.add(jokerNameLabel);
        thePanel.add(jokerSellButton);
        thePanel.add(consumableUseButton);
        thePanel.add(consumableSellButton);
        thePanel.add(consumableDescLabel);
        thePanel.add(consumableNameLabel);

        infoPanel.add(handLabel);
        infoPanel.add(scoreLabel);
        infoPanel.add(handScoreLabel);
        infoPanel.add(handsDiscardsLabel);
        infoPanel.add(moneyLabel);

        winPanel.add(continueButton);

        menuPanel.setLayout(null);
        menuPanel.add(startButton);
        menuPanel.add(titleLabel);

        theWindow.setContentPane(menuPanel);
        theWindow.setVisible(true);
    }

    private static void drawCards(Deck from, Deck to, int num) {
        // Draw randomly selected cards from one deck to another, used to draw cards
        // from the game deck to the hand
        int random;
        for (int i = 0; i < num; i++) {
            if (from.cards.length == 0) {
                break;
            }
            random = (int) (Math.random() * from.cards.length);
            from.transferCard(random, to);
        }
    }

    private static Joker[] removeJoker(Joker[] jokers, int index) {
        // Returns provided Joker array with the Joker at the provided index removed
        Joker[] temp = new Joker[jokers.length - 1];
        int tempIndex = 0;
        for (int i = 0; i < jokers.length; i++) {
            if (i != index) {
                temp[tempIndex] = jokers[i];
                tempIndex++;
            }
        }
        return temp;
    }

    private static Joker[] addJoker(Joker[] jokers, Joker newjoker, int index) {
        // Returns provided Joker array with a new Joker at the provided index
        if (jokers.length == 5) {
            return jokers;
        }
        Joker[] temp = new Joker[jokers.length + 1];
        int jokerIndex = 0;
        for (int i = 0; i < temp.length; i++) {
            if (i != index) {
                temp[i] = jokers[jokerIndex];
                jokerIndex++;
            } else {
                temp[i] = newjoker;
            }
        }
        return temp;
    }

    private static Consumable[] removeConsumable(Consumable[] consumables, int index) {
        Consumable[] temp = new Consumable[consumables.length - 1];
        int tempIndex = 0;
        for (int i = 0; i < consumables.length; i++) {
            if (i != index) {
                temp[tempIndex] = consumables[i];
                tempIndex++;
            }
        }
        return temp;
    }

    private static Consumable[] addConsumable(Consumable[] consumables, Consumable newConsumable, int index) {
        if (consumables.length == 5) {
            return consumables;
        }
        Consumable[] temp = new Consumable[consumables.length + 1];
        int consumableIndex = 0;
        for (int i = 0; i < temp.length; i++) {
            if (i != index) {
                temp[i] = consumables[consumableIndex];
                consumableIndex++;
            } else {
                temp[i] = newConsumable;
            }
        }
        return temp;
    }

    public static void main(String[] args) {
        // Deck parameters currently do nothing, but in the future could be used to
        // select max hands, discards, hand size, etc.
        int[] defaultDeck = { 5, 3, 4, 5, 2, 8 };
        Deck gameDeck = new Deck(defaultDeck);
        new CardGame(gameDeck);
    }
}
