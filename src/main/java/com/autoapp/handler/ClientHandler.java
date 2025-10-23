package com.autoapp.handler;

import com.autoapp.controller.AuthController;
import com.autoapp.controller.CarController;
import com.autoapp.controller.MaintenanceController;
import com.autoapp.model.Car;
import com.autoapp.model.Maintenance;
import java.io.*;
import java.net.Socket;
import java.util.List;

public class ClientHandler extends Thread {
    private Socket clientSocket;
    private AuthController authController;
    private CarController carController;
    private MaintenanceController maintenanceController;
    private String currentUser;

    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
        this.authController = new AuthController();
        this.carController = new CarController();
        this.maintenanceController = new MaintenanceController(carController.getCarService());
    }

    @Override
    public void run() {
        try (ObjectInputStream input = new ObjectInputStream(clientSocket.getInputStream());
             ObjectOutputStream output = new ObjectOutputStream(clientSocket.getOutputStream())) {

            while (true) {
                String command = (String) input.readObject();

                switch (command) {
                    case "LOGIN":
                        handleLogin(input, output);
                        break;
                    case "GET_CARS":
                        handleGetCars(output);
                        break;
                    case "ADD_CAR":
                        handleAddCar(input, output);
                        break;
                    case "UPDATE_CAR":
                        handleUpdateCar(input, output);
                        break;
                    case "DELETE_CAR":
                        handleDeleteCar(input, output);
                        break;
                    case "ADD_MAINTENANCE":
                        handleAddMaintenance(input, output);
                        break;
                    case "GET_MAINTENANCES":
                        handleGetMaintenances(input, output);
                        break;
                    case "DELETE_MAINTENANCE":
                        handleDeleteMaintenance(input, output);
                        break;
                    case "LOGOUT":
                        return;
                    default:
                        output.writeObject("ERROR: Comando desconocido");
                        break;
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Cliente desconectado: " + e.getMessage());
        }
    }

    private void handleLogin(ObjectInputStream input, ObjectOutputStream output)
            throws IOException, ClassNotFoundException {
        String username = (String) input.readObject();
        String password = (String) input.readObject();

        boolean success = authController.login(username, password);
        if (success) {
            currentUser = username;
            output.writeObject("SUCCESS");
        } else {
            output.writeObject("ERROR: Credenciales inválidas");
        }
    }

    private void handleGetCars(ObjectOutputStream output) throws IOException {
        if (currentUser == null) {
            output.writeObject("ERROR: No autenticado");
            return;
        }
        List<Car> cars = carController.getUserCars(currentUser);
        output.writeObject(cars);
    }

    private void handleAddCar(ObjectInputStream input, ObjectOutputStream output)
            throws IOException, ClassNotFoundException {
        if (currentUser == null) {
            output.writeObject("ERROR: No autenticado");
            return;
        }
        String brand = (String) input.readObject();
        String model = (String) input.readObject();
        int year = (Integer) input.readObject();

        Car car = carController.addCar(brand, model, year, currentUser);
        if (car != null) {
            output.writeObject("SUCCESS:" + car.getId());
        } else {
            output.writeObject("ERROR: No se pudo agregar el auto");
        }
    }

    private void handleUpdateCar(ObjectInputStream input, ObjectOutputStream output)
            throws IOException, ClassNotFoundException {
        if (currentUser == null) {
            output.writeObject("ERROR: No autenticado");
            return;
        }
        int id = (Integer) input.readObject();
        String brand = (String) input.readObject();
        String model = (String) input.readObject();
        int year = (Integer) input.readObject();

        boolean success = carController.updateCar(id, brand, model, year, currentUser);
        output.writeObject(success ? "SUCCESS" : "ERROR: Auto no encontrado");
    }

    private void handleDeleteCar(ObjectInputStream input, ObjectOutputStream output)
            throws IOException, ClassNotFoundException {
        if (currentUser == null) {
            output.writeObject("ERROR: No autenticado");
            return;
        }
        int id = (Integer) input.readObject();
        boolean success = carController.deleteCar(id, currentUser);
        output.writeObject(success ? "SUCCESS" : "ERROR: Auto no encontrado");
    }

    private void handleAddMaintenance(ObjectInputStream input, ObjectOutputStream output)
            throws IOException, ClassNotFoundException {
        if (currentUser == null) {
            output.writeObject("ERROR: No autenticado");
            return;
        }
        int carId = (Integer) input.readObject();
        String description = (String) input.readObject();
        java.util.Date date = (java.util.Date) input.readObject();

        // CORRECCIÓN: Recibir como String y convertirlo
        String typeString = (String) input.readObject();
        Maintenance.MaintenanceType type;

        try {
            type = Maintenance.MaintenanceType.valueOf(typeString);
        } catch (IllegalArgumentException e) {
            output.writeObject("ERROR: Tipo de mantenimiento inválido. Use: RUTINA, MODIFICACION o REPARACION");
            return;
        }

        boolean success = maintenanceController.addMaintenance(carId, currentUser, description, date, type);
        output.writeObject(success ? "SUCCESS" : "ERROR: No se pudo agregar el mantenimiento");
    }

    private void handleGetMaintenances(ObjectInputStream input, ObjectOutputStream output)
            throws IOException, ClassNotFoundException {
        if (currentUser == null) {
            output.writeObject("ERROR: No autenticado");
            return;
        }
        int carId = (Integer) input.readObject();
        Car car = carController.getCar(carId, currentUser);
        if (car != null) {
            output.writeObject(car.getMaintenances());
        } else {
            output.writeObject("ERROR: Auto no encontrado");
        }
    }

    private void handleDeleteMaintenance(ObjectInputStream input, ObjectOutputStream output)
            throws IOException, ClassNotFoundException {
        if (currentUser == null) {
            output.writeObject("ERROR: No autenticado");
            return;
        }
        int carId = (Integer) input.readObject();
        int maintenanceId = (Integer) input.readObject();

        boolean success = maintenanceController.removeMaintenance(carId, maintenanceId, currentUser);
        output.writeObject(success ? "SUCCESS" : "ERROR: No se pudo eliminar el mantenimiento");
    }
}