package com.autoapp.socketcontroller;

import basecontroller.IBaseController;
import com.autoapp.model.Car;
import com.autoapp.model.Maintenance;
import com.autoapp.service.CarService;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Controlador de autos que implementa IBaseController
 */
public class CarSocketController implements IBaseController<JsonObject, JsonObject> {

    private final CarService carService;
    private final Gson gson;
    private final SimpleDateFormat dateFormat;

    public CarSocketController() {
        this.carService = new CarService();
        this.gson = new Gson();
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    }

    @Override
    public String getControllerName() {
        return "Car";
    }

    @Override
    public JsonObject route(JsonObject request) {
        String action = request.get("action").getAsString();
        JsonObject response = new JsonObject();

        switch (action) {
            case "getAll":
                return handleGetAll(request);
            case "getById":
                return handleGetById(request);
            case "add":
                return handleAdd(request);
            case "update":
                return handleUpdate(request);
            case "delete":
                return handleDelete(request);
            default:
                response.addProperty("success", false);
                response.addProperty("error", "Acción desconocida: " + action);
                return response;
        }
    }

    private JsonObject handleGetAll(JsonObject request) {
        JsonObject response = new JsonObject();

        try {
            String owner = request.get("owner").getAsString();
            List<Car> cars = carService.getCarsByOwner(owner);

            JsonArray carsArray = new JsonArray();
            for (Car car : cars) {
                JsonObject carJson = new JsonObject();
                carJson.addProperty("id", car.getId());
                carJson.addProperty("brand", car.getBrand());
                carJson.addProperty("model", car.getModel());
                carJson.addProperty("year", car.getYear());
                carJson.addProperty("owner", car.getOwner());

                // Incluir mantenimientos si existen
                if (car.getMaintenances() != null && !car.getMaintenances().isEmpty()) {
                    JsonArray maintenancesArray = new JsonArray();
                    for (Maintenance m : car.getMaintenances()) {
                        JsonObject mJson = new JsonObject();
                        mJson.addProperty("id", m.getId());
                        mJson.addProperty("description", m.getDescription());
                        mJson.addProperty("date", dateFormat.format(m.getDate()));
                        mJson.addProperty("type", m.getType().toString());
                        maintenancesArray.add(mJson);
                    }
                    carJson.add("maintenances", maintenancesArray);
                }

                carsArray.add(carJson);
            }

            response.addProperty("success", true);
            response.add("data", carsArray);
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("error", "Error obteniendo autos: " + e.getMessage());
            e.printStackTrace();
        }

        return response;
    }

    private JsonObject handleGetById(JsonObject request) {
        JsonObject response = new JsonObject();

        try {
            int id = request.get("id").getAsInt();
            String owner = request.get("owner").getAsString();

            Car car = carService.getCarById(id, owner);

            if (car != null) {
                JsonObject carJson = new JsonObject();
                carJson.addProperty("id", car.getId());
                carJson.addProperty("brand", car.getBrand());
                carJson.addProperty("model", car.getModel());
                carJson.addProperty("year", car.getYear());
                carJson.addProperty("owner", car.getOwner());

                response.addProperty("success", true);
                response.add("data", carJson);
            } else {
                response.addProperty("success", false);
                response.addProperty("error", "Auto no encontrado");
            }
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("error", "Error obteniendo auto: " + e.getMessage());
            e.printStackTrace();
        }

        return response;
    }

    private JsonObject handleAdd(JsonObject request) {
        JsonObject response = new JsonObject();

        try {
            String brand = request.get("brand").getAsString();
            String model = request.get("model").getAsString();
            int year = request.get("year").getAsInt();
            String owner = request.get("owner").getAsString();

            Car car = carService.addCar(brand, model, year, owner);

            if (car != null) {
                JsonObject carJson = new JsonObject();
                carJson.addProperty("id", car.getId());
                carJson.addProperty("brand", car.getBrand());
                carJson.addProperty("model", car.getModel());
                carJson.addProperty("year", car.getYear());
                carJson.addProperty("owner", car.getOwner());

                response.addProperty("success", true);
                response.addProperty("message", "Auto agregado exitosamente");
                response.addProperty("id", car.getId());
                response.add("data", carJson);
            } else {
                response.addProperty("success", false);
                response.addProperty("error", "No se pudo agregar el auto");
            }
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("error", "Error agregando auto: " + e.getMessage());
            e.printStackTrace();
        }

        return response;
    }

    private JsonObject handleUpdate(JsonObject request) {
        JsonObject response = new JsonObject();

        try {
            int id = request.get("id").getAsInt();
            String brand = request.get("brand").getAsString();
            String model = request.get("model").getAsString();
            int year = request.get("year").getAsInt();
            String owner = request.get("owner").getAsString();

            boolean success = carService.updateCar(id, brand, model, year, owner);

            if (success) {
                response.addProperty("success", true);
                response.addProperty("message", "Auto actualizado exitosamente");
            } else {
                response.addProperty("success", false);
                response.addProperty("error", "Auto no encontrado o no se pudo actualizar");
            }
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("error", "Error actualizando auto: " + e.getMessage());
            e.printStackTrace();
        }

        return response;
    }

    private JsonObject handleDelete(JsonObject request) {
        JsonObject response = new JsonObject();

        try {
            int id = request.get("id").getAsInt();
            String owner = request.get("owner").getAsString();

            boolean success = carService.deleteCar(id, owner);

            if (success) {
                response.addProperty("success", true);
                response.addProperty("message", "Auto eliminado exitosamente");
            } else {
                response.addProperty("success", false);
                response.addProperty("error", "Auto no encontrado o no se pudo eliminar");
            }
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("error", "Error eliminando auto: " + e.getMessage());
            e.printStackTrace();
        }

        return response;
    }

    // Método público para que MaintenanceController pueda acceder al servicio
    public CarService getCarService() {
        return carService;
    }
}