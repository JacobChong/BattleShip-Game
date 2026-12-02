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
 * Purpose: The responsibility of HumanPlayer is to represent a human player who supplies their next attack
 *
 */
public final class HumanPlayer extends Player
{
	private Coordinate nextAttack;
	
	public HumanPlayer(String name)
	{
		super(name);
		nextAttack = null;
	}
	
	/**
	 * Purpose: Records the position chosen by the player
	 * @param position position to attack
	 */
	public void setNextAttack(Coordinate position)
	{
		if (position == null)
		{
			throw new IllegalArgumentException("Choose a position to attack.");
		}
		
		nextAttack = position;
	}
	
	@Override
	public Coordinate chooseAttack(Board opponentBoard)
	{
		if (opponentBoard == null)
		{
			throw new IllegalArgumentException("An opponent board is required.");
		}
		
		if (opponentBoard.getShotResult(nextAttack) != ShotResult.UNTRIED)
		{
			throw new IllegalArgumentException("That position was already attacked.");
		}
		
		Coordinate position = nextAttack;
		nextAttack = null;
		return position;
	}
	
}
