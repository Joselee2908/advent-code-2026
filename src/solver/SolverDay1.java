package solver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SolverDay1 implements ISolver {

    public void solve() throws IOException {
        List<Integer> numbers = Files.readAllLines(Path.of("resources", "input1.txt"))
                .stream()
                .map(Integer::parseInt)
                .toList();

        Map<Integer, Integer> frequencies = new HashMap<>();

        for (int x : numbers) {
            if (frequencies.containsKey(x)) {
                frequencies.put(x, frequencies.get(x) + 1);
            } else {
                frequencies.put(x, 1);
            }
        }

        System.out.println("============ Part 1 ============");

        List<Map.Entry<Integer, Integer>> top3 = frequencies.entrySet().stream()
                .sorted(Map.Entry.<Integer, Integer>comparingByValue()
                    .reversed()
                    .thenComparing(Map.Entry.comparingByKey()))
                .limit(3)
                .toList();

        System.out.println("Top 3 numbers and their frequencies:" + top3);
        System.out.println("Multiplication of the top 3 numbers:");

        System.out.println(top3.stream()
                .map(Map.Entry::getKey)
                .reduce(1, (a, b) -> a * b));

        System.out.println();
        System.out.println("============ Part 2 ============");

        List<Map.Entry<Integer, Integer>> bottom3 = frequencies.entrySet().stream()
                .sorted(Map.Entry.<Integer, Integer>comparingByValue()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(3)
                .toList();

        System.out.println("Top 3 numbers and their frequencies:" + bottom3);
        System.out.println("Multiplication of the top 3 numbers:");

        System.out.println(bottom3.stream()
                .map(Map.Entry::getKey)
                .reduce(1, (a, b) -> a * b));
    }
}
