package org.example.lager.repository;

import org.example.lager.Database;
import org.example.lager.SqlQueries;
import org.example.lager.model.Storage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class StorageRepository {

    public boolean insert(Storage storage) {
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(SqlQueries.STORAGE_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, storage.getLocation());
            pstmt.setString(2, storage.getName());

            if (pstmt.executeUpdate() == 0) {
                return false;
            }

            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    storage.setId(keys.getInt(1));
                }
            }
            return true;
        } catch (SQLException e) {
            System.err.println("Error inserting storage: " + e.getMessage());
            return false;
        }
    }

    public Storage findById(int id) {
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(SqlQueries.STORAGE_SELECT_BY_ID)) {
            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding storage by ID: " + e.getMessage());
        }
        return null;
    }

    public List<Storage> findAll() {
        List<Storage> storages = new ArrayList<>();

        try (Connection conn = Database.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SqlQueries.STORAGE_SELECT_ALL)) {
            while (rs.next()) {
                storages.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error loading storages: " + e.getMessage());
        }
        return storages;
    }

    public boolean update(Storage storage) {
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(SqlQueries.STORAGE_UPDATE)) {
            pstmt.setString(1, storage.getLocation());
            pstmt.setString(2, storage.getName());
            pstmt.setInt(3, storage.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating storage: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(SqlQueries.STORAGE_DELETE)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting storage: " + e.getMessage());
            return false;
        }
    }

    private Storage mapRow(ResultSet rs) throws SQLException {
        return new Storage(
                rs.getInt("ID"),
                rs.getString("Location"),
                rs.getString("Name")
        );
    }
}
