package solver;

import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class SolverDay8 implements ISolver {

    private static final BigInteger TWO = BigInteger.valueOf(2);

    public void solve() throws IOException {

        List<String> lines = Files.readAllLines(Path.of("resources", "input8.txt"));

        String seed = lines.get(0).split(": ")[1];
        long startIndex = Long.parseLong(lines.get(1).split(": ")[1]);
        int passWordLength = Integer.parseInt(lines.get(2).split(": ")[1]);

        System.out.println("============ Part 1 ============");

        String password = getPassword(seed, 1492, passWordLength);
        System.out.println("Password: " + password);

        System.out.println();
        System.out.println("============ Part 2 ============");

        password = getPassword(seed, startIndex, passWordLength);
        System.out.println("Password: " + password);
    }

    private String getPassword(String seed, long startIndex, int passWordLength) {
        if (startIndex < 1) {
            throw new IllegalArgumentException("startIndex debe ser al menos 1");
        }
        if (passWordLength < 0) {
            throw new IllegalArgumentException("passWordLength no puede ser negativo");
        }

        BigInteger position = BigInteger.valueOf(startIndex - 1);
        StringBuilder password = new StringBuilder(passWordLength);
        for (int i = 0; i < passWordLength; i++) {
            password.append(getCharacter(seed, position.add(BigInteger.valueOf(i))));
        }

        return password.toString();
    }

    private char getCharacter(String seed, BigInteger position) {
        BigInteger seedLength = BigInteger.valueOf(seed.length());

        while (position.compareTo(seedLength) >= 0) {
            BigInteger indexAfterSeed = position.subtract(seedLength);
            BigInteger step = indexAfterSeed.shiftLeft(3)
                    .add(BigInteger.ONE)
                    .sqrt()
                    .subtract(BigInteger.ONE)
                    .divide(TWO)
                    .add(BigInteger.ONE);

            BigInteger previousLength = seedLength.add(
                    step.multiply(step.subtract(BigInteger.ONE)).divide(TWO));
            BigInteger offsetInAppend = position.subtract(previousLength);

            // Each appended block is the reversed slice [step - 1, 2 * step - 1).
            position = step.multiply(TWO)
                    .subtract(TWO)
                    .subtract(offsetInAppend);
        }

        return seed.charAt(position.intValueExact());
    }
}
