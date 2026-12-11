import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CreatorTest {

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

    // --- generating a full sudoku (random, so repeated) ---

    @RepeatedTest(20)
    void createsValidCompleteSudoku() {
        Creator creator = new Creator(9, 3, 0);

        SudokuAssertions.assertValidSolution(creator.getSudoku());
    }

    @RepeatedTest(20)
    void diagonalBoxesEachContainOneToNine() {
        Creator creator = new Creator(9, 3, 0);
        int[][] sudoku = creator.getSudoku();

        for (int box = 0; box < 3; box++) {
            Set<Integer> numbers = new HashSet<>();
            for (int x = 0; x < 3; x++) {
                for (int y = 0; y < 3; y++) {
                    numbers.add(sudoku[box * 3 + x][box * 3 + y]);
                }
            }
            assertEquals(Set.of(1, 2, 3, 4, 5, 6, 7, 8, 9), numbers, "diagonal box " + box);
        }
    }

    @Test
    void generatesDifferentSudokus() {
        // Two random sudokus being identical is practically impossible.
        int[][] first = new Creator(9, 3, 0).getSudoku();
        int[][] second = new Creator(9, 3, 0).getSudoku();

        assertFalse(java.util.Arrays.deepEquals(first, second));
    }

    // --- makeHoles() ---

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 17, 40, 64, 81})
    void makeHolesRemovesExactlyTheRequestedNumberOfCells(int holes) {
        Creator creator = new Creator(9, 3, holes);

        int[][] puzzle = creator.makeHoles(SudokuAssertions.copy(creator.getSudoku()));

        assertEquals(holes, SudokuAssertions.countZeros(puzzle));
    }

    @RepeatedTest(10)
    void makeHolesOnlyRemovesNumbers() {
        Creator creator = new Creator(9, 3, 40);
        int[][] full = SudokuAssertions.copy(creator.getSudoku());

        int[][] puzzle = creator.makeHoles(SudokuAssertions.copy(full));

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (puzzle[i][j] != 0) {
                    assertEquals(full[i][j], puzzle[i][j], "cell " + i + "," + j + " was changed");
                }
            }
        }
    }

    @RepeatedTest(10)
    void puzzleWithHolesCanBeSolved() {
        Creator creator = new Creator(9, 3, 64); // most holes the slider allows
        int[][] puzzle = creator.makeHoles(SudokuAssertions.copy(creator.getSudoku()));

        Solver solver = new Solver(puzzle, 9, 3);

        assertTrue(solver.solve());
        SudokuAssertions.assertValidSolution(solver.getSudoku());
    }

    // --- checkIfSafe() as used by the Check button on a filled-in grid ---

    @Test
    void checkIfSafeAcceptsEveryCellOfACorrectSolution() {
        Creator creator = new Creator(9, 3, 0);

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                assertTrue(creator.checkIfSafe(i, j, SOLUTION[i][j], SOLUTION), "cell " + i + "," + j);
            }
        }
    }

    @Test
    void checkIfSafeRejectsDuplicateInRow() {
        Creator creator = new Creator(9, 3, 0);
        int[][] grid = SudokuAssertions.copy(SOLUTION);
        grid[0][8] = 5; // 5 is already at (0,0)

        assertFalse(creator.checkIfSafe(0, 8, 5, grid));
    }

    @Test
    void checkIfSafeRejectsDuplicateInColumn() {
        Creator creator = new Creator(9, 3, 0);
        int[][] grid = SudokuAssertions.copy(SOLUTION);
        grid[8][0] = 5; // 5 is already at (0,0)

        assertFalse(creator.checkIfSafe(8, 0, 5, grid));
    }

    @Test
    void checkIfSafeRejectsDuplicateInBoxOnly() {
        Creator creator = new Creator(9, 3, 0);
        int[][] grid = new int[9][9];
        grid[0][0] = 7;
        grid[1][1] = 7; // same box, different row and column

        assertFalse(creator.checkIfSafe(1, 1, 7, grid));
    }

    // --- checkIfAlreadyUsed() ---

    @Test
    void checkIfAlreadyUsed() {
        Creator creator = new Creator(9, 3, 0);
        int[][] box = {{1, 2, 3}, {4, 0, 0}, {0, 0, 0}};

        assertTrue(creator.checkIfAlreadyUsed(4, box));
        assertFalse(creator.checkIfAlreadyUsed(9, box));
    }
}
