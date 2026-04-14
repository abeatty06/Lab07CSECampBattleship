import javax.swing.JButton;

public class BattleShipButton extends JButton {
    private final int row;
    private final int col;

    public BattleShipButton(int row, int col) {
        super("~"); // wave for BLANK
        this.row = row;
        this.col = col;
    }

    public int getRowIndex() {
        return row;
    }

    public int getColIndex() {
        return col;
    }
}
