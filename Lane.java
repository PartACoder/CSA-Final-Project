// The four playable lanes. Their enum order is also used to position lanes
// across the screen, so keep it consistent with the chart and controls.
public enum Lane
{
    LEFT("←"),
    DOWN("↓"),
    UP("↑"),
    RIGHT("→");

    private final String symbol;

    // Store the matching arrow symbol with each direction.
    Lane(String symbol)
    {
        this.symbol = symbol;
    }

    public String getSymbol()
    {
        return symbol;
    }
}
