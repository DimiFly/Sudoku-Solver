import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test: IO and Solver working together with real files,
 * following the same steps as the Load and Solve buttons in ViewController.
 */
class SudokuFileIT {

    private static final String PUZZLE_FILE =
            "5 3 0 0 7 0 0 0 0 \n" +
            "6 0 0 1 9 5 0 0 0 \n" +
            "0 9 8 0 0 0 0 6 0 \n" +
            "8 0 0 0 6 0 0 0 3 \n" +
            "4 0 0 8 0 3 0 0 1 \n" +
            "7 0 0 0 2 0 0 0 6 \n" +
            "0 6 0 0 0 0 2 8 0 \n" +
            "0 0 0 4 1 9 0 0 5 \n" +
            "0 0 0 0 8 0 0 7 9 \n";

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

    @TempDir
    Path tempDir;

    private final IO io = new IO();
    private final File tempSudoku = new File("Sudokus", "temp.sudoku");
    private boolean sudokusDirExisted;
    private byte[] tempSudokuBackup;

    // IO always uses Sudokus/temp.sudoku in the working directory:
    // keep whatever was there before and put it back afterwards.
    @BeforeEach
    void backUpTempFile() throws IOException {
        sudokusDirExisted = tempSudoku.getParentFile().exists();
        tempSudokuBackup = tempSudoku.exists() ? Files.readAllBytes(tempSudoku.toPath()) : null;
    }

    @AfterEach
    void restoreTempFile() throws IOException {
        if (tempSudokuBackup != null) {
            Files.write(tempSudoku.toPath(), tempSudokuBackup);
        } else {
            Files.deleteIfExists(tempSudoku.toPath());
            if (!sudokusDirExisted) {
                Files.deleteIfExists(tempSudoku.getParentFile().toPath());
            }
        }
    }

    @Test
    void loadFileThenSolve() throws IOException {
        Path puzzle = tempDir.resolve("puzzle.sudoku");
        Files.writeString(puzzle, PUZZLE_FILE);

        // Load button: read the chosen file and store it as the temp sudoku
        io.outputTempSudoku(io.inputSudoku(puzzle.toString()));
        assertTrue(tempSudoku.exists(), "Sudokus/temp.sudoku should have been created");

        // Solve button: read the temp sudoku and solve it
        Solver solver = new Solver(io.inputTempSudoku(), 9, 3);
        assertTrue(solver.solve());
        assertArrayEquals(SOLUTION, solver.getSudoku());
    }

    @Test
    void solvedSudokuSurvivesWriteAndReload() {
        Solver solver = new Solver(io.inputSudoku(writePuzzle()), 9, 3);
        solver.solve();

        io.outputTempSudoku(solver.getSudoku());

        assertArrayEquals(SOLUTION, io.inputTempSudoku());
    }

    @Test
    void fileWrittenByAppCanBeLoadedAgain() {
        int[][] original = io.inputSudoku(writePuzzle());
        io.outputTempSudoku(original);

        // The temp file uses the same format as saved .sudoku files
        int[][] reloaded = io.inputSudoku(tempSudoku.getPath());

        assertArrayEquals(original, reloaded);
    }

    @Test
    void missingFileReturnsNull() {
        assertNull(io.inputSudoku(tempDir.resolve("does-not-exist.sudoku").toString()));
    }

    private String writePuzzle() {
        try {
            Path puzzle = tempDir.resolve("puzzle.sudoku");
            Files.writeString(puzzle, PUZZLE_FILE);
            return puzzle.toString();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
