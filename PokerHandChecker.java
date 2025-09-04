import java.util.HashMap;
import java.util.Set;
import java.util.Map;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.stream.IntStream;

public class PokerHandChecker {

    private static int[] fiveHigh = { 14, 5, 4, 3, 2 };

    public static int[][] checkHand(Deck hand) {
        // Count the occurrences of each card
        Map<String, Integer> rankCount = new HashMap<>();
        for (Card card : hand.cards) {
            String rank = String.valueOf(card.id);
            rankCount.put(rank, rankCount.getOrDefault(rank, 0) + 1);
        }

        Set<Integer> suits = new HashSet<>();
        Collection<Integer> counts = rankCount.values();

        boolean isStraight = (hand.cards.length == 5);
        int[] handIndexes;

        List<Integer> result = new ArrayList<>();

        hand.sortHand(false);
        for (int i = 0; i < hand.cards.length; i++) {
            suits.add(hand.cards[i].suit);
            if (i > 0) {
                // Check for straight or five high straight (which is currently hardcoded)
                if (hand.cards[i - 1].id - 1 != hand.cards[i].id) {
                    if (hand.idArray() != fiveHigh) {
                        isStraight = false;
                        continue;
                    }
                }
            }
        }
        // Array from 0 to hand.cards.length, default for the first few hand types
        handIndexes = IntStream.range(0, hand.cards.length).toArray();
        // Check for flush or straight flush
        if (suits.size() == 1 && hand.cards.length == 5) {
            if (isStraight) {
                result.add(0);
            } else if (counts.contains(3) && counts.contains(2)) {
                result.add(1);
            }
            result.add(2);
        }
        if (isStraight) {
            result.add(3);
        } else if (counts.contains(3) && counts.contains(2)) {
            result.add(6);
        }
        // if (counts.contains(5)) {
        // result.add(4);
        // }

        if (result.size() == 0) {
            handIndexes = null;
        }

        if (Collections.frequency(counts, 2) == 2) {
            if (handIndexes == null) {
                List<String> pairs = rankCount.entrySet().stream()
                        .filter(entry -> entry.getValue() == 2)
                        .map(Map.Entry::getKey)
                        .toList();
                handIndexes = IntStream.range(0, hand.cards.length)
                        .filter(i -> pairs.contains(String.valueOf(hand.cards[i].id)))
                        .toArray();
            }
            result.add(8);
        }

        if (counts.contains(4)) {
            if (handIndexes == null) {
                String fourOfAKind = kindCheck(4, rankCount);
                handIndexes = IntStream.range(0, hand.cards.length)
                        .filter(i -> String.valueOf(hand.cards[i].id).equals(fourOfAKind))
                        .toArray();
            }
            result.add(5);
            result.add(7);
            result.add(9);
        } else if (counts.contains(3)) {
            if (handIndexes == null) {
                String threeOfAKind = kindCheck(3, rankCount);
                handIndexes = IntStream.range(0, hand.cards.length)
                        .filter(i -> String.valueOf(hand.cards[i].id).equals(threeOfAKind)).toArray();
            }
            result.add(7);
            result.add(9);
        } else if (counts.contains(2)) {
            if (handIndexes == null) {
                String pair = kindCheck(2, rankCount);
                handIndexes = IntStream.range(0, hand.cards.length)
                        .filter(i -> String.valueOf(hand.cards[i].id).equals(pair)).toArray();
            }
            result.add(9);
        }

        if (result.size() == 0) {
            int maxIndex = 0;
            int maxValue = hand.cards[0].value;
            for (int i = 1; i < hand.cards.length; i++) {
                int val = hand.cards[i].value;
                if (val > maxValue) {
                    maxValue = val;
                    maxIndex = i;
                }
            }
            handIndexes = new int[] { maxIndex };
        }
        result.add(10);
        return new int[][] { result.stream().mapToInt(Integer::intValue).sorted().toArray(), handIndexes };
    }

    // Checks
    private static String kindCheck(int kind, Map<String, Integer> rankCount) {
        return rankCount.entrySet().stream()
                .filter(entry -> entry.getValue() == kind)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }
}