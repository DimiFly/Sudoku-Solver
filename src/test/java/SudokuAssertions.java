import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Shared test helpers for sudoku grids. */
final class SudokuAssertions {

    private SudokuAssertions() {
    }

    /** Checks that every row, column and box contains each number 1..n exactly once. */
    static void assertValidSolution(int[][] grid) {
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

    static int[][] copy(int[][] grid) {
        int[][] result = new int[grid.length][];
        for (int i = 0; i < grid.length; i++) {
            result[i] = grid[i].clone();
        }
        return result;
    }

    static int countZeros(int[][] grid) {
        int zeros = 0;
        for (int[] row : grid) {
            for (int value : row) {
                if (value == 0) {
                    zeros++;
                }
            }
        }
        return zeros;
    }
}
