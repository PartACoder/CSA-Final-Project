import java.util.ArrayList;

// Builds the fixed sequence of notes used for each playthrough.
public class Chart
{
    // Repeating lane sequence that determines the direction of each note.
    private static final Lane[] PATTERN = {
        Lane.LEFT, Lane.DOWN, Lane.UP, Lane.RIGHT,
        Lane.LEFT, Lane.UP, Lane.DOWN, Lane.RIGHT
    };

    private static final int NOTE_COUNT = 24;
    private static final double FIRST_HIT_TIME = 2200.0;
    private static final double NOTE_INTERVAL = 600.0;

    public static ArrayList<GameNote> createFixedChart()
    {
        ArrayList<GameNote> notes = new ArrayList<>();

        // Start at index zero; the recursive helper fills and returns this list.
        addNotesRecursively(notes, 0);
        return notes;
    }

    // Adds one note for the current index, then advances until NOTE_COUNT is
    // reached. The index also determines the lane and scheduled hit time.
    private static void addNotesRecursively(ArrayList<GameNote> notes, int index)
    {
        // Base case: stop after the fixed number of notes has been added.
        if (index >= NOTE_COUNT)
            return;

        Lane lane = PATTERN[index % PATTERN.length];
        double hitTime = FIRST_HIT_TIME + index * NOTE_INTERVAL;
        notes.add(new ArrowEvent(lane, hitTime));

        // Recursive case: add the next note.
        addNotesRecursively(notes, index + 1);
    }
}
