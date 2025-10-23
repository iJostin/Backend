package com.autoapp.database;

import com.autoapp.model.Car;
import com.autoapp.model.Maintenance;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CarDAO {

    public List<Car> getCarsByOwner(String owner) {
        List<Car> cars = new ArrayList<>();
        String sql = "SELECT * FROM cars WHERE owner_username = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, owner);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Car car = new Car(
                        rs.getInt("id"),
                        rs.getString("brand"),
                        rs.getString("model"),
                        rs.getInt("year"),
                        rs.getString("owner_username")
                );

                // Cargar mantenimientos del auto
                car.setMaintenances(getMaintenancesByCarId(car.getId()));
                cars.add(car);
            }

        } catch (SQLException e) {
            System.err.println("Error obteniendo autos: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Cerrar recursos manualmente en el orden inverso
            closeResources(rs, pstmt, conn);
        }
        return cars;
    }

    public Car getCarById(int id, String owner) {
        String sql = "SELECT * FROM cars WHERE id = ? AND owner_username = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            pstmt.setString(2, owner);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                Car car = new Car(
                        rs.getInt("id"),
                        rs.getString("brand"),
                        rs.getString("model"),
                        rs.getInt("year"),
                        rs.getString("owner_username")
                );
                car.setMaintenances(getMaintenancesByCarId(car.getId()));
                return car;
            }

        } catch (SQLException e) {
            System.err.println("Error obteniendo auto: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return null;
    }

    public int addCar(Car car) {
        String sql = "INSERT INTO cars (brand, model, year, owner_username) VALUES (?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet generatedKeys = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            pstmt.setString(1, car.getBrand());
            pstmt.setString(2, car.getModel());
            pstmt.setInt(3, car.getYear());
            pstmt.setString(4, car.getOwner());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error agregando auto: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(generatedKeys, pstmt, conn);
        }
        return -1;
    }

    public boolean updateCar(Car car) {
        String sql = "UPDATE cars SET brand = ?, model = ?, year = ? WHERE id = ? AND owner_username = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, car.getBrand());
            pstmt.setString(2, car.getModel());
            pstmt.setInt(3, car.getYear());
            pstmt.setInt(4, car.getId());
            pstmt.setString(5, car.getOwner());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error actualizando auto: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(null, pstmt, conn);
        }
    }

    public boolean deleteCar(int id, String owner) {
        String sql = "DELETE FROM cars WHERE id = ? AND owner_username = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setInt(1, id);
            pstmt.setString(2, owner);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error eliminando auto: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeResources(null, pstmt, conn);
        }
    }

    private List<Maintenance> getMaintenancesByCarId(int carId) {
        List<Maintenance> maintenances = new ArrayList<>();
        String sql = "SELECT * FROM maintenances WHERE car_id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getInstance().getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, carId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Maintenance maintenance = new Maintenance(
                        rs.getInt("id"),
                        rs.getString("description"),
                        rs.getDate("date"),
                        Maintenance.MaintenanceType.valueOf(rs.getString("type"))
                );
                maintenances.add(maintenance);
            }

        } catch (SQLException e) {
            System.err.println("Error obteniendo mantenimientos: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return maintenances;
    }

    // Método auxiliar para cerrar recursos
    private void closeResources(ResultSet rs, PreparedStatement pstmt, Connection conn) {
        try {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
            // NO cerramos la conexión aquí, la reutilizamos
        } catch (SQLException e) {
            System.err.println("Error cerrando recursos: " + e.getMessage());
        }
    }
}