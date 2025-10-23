package com.autoapp.database;

import com.autoapp.model.Maintenance;
import java.sql.*;

public class MaintenanceDAO {

    public boolean addMaintenance(int carId, Maintenance maintenance) {
        String sql = "INSERT INTO maintenances (car_id, description, date, type) VALUES (?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setInt(1, carId);
            pstmt.setString(2, maintenance.getDescription());
            pstmt.setDate(3, new java.sql.Date(maintenance.getDate().getTime()));
            pstmt.setString(4, maintenance.getType().toString());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error agregando mantenimiento: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(null, pstmt, conn);
        }
    }

    public boolean removeMaintenance(int maintenanceId) {
        String sql = "DELETE FROM maintenances WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setInt(1, maintenanceId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error eliminando mantenimiento: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(null, pstmt, conn);
        }
    }

    public boolean maintenanceExists(int carId, int maintenanceId) {
        String sql = "SELECT id FROM maintenances WHERE id = ? AND car_id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setInt(1, maintenanceId);
            pstmt.setInt(2, carId);

            rs = pstmt.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            System.err.println("Error verificando mantenimiento: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(rs, pstmt, conn);
        }
    }

    // Método auxiliar para cerrar recursos
    private void closeResources(ResultSet rs, PreparedStatement pstmt, Connection conn) {
        try {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
            // NO cerramos la conexión aquí
        } catch (SQLException e) {
            System.err.println("Error cerrando recursos: " + e.getMessage());
        }
    }
}