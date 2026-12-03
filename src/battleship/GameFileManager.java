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
* Version: December 2026
*/
package battleship;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Random;

/**
 * Purpose: The responsibility of GameFileManager is
 */
public final class GameFileManager
{
	private static final String VERSION = "BATTLESHIP 1";
	
	/**
	 * Purpose: Save the current game to a text file
	 * @param game the game being saved
	 * @param path the destination file
	 * @throws IOException if saving fails
	 */
	public static void saveGame(BattleshipGame game, Path path) throws IOException
	{
		try(BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8))
		{
			writeLine(writer, VERSION);
			
			writeLine(writer, "STARTED " + game.isGameStarted());
			
			writeBoard(writer, game.getHumanBoard(), "HUMAN");
			
			writeBoard(writer, game.getComputerBoard(), "COMPUTER");
			
			ArrayList<Coordinate> attacks = game.getAttackHistory();
			
			writeLine(writer, "ATTACKS " + attacks.size());
			
			for (Coordinate position : attacks)
			{
				int[] values = getPosition(position);
				
				writeLine(writer, values[0] + " " + values[1]);
			}
			
			writeLine(writer, "END");
		}
	}
	
	/**
	 * Purpose: Save the ships belonging to one board
	 */
	private static void writeBoard(BufferedWriter writer, Board board, String label) throws IOException
	{
		writeLine(writer, label + " " + board.getShips().size());
		
		for (Ship ship : board.getShips())
		{
			int minRow = Board.SIZE;
			int minCol = Board.SIZE;
			
			int maxRow = -1;
			int maxCol = -1;
			
			int length = 0;
			
			for (Coordinate cell : ship.getCells())
			{
				int[] values = getPosition(cell);
				
				minRow = Math.min(minRow, values[0]);
				minCol = Math.min(minCol, values[1]);
				
				maxRow = Math.max(maxRow, values[0]);
				maxCol = Math.max(maxCol, values[1]);
				
				length++;
			}
			
			boolean vertical = maxRow > minRow;
			
			String name = ship.getName();
			
			if (name.contains("\t") || name.contains("\n") || name.contains("\r"))
			{
				throw new IOException("Invalid ship name.");
			}
			
			writeLine(writer, name + "\t" + length + "\t" + minRow + "\t" + minCol + "\t" + vertical);
		}
	}
	
	/**
	 * Purpose: Load a game from a text file
	 * @param path the file being loaded
	 * @return the restored game
	 * @throws IOException if the file is invalid
	 */
	public static BattleshipGame loadGame(Path path) throws IOException
	{
		try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8))
		{
			String version = readRequiredLine(reader);
			
			if(!VERSION.equals(version))
			{
				throw new IOException("Unsupported save file version");
			}
			
			String startedLine = readRequiredLine(reader);
			
			boolean started;
			
			if (startedLine.equals("STARTED true"))
			{
				started = true;
			}
			else if (startedLine.equals("STARTED false"))
			{
				started = false;
			}
			else
			{
				throw new IOException( "Invalid game status.");
			}
			
			BattleshipGame loadedGame = new BattleshipGame(new Random(), false);
			
			readBoard(reader, loadedGame.getHumanBoard(), "HUMAN");
			
			readBoard(reader, loadedGame.getComputerBoard(), "COMPUTER");
			
			if (!loadedGame.getComputerBoard().isFleetReady())
			{
				throw new IOException( "Computer fleet is imcomplete.");
			}
			
			if (started)
			{
				loadedGame.startGame();
			}
			
			int attackCount = readCount(reader, "ATTACKS", Board.SIZE * Board.SIZE * 2);
			
			if (!started && attackCount > 0)
			{
				throw new IOException( "An unstarted game cannot contain attacks.");
			}
			
			for (int index = 0; index < attackCount; index++)
			{
				String[] values = readRequiredLine(reader).split(" ");
				
				if (values.length != 2)
				{
					throw new IOException( "Invalid attack date.");
				}
				
				int row = Integer.parseInt(values[0]);
				int col = Integer.parseInt(values[1]);
				
				validateCoordinate(row, col);
				
				Coordinate position = new Coordinate(row, col);
				
				if(loadedGame.isGameOver())
				{
					throw new IOException("Attacks found after game over.");
				}
				
				if (index % 2 == 0)
				{
					loadedGame.humanAttack(position);
				}
				else
				{
					loadedGame.computerAttackAt(position);
				}
			}
			
			if(!readRequiredLine(reader).equals("END"))
			{
				throw new IOException("Missing end of save file.");
			}
			
			if (reader.readLine() != null)
			{
				throw new IOException("Unexpected data after end of file.");
			}
			
			return loadedGame;
		}
		catch (IOException problem)
		{
			throw problem;
		}
		catch (Exception problem)
		{
			throw new IOException("Invalid save file: " + problem.getMessage(), problem);
		}
	}
	
	/**
	 * Purpose: Read the saved ships for one board
	 */
	private static void readBoard(BufferedReader reader, Board board, String label) throws Exception
	{
		int shipCount = readCount(reader, label, 5);
		
		for (int index = 0; index < shipCount; index++)
		{
			String[] values = readRequiredLine(reader).split("\t", -1);
			
			if (values.length != 5)
			{
				throw new IOException("Invalid ship data.");
			}
			
			String name = values[0];
			
			int length = Integer.parseInt(values[1]);
			int row = Integer.parseInt(values[2]);
			int col = Integer.parseInt(values[3]);
			
			if (name.trim().isEmpty())
			{
				throw new IOException("Ship name is missing.");
			}
			
			if (length < 2 || length > 5)
			{
				throw new IOException( "Invalid ship length.");
			}
			
			validateCoordinate(row, col);
			
			if(!values[4].equals("true") && !values[4].equals("false"))
			{
				throw new IOException("Invalid ship orientation.");
			}
			
			boolean vertical = Boolean.parseBoolean(values[4]);
			
			Ship ship = new Ship(name, length);
			
			board.placeShip(ship, new Coordinate(row, col), vertical);
		}
	}
	
	/**
	 * Read and validate a section count
	 */
	private static int readCount(BufferedReader reader, String label, int maximum) throws IOException
	{
		String[] values = readRequiredLine(reader).split(" ");
		
		if (values.length != 2 || !values[0].equals(label))
		{
			throw new IOException( "Missing section: " + label);
		}
		
		int count = Integer.parseInt(values[1]);
		
		if (count < 0 || count > maximum)
		{
			throw new IOException("Invalid count for " + label);
		}
		
		return count;
	}
	
	/**
	 * Check that a coordinate is inside the board
	 */
	private static void validateCoordinate( int row, int col) throws IOException
	{
		if (row < 0 || row >= Board.SIZE || col < 0 || col >= Board.SIZE)
		{
			throw new IOException( "Coordinate is outside the board.");
		}
	}
	
	/**
	 * Find the row and column of a coordinate
	 */
	private static int[] getPosition( Coordinate position) throws IOException
	{
		for (int row = 0; row < Board.SIZE; row++)
		{
			for (int col = 0; col < Board.SIZE; col++)
			{
				if ( new Coordinate(row, col).equals(position))
				{
					return new int[] {row, col};
				}
			}
		}
		
		throw new IOException( "Invalid coordinate.");
	}
	
	/**
	 * Read a line and reject incomplete lines
	 */
	private static String readRequiredLine(BufferedReader reader) throws IOException
	{
		String line = reader.readLine();
		
		if (line == null)
		{
			throw new IOException("Save file is incomplete.");
		}
		
		return line;
	}
	
	/**
	 * Write one line to the save file
	 */
	private static void writeLine( BufferedWriter writer, String value) throws IOException
	{
		writer.write(value);
		writer.newLine();
	}
}
