// A directional note in the chart. GameNote supplies its timing and completion
// state; this class supplies the lane-specific behavior.
public class ArrowEvent extends GameNote
{
    private final Lane lane;

    public ArrowEvent(Lane lane, double hitTime)
    {
        super(hitTime);
        this.lane = lane;
    }

    // The lane is fixed when the note is created, so callers can safely read it.
    @Override
    public Lane getLane()
    {
        return lane;
    }

    // Delegate the symbol to the lane so the displayed arrow matches its lane.
    @Override
    public String getSymbol()
    {
        return lane.getSymbol();
    }
}
