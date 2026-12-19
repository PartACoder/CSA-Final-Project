import javax.swing.*;
import java.awt.*;

// Owns the main window and switches between the start, gameplay, and results
// screens without opening a separate window for each part of the game.
public class GameWindow extends JFrame
{
    private final CardLayout cardLayout;
    private final JPanel screenContainer;
    private GamePanel gamePanel;
    private Results resultsPanel;

    public GameWindow()
    {
        setTitle("BeatLane");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // CardLayout keeps each screen in the same window and displays one card
        // at a time. The start screen calls startGame when its button is pressed.
        cardLayout = new CardLayout();
        screenContainer = new JPanel(cardLayout);
        screenContainer.add(new StartScreen(() -> startGame()), "START");

        setContentPane(screenContainer);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
        cardLayout.show(screenContainer, "START");
    }

    // Create a fresh gameplay panel so a replay gets a new chart and score.
    private void startGame()
    {
        // Stop the previous timer before removing its panel to prevent an old
        // game from continuing to update in the background.
        if (gamePanel != null)
        {
            screenContainer.remove(gamePanel);
            gamePanel.stopGame();
        }
        if (resultsPanel != null)
        {
            screenContainer.remove(resultsPanel);
            resultsPanel = null;
        }

        gamePanel = new GamePanel(this);
        screenContainer.add(gamePanel, "GAME");
        cardLayout.show(screenContainer, "GAME");
        gamePanel.requestFocusInWindow();
        screenContainer.revalidate();
        screenContainer.repaint();
    }

    // Replace the previous results screen with the final stats for this game.
    public void showResults(ScoreManager scoreManager)
    {
        if (resultsPanel != null)
            screenContainer.remove(resultsPanel);

        resultsPanel = new Results(scoreManager, () -> startGame());
        screenContainer.add(resultsPanel, "RESULTS");
        cardLayout.show(screenContainer, "RESULTS");
        screenContainer.revalidate();
        screenContainer.repaint();
    }
}
