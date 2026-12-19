// Shared model for chart notes. Subclasses provide their lane and display
// symbol, while this class stores timing and whether the note was judged.
public abstract class GameNote
{
    private final double hitTime;
    private boolean done;

    public GameNote(double hitTime)
    {
        this.hitTime = hitTime;
        done = false;
    }

    // Hit time is set at construction and remains constant during a game.
    public double getHitTime()
    {
        return hitTime;
    }

    public boolean isDone()
    {
        return done;
    }

    public void setDone(boolean done)
    {
        this.done = done;
    }

    // These abstract methods let gameplay code use GameNote references while
    // each concrete note defines its own lane and appearance.
    public abstract Lane getLane();
    public abstract String getSymbol();
}
