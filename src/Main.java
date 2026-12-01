import solver.ISolver;
import solver.SolverDay1;

void main() {
    ISolver solver = new SolverDay1();

    try {
        solver.solve();
    }
    catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
    }
}
