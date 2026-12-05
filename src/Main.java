import solver.*;

void main() {
    ISolver solver = new SolverDay5();

    try {
        solver.solve();
    }
    catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
    }
}
