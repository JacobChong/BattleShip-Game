/**
* Lead Author(s): Jacob Chong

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

/**
 * Purpose: The responsibility of Player is to represent a battleship player with a name and a board
 * HumanPlayer and ComputerPlayer choose attacks differently
 */
public abstract class Player
{
	private final String name;
	private final Board board;
	
	public Player(String name)
	{
		if (name == null || name.trim().isEmpty())
		{
			throw new IllegalArgumentException("A player must have a name.");
		}
		
		this.name = name.trim();
		board = new Board();
	}
	
	public String getName()
	{
		return name;
	}
	
	public Board getBoard()
	{
		return board;
	}
	
	/**
	 * Chooses a legal, untried position on the opponents board
	 * @param opponentBoard board to attack
	 * @return position to attack
	 */
	public abstract Coordinate chooseAttack(Board opponentBoard);
}
