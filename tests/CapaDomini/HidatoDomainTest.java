package CapaDomini;

import CapaDomini.Misc.Position;
import CapaDomini.Misc.PositionValue;
import CapaDomini.Misc.Utils;
import CapaDomini.Partida.Difficulty;
import CapaDomini.Rank.Ranking;
import CapaDomini.Rank.RankingEntry;
import CapaDomini.Tauler.Cell;
import CapaDomini.Tauler.DifficultyController;
import CapaDomini.Tauler.GeneratorController;
import CapaDomini.Tauler.Hidato;
import CapaDomini.Tauler.HidatoController;
import CapaDomini.Tauler.HidatoSet;
import CapaDomini.Tauler.SolverController;
import CapaDomini.Tauler.SolverControllerStop;
import CapaDomini.Tauler.Type;

import java.util.ArrayList;
import java.util.Date;

/**
 * Automated domain, validation, solver, generator, difficulty, and ranking tests for Hidato.
 */
public final class HidatoDomainTest {

    private static int passed = 0;

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Assertion failed: " + message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private static void runTest(String name, Runnable body) {
        body.run();
        passed++;
        System.out.println("PASS: " + name);
    }

    public static void main(String[] args) {
        runTest("Position and PositionValue geometry and Chebyshev reachability", () -> {
            Position p1 = new Position(1, 2);
            Position p2 = new Position(4, 0);
            assertEquals(new Position(5, 2), Position.add(p1, p2), "Position.add");
            assertEquals(new Position(-1, -2), Position.symmetric(p1), "Position.symmetric");
            assertEquals(3, Position.norm(new Position(-3, 2)), "Chebyshev norm");
            assertEquals(3, Position.distance(p1, p2), "Chebyshev distance");
            assertTrue(Position.notEnoughDistance(1, p1, 3, p2), "distance 3 > |1-3| is unreachable");
            assertTrue(!Position.notEnoughDistance(1, p1, 4, p2), "distance 3 <= |1-4| is reachable");

            PositionValue pv1 = new PositionValue(0, 0, 1);
            PositionValue pv2 = PositionValue.addValue(pv1, new Position(1, 1));
            assertEquals(1, pv2.getX(), "addValue x");
            assertEquals(1, pv2.getY(), "addValue y");
            assertEquals(2, pv2.getValue(), "addValue increments value");
            assertTrue(!PositionValue.notEnoughDistance(pv1, pv2), "adjacent values reachable");
        });

        runTest("Hidato deep copy, Cell utilities, and HidatoController validation", () -> {
            Hidato h = new Hidato(3, 3);
            assertEquals(3, h.getSizeX(), "sizeX");
            assertEquals(3, h.getSizeY(), "sizeY");
            assertEquals(1, h.getCell(0, 0).getVal(), "origin default value");
            assertEquals(Type.GIVEN, h.getCell(0, 0).getType(), "origin type");
            assertEquals(9, h.getCell(2, 2).getVal(), "final default value");
            assertEquals(Type.GIVEN, h.getCell(2, 2).getType(), "final type");

            HidatoController ctrl = new HidatoController(h);
            assertEquals(9, ctrl.countValidCells(), "all 9 cells valid");
            assertTrue(ctrl.hasOrigin(), "hasOrigin true");
            assertTrue(ctrl.hasFinal(), "hasFinal true");
            assertTrue(!ctrl.isSolved(), "unfilled board is not solved");

            // Deep copy isolation
            Hidato copy = new Hidato(h);
            copy.setCell(0, 1, new Cell(2, Type.BLANK));
            assertEquals(0, h.getCell(0, 1).getVal(), "original unaffected by copy mutation");

            // Utils helpers
            Cell blank = new Cell(5, Type.BLANK);
            assertEquals(5, Utils.toInt(blank), "toInt returns value for BLANK");
            assertEquals(0, Utils.toIntZero(blank), "toIntZero returns 0 for BLANK");
            Utils.blankToGiven(blank);
            assertEquals(Type.GIVEN, blank.getType(), "blankToGiven promotes non-zero BLANK");
            assertEquals(-1, Utils.toInt(new Cell(0, Type.VOID)), "toInt returns -1 for VOID");

            Utils.clean(copy);
            assertEquals(0, copy.getCell(0, 1).getVal(), "Utils.clean zeroes BLANK cells");
            assertEquals(1, copy.getCell(0, 0).getVal(), "Utils.clean preserves GIVEN cells");
        });

        runTest("SolverController solves 3x3 and 4x4 puzzles with GIVEN clues and VOID holes", () -> {
            // 3x3 puzzle with a VOID hole at (0, 2) -> 8 valid cells (1..8)
            // 1 _ #
            // _ 4 _
            // _ _ 8
            Hidato puzzle = new Hidato(3, 3);
            puzzle.setCell(0, 2, new Cell(0, Type.VOID));
            puzzle.setCell(1, 1, new Cell(4, Type.GIVEN));
            puzzle.setCell(2, 2, new Cell(8, Type.GIVEN));

            SolverController solver = new SolverController();
            assertTrue(solver.solve(puzzle), "3x3 puzzle with VOID hole must be solvable");
            Hidato solved = solver.getHidato(puzzle);
            HidatoController solvedCtrl = new HidatoController(solved);

            assertEquals(8, solvedCtrl.countValidCells(), "valid cell count preserved");
            assertTrue(solvedCtrl.isSolved(), "solved Hidato must satisfy HidatoController.isSolved()");
            assertEquals(Type.VOID, solved.getCell(0, 2).getType(), "VOID hole preserved");
            assertEquals(Type.GIVEN, solved.getCell(1, 1).getType(), "GIVEN clue type preserved");
            assertEquals(4, solved.getCell(1, 1).getVal(), "GIVEN clue value preserved");
            assertEquals(Type.BLANK, solved.getCell(0, 1).getType(), "BLANK cell type preserved");
            assertTrue(solved.getCell(0, 1).getVal() >= 2 && solved.getCell(0, 1).getVal() <= 7, "BLANK filled");

            // 4x4 puzzle with sparse givens
            Hidato h4 = new Hidato(4, 4);
            h4.setCell(1, 2, new Cell(6, Type.GIVEN));
            h4.setCell(2, 1, new Cell(11, Type.GIVEN));
            assertTrue(solver.solve(h4), "4x4 puzzle must be solvable");
            Hidato solved4 = solver.getHidato(h4);
            assertTrue(new HidatoController(solved4).isSolved(), "4x4 solved board must pass validation");
        });

        runTest("SolverController rejects unsolvable puzzles and honors SolverControllerStop", () -> {
            // Impossible distance: 1 at (0,0), 2 at (2,2) -> Chebyshev distance 2 > 1
            Hidato impossible = new Hidato(3, 3);
            impossible.setCell(2, 2, new Cell(2, Type.GIVEN));
            impossible.setCell(0, 2, new Cell(9, Type.GIVEN));

            SolverController solver = new SolverController();
            assertTrue(!solver.solve(impossible), "unreachable consecutive clue must be unsolvable");

            // Disconnected board split by a vertical VOID wall
            Hidato split = new Hidato(3, 3);
            split.setCell(0, 1, new Cell(0, Type.VOID));
            split.setCell(1, 1, new Cell(0, Type.VOID));
            split.setCell(2, 1, new Cell(0, Type.VOID));
            split.setCell(2, 2, new Cell(6, Type.GIVEN));
            assertTrue(!solver.solve(split), "disconnected board must be unsolvable");

            // Verify stop flag lifecycle
            SolverControllerStop.stop();
            assertTrue(SolverControllerStop.isStopped(), "stop() sets stopped flag");
            SolverControllerStop.allow();
            assertTrue(!SolverControllerStop.isStopped(), "allow() clears stopped flag");
        });

        runTest("SolverController.getHint returns valid hint for solvable puzzle and null for unsolvable", () -> {
            Hidato puzzle = new Hidato(3, 3);
            SolverController solver = new SolverController();
            ArrayList<Integer> hint = solver.getHint(puzzle);
            assertTrue(hint != null && hint.size() == 3, "hint returns [x, y, val]");
            int hx = hint.get(0);
            int hy = hint.get(1);
            int hval = hint.get(2);
            assertEquals(Type.BLANK, puzzle.getCell(hx, hy).getType(), "hint targets a BLANK cell");
            assertTrue(hval > 1 && hval < 9, "hint value lies strictly between start and finish");

            // Applying hint keeps puzzle solvable
            puzzle.setCell(hx, hy, new Cell(hval, Type.GIVEN));
            assertTrue(solver.solve(puzzle), "applying hint preserves solvability");

            Hidato unsolvable = new Hidato(3, 3);
            unsolvable.setCell(2, 2, new Cell(2, Type.GIVEN));
            unsolvable.setCell(0, 2, new Cell(9, Type.GIVEN));
            assertEquals(null, solver.getHint(unsolvable), "unsolvable puzzle yields null hint");
        });

        runTest("GeneratorController generates valid solvable boards and DifficultyController scores them", () -> {
            GeneratorController gen = new GeneratorController();
            Hidato generated = gen.generateHidato(4, 4);
            assertTrue(generated != null, "generator produces 4x4 Hidato");
            HidatoController ctrl = new HidatoController(generated);
            assertTrue(ctrl.hasOrigin(), "generated board has origin 1");
            assertTrue(ctrl.hasFinal(), "generated board has final value");
            assertTrue(ctrl.isSolved(), "generated board contains a valid solution path");

            // Clearing BLANK cells yields a puzzle solvable by SolverController
            Hidato playable = new Hidato(generated);
            Utils.clean(playable);
            SolverController solver = new SolverController();
            assertTrue(solver.solve(playable), "cleaned generated Hidato must be solvable");
            assertTrue(new HidatoController(solver.getHidato(playable)).isSolved(), "solved generated Hidato valid");

            DifficultyController diffCtrl = new DifficultyController();
            double score = diffCtrl.getDifficultyAsDouble(playable);
            Difficulty diff = diffCtrl.getDifficulty(playable);
            assertTrue(Double.isFinite(score) && score >= 0.0, "difficulty score is finite and non-negative");
            assertTrue(diff != null, "difficulty enum is non-null");
        });

        runTest("HidatoSet and Ranking maintain repository and top-N descending score order", () -> {
            HidatoSet set = new HidatoSet();
            Hidato h1 = new Hidato(3, 3);
            h1.setBoardName("alpha");
            Hidato h2 = new Hidato(4, 4);
            h2.setBoardName("beta");

            set.addHidato(h1);
            set.addHidato(h2);
            set.addHidato(h1); // duplicate name must be ignored
            assertEquals(2, set.getTotalHidatos(), "total hidatos ignores duplicate board name");
            assertEquals("alpha", set.getHidatoByName("alpha").getBoardName(), "lookup by name");
            set.deleteHidatoByName("alpha");
            assertEquals(1, set.getTotalHidatos(), "size after delete");
            assertEquals(null, set.getHidatoByName("alpha"), "deleted board absent");

            Ranking ranking = new Ranking(Difficulty.MEDIUM);
            Date now = new Date();
            for (int score = 10; score <= 250; score += 10) {
                ranking.addRankingEntry(new RankingEntry(now, "user" + score, score));
            }
            assertEquals(Ranking.getMaxSize(), ranking.getSize(), "ranking capped at max size 20");
            assertEquals(250, ranking.get(0).getScore(), "highest score first");
            assertEquals(60, ranking.get(Ranking.getMaxSize() - 1).getScore(), "lowest retained score last");
            for (int i = 0; i + 1 < ranking.getSize(); i++) {
                assertTrue(
                        ranking.get(i).getScore() >= ranking.get(i + 1).getScore(),
                        "ranking strictly non-increasing"
                );
            }
        });

        System.out.println("All " + passed + " FIB_PROP Hidato tests passed.");
    }
}
