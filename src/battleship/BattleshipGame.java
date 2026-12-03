/**
* Lead Author(s):Jacob Chong
* 
* <<Add additional lead authors here>>
*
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
* Version: November 2026
*/
package battleship;

import java.util.ArrayList;
import java.util.Random;

/**
 * Purpose: The responsibility of BattleshipGame is to coordinate the two players, turns, and win conditions
 * This class contains game logic, not GUI code
 */
public final class BattleshipGame
{
    private final HumanPlayer human;
    private final ComputerPlayer computer;

    private boolean started;
    private boolean humanTurn;

    private Player winner;

    private Coordinate lastHumanAttack;
    private Coordinate lastComputerAttack;

    private final ArrayList<Coordinate> attackHistory;

    public BattleshipGame()
    {
        this(new Random());
    }

    public BattleshipGame(Random random)
    {
        this(random, true);
    }

    /**
     * Construct a game with or without automatic
     * computer ship placement.
     */
    BattleshipGame(Random random, boolean placeComputerFleet)
    {
        human = new HumanPlayer("Human");
        computer = new ComputerPlayer("Computer", random);

        if (placeComputerFleet)
        {
            computer.placeFleet();
        }

        started = false;
        humanTurn = true;
        winner = null;

        lastHumanAttack = null;
        lastComputerAttack = null;

        attackHistory = new ArrayList<Coordinate>();
    }

    public Board getHumanBoard()
    {
        return human.getBoard();
    }

    public Board getComputerBoard()
    {
        return computer.getBoard();
    }

    public void placeHumanShip(
            Ship ship, Coordinate start, boolean vertical)
            throws InvalidPlacementException
    {
        if (started)
        {
            throw new IllegalStateException(
                "Ships cannot be placed after the game starts.");
        }

        human.getBoard().placeShip(ship, start, vertical);
    }

    public void startGame()
    {
        if (started)
        {
            throw new IllegalStateException(
                "The game has already started.");
        }

        if (!human.getBoard().isFleetReady()
                || !computer.getBoard().isFleetReady())
        {
            throw new IllegalStateException(
                "Place all five ships before starting.");
        }

        started = true;
        humanTurn = true;
    }

    public ShotResult humanAttack(Coordinate position)
    {
        requireTurn(true);

        human.setNextAttack(position);

        Coordinate target =
            human.chooseAttack(computer.getBoard());

        ShotResult result =
            computer.getBoard().receiveAttack(target);

        lastHumanAttack = target;

        attackHistory.add(target);

        if (computer.getBoard().allSunk())
        {
            winner = human;
        }
        else
        {
            humanTurn = false;
        }

        return result;
    }

    public ShotResult computerAttack()
    {
        requireTurn(false);

        Coordinate target =
            computer.chooseAttack(human.getBoard());

        return computerAttackAt(target);
    }

    /**
     * Resolve a computer attack at a specified position.
     * Also used when restoring a saved game.
     */
    ShotResult computerAttackAt(Coordinate target)
    {
        requireTurn(false);

        if (target == null)
        {
            throw new IllegalArgumentException(
                "An attack coordinate is required.");
        }

        if (human.getBoard().getShotResult(target)
                != ShotResult.UNTRIED)
        {
            throw new IllegalArgumentException(
                "That position was already attacked.");
        }

        ShotResult result =
            human.getBoard().receiveAttack(target);

        lastComputerAttack = target;

        attackHistory.add(target);

        if (human.getBoard().allSunk())
        {
            winner = computer;
        }
        else
        {
            humanTurn = true;
        }

        return result;
    }

    /**
     * Return a copy of the recorded attacks.
     */
    public ArrayList<Coordinate> getAttackHistory()
    {
        return new ArrayList<Coordinate>(attackHistory);
    }

    public boolean isGameStarted()
    {
        return started;
    }

    public boolean isHumanTurn()
    {
        return started && winner == null && humanTurn;
    }

    public boolean isGameOver()
    {
        return winner != null;
    }

    public String getWinnerName()
    {
        if (winner == null)
        {
            return "";
        }

        return winner.getName();
    }

    public Coordinate getLastHumanAttack()
    {
        return lastHumanAttack;
    }

    public Coordinate getLastComputerAttack()
    {
        return lastComputerAttack;
    }

    private void requireTurn(boolean humanExpected)
    {
        if (!started)
        {
            throw new IllegalStateException(
                "Start the game before attacking.");
        }

        if (winner != null)
        {
            throw new IllegalStateException(
                "The game is already over.");
        }

        if (humanTurn != humanExpected)
        {
            throw new IllegalStateException(
                "It is not this player's turn.");
        }
    }
}