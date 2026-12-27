package game;

// EntitySpawn: catatan "simbol apa muncul di petak mana", hasil membaca file peta.
// Ini belum berupa Entity. Object Coin atau Enemy-nya baru dibuat oleh GamePanel
public class EntitySpawn {

    private final char symbol; // huruf di file peta, misalnya 'C'
    private final int col;
    private final int row;

    public EntitySpawn(char symbol, int col, int row) {
        this.symbol = symbol;
        this.col = col;
        this.row = row;
    }

    public char getSymbol() { return symbol; }
    public int getCol() { return col; }
    public int getRow() { return row; }
}
