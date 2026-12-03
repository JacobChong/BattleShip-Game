/**
* Lead Author(s): Jacob Chong
* Other Contributors:
* Full name; student ID or contact information if not in class
* <<Add additional contributors (mentors, tutors, friends) here, with contact information>>
*
* References:
* Morelli, R., & Walde, R. (2016).
* Java, Java, Java: Object-Oriented Problem Solving
* https://open.umn.edu/opentextbooks/textbooks/java-java-java-object-oriented-problem-solving
*
* <<Add more references here>>
*
* Version: 2026-11-11
*/
package battleship;

import java.util.HashSet;
import java.util.Random;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Purpose: The responsibility of Week4Tests is to run the checks for this week
 */


public class Week4Tests
{
    public static void main(String[] args)
    {
        try
        {
            testRecursivePlacement();

            testInvalidPlacement();

            testSaveLoad();

            testInvalidFiles();

            System.out.println(
                "\nAll Week 4 checks passed.");
        }
        catch (Exception problem)
        {
            System.err.println(
                "TEST FAILED: " + problem.getMessage());

            problem.printStackTrace();
        }
    }

    /**
     * Test computer fleet placement with different
     * random number generators.
     */
    private static void testRecursivePlacement()
    {
        for (int seed = 0; seed < 50; seed++)
        {
            BattleshipGame game =
                new BattleshipGame(new Random(seed));

            if (!game.getComputerBoard().isFleetReady())
            {
                throw new IllegalStateException(
                    "Computer fleet placement failed.");
            }
        }

        check(true,
            "Recursive placement works with 50 random seeds");
    }

    /**
     * Test overlapping and out-of-bounds ships.
     */
    private static void testInvalidPlacement()
            throws Exception
    {
        Board board = new Board();

        board.placeShip(
            new Ship("Carrier", 5),
            new Coordinate(0, 0), false);

        boolean overlapRejected = false;

        try
        {
            board.placeShip(
                new Ship("Destroyer", 2),
                new Coordinate(0, 0), false);
        }
        catch (InvalidPlacementException problem)
        {
            overlapRejected = true;
        }

        check(overlapRejected,
            "Overlapping ships are rejected");

        boolean boundsRejected = false;

        try
        {
            board.placeShip(
                new Ship("Battleship", 4),
                new Coordinate(9, 9), false);
        }
        catch (InvalidPlacementException problem)
        {
            boundsRejected = true;
        }

        check(boundsRejected,
            "Out-of-bounds placement is rejected");
    }

    /**
     * Create a game with both fleets ready.
     */
    private static BattleshipGame createGame()
            throws Exception
    {
        BattleshipGame game =
            new BattleshipGame(new Random(191));

        String[] names =
        {
            "Carrier",
            "Battleship",
            "Cruiser",
            "Submarine",
            "Destroyer"
        };

        int[] lengths = {5, 4, 3, 3, 2};

        for (int index = 0;
                index < lengths.length; index++)
        {
            game.placeHumanShip(
                new Ship(names[index], lengths[index]),
                new Coordinate(index, 0), false);
        }

        game.startGame();

        return game;
    }

    /**
     * Test that a saved game can be restored.
     */
    private static void testSaveLoad()
            throws Exception
    {
        BattleshipGame original = createGame();

        original.humanAttack(new Coordinate(9, 9));

        original.computerAttack();

        original.humanAttack(new Coordinate(8, 8));

        Path firstFile =
            Files.createTempFile("battleship", ".txt");

        Path secondFile =
            Files.createTempFile("battleship-copy", ".txt");

        try
        {
            GameFileManager.saveGame(original, firstFile);

            check(Files.size(firstFile) > 0,
                "Game is saved to a text file");

            BattleshipGame loaded =
                GameFileManager.loadGame(firstFile);

            check(loaded.isGameStarted(),
                "Game started status is restored");

            check(original.isHumanTurn()
                    == loaded.isHumanTurn(),
                "Player turn is restored");

            check(original.getAttackHistory().equals(
                    loaded.getAttackHistory()),
                "Attack history is restored");

            check(original.getLastHumanAttack().equals(
                    loaded.getLastHumanAttack()),
                "Last human attack is restored");

            check(original.getLastComputerAttack().equals(
                    loaded.getLastComputerAttack()),
                "Last computer attack is restored");

            boolean sameResults = true;

            for (int row = 0; row < Board.SIZE; row++)
            {
                for (int col = 0; col < Board.SIZE; col++)
                {
                    Coordinate position =
                        new Coordinate(row, col);

                    if (original.getHumanBoard()
                            .getShotResult(position)
                        != loaded.getHumanBoard()
                            .getShotResult(position))
                    {
                        sameResults = false;
                    }

                    if (original.getComputerBoard()
                            .getShotResult(position)
                        != loaded.getComputerBoard()
                            .getShotResult(position))
                    {
                        sameResults = false;
                    }
                }
            }

            check(sameResults,
                "Hits and misses are restored");

            check(original.getWinnerName().equals(
                    loaded.getWinnerName()),
                "Winner status is restored");

            GameFileManager.saveGame(loaded, secondFile);

            check(Files.readAllLines(firstFile).equals(
                    Files.readAllLines(secondFile)),
                "Save/load round trip produces equivalent files");

            // Finish the game by attacking all enemy ship cells.
            if (!original.isHumanTurn())
            {
                original.computerAttack();
            }

            for (Ship ship :
                    original.getComputerBoard().getShips())
            {
                for (Coordinate cell : ship.getCells())
                {
                    if (original.isGameOver())
                    {
                        break;
                    }

                    if (original.getComputerBoard()
                            .getShotResult(cell)
                            == ShotResult.UNTRIED)
                    {
                        original.humanAttack(cell);

                        if (!original.isGameOver())
                        {
                            original.computerAttack();
                        }
                    }
                }
            }

            check(original.isGameOver(),
                "Game ends when a fleet is destroyed");

            GameFileManager.saveGame(original, firstFile);

            BattleshipGame finishedGame =
                GameFileManager.loadGame(firstFile);

            check(finishedGame.isGameOver(),
                "Finished game status is restored");

            check(original.getWinnerName().equals(
                    finishedGame.getWinnerName()),
                "Winning player is restored");
        }
        finally
        {
            Files.deleteIfExists(firstFile);
            Files.deleteIfExists(secondFile);
        }

        check(!Files.exists(firstFile)
                && !Files.exists(secondFile),
            "Temporary save files can be deleted");
    }

    /**
     * Test invalid, missing and incomplete files.
     */
    private static void testInvalidFiles()
            throws Exception
    {
        BattleshipGame currentGame = createGame();

        currentGame.humanAttack(new Coordinate(9, 9));

        currentGame.computerAttack();

        Path directory =
            Files.createTempDirectory("battleship-tests");

        Path validFile = directory.resolve("valid.txt");

        Path invalidFile = directory.resolve("invalid.txt");

        try
        {
            GameFileManager.saveGame(
                currentGame, validFile);

            List<String> original =
                Files.readAllLines(validFile);

            expectLoadFailure(
                directory.resolve("missing.txt"),
                "Missing file is rejected");

            ArrayList<String> invalidVersion =
                new ArrayList<String>(original);

            invalidVersion.set(0, "BATTLESHIP 99");

            Files.write(invalidFile, invalidVersion);

            expectLoadFailure(invalidFile,
                "Invalid file version is rejected");

            ArrayList<String> overlap =
                new ArrayList<String>(original);

            String[] firstShip =
                overlap.get(3).split("\t");

            String[] secondShip =
                overlap.get(4).split("\t");

            secondShip[2] = firstShip[2];
            secondShip[3] = firstShip[3];

            overlap.set(4,
                String.join("\t", secondShip));

            Files.write(invalidFile, overlap);

            expectLoadFailure(invalidFile,
                "Overlapping saved ships are rejected");

            ArrayList<String> badCoordinates =
                new ArrayList<String>(original);

            String[] ship =
                badCoordinates.get(3).split("\t");

            ship[2] = "99";

            badCoordinates.set(3,
                String.join("\t", ship));

            Files.write(invalidFile, badCoordinates);

            expectLoadFailure(invalidFile,
                "Invalid saved coordinates are rejected");

            ArrayList<String> truncated =
                new ArrayList<String>(original);

            truncated.remove(truncated.size() - 1);

            Files.write(invalidFile, truncated);

            expectLoadFailure(invalidFile,
                "Truncated file is rejected");

            BattleshipGame previousGame = currentGame;

            boolean loadFailed = false;

            try
            {
                currentGame =
                    GameFileManager.loadGame(invalidFile);
            }
            catch (IOException problem)
            {
                loadFailed = true;
            }

            check(loadFailed
                    && currentGame == previousGame,
                "Failed load preserves the current game");

            GameFileManager.saveGame(
                currentGame, invalidFile);

            check(original.equals(
                    Files.readAllLines(invalidFile)),
                "Current game state remains unchanged");
        }
        finally
        {
            Files.deleteIfExists(validFile);
            Files.deleteIfExists(invalidFile);
            Files.deleteIfExists(directory);
        }
    }

    /**
     * Confirm that an invalid file cannot be loaded.
     */
    private static void expectLoadFailure(
            Path path, String description)
            throws Exception
    {
        boolean rejected = false;

        try
        {
            GameFileManager.loadGame(path);
        }
        catch (IOException problem)
        {
            rejected = true;
        }

        check(rejected, description);
    }

    /**
     * Display the result of a test.
     */
    private static void check(
            boolean condition, String description)
    {
        if (!condition)
        {
            throw new IllegalStateException(description);
        }

        System.out.println("PASS: " + description);
    }
}