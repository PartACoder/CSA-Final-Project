import javax.swing.SwingUtilities;

// Application entry point. Swing components should be created on the event
// dispatch thread so UI events and screen updates stay coordinated.
public class BeatLane
{
    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(() -> new GameWindow());
    }
}
