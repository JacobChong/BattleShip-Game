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

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;


/**
 * Purpose: The reponsibility of BattleshipView is ...
 *
 */
public class BattleshipView extends JFrame
{
	private final JButton[][] humanButtons;
	private final JButton[][] computerButtons;
	
	private final JComboBox<String> shipSelector;
	private final JComboBox<String> orientationSelector;
	
	private final JButton placeShipButton;
	private final JButton startButton;
	private final JButton newGameButton;
	private final JButton saveButton;
	private final JButton loadButton;
	
	private final JLabel statusLabel;
	private final JLabel humanShipsLabel;
	private final JLabel computerShipsLabel;
	
	private static final Color WATER_COLOR = new Color(190, 220, 240);
	
	public BattleshipView()
	{
		super("Battleship");
		
		humanButtons = new JButton[Board.SIZE][Board.SIZE];
		
		computerButtons = new JButton[Board.SIZE][Board.SIZE];
		
		String[] ships = { "Carrier (5)", "Battleship (4)", "Cruiser (3)", "Submarine (3)", "Destroyer (2)"};
		
		String[] orientations =  {"Horizontal", "Vertical"};
		
		shipSelector = new JComboBox<String>(ships);
		
		orientationSelector = new JComboBox<String>(orientations);
		
		placeShipButton = new JButton("Place Ship");
		startButton = new JButton("Start Game");
		newGameButton = new JButton("New Game");
		
		saveButton = new JButton("Save Game");
		loadButton = new JButton("Load Game");
		
		statusLabel = new JLabel("Place your ships to begin.", SwingConstants.CENTER);
		
		humanShipsLabel = new JLabel("Your ships remaining: 5");
		
		computerShipsLabel = new JLabel("Computer ships remaining: 5");
		
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		
		setLayout(new BorderLayout(10, 10));
		
		add(createHeader(), BorderLayout.NORTH);
		add(createBoard(), BorderLayout.CENTER);
		add(createControls(), BorderLayout.SOUTH);
		
		setMinimumSize(new Dimension(900, 550));
		
		setSize(1100, 650);
		
		setLocationRelativeTo(null);
	}
	
	/**
	 * Create the title and game status
	 */
	private JPanel createHeader()
	{
		JPanel panel = new JPanel( new GridLayout(3, 1, 5, 5));
		
		JLabel title = new JLabel("BATTLESHIP", SwingConstants.CENTER);
		
		title.setFont(new Font("SansSerif", Font.BOLD, 30));
		
		title.setFont(new Font("SansSerif", Font.PLAIN, 30));
		
		JPanel shipStatus = new JPanel( new FlowLayout(FlowLayout.CENTER, 40, 5));
		
		shipStatus.add(humanShipsLabel);
		shipStatus.add(computerShipsLabel);
		
		panel.add(title);
		panel.add(statusLabel);
		panel.add(shipStatus);
		
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
		
		return panel;
	}
	
	/**
	 * Create both Battleship boards
	 */
	private JPanel createBoard()
	{
		JPanel panel = new JPanel( new GridLayout(1, 2, 20, 10));
		
		panel.add(createBoardPanel("Your Board", humanButtons));
		
		panel.add(createBoardPanel("Computer Board", computerButtons));
		
		panel.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
		
		return panel;
	}
	
	/**
	 * Create a labeled 10 by 10 grid
	 */
	private JPanel createBoardPanel( String title, JButton[][] buttons)
	{
		JPanel container = new JPanel(new BorderLayout(5, 5));
		
		JLabel boardTitle = new JLabel(title, SwingConstants.CENTER);
		
		boardTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
		
		JPanel grid = new JPanel( new GridLayout( Board.SIZE + 1, Board.SIZE + 1, 2, 2));
		
		grid.add(new JLabel(""));
		
		for (int col = 0; col < Board.SIZE; col++)
		{
			JLabel columnLabel = new JLabel(String.valueOf(col + 1), SwingConstants.CENTER);
			
			grid.add(columnLabel);
		}
		
		for (int row = 0; row < Board.SIZE; row++)
		{
			JLabel rowLabel = new JLabel( String.valueOf((char) ('A' + row)), SwingConstants.CENTER);
			
			grid.add(rowLabel);
			
			for( int col = 0; col < Board.SIZE; col++)
			{
				JButton cell = new JButton("");
				
				cell.setBackground(WATER_COLOR);
				cell.setOpaque(true);
				
				cell.setBorderPainted(true);
				
				cell.setFocusPainted(true);
				
				cell.setPreferredSize(new Dimension(32, 32));
				
				String coordinate = String.valueOf((char) ('A' + row)) + (col + 1);
				
				cell.setToolTipText(coordinate);
				
				cell.getAccessibleContext().setAccessibleName(title + " " + coordinate);
				
				buttons[row][col] = cell;
				
				grid.add(cell);
			}
		}
		
		container.add(boardTitle, BorderLayout.NORTH);
		container.add(grid, BorderLayout.CENTER);
		
		return container;
	}
	
	/**
	 * Create the ship placement and file controls
	 */
	private JPanel createControls()
	{
		JPanel controls = new JPanel(new GridLayout(3, 1, 5, 5));
		
		JPanel placementPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
		
		placementPanel.add(new JLabel("Ship:"));
		placementPanel.add(shipSelector);
		
		placementPanel.add(new JLabel("Orientation:"));
		placementPanel.add(orientationSelector);
		
		placementPanel.add(placeShipButton);
		
		JPanel gamePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
		
		gamePanel.add(startButton);
		gamePanel.add(newGameButton);
		gamePanel.add(saveButton);
		gamePanel.add(loadButton);
		
		JPanel legendPanel = new JPanel(
			    new FlowLayout(FlowLayout.CENTER, 20, 5));
		
		legendPanel.add(createLegend("Water", WATER_COLOR));
		
		legendPanel.add(createLegend("Ship", Color.GRAY));
		
		legendPanel.add(createLegend("Hit (X)", Color.RED));
		
		 legendPanel.add(createLegend(
		            "Miss (O)", Color.WHITE));

		        legendPanel.add(createLegend(
		            "Sunk", Color.DARK_GRAY));

		        controls.add(placementPanel);
		        controls.add(gamePanel);
		        controls.add(legendPanel);

		        controls.setBorder(
		            BorderFactory.createEmptyBorder(5, 10, 10, 10));

		        return controls;
		    }

		    /**
		     * Create a color indicator for the board legend.
		     */
		    private JPanel createLegend(
		            String text, Color color)
		    {
		        JPanel panel = new JPanel(
		            new FlowLayout(FlowLayout.LEFT, 5, 0));

		        JLabel square = new JLabel(" ");

		        square.setOpaque(true);
		        square.setBackground(color);

		        square.setPreferredSize(
		            new Dimension(18, 18));

		        square.setBorder(
		            BorderFactory.createLineBorder(Color.BLACK));

		        panel.add(square);
		        panel.add(new JLabel(text));

		        return panel;
		    }

		    public JButton[][] getHumanButtons()
		    {
		        return humanButtons;
		    }

		    public JButton[][] getComputerButtons()
		    {
		        return computerButtons;
		    }

		    public JComboBox<String> getShipSelector()
		    {
		        return shipSelector;
		    }

		    public JComboBox<String> getOrientationSelector()
		    {
		        return orientationSelector;
		    }

		    public JButton getPlaceShipButton()
		    {
		        return placeShipButton;
		    }

		    public JButton getStartButton()
		    {
		        return startButton;
		    }

		    public JButton getNewGameButton()
		    {
		        return newGameButton;
		    }

		    public JButton getSaveButton()
		    {
		        return saveButton;
		    }

		    public JButton getLoadButton()
		    {
		        return loadButton;
		    }

		    public void setStatus(String status)
		    {
		        statusLabel.setText(status);
		    }

		    public void setShipsRemaining(
		            int humanRemaining, int computerRemaining)
		    {
		        humanShipsLabel.setText(
		            "Your ships remaining: " + humanRemaining);

		        computerShipsLabel.setText(
		            "Computer ships remaining: " + computerRemaining);
		    }

		    /**
		     * Launch the Battleship GUI.
		     */
		    public static void main(String[] args)
		    {
		        SwingUtilities.invokeLater(new Runnable()
		        {
		            @Override
		            public void run()
		            {
		                BattleshipView view =
		                    new BattleshipView();

		                view.setVisible(true);
		            }
		        });
		    }
	
}
