import java.util.ArrayList;
import java.util.List;

public class Ship {
    private final int size;
    private final List<int[]> coordinates; // each element: {row, col}
    private int hits;

    public Ship(int size) {
        this.size = size;
        this.coordinates = new ArrayList<>();
        this.hits = 0;
    }

    public int getSize() {
        return size;
    }

    public void addCoordinate(int row, int col) {
        coordinates.add(new int[]{row, col});
    }

    public boolean occupies(int row, int col) {
        for (int[] coord : coordinates) {
            if (coord[0] == row && coord[1] == col) {
                return true;
            }
        }
        return false;
    }

    public void registerHit() {
        hits++;
    }

    public boolean isSunk() {
        return hits >= size;
    }
}
