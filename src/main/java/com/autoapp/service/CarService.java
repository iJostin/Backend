package com.autoapp.service;

import com.autoapp.model.Car;
import com.autoapp.database.CarDAO;
import java.util.List;

public class CarService {
    private CarDAO carDAO;

    public CarService() {
        this.carDAO = new CarDAO();
    }

    public List<Car> getCarsByOwner(String owner) {
        return carDAO.getCarsByOwner(owner);
    }

    public Car getCarById(int id, String owner) {
        return carDAO.getCarById(id, owner);
    }

    public Car addCar(String brand, String model, int year, String owner) {
        Car car = new Car(-1, brand, model, year, owner);
        int generatedId = carDAO.addCar(car);
        if (generatedId != -1) {
            car.setId(generatedId);
            return car;
        }
        return null;
    }

    public boolean updateCar(int id, String brand, String model, int year, String owner) {
        Car car = new Car(id, brand, model, year, owner);
        return carDAO.updateCar(car);
    }

    public boolean deleteCar(int id, String owner) {
        return carDAO.deleteCar(id, owner);
    }

    // Getter para el DAO (necesario para MaintenanceService)
    public CarDAO getCarDAO() {
        return carDAO;
    }
}