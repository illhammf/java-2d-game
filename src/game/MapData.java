package game;

import java.util.List;

// MapData: hasil membaca satu file peta. Sebuah method hanya bisa mengembalikan satu nilai,
// jadi petak dan posisi semua entity dibungkus menjadi satu object
public class MapData {

    private final int[][] tiles;         // [baris][kolom], lihat kode petak di TileMap
    private final EntitySpawn player;

    // LIST adalah interface: ia menjelaskan APA yang bisa dilakukan (add, get, size), bukan caranya.
    // Isinya ArrayList yang dibuat oleh MapLoader. <EntitySpawn> = daftar ini hanya untuk EntitySpawn
    private final List<EntitySpawn> coins;
    private final List<EntitySpawn> potions;
    private final List<EntitySpawn> enemies; // semua jenis musuh, dibedakan oleh simbolnya

    public MapData(int[][] tiles, EntitySpawn player, List<EntitySpawn> coins,
                   List<EntitySpawn> potions, List<EntitySpawn> enemies) {
        this.tiles = tiles;
        this.player = player;
        this.coins = coins;
        this.potions = potions;
        this.enemies = enemies;
    }

    public int[][] getTiles() { return tiles; }
    public EntitySpawn getPlayer() { return player; }
    public List<EntitySpawn> getCoins() { return coins; }
    public List<EntitySpawn> getPotions() { return potions; }
    public List<EntitySpawn> getEnemies() { return enemies; }
}
