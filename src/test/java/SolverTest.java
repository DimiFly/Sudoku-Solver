import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SolverTest {

    private static final int[][] PUZZLE = {
            {5, 3, 0, 0, 7, 0, 0, 0, 0},
            {6, 0, 0, 1, 9, 5, 0, 0, 0},
            {0, 9, 8, 0, 0, 0, 0, 6, 0},
            {8, 0, 0, 0, 6, 0, 0, 0, 3},
            {4, 0, 0, 8, 0, 3, 0, 0, 1},
            {7, 0, 0, 0, 2, 0, 0, 0, 6},
            {0, 6, 0, 0, 0, 0, 2, 8, 0},
            {0, 0, 0, 4, 1, 9, 0, 0, 5},
            {0, 0, 0, 0, 8, 0, 0, 7, 9}
    };

    private static final int[][] SOLUTION = {
            {5, 3, 4, 6, 7, 8, 9, 1, 2},
            {6, 7, 2, 1, 9, 5, 3, 4, 8},
            {1, 9, 8, 3, 4, 2, 5, 6, 7},
            {8, 5, 9, 7, 6, 1, 4, 2, 3},
            {4, 2, 6, 8, 5, 3, 7, 9, 1},
            {7, 1, 3, 9, 2, 4, 8, 5, 6},
            {9, 6, 1, 5, 3, 7, 2, 8, 4},
            {2, 8, 7, 4, 1, 9, 6, 3, 5},
            {3, 4, 5, 2, 8, 6, 1, 7, 9}
    };

    private static int[][] copy(int[][] grid) {
        int[][] result = new int[grid.length][];
        for (int i = 0; i < grid.length; i++) {
            result[i] = grid[i].clone();
        }
        return result;
    }

    private static Solver solver(int[][] grid) {
        int n = grid.length;
        return new Solver(grid, n, (int) Math.sqrt(n));
    }

    /** Checks that every row, column and box contains each number 1..n exactly once. */
    private static void assertValidSolution(int[][] grid) {
        int n = grid.length;
        int box = (int) Math.sqrt(n);
        for (int i = 0; i < n; i++) {
            Set<Integer> row = new HashSet<>();
            Set<Integer> col = new HashSet<>();
            Set<Integer> square = new HashSet<>();
            for (int j = 0; j < n; j++) {
                row.add(grid[i][j]);
                col.add(grid[j][i]);
                square.add(grid[(i / box) * box + j / box][(i % box) * box + j % box]);
            }
            for (int num = 1; num <= n; num++) {
                assertTrue(row.contains(num), "row " + i + " is missing " + num);
                assertTrue(col.contains(num), "column " + i + " is missing " + num);
                assertTrue(square.contains(num), "box " + i + " is missing " + num);
            }
        }
    }

    // --- solve() ---

    @Test
    void solvesKnownPuzzle() {
        Solver solver = solver(copy(PUZZLE));

        assertTrue(solver.solve());
        assertArrayEquals(SOLUTION, solver.getSudoku());
    }

    @Test
    void solveKeepsGivenNumbers() {
        Solver solver = solver(copy(PUZZLE));
        solver.solve();

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (PUZZLE[i][j] != 0) {
                    assertEquals(PUZZLE[i][j], solver.getSudoku()[i][j], "given at " + i + "," + j + " changed");
                }
            }
        }
    }

    @Test
    void solvesEmptyGrid() {
        Solver solver = solver(new int[9][9]);

        assertTrue(solver.solve());
        assertValidSolution(solver.getSudoku());
    }

    @Test
    void alreadySolvedGridStaysUnchanged() {
        Solver solver = solver(copy(SOLUTION));

        assertTrue(solver.solve());
        assertArrayEquals(SOLUTION, solver.getSudoku());
    }

    @Test
    void solveSucceedsWithSingleMissingCell() {
        int[][] grid = copy(SOLUTION);
        grid[4][4] = 0;
        Solver solver = solver(grid);

        assertTrue(solver.solve());
        assertEquals(5, solver.getSudoku()[4][4]);
    }

    @Test
    void returnsFalseForUnsolvablePuzzle() {
        // Row 0 holds 1-8, so cell (0,8) must be 9 - but column 8 already has a 9.
        int[][] grid = new int[9][9];
        grid[0] = new int[]{1, 2, 3, 4, 5, 6, 7, 8, 0};
        grid[4][8] = 9;
        Solver solver = solver(grid);

        assertFalse(solver.solve());
    }

    @Test
    void unsolvablePuzzleIsLeftAsGiven() {
        int[][] grid = new int[9][9];
        grid[0] = new int[]{1, 2, 3, 4, 5, 6, 7, 8, 0};
        grid[4][8] = 9;
        int[][] original = copy(grid);
        Solver solver = solver(grid);

        solver.solve();

        assertArrayEquals(original, solver.getSudoku());
    }

    @Test
    void solves4x4Grid() {
        int[][] grid = {
                {1, 0, 0, 0},
                {0, 0, 3, 0},
                {0, 4, 0, 0},
                {0, 0, 0, 2}
        };
        Solver solver = solver(grid);

        assertTrue(solver.solve());
        assertValidSolution(solver.getSudoku());
        assertEquals(1, solver.getSudoku()[0][0]);
        assertEquals(2, solver.getSudoku()[3][3]);
    }

    // --- rule checks ---

    @Test
    void unUsedInRow() {
        Solver solver = solver(copy(PUZZLE));

        assertFalse(solver.unUsedInRow(0, 5));
        assertFalse(solver.unUsedInRow(0, 7));
        assertTrue(solver.unUsedInRow(0, 1));
    }

    @Test
    void unUsedInCol() {
        Solver solver = solver(copy(PUZZLE));

        assertFalse(solver.unUsedInCol(0, 8));
        assertFalse(solver.unUsedInCol(0, 4));
        assertTrue(solver.unUsedInCol(0, 9));
    }

    @Test
    void unUsedInBox() {
        Solver solver = solver(copy(PUZZLE));

        // top-left box contains 5 3 6 9 8
        assertFalse(solver.unUsedInBox(0, 0, 9));
        assertTrue(solver.unUsedInBox(0, 0, 1));
        // centre box contains 6 8 3 2
        assertFalse(solver.unUsedInBox(3, 3, 2));
        assertTrue(solver.unUsedInBox(3, 3, 1));
    }

    @Test
    void checkIfSafeCombinesRowColumnAndBox() {
        Solver solver = solver(copy(PUZZLE));

        assertTrue(solver.checkIfSafe(0, 2, 4));  // correct value for (0,2)
        assertFalse(solver.checkIfSafe(0, 2, 7)); // 7 already in row 0
        assertFalse(solver.checkIfSafe(0, 2, 6)); // 6 already in box (and not in row/col 2)
        assertFalse(solver.checkIfSafe(0, 2, 8)); // 8 already in column 2
    }
}
