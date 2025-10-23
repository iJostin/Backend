package com.autoapp.service;

import com.autoapp.model.Maintenance;
import com.autoapp.database.MaintenanceDAO;
import com.autoapp.database.CarDAO;

public class MaintenanceService {
    private MaintenanceDAO maintenanceDAO;
    private CarDAO carDAO;

    public MaintenanceService(CarService carService) {
        this.maintenanceDAO = new MaintenanceDAO();
        this.carDAO = carService.getCarDAO();
    }

    public boolean addMaintenanceToCar(int carId, String owner, String description,
                                       java.util.Date date, Maintenance.MaintenanceType type) {
        // Verificar que el auto existe y pertenece al usuario
        if (carDAO.getCarById(carId, owner) == null) {
            return false;
        }

        Maintenance maintenance = new Maintenance(-1, description, date, type);
        return maintenanceDAO.addMaintenance(carId, maintenance);
    }

    public boolean removeMaintenanceFromCar(int carId, int maintenanceId, String owner) {
        // Verificar que el auto existe y pertenece al usuario
        if (carDAO.getCarById(carId, owner) == null) {
            return false;
        }

        // Verificar que el mantenimiento existe y pertenece al auto
        if (!maintenanceDAO.maintenanceExists(carId, maintenanceId)) {
            return false;
        }

        return maintenanceDAO.removeMaintenance(maintenanceId);
    }
}