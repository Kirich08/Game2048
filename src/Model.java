
import java.util.*;

public class Model {
    private static final int FIELD_WIDTH = 4;
    private Tile[][] gameTiles;

    protected int maxTile;

    protected int score;

    private Stack<Tile[][]> previousStates = new Stack<>();
    private Stack<Integer> previousScores = new Stack<>();
    private boolean isSaveNeeded = true;

    public Model() {
        resetGameTiles();
    }

    public void autoMove () {
        PriorityQueue<MoveEfficiency> queue = new PriorityQueue<>(4, Collections.reverseOrder());
        queue.offer(getMoveEfficiency(() -> left()));
        queue.offer(getMoveEfficiency(() -> right()));
        queue.offer(getMoveEfficiency(() -> up()));
        queue.offer(getMoveEfficiency(() -> down()));

        MoveEfficiency moveEfficiency = queue.peek();
        moveEfficiency.getMove().move();
    }

    public MoveEfficiency getMoveEfficiency(Move move) {
        saveState(gameTiles);
        move.move();

        List<Tile> emptyTiles = getEmptyTiles();
        int numberOfEmptyTiles = emptyTiles.size();
        MoveEfficiency result;

        if (!hasBoardChanged()) {
            result = new MoveEfficiency(-1, 0, move);
        } else {
            result = new MoveEfficiency(numberOfEmptyTiles, score, move);
        }

        rollback();
        return result;
    }

    public boolean hasBoardChanged () {
        int tilesValue = 0;
        int stackValue = 0;

        boolean result = false;

        for (int i = 0; i < gameTiles.length; i++) {
            for (int j = 0; j < gameTiles.length; j++) {
                tilesValue = tilesValue + gameTiles[i][j].value;
            }
        }

        Tile[][] stackTiles = previousStates.peek();

        for (int i = 0; i < stackTiles.length; i++) {
            for (int j = 0; j < stackTiles.length; j++) {
                stackValue = stackValue + stackTiles[i][j].value;
            }
        }

        if (tilesValue != stackValue) {
            result = true;
        }
        return result;
    }

    private void saveState (Tile[][] tiles) {
        Tile[][] temp = new Tile[FIELD_WIDTH][FIELD_WIDTH];
        for (int i = 0; i < temp.length; i++) {
            for (int j = 0; j < temp.length; j++) {
                temp[i][j] = new Tile(tiles[i][j].value);
            }
        }

        previousStates.push(temp);
        previousScores.push(score);
        isSaveNeeded = false;
    }

    public void randomMove () {
        int n = ((int) (Math.random() * 100)) % 4;
        if (n == 0) {
            left();
        } else if (n == 1) {
            right();
        } else if (n == 2) {
            up();
        } else if (n == 3) {
            down();
        }
    }

    public void rollback () {
        if (!previousStates.empty() && !previousScores.empty()) {
            gameTiles = previousStates.pop();
            score = previousScores.pop();

        }
    }



    private List<Tile> getEmptyTiles () {
        List<Tile> result = new ArrayList<>();

        for (int i = 0; i < gameTiles.length; i++) {
            for (int j = 0; j < gameTiles.length; j++) {
                if (gameTiles[i][j].isEmpty()) {
                    result.add(gameTiles[i][j]);
                }
            }
        }

        return result;
    }

    public Tile[][] getGameTiles() {
        return gameTiles;
    }

    public boolean canMove () {
        for (int i = 0; i < FIELD_WIDTH - 1; i++) {
            for (int j = 0; j < FIELD_WIDTH - 1; j++) {
                if (gameTiles[i][j].value == 0) {
                    return true;
                }

                if (gameTiles[i][j].value == gameTiles[i + 1][j].value) {
                    return true;
                }

                if (gameTiles[i][j].value == gameTiles[i][j + 1].value) {
                    return true;
                }

            }
        }


        return false;
    }

    private void addTile () {
        List<Tile> emptyTiles = getEmptyTiles();

        if (!emptyTiles.isEmpty()) {
            double randomTileIndex = emptyTiles.size() * Math.random();

            Tile randomTile = emptyTiles.get((int) randomTileIndex);

            double probability = Math.random();
            if (probability < 0.9) {
                randomTile.value = 2;
            } else {
                randomTile.value = 4;
            }
        }

    }

    protected void resetGameTiles () {
        this.gameTiles = new Tile[FIELD_WIDTH][FIELD_WIDTH];

        for (int  i= 0; i < gameTiles.length; i++) {
            for (int j = 0; j < gameTiles.length; j++) {
                gameTiles[i][j] = new Tile();
            }
        }

        addTile();
        addTile();

    }

    private boolean compressTiles(Tile[] tiles) {
        Tile[] copy = Arrays.copyOf(tiles, tiles.length);

        Arrays.sort(tiles, (o1, o2) -> {
            if (o1.value == 0 && o2.value != 0) {
                return 1;
            } else if (o1.value != 0 && o2.value == 0) {
                return -1;
            } else {
                return 0;
            }
        });
        return !Arrays.equals(copy, tiles);
    }

    private boolean mergeTiles(Tile[] tiles) {
        Tile[] copy = Arrays.copyOf(tiles, tiles.length);
        boolean changed = false;

        for (int i = 0; i < tiles.length - 1; i++) {
            if (tiles[i].value == tiles[i + 1].value && tiles[i].value != 0) {
                int newValue = tiles[i].value * 2;
                tiles[i].value = newValue;
                tiles[i + 1].value = 0;
                score += newValue; // Обновляем счет
                if (newValue > maxTile) {
                    maxTile = newValue; // Обновляем максимальную плитку
                }
                i++; // Пропускаем следующую плитку, чтобы избежать повторного слияния
                changed = true;
            }
        }

        // compressTiles также возвращает true, если вносит изменения
        return compressTiles(tiles) || changed || !Arrays.equals(copy, tiles);
    }

    public void left () {
        if (isSaveNeeded) {
            saveState(gameTiles);
        }
        boolean moveFlag = false;
        for (int i = 0; i < gameTiles.length; i++){
            if (compressTiles(gameTiles[i]) | mergeTiles(gameTiles[i])) {
                moveFlag = true;
            }
        }
        if (moveFlag) {
            addTile();
        }
    }

    public void right() {
        saveState(gameTiles);
        boolean moveFlag = false;
        for (int i = 0; i < gameTiles.length; i++) {
            // Переворачиваем строку
            reverseArray(gameTiles[i]);

            // Применяем логику сжатия и слияния, как в методе left()
            if (compressTiles(gameTiles[i]) | mergeTiles(gameTiles[i])) {
                moveFlag = true;
            }

            // Переворачиваем строку обратно
            reverseArray(gameTiles[i]);
        }
        if (moveFlag) {
            addTile();
        }
    }

    public void up() {
        saveState(gameTiles);
        boolean changed = false;

        for (int col = 0; col < gameTiles.length; col++) {
            Tile[] tiles = new Tile[gameTiles.length];

            // Извлекаем колонку из доски
            for (int row = 0; row < gameTiles.length; row++) {
                tiles[row] = gameTiles[row][col];
            }

            // Сжимаем и сливаем плитки в колонке
            boolean compressed = compressTiles(tiles);
            boolean merged = mergeTiles(tiles);

            // Вставляем обратно колонку в доску
            for (int row = 0; row < gameTiles.length; row++) {
                gameTiles[row][col] = tiles[row];
            }

            // Если что-то изменилось, устанавливаем флаг changed
            if (compressed || merged) {
                changed = true;
            }
        }

        if (changed) {
            addTile();
        }
    }

    public void down() {
        saveState(gameTiles);
        boolean changed = false;

        for (int col = 0; col < gameTiles.length; col++) {
            Tile[] tiles = new Tile[gameTiles.length];

            // Извлекаем колонку из доски
            for (int row = 0; row < gameTiles.length; row++) {
                tiles[row] = gameTiles[gameTiles.length - 1 - row][col];
            }

            // Сжимаем и сливаем плитки в колонке
            boolean compressed = compressTiles(tiles);
            boolean merged = mergeTiles(tiles);

            // Вставляем обратно колонку в доску
            for (int row = 0; row < gameTiles.length; row++) {
                gameTiles[gameTiles.length - 1 - row][col] = tiles[row];
            }

            // Если что-то изменилось, устанавливаем флаг changed
            if (compressed || merged) {
                changed = true;
            }
        }

        if (changed) {
            addTile();
        }

    }

    private void reverseArray(Tile[] array) {
        int left = 0;
        int right = array.length - 1;
        while (left < right) {
            Tile temp = array[left];
            array[left] = array[right];
            array[right] = temp;
            left++;
            right--;
        }
    }

}
