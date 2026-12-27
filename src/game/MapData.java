package game;

// MapData: hasil membaca satu file peta. Sebuah method hanya bisa mengembalikan satu nilai,
// jadi petak dan posisi semua entity dibungkus menjadi satu object
public class MapData {

    private final int[][] tiles;         // [baris][kolom], lihat kode petak di TileMap
    private final EntitySpawn player;
    private final EntitySpawn[] coins;
    private final EntitySpawn[] enemies; // semua jenis musuh, dibedakan oleh simbolnya

    public MapData(int[][] tiles, EntitySpawn player, EntitySpawn[] coins, EntitySpawn[] enemies) {
        this.tiles = tiles;
        this.player = player;
        this.coins = coins;
        this.enemies = enemies;
    }

    public int[][] getTiles() { return tiles; }
    public EntitySpawn getPlayer() { return player; }
    public EntitySpawn[] getCoins() { return coins; }
    public EntitySpawn[] getEnemies() { return enemies; }
}
