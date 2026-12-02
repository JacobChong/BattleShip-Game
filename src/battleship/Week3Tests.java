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

/**
 * Purpose: The responsibility of Week3Tests is to run the checks for this week
 */
public class Week3Tests
{
    public static void main(String[] args)
    {
        try
        {
            BattleshipGame game = new BattleshipGame(new Random(191));
            check(game.getComputerBoard().isFleetReady(),
                "Computer automatically places five ships");
            check(!game.isGameStarted(), "Game waits for human fleet");

            expectIllegalState(new Runnable()
            {
                public void run()
                {
                    game.startGame();
                }
            }, "Cannot start without human fleet");

            int[] lengths = {5, 4, 3, 3, 2};
            String[] names = {"Carrier", "Battleship", "Cruiser", "Submarine", "Destroyer"};

            for (int index = 0; index < lengths.length; index++)
            {
                game.placeHumanShip(new Ship(names[index], lengths[index]),
                    new Coordinate(index, 0), false);
            }

            check(game.getHumanBoard().isFleetReady(), "Human fleet is ready");
            game.startGame();
            check(game.isHumanTurn(), "Human takes the first turn");

            expectIllegalState(new Runnable()
            {
                public void run()
                {
                    game.computerAttack();
                }
            }, "Computer cannot attack out of turn");

            Coordinate first = new Coordinate(9, 9);
            ShotResult humanResult = game.humanAttack(first);
            check(humanResult != ShotResult.UNTRIED, "Human attack is resolved");
            check(!game.isHumanTurn(), "Turn passes to computer");

            game.computerAttack();
            check(game.isHumanTurn(), "Turn returns to human");
            check(game.getLastComputerAttack() != null, "Computer chooses a target");

            boolean rejected = false;

            try
            {
                game.humanAttack(first);
            }
            catch (IllegalArgumentException expected)
            {
                rejected = true;
            }

            check(rejected && game.isHumanTurn(),
                "Repeated attack is rejected without losing turn");

            HashSet<Coordinate> computerTargets = new HashSet<Coordinate>();
            computerTargets.add(game.getLastComputerAttack());

            // Sink all computer ships, alternating turns as required.
            for (Ship ship : game.getComputerBoard().getShips())
            {
                for (Coordinate cell : ship.getCells())
                {
                    if (game.getComputerBoard().getShotResult(cell) != ShotResult.UNTRIED)
                    {
                        continue;
                    }

                    check(game.isHumanTurn(), "Human turn available");
                    game.humanAttack(cell);

                    if (!game.isGameOver())
                    {
                        game.computerAttack();
                        check(computerTargets.add(game.getLastComputerAttack()),
                            "Computer never repeats an attack");
                    }
                }
            }

            check(game.isGameOver(), "Game ends when all enemy ships sink");
            check(game.getWinnerName().equals("Human"), "Winner is the human");

            expectIllegalState(new Runnable()
            {
                public void run()
                {
                    game.computerAttack();
                }
            }, "No attacks after game over");

            System.out.println("\nAll Week 3 checks passed.");
        }
        catch (Exception problem)
        {
            System.err.println("TEST FAILED: " + problem.getMessage());
            problem.printStackTrace();
            System.exit(1);
        }
    }

    private static void check(boolean condition, String description)
    {
        if (!condition)
        {
            throw new IllegalStateException(description);
        }

        System.out.println("PASS: " + description);
    }

    private static void expectIllegalState(Runnable action, String description)
    {
        boolean rejected = false;

        try
        {
            action.run();
        }
        catch (IllegalStateException expected)
        {
            rejected = true;
        }

        check(rejected, description);
    }
}