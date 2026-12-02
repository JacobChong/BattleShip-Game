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
	
	public BattleshipGame()
	{
		this(new Random());
	}
	
	/**
	 * Purpose: A supplied Random makes the computer predictable during tests
	 */
	public BattleshipGame(Random random)
	{
		human = new HumanPlayer("Human");
		computer = new ComputerPlayer("Computer", random);
		computer.placeFleet();
		started = false;
		humanTurn = true;
		winner = null;
		lastHumanAttack = null;
		lastComputerAttack = null;
	}
	
	public Board getComputerBoard()
	{
		return computer.getBoard();
	}
	
	public Board getHumanBoard()
	{
		return human.getBoard();
	}
	
	/**
	 * Purpose: Places one human ship before the game starts
	 */
	public void placeHumanShip(Ship ship, Coordinate start, boolean vertical)
	throws InvalidPlacementException
	{
		if (started)
		{
			throw new IllegalStateException("Ships cannot be placed after the game starts.");
		}
		
		human.getBoard().placeShip(ship, start, vertical);
	}
	
	/**
	 * Purpose: Begins play after both standard fleets are ready
	 */
	public void startGame()
	{
		if (started)
		{
			throw new IllegalStateException("The game has already started.");
		}
		
		if (!human.getBoard().isFleetReady() || !computer.getBoard().isFleetReady())
		{
			throw new IllegalStateException("Place all five ships before starting.");
		}
		
		started = true;
		humanTurn = true;
	}
	
	/**
	 * Purpose: Processes the humans attack and gives the computer its turn next
	 * @return HIT, MISS, or SUNK
	 */
	public ShotResult humanAttack(Coordinate position)
	{
		requireTurn(true);
		human.setNextAttack(position);
		Coordinate target = human.chooseAttack(computer.getBoard());
		ShotResult result = computer.getBoard().receiveAttack(target);
		lastHumanAttack = target;
		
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
	
	/**
	 * Purpose: Processes one computer attack and returns control to the human
	 * @return HIT, MISS, or SUNK
	 */
	public ShotResult computerAttack()
	{
		requireTurn(false);
		Coordinate target = computer.chooseAttack(human.getBoard());
		ShotResult result = human.getBoard().receiveAttack(target);
		lastComputerAttack = target;
		
		if ( human.getBoard().allSunk())
		{
			winner = computer;
		}
		else
		{
			humanTurn = true;
		}
		
		return result;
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
	
	/**
	 * Purpose: Returns the winners name, or an empty String while playing
	 */
	public String getWinnerName()
	{
		return winner == null ? "" : winner.getName();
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
			throw new IllegalStateException("Start the game before attacking.");
		}
		
		if (winner != null)
		{
			throw new IllegalStateException("The game is already over.");
		}
		
		if (humanTurn != humanExpected)
		{
			throw new IllegalStateException("It is not this players turn.");
		}
	}
}
