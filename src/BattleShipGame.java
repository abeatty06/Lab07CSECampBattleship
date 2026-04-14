import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BattleShipGame {

    public static final int BOARD_SIZE = 10;
    private static final int[] SHIP_SIZES = {5, 4, 3, 3, 2}; // descending

    private final CellState[][] board;
    private final List<Ship> ships;

    private int missCounter;       // current consecutive misses [0-5]
    private int strikeCounter;     // [0-3]
    private int totalMissCounter;  // [0-83]
    private int totalHitCounter;   // [0-17]

    private boolean gameOver;

    public BattleShipGame() {
        board = new CellState[BOARD_SIZE][BOARD_SIZE];
        ships = new ArrayList<>();
        resetGame();
    }

    public void resetGame() {
        // initialize board
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                board[r][c] = CellState.BLANK;
            }
        }
        ships.clear();
        placeAllShipsRandomly();

        missCounter = 0;
        strikeCounter = 0;
        totalMissCounter = 0;
        totalHitCounter = 0;
        gameOver = false;
    }

    public CellState getCellState(int row, int col) {
        return board[row][col];
    }

    public int getMissCounter() {
        return missCounter;
    }

    public int getStrikeCounter() {
        return strikeCounter;
    }

    public int getTotalMissCounter() {
        return totalMissCounter;
    }

    public int getTotalHitCounter() {
        return totalHitCounter;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean allShipsSunk() {
        for (Ship s : ships) {
            if (!s.isSunk()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Process a shot at (row, col).
     * Returns a small result object describing what happened.
     */
    public ShotResult fireAt(int row, int col) {
        if (gameOver) {
            return new ShotResult(false, false, false, null);
        }

        CellState current = board[row][col];

        // If already hit or miss, ignore (GUI should disable button anyway)
        if (current == CellState.HIT || current == CellState.MISS) {
            return new ShotResult(false, false, false, null);
        }

        boolean isHit = false;
        boolean shipSunk = false;
        Ship sunkShip = null;

        if (current == CellState.SHIP) {
            // hit
            board[row][col] = CellState.HIT;
            isHit = true;
            totalHitCounter++;
            missCounter = 0; // reset consecutive misses

            // find which ship and register hit
            for (Ship s : ships) {
                if (s.occupies(row, col)) {
                    s.registerHit();
                    if (s.isSunk()) {
                        shipSunk = true;
                        sunkShip = s;
                    }
                    break;
                }
            }

            // check win
            if (allShipsSunk()) {
                gameOver = true;
            }

        } else {
            // miss
            board[row][col] = CellState.MISS;
            isHit = false;
            totalMissCounter++;
            missCounter++;

            if (missCounter >= 5) {
                strikeCounter++;
                missCounter = 0;
                if (strikeCounter >= 3) {
                    gameOver = true;
                }
            }
        }

        return new ShotResult(isHit, shipSunk, gameOver, sunkShip);
    }

    private void placeAllShipsRandomly() {
        Random rand = new Random();

        for (int size : SHIP_SIZES) {
            boolean placed = false;
            while (!placed) {
                boolean horizontal = rand.nextBoolean();
                int row = rand.nextInt(BOARD_SIZE);
                int col = rand.nextInt(BOARD_SIZE);

                if (canPlaceShip(row, col, size, horizontal)) {
                    Ship ship = new Ship(size);
                    if (horizontal) {
                        for (int c = col; c < col + size; c++) {
                            board[row][c] = CellState.SHIP;
                            ship.addCoordinate(row, c);
                        }
                    } else {
                        for (int r = row; r < row + size; r++) {
                            board[r][col] = CellState.SHIP;
                            ship.addCoordinate(r, col);
                        }
                    }
                    ships.add(ship);
                    placed = true;
                }
            }
        }
    }

    private boolean canPlaceShip(int row, int col, int size, boolean horizontal) {
        if (horizontal) {
            if (col + size > BOARD_SIZE) {
                return false;
            }
            for (int c = col; c < col + size; c++) {
                if (board[row][c] != CellState.BLANK) {
                    return false;
                }
            }
        } else {
            if (row + size > BOARD_SIZE) {
                return false;
            }
            for (int r = row; r < row + size; r++) {
                if (board[r][col] != CellState.BLANK) {
                    return false;
                }
            }
        }
        return true;
    }

    // Helper class to describe the result of a shot
    public static class ShotResult {
        public final boolean hit;
        public final boolean shipSunk;
        public final boolean gameOver;
        public final Ship sunkShip;

        public ShotResult(boolean hit, boolean shipSunk, boolean gameOver, Ship sunkShip) {
            this.hit = hit;
            this.shipSunk = shipSunk;
            this.gameOver = gameOver;
            this.sunkShip = sunkShip;
        }
    }
}
