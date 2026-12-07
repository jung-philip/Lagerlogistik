package org.example.lager;

/**
 * Alle SQL-Befehle der Anwendung an einer Stelle.
 */
public final class SqlQueries {

    private SqlQueries() {
    }

    // ---------- Tabellen ----------

    public static final String CREATE_STORAGE_TABLE = """
        CREATE TABLE IF NOT EXISTS Storage (
            ID INTEGER PRIMARY KEY AUTOINCREMENT,
            Location TEXT NOT NULL,
            Name TEXT NOT NULL
        );
        """;

    public static final String CREATE_ITEM_TABLE = """
        CREATE TABLE IF NOT EXISTS Item (
            ID INTEGER PRIMARY KEY AUTOINCREMENT,
            Name TEXT NOT NULL,
            Quantity INTEGER NOT NULL DEFAULT 0,
            StorageID INTEGER,
            MinInventory INTEGER NOT NULL DEFAULT 0,
            FOREIGN KEY (StorageID) REFERENCES Storage(ID) ON DELETE SET NULL
        );
        """;

    public static final String ENABLE_FOREIGN_KEYS = "PRAGMA foreign_keys = ON;";

    // ---------- Storage ----------

    public static final String STORAGE_INSERT = "INSERT INTO Storage (Location, Name) VALUES (?, ?);";
    public static final String STORAGE_SELECT_BY_ID = "SELECT ID, Location, Name FROM Storage WHERE ID = ?;";
    public static final String STORAGE_SELECT_ALL = "SELECT ID, Location, Name FROM Storage ORDER BY ID;";
    public static final String STORAGE_UPDATE = "UPDATE Storage SET Location = ?, Name = ? WHERE ID = ?;";
    public static final String STORAGE_DELETE = "DELETE FROM Storage WHERE ID = ?;";

    // ---------- Item ----------

    private static final String ITEM_SELECT_WITH_STORAGE = """
        SELECT
            i.ID,
            i.Name,
            i.Quantity,
            i.StorageID,
            i.MinInventory,
            s.Location AS StorageLocation,
            s.Name AS StorageName
        FROM Item i
        LEFT JOIN Storage s ON i.StorageID = s.ID
        """;

    public static final String ITEM_SELECT_BY_ID = ITEM_SELECT_WITH_STORAGE + " WHERE i.ID = ?;";
    public static final String ITEM_SELECT_ALL = ITEM_SELECT_WITH_STORAGE + " ORDER BY i.ID;";
    public static final String ITEM_INSERT =
            "INSERT INTO Item (Name, Quantity, StorageID, MinInventory) VALUES (?, ?, ?, ?);";
    public static final String ITEM_UPDATE =
            "UPDATE Item SET Name = ?, Quantity = ?, StorageID = ?, MinInventory = ? WHERE ID = ?;";
    public static final String ITEM_DELETE = "DELETE FROM Item WHERE ID = ?;";
}
