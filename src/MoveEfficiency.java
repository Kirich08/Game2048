
public class MoveEfficiency implements Comparable<MoveEfficiency> {
    private int numberOfEmptyTiles;
    private int score;
    private Move move;

    public MoveEfficiency(int numberOfEmptyTiles, int score, Move move) {
        this.numberOfEmptyTiles = numberOfEmptyTiles;
        this.score = score;
        this.move = move;
    }

    public Move getMove() {
        return move;
    }

    @Override
    public int compareTo(MoveEfficiency o) {
        int tilesComparison = Integer.compare(this.numberOfEmptyTiles, o.numberOfEmptyTiles);
        int scoreComparison;

        if (tilesComparison != 0) {
            return tilesComparison;
        } else {
            scoreComparison = Integer.compare(this.score, o.score);
        }

        return scoreComparison;
    }
}
