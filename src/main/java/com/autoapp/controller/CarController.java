package com.autoapp.controller;

import com.autoapp.model.Car;
import com.autoapp.service.CarService;
import java.util.List;

public class CarController {
    private CarService carService;

    public CarController() {
        this.carService = new CarService();
    }

    // Método getter para el servicio (NUEVO)
    public CarService getCarService() {
        return carService;
    }

    public List<Car> getUserCars(String owner) {
        return carService.getCarsByOwner(owner);
    }

    public Car getCar(int id, String owner) {
        return carService.getCarById(id, owner);
    }

    public Car addCar(String brand, String model, int year, String owner) {
        return carService.addCar(brand, model, year, owner);
    }

    public boolean updateCar(int id, String brand, String model, int year, String owner) {
        return carService.updateCar(id, brand, model, year, owner);
    }

    public boolean deleteCar(int id, String owner) {
        return carService.deleteCar(id, owner);
    }
}