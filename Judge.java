// Possible outcomes for a note, with the point value associated with each.
public enum Judge
{
    PERFECT(1000),
    GOOD(700),
    BAD(300),
    MISS(0);

    private final int points;

    // Each enum value is initialized with its score contribution.
    Judge(int points)
    {
        this.points = points;
    }

    public int getPoints()
    {
        return points;
    }
}
