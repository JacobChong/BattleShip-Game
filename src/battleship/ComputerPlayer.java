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

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

/**
 * Purpose: The responsibility of ComputerPlayer is to represent a computer player that places ships and attacks randomly
 *
 */
public final class ComputerPlayer extends Player
{
	  private static final int[] FLEET_LENGTHS = {5, 4, 3, 3, 2};
	    private static final String[] FLEET_NAMES =
	        {"Carrier", "Battleship", "Cruiser", "Submarine", "Destroyer"};
	
	private final Random random;
	
	public ComputerPlayer(String name)
	{
		this(name, new Random());
	}
	
	public ComputerPlayer(String name, Random random)
	{
		super(name);
		
		if(random == null)
		{
			throw new IllegalArgumentException("A random number generator is required.");
		}
		
		this.random = random;
	}
	
	/**
	 * Purpose: Places the standard five ships without overlap
	 * Invalid Attempts are skipped an another position is tried
	 */
	public void placeFleet()
	{
		if (!getBoard().getShips().isEmpty())
		{
			throw new IllegalStateException("The computer fleet is already being placed.");
		}
		
		for (int index = 0; index < FLEET_LENGTHS.length; index++)
		{
			Ship ship = new Ship(FLEET_NAMES[index], FLEET_LENGTHS[index]);
			ArrayList<Coordinate> positions = new ArrayList<Coordinate>();
			
			for (int row = 0; row < Board.SIZE; row++)
			{
				for (int col = 0; col < Board.SIZE; col++)
				{
					positions.add(new Coordinate(row, col));
				}
			}
			
			Collections.shuffle(positions, random);
			boolean placed = false;
			
			for (Coordinate position : positions)
			{
				//Try either orientation first, chosen at random.
				boolean firstVertical = random.nextBoolean();
				
				for (int attempt = 0; attempt < 2; attempt++)
				{
					boolean vertical = (attempt == 0) ? firstVertical : !firstVertical;
					
					try
					{
						getBoard().placeShip(ship, position, vertical);
						placed = true;
						break;
					}
					catch (InvalidPlacementException problem)
					{
						// This position does not fit. try another
					}
				}
				
				if (placed)
				{
					break;
				}
			}
			
			if (!placed)
			{
				throw new IllegalStateException("Unable to place the computer fleet.");
			}
		}
	}
	
	/**
	 * Recursively search for a valid ship placement
	 * @param ship the ship being placed
	 * @param positions possible starting positions
	 * @param index the current position being checked
	 * @return true if the ship was successfully placed
	 */
	private boolean findPlacement(Ship ship, ArrayList<Coordinate> positions, int index)
	{
		// Base case: all possible positions were checked
		if ( index >= positions.size())
		{
			return false;
		}
		
		Coordinate position  = positions.get(index);
		
		boolean vertical = random.nextBoolean();
		
		// Try the first orientation
		try
		{
			getBoard().placeShip(ship, position, vertical);
			return true;
		}
		catch (InvalidPlacementException problem)
		{
			// Try the opposite orientation below
		}
		
		// Try the opposite orientation
		try
		{
			getBoard().placeShip(ship, position, !vertical);
			return true;
		}
		catch (InvalidPlacementException problem)
		{
			// Continue to the next position
		}
		
		// Recursive case: check the next position
		return findPlacement(ship, positions, index + 1);
		
	}
	
	@Override
	public Coordinate chooseAttack(Board opponentBoard)
	{
		if (opponentBoard == null)
		{
			throw new IllegalArgumentException("An opponent board is required.");
		}
		
		ArrayList<Coordinate> positions = opponentBoard.getUntriedCells();
		
		if (positions.isEmpty())
		{
			throw new IllegalStateException("No positions remain to attack.");
		}
		
		return positions.get(random.nextInt(positions.size()));
	}
}
