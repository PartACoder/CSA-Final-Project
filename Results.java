import javax.swing.*;
import java.awt.*;

// Final screen showing the player's performance and offering a replay action.
// The panel reads the completed score and leaves navigation to GameWindow.
public class Results extends JPanel
{
    public Results(ScoreManager scoreManager, Runnable playAgainAction)
    {
        setBackground(new Color(15, 18, 30));
        // GridBagLayout places the summary labels and button in a centered column.
        setLayout(new GridBagLayout());

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(8, 20, 8, 20);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = makeLabel("GAME COMPLETE", 38, true);
        c.gridy = 0;
        add(title, c);

        JLabel score = makeLabel("Score: " + scoreManager.getScore(), 25, true);
        c.gridy = 1;
        c.insets = new Insets(24, 20, 8, 20);
        add(score, c);

        JLabel accuracy = makeLabel(String.format("Accuracy: %.2f%%", scoreManager.getAccuracy()), 21, false);
        c.gridy = 2;
        c.insets = new Insets(8, 20, 8, 20);
        add(accuracy, c);

        JLabel combo = makeLabel("Max Combo: " + scoreManager.getMaxCombo(), 21, false);
        c.gridy = 3;
        add(combo, c);

        JLabel perfect = makeLabel("Perfect: " + scoreManager.getPerfects(), 18, false);
        c.gridy = 4;
        add(perfect, c);

        JLabel good = makeLabel("Good: " + scoreManager.getGoods(), 18, false);
        c.gridy = 5;
        add(good, c);

        JLabel bad = makeLabel("Bad: " + scoreManager.getBads(), 18, false);
        c.gridy = 6;
        add(bad, c);

        JLabel miss = makeLabel("Miss: " + scoreManager.getMisses(), 18, false);
        c.gridy = 7;
        add(miss, c);

        JButton playAgain = new JButton("PLAY AGAIN");
        playAgain.setFont(new Font("Arial", Font.BOLD, 18));
        playAgain.setFocusPainted(false);
        // Reuse the window's game-start flow so replay resets the chart and score.
        playAgain.addActionListener(e -> playAgainAction.run());
        c.gridy = 8;
        c.insets = new Insets(24, 20, 8, 20);
        c.fill = GridBagConstraints.NONE;
        add(playAgain, c);
    }

    private JLabel makeLabel(String text, int size, boolean bold)
    {
        // Keep label styling consistent while allowing each result to choose
        // its own text, size, and emphasis.
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", bold ? Font.BOLD : Font.PLAIN, size));
        return label;
    }
}
