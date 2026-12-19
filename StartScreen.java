import javax.swing.*;
import java.awt.*;

// Initial screen showing the game title, controls, timing windows, and start
// button. The supplied action keeps screen navigation in GameWindow.
public class StartScreen extends JPanel
{
    public StartScreen(Runnable startAction)
    {
        setPreferredSize(new Dimension(900, 600));
        setBackground(new Color(15, 18, 30));
        // GridBagLayout lets the content stay centered as a group.
        setLayout(new GridBagLayout());

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(10, 20, 10, 20);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("BEATLANE", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 52));
        c.gridy = 0;
        add(title, c);

        JLabel instructions = new JLabel(
            "Use the arrow keys to hit the matching arrows.",
            SwingConstants.CENTER);
        instructions.setForeground(Color.WHITE);
        instructions.setFont(new Font("Arial", Font.PLAIN, 16));
        c.gridy = 2;
        c.insets = new Insets(28, 20, 18, 20);
        add(instructions, c);

        JButton startButton = new JButton("START GAME");
        startButton.setFont(new Font("Arial", Font.BOLD, 20));
        startButton.setFocusPainted(false);
        // Pass the click back to the window instead of starting game logic here.
        startButton.addActionListener(e -> startAction.run());
        c.gridy = 3;
        c.insets = new Insets(12, 20, 12, 20);
        c.fill = GridBagConstraints.NONE;
        add(startButton, c);

        JLabel timing = new JLabel("Perfect: ±50 ms     Good: ±100 ms     Bad: ±175 ms", SwingConstants.CENTER);
        timing.setForeground(new Color(175, 185, 205));
        timing.setFont(new Font("Arial", Font.PLAIN, 14));
        c.gridy = 4;
        c.insets = new Insets(20, 20, 10, 20);
        c.fill = GridBagConstraints.HORIZONTAL;
        add(timing, c);
    }
}
