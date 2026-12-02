import solver.ISolver;
import solver.SolverDay1;
import solver.SolverDay2;

void main() {
    ISolver solver = new SolverDay2();

    try {
        solver.solve();
    }
    catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
    }
}
