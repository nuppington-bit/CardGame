public class Deck {
    Card cards[];
    int[] params;

    Deck(int[] deckParams) {
        this.params = deckParams;
        this.cards = new Card[52];
        for (int i = 0; i < this.cards.length; i++) {
            // Create deck of cards
            // 2-10, J, Q, K, A
            this.cards[i] = new Card((i % 13) + 2,
                    Math.floorDiv(i, 13) + 1, 14, false);
        }

    }

    Deck(int size) {
        this.cards = new Card[size];
    }

    Deck() {
        this.cards = new Card[0];
    }

    public void transferCard(int index, Deck transferDeck) {
        Card[] newCards = new Card[transferDeck.cards.length + 1];
        for (int i = 0; i < newCards.length; i++) {
            if (i < transferDeck.cards.length) {
                newCards[i] = transferDeck.cards[i];
            }
        }
        newCards[transferDeck.cards.length] = this.cards[index];
        transferDeck.cards = newCards;
        Card[] updatedCards = new Card[this.cards.length - 1];
        int j = 0;
        for (int i = 0; i < this.cards.length; i++) {
            if (i != index) {
                updatedCards[j] = this.cards[i];
                j++;
            }
        }
        this.cards = updatedCards;
    }

    public void setSuit(int[] indexes, int suit) {
        for (int i : indexes) {
            this.cards[i].setSuit(suit);
        }
    }

    public int[] idArray() {
        int[] array = new int[this.cards.length];
        for (int i = 0; i < this.cards.length; i++) {
            array[i] = this.cards[i].id;
        }
        return array;
    }

    public void sortHand(boolean suits) {
        for (int i = 0; i < this.cards.length - 1; i++) {
            for (int j = 0; j < this.cards.length - i - 1; j++) {
                if (this.cards[j].id < this.cards[j + 1].id) {
                    Card temp = this.cards[j];
                    this.cards[j] = this.cards[j + 1];
                    this.cards[j + 1] = temp;
                }
            }
        }
        if (suits) {
            for (int i = 0; i < this.cards.length - 1; i++) {
                for (int j = 0; j < this.cards.length - i - 1; j++) {
                    if (this.cards[j].suit < this.cards[j + 1].suit) {
                        Card temp = this.cards[j];
                        this.cards[j] = this.cards[j + 1];
                        this.cards[j + 1] = temp;
                    }
                }
            }
        }
    }
}