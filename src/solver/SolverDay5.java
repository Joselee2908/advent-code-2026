package solver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class SolverDay5 implements ISolver {

    private String[] buttons;

    private final Set<Integer> results = new HashSet<>();
    private final boolean[] reachableNumbers = new boolean[10_000];

    public void solve() throws IOException {
        String input = Files.readString(Path.of("resources", "input5.txt"));
        buttons = Arrays.stream(input.split(" "))
            .map(s -> s.substring(1, s.length() - 1))
            .peek(System.out::println)
            .toArray(String[]::new);

        System.out.println("============ Part 1 ============");

        getAmount(0, new Stack<>());

        int totalAmount = results.stream()
                .mapToInt(Integer::intValue)
                .sum();

        System.out.println("Total amount: " + totalAmount);

        System.out.println();
        System.out.println("============ Part 2 ============");

        totalAmount = 0;
        getAllReachableNumbers();

        for (int i = 0; i < reachableNumbers.length; i++) {
            if (reachableNumbers[i]) {
                totalAmount += i;
            }
        }

        System.out.println("Total amount: " + totalAmount);

    }

    private void getAmount(int acc, Stack<String> pushedButtons) {
        results.add(acc);

        if (pushedButtons.size() == 3) {
            return;
        }

        for (String button : buttons) {
            int newAcc = handleButton(acc, button);

            pushedButtons.push(button);
            getAmount(newAcc, pushedButtons);
            pushedButtons.pop();
        }
    }


    private void getAllReachableNumbers() {
        Queue<Integer> queue = new ArrayDeque<>();

        reachableNumbers[0] = true;
        queue.add(0);

        while (!queue.isEmpty()) {

            int current = queue.poll();
            reachableNumbers[current] = true;

            for (String button : buttons) {
                int next = handleButton(current, button);

                if (reachableNumbers[next]) {
                    continue;
                }

                queue.add(next);
            }
        }
    }

    private int handleButton(int acc, String button) {
        int newAcc = acc;
        switch (button) {
            case "oct":
                newAcc = Integer.parseInt(Integer.toOctalString(newAcc));
                break;
            case "bksp":
                newAcc = newAcc / 10;
                break;
            case String s when s.matches("\\d"):
                newAcc = newAcc * 10 + Integer.parseInt(s);
                break;
            case String s when s.matches("\\d->\\d"):
                String strAcc = Integer.toString(newAcc);
                strAcc = strAcc.replaceAll(s.substring(0,1), s.substring(s.length()-1, s.length()));
                newAcc = Integer.parseInt(strAcc);
                break;
            case String s when s.matches("\\*\\d"):
                newAcc = newAcc * Integer.parseInt(s.substring(1));
                break;
            case String s when s.matches("/\\d"):
                newAcc = newAcc / Integer.parseInt(s.substring(1));
                break;
            default:
                break;
        }

        return newAcc > 9999 ? acc : newAcc;
    }
}
