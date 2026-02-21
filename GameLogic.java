import java.util.Random;

public class GameLogic {
    private int[][] board;
    private int size = 4;
    private int emptyRow;
    private int emptyCol;
    private int moveCount = 0;
    private boolean isGameFinished = false;

    public GameLogic() {
        startNewGame();
    }

    public void setSize(int newSize) {
        this.size = newSize;
        startNewGame();
    }

    public int getSize() {
        return size;
    }

    public void startNewGame() {
        board = new int[size][size];
        moveCount = 0;
        isGameFinished = false;
        initSolvedBoard();
        shuffle();
    }

    public void cheatSolve() {
        initSolvedBoard();
        isGameFinished = true;
    }

    private void initSolvedBoard() {
        int count = 1;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                board[i][j] = count;
                count++;
            }
        }
        board[size - 1][size - 1] = 0;
        emptyRow = size - 1;
        emptyCol = size - 1;
    }

    public void shuffle() {
        Random random = new Random();
        int n = 200;
        while (n > 0) {
            int direction = random.nextInt(4);
            int row = emptyRow;
            int col = emptyCol;

            if (direction == 0) row--;
            else if (direction == 1) row++;
            else if (direction == 2) col--;
            else col++;

            if (isValid(row, col)) {
                makeMove(row, col);
                n--;
            }
        }
    }

    private boolean isValid(int row, int col) {
        return row >= 0 && row < size && col >= 0 && col < size;
    }

    public boolean move(int row, int col) {
        if (isGameFinished) return false;

        if (Math.abs(emptyRow - row) + Math.abs(emptyCol - col) == 1) {
            makeMove(row, col);
            moveCount++;

            if (checkWinCondition()) {
                isGameFinished = true;
            }
            return true;
        }
        return false;
    }

    private void makeMove(int row, int col) {
        board[emptyRow][emptyCol] = board[row][col];
        board[row][col] = 0;
        emptyRow = row;
        emptyCol = col;
    }

    private boolean checkWinCondition() {
        int count = 1;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (i == size - 1 && j == size - 1) return board[i][j] == 0;
                if (board[i][j] != count) return false;
                count++;
            }
        }
        return true;
    }

    public int getTile(int row, int col) {
        return board[row][col];
    }

    public int getMoveCount() {
        return moveCount;
    }

    public boolean isGameFinished() {
        return isGameFinished;
    }
}