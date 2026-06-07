import java.util.*;

public class PokerHand implements Comparable<PokerHand> {

    private final List<Card> cards;
    private final int rank;
    private final List<Integer> tiebreakers;

    public PokerHand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length != 5) {
            throw new IllegalArgumentException("Une main doit contenir 5 cartes");
        }

        cards = new ArrayList<>();
        for (String part : parts) {
            cards.add(new Card(part));
        }

        Collections.sort(cards, Collections.reverseOrder());

        Evaluation e = evaluate();
        this.rank = e.rank;
        this.tiebreakers = e.tiebreakers;
    }

    public Result compareWith(PokerHand other) {
        int cmp = compareTo(other);
        if (cmp > 0) return Result.WIN;
        if (cmp < 0) return Result.LOSS;
        return Result.TIE;
    }

    @Override
    public int compareTo(PokerHand other) {
        if (this.rank != other.rank) {
            return Integer.compare(this.rank, other.rank);
        }

        for (int i = 0; i < Math.min(this.tiebreakers.size(), other.tiebreakers.size()); i++) {
            int cmp = Integer.compare(this.tiebreakers.get(i), other.tiebreakers.get(i));
            if (cmp != 0) return cmp;
        }
        return 0;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cards.size(); i++) {
            sb.append(cards.get(i));
            if (i < cards.size() - 1) sb.append(" ");
        }
        return sb.toString();
    }

    public String toAsciiArt() {
        StringBuilder line1 = new StringBuilder();
        StringBuilder line2 = new StringBuilder();
        StringBuilder line3 = new StringBuilder();
        StringBuilder line4 = new StringBuilder();
        StringBuilder line5 = new StringBuilder();

        for (Card card : cards) {
            String[] art = card.ascii();
            line1.append(art[0]).append(" ");
            line2.append(art[1]).append(" ");
            line3.append(art[2]).append(" ");
            line4.append(art[3]).append(" ");
            line5.append(art[4]).append(" ");
        }

        return line1 + "\n" + line2 + "\n" + line3 + "\n" + line4 + "\n" + line5;
    }

    private Evaluation evaluate() {
        Map<Integer, Integer> count = new HashMap<>();
        for (Card c : cards) {
            count.put(c.getValue(), count.getOrDefault(c.getValue(), 0) + 1);
        }

        boolean flush = isFlush();
        boolean straight = isStraight();
        int straightHigh = getStraightHighCard();
        List<Integer> valuesDesc = getValuesDescending();

        if (straight && flush && straightHigh == 14) {
            return new Evaluation(10, Arrays.asList(14));
        }
        if (straight && flush) {
            return new Evaluation(9, Arrays.asList(straightHigh));
        }

        int four = getValueByCount(count, 4);
        if (four != -1) {
            return new Evaluation(8, Arrays.asList(four, getKicker(count, four)));
        }

        int three = getValueByCount(count, 3);
        int pair = getValueByCount(count, 2);
        if (three != -1 && pair != -1) {
            return new Evaluation(7, Arrays.asList(three, pair));
        }

        if (flush) {
            return new Evaluation(6, valuesDesc);
        }

        if (straight) {
            return new Evaluation(5, Arrays.asList(straightHigh));
        }

        if (three != -1) {
            List<Integer> t = new ArrayList<>();
            t.add(three);
            addKickers(count, t, 1);
            return new Evaluation(4, t);
        }

        List<Integer> pairs = getPairs(count);
        if (pairs.size() == 2) {
            int highPair = Math.max(pairs.get(0), pairs.get(1));
            int lowPair = Math.min(pairs.get(0), pairs.get(1));
            int kicker = getKickerForTwoPairs(count, highPair, lowPair);
            return new Evaluation(3, Arrays.asList(highPair, lowPair, kicker));
        }

        if (pair != -1) {
            List<Integer> t = new ArrayList<>();
            t.add(pair);
            addKickers(count, t, 1);
            return new Evaluation(2, t);
        }

        return new Evaluation(1, valuesDesc);
    }

    private boolean isFlush() {
        char suit = cards.get(0).getSuit();
        for (Card c : cards) {
            if (c.getSuit() != suit) return false;
        }
        return true;
    }

    private boolean isStraight() {
        List<Integer> values = getValuesDescending();
        if (values.equals(Arrays.asList(14, 5, 4, 3, 2))) {
            return true;
        }

        for (int i = 0; i < values.size() - 1; i++) {
            if (values.get(i) - 1 != values.get(i + 1)) {
                return false;
            }
        }
        return true;
    }

    private int getStraightHighCard() {
        List<Integer> values = getValuesDescending();
        if (values.equals(Arrays.asList(14, 5, 4, 3, 2))) {
            return 5;
        }
        return values.get(0);
    }

    private List<Integer> getValuesDescending() {
        List<Integer> values = new ArrayList<>();
        for (Card c : cards) {
            values.add(c.getValue());
        }
        Collections.sort(values, Collections.reverseOrder());
        return values;
    }

    private int getValueByCount(Map<Integer, Integer> count, int wanted) {
        for (Map.Entry<Integer, Integer> e : count.entrySet()) {
            if (e.getValue() == wanted) {
                return e.getKey();
            }
        }
        return -1;
    }

    private int getKicker(Map<Integer, Integer> count, int excluded) {
        int best = -1;
        for (Card c : cards) {
            if (c.getValue() != excluded && c.getValue() > best) {
                best = c.getValue();
            }
        }
        return best;
    }

    private void addKickers(Map<Integer, Integer> count, List<Integer> t, int wantedCount) {
        List<Integer> kickers = new ArrayList<>();
        for (Card c : cards) {
            if (count.get(c.getValue()) != wantedCount) {
                continue;
            }
            if (!kickers.contains(c.getValue())) {
                kickers.add(c.getValue());
            }
        }
        Collections.sort(kickers, Collections.reverseOrder());
        t.addAll(kickers);
    }

    private List<Integer> getPairs(Map<Integer, Integer> count) {
        List<Integer> pairs = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e : count.entrySet()) {
            if (e.getValue() == 2) {
                pairs.add(e.getKey());
            }
        }
        return pairs;
    }

    private int getKickerForTwoPairs(Map<Integer, Integer> count, int a, int b) {
        for (Card c : cards) {
            if (c.getValue() != a && c.getValue() != b) {
                return c.getValue();
            }
        }
        return -1;
    }

    private static class Evaluation {
        int rank;
        List<Integer> tiebreakers;

        Evaluation(int rank, List<Integer> tiebreakers) {
            this.rank = rank;
            this.tiebreakers = tiebreakers;
        }
    }
}