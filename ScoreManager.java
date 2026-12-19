// Keeps the score and performance totals separate from the gameplay and UI.
public class ScoreManager
{
    private int score;
    private int combo;
    private int maxCombo;
    private int perfects;
    private int goods;
    private int bads;
    private int misses;

    public ScoreManager()
    {
        // Explicit initialization makes a new game start with clean statistics.
        score = 0;
        combo = 0;
        maxCombo = 0;
        perfects = 0;
        goods = 0;
        bads = 0;
        misses = 0;
    }

    // Apply the points and update the matching count and combo for one note.
    public void registerJudge(Judge judge)
    {
        score += judge.getPoints();

        switch (judge)
        {
            case PERFECT:
                perfects++;
                combo++;
                break;
            case GOOD:
                goods++;
                combo++;
                break;
            case BAD:
                bads++;
                combo = 0;
                break;
            case MISS:
                misses++;
                combo = 0;
                break;
        }

        // Preserve the best combo even if the current combo later resets.
        if (combo > maxCombo)
            maxCombo = combo;
    }

    // Accessors let the game and results screen read stats without modifying
    // the fields directly.
    public int getScore() { return score; }
    public int getCombo() { return combo; }
    public int getMaxCombo() { return maxCombo; }
    public int getPerfects() { return perfects; }
    public int getGoods() { return goods; }
    public int getBads() { return bads; }
    public int getMisses() { return misses; }

    public int getTotalNotes()
    {
        // Every completed note belongs to exactly one judgment category.
        return perfects + goods + bads + misses;
    }

    // Accuracy is the share of maximum possible points earned across all
    // judged notes. An empty game has no possible points to divide by.
    public double getAccuracy()
    {
        int totalNotes = getTotalNotes();
        if (totalNotes == 0)
            return 0.0;

        double possiblePoints = totalNotes * 1000.0;
        return score / possiblePoints * 100.0;
    }
}
