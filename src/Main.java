import java.nio.file.*;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        Path input = Path.of("input.txt");
        Path output = Path.of("output.txt");

        List<String> lines = Files.readAllLines(input);
        List<PokerHand> hands = new ArrayList<PokerHand>();

        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                hands.add(new PokerHand(line.trim()));
            }
        }

        Collections.sort(hands, Collections.reverseOrder());

        StringBuilder out = new StringBuilder();
        for (PokerHand hand : hands) {
            out.append(hand.toAsciiArt()).append(System.lineSeparator());
            out.append(System.lineSeparator());
        }

        Files.writeString(output, out.toString());
    }
}