import solver.*;

void main() {
    ISolver solver = new SolverDay7();

    try {
        solver.solve();
    }
    catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
    }
}
