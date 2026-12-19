import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

// Main gameplay screen. It updates note timing, handles player input, tracks
// judgments, and draws the lanes and heads-up display.
public class GamePanel extends JPanel
{
    // Screen geometry and hit-window sizes are centralized so drawing and
    // gameplay calculations use the same values.
    private static final int WIDTH = 900;
    private static final int HEIGHT = 600;
    private static final int LANE_WIDTH = 110;
    private static final int LANE_GAP = 15;
    private static final int START_X = 205;
    private static final int TARGET_Y = 490;

    private static final int PERFECT_TIME = 50;
    private static final int GOOD_TIME = 100;
    private static final int MISS_TIME = 175;
    private static final double ARROW_SPEED = 0.20;

    private final GameWindow window;
    private final ArrayList<GameNote> notes;
    private final ScoreManager scoreManager;
    private final Timer timer;

    private long startTimeNanos;
    private double currentTimeMillis;
    private String lastJudgment = "GET READY!";

    public GamePanel(GameWindow window)
    {
        this.window = window;
        // The chart stores notes by their shared GameNote type, allowing the
        // panel to process notes without depending on a specific subclass.
        notes = Chart.createFixedChart();
        scoreManager = new ScoreManager();

        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(15, 18, 30));
        setFocusable(true);
        setupKeyBindings();

        // Swing Timer schedules regular updates; elapsed time is measured from
        // System.nanoTime rather than assuming every timer tick is exact.
        timer = new Timer(16, e -> updateGame());
        startTimeNanos = System.nanoTime();
        timer.start();
    }

    // Key bindings work even when a button or another child has focus
    private void setupKeyBindings()
    {
        bindKey("LEFT", "leftArrow", Lane.LEFT);
        bindKey("DOWN", "downArrow", Lane.DOWN);
        bindKey("UP", "upArrow", Lane.UP);
        bindKey("RIGHT", "rightArrow", Lane.RIGHT);
    }

    private void bindKey(String key, String actionName, Lane lane)
    {
        // WHEN_IN_FOCUSED_WINDOW keeps gameplay input available if focus moves
        // to a Swing child component, such as a button.
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("pressed " + key), actionName);
        getActionMap().put(actionName, new AbstractAction()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                checkHit(lane);
            }
        });
    }

    private void updateGame()
    {
        // Convert elapsed nanoseconds to milliseconds to compare with chart
        // hit times and the judgment windows.
        currentTimeMillis = (System.nanoTime() - startTimeNanos) / 1_000_000.0;

        // Notes that remain unfinished after the full hit window are counted
        // as misses once, then marked done so later ticks skip them.
        for (GameNote note : notes)
        {
            if (!note.isDone() && currentTimeMillis > note.getHitTime() + MISS_TIME)
            {
                note.setDone(true);
                scoreManager.registerJudge(Judge.MISS);
                lastJudgment = "MISS";
            }
        }

        repaint();

        // Only switch screens when every note has been hit or missed.
        boolean allNotesDone = true;
        for (GameNote note : notes)
        {
            if (!note.isDone())
            {
                allNotesDone = false;
                break;
            }
        }

        if (allNotesDone)
        {
            timer.stop();
            window.showResults(scoreManager);
        }
    }

    private void checkHit(Lane lane)
    {
        // Refresh the clock here so the judgment uses the key-press time,
        // rather than the time of the most recent timer update.
        currentTimeMillis = (System.nanoTime() - startTimeNanos) / 1_000_000.0;

        GameNote closestNote = null;
        double closestDifference = Double.MAX_VALUE;

        // Find the closest unfinished note in this lane. Comparing absolute
        // time differences handles early and late key presses symmetrically.
        for (GameNote note : notes)
        {
            if (note.isDone() || note.getLane() != lane)
                continue;

            double difference = Math.abs(currentTimeMillis - note.getHitTime());
            if (difference < closestDifference)
            {
                closestDifference = difference;
                closestNote = note;
            }
        }

        // Ignore the key press if no note in this lane is within the allowed
        // window; the update loop will eventually record that note as a miss.
        if (closestNote == null || closestDifference > MISS_TIME)
            return;

        // Mark the note before updating the score so it cannot be judged twice.
        closestNote.setDone(true);

        // Narrower timing differences earn better judgments and more points.
        if (closestDifference <= PERFECT_TIME)
        {
            scoreManager.registerJudge(Judge.PERFECT);
            lastJudgment = "PERFECT";
        }
        else if (closestDifference <= GOOD_TIME)
        {
            scoreManager.registerJudge(Judge.GOOD);
            lastJudgment = "GOOD";
        }
        else
        {
            scoreManager.registerJudge(Judge.BAD);
            lastJudgment = "BAD";
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);
        // Draw on a copy so rendering hints and other graphics settings do not
        // affect Swing's original Graphics object.
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw the background elements first and the HUD last so important text
        // remains visible above the lanes and notes.
        drawLanes(g2);
        drawFallingArrows(g2);
        drawTargetArrows(g2);
        drawHud(g2);

        g2.dispose();
    }

    private void drawLanes(Graphics2D g2)
    {
        // Lane positions are calculated from a shared width and gap instead of
        // repeating separate coordinates for each lane.
        for (int i = 0; i < 4; i++)
        {
            int x = START_X + i * (LANE_WIDTH + LANE_GAP);
            g2.setColor(new Color(35, 40, 60));
            g2.fillRoundRect(x, 0, LANE_WIDTH, 550, 12, 12);
            g2.setColor(new Color(75, 85, 110));
            g2.drawRoundRect(x, 0, LANE_WIDTH, 550, 12, 12);
        }

        g2.setColor(new Color(100, 190, 255));
        g2.setStroke(new BasicStroke(3));
        g2.drawLine(190, TARGET_Y, 690, TARGET_Y);
    }

    private void drawTargetArrows(Graphics2D g2)
    {
        // Enum order matches the lane positions used by the chart and controls.
        for (Lane lane : Lane.values())
        {
            int laneIndex = lane.ordinal();
            int centerX = START_X + laneIndex * (LANE_WIDTH + LANE_GAP) + LANE_WIDTH / 2;
            drawArrow(g2, lane.getSymbol(), centerX, TARGET_Y);
        }
    }

    private void drawFallingArrows(Graphics2D g2)
    {
        // Position each note from the time remaining until its scheduled hit:
        // at the hit time, timeUntilHit is zero and the note is on TARGET_Y.
        for (GameNote note : notes)
        {
            if (note.isDone())
                continue;

            double timeUntilHit = note.getHitTime() - currentTimeMillis;
            int y = (int) (TARGET_Y - ARROW_SPEED * timeUntilHit);

            if (y >= -50 && y <= HEIGHT + 50)
            {
                int laneIndex = note.getLane().ordinal();
                int centerX = START_X + laneIndex * (LANE_WIDTH + LANE_GAP) + LANE_WIDTH / 2;
                drawArrow(g2, note.getSymbol(), centerX, y);
            }
        }
    }

    private void drawArrow(Graphics2D g2, String symbol, int centerX, int centerY)
    {
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 48));
        FontMetrics metrics = g2.getFontMetrics();
        // Font metrics center the symbol visually, accounting for its actual
        // rendered width and baseline rather than just its character count.
        int x = centerX - metrics.stringWidth(symbol) / 2;
        int y = centerY + (metrics.getAscent() - metrics.getDescent()) / 2;
        g2.drawString(symbol, x, y);
    }

    private void drawHud(Graphics2D g2)
    {
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 29));
        g2.drawString("BEATLANE", 30, 42);

        g2.setFont(new Font("Arial", Font.PLAIN, 16));
        g2.drawString("Use arrow keys", 30, 72);
        g2.drawString("SCORE: " + scoreManager.getScore(), 710, 32);
        g2.drawString("COMBO: " + scoreManager.getCombo(), 710, 57);

        g2.setFont(new Font("Arial", Font.BOLD, 18));
        g2.setColor(new Color(130, 200, 255));
        g2.drawString(lastJudgment, 385, 570);
    }

    public ScoreManager getScoreManager()
    {
        return scoreManager;
    }

    // Called when this panel is replaced so its timer cannot keep running.
    public void stopGame()
    {
        timer.stop();
    }
}
