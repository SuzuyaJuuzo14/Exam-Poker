public class Card implements Comparable<Card> {

    private final int value;
    private final char suit;

    public Card(String code) {
        if (code == null || code.length() != 2) {
            throw new IllegalArgumentException("Carte invalide : " + code);
        }
        this.value = parseValue(code.charAt(0));
        this.suit = code.charAt(1);
    }

    private int parseValue(char c) {
        if (c == '2') return 2;
        if (c == '3') return 3;
        if (c == '4') return 4;
        if (c == '5') return 5;
        if (c == '6') return 6;
        if (c == '7') return 7;
        if (c == '8') return 8;
        if (c == '9') return 9;
        if (c == 'T') return 10;
        if (c == 'J') return 11;
        if (c == 'Q') return 12;
        if (c == 'K') return 13;
        if (c == 'A') return 14;
        throw new IllegalArgumentException("Valeur invalide : " + c);
    }

    public int getValue() {
        return value;
    }

    public char getSuit() {
        return suit;
    }

    @Override
    public int compareTo(Card other) {
        return Integer.compare(this.value, other.value);
    }

    @Override
    public String toString() {
        return valueToString() + suit;
    }

    public String[] ascii() {
        String v = valueToString();
        String s = suitToString();

        return new String[] {
                "┌─────┐",
                "│" + padRight(v, 2) + "   │",
                "│  " + s + "  │",
                "│   " + padLeft(v, 2) + "│",
                "└─────┘"
        };
    }

    private String valueToString() {
        if (value == 10) return "T";
        if (value == 11) return "J";
        if (value == 12) return "Q";
        if (value == 13) return "K";
        if (value == 14) return "A";
        return String.valueOf(value);
    }

    private String suitToString() {
        if (suit == 'S') return "♠";
        if (suit == 'H') return "♥";
        if (suit == 'D') return "♦";
        if (suit == 'C') return "♣";
        return "?";
    }

    private String padRight(String s, int n) {
        while (s.length() < n) s = s + " ";
        return s;
    }

    private String padLeft(String s, int n) {
        while (s.length() < n) s = " " + s;
        return s;
    }
}