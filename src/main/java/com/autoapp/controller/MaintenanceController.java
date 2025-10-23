package com.autoapp.controller;

import com.autoapp.service.MaintenanceService;
import com.autoapp.service.CarService;
import com.autoapp.model.Maintenance;
import java.util.Date;

public class MaintenanceController {
    private MaintenanceService maintenanceService;

    // Constructor actualizado para aceptar CarService
    public MaintenanceController(CarService carService) {
        this.maintenanceService = new MaintenanceService(carService);
    }

    public boolean addMaintenance(int carId, String owner, String description,
                                  Date date, Maintenance.MaintenanceType type) {
        return maintenanceService.addMaintenanceToCar(carId, owner, description, date, type);
    }

    public boolean removeMaintenance(int carId, int maintenanceId, String owner) {
        return maintenanceService.removeMaintenanceFromCar(carId, maintenanceId, owner);
    }
}