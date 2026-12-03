import solver.ISolver;
import solver.SolverDay1;
import solver.SolverDay2;
import solver.SolverDay3;

void main() {
    ISolver solver = new SolverDay3();

    try {
        solver.solve();
    }
    catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
    }
}
