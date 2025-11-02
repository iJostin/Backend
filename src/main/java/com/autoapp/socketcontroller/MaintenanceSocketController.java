package com.autoapp.socketcontroller;

import basecontroller.IBaseController;
import com.autoapp.model.Maintenance;
import com.autoapp.service.MaintenanceService;
import com.google.gson.JsonObject;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Controlador de mantenimientos que implementa IBaseController
 */
public class MaintenanceSocketController implements IBaseController<JsonObject, JsonObject> {

    private final MaintenanceService maintenanceService;
    private final SimpleDateFormat dateFormat;

    public MaintenanceSocketController(CarSocketController carController) {
        this.maintenanceService = new MaintenanceService(carController.getCarService());
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    }

    @Override
    public String getControllerName() {
        return "Maintenance";
    }

    @Override
    public JsonObject route(JsonObject request) {
        String action = request.get("action").getAsString();
        JsonObject response = new JsonObject();

        switch (action) {
            case "add":
                return handleAdd(request);
            case "remove":
                return handleRemove(request);
            default:
                response.addProperty("success", false);
                response.addProperty("error", "Acción desconocida: " + action);
                return response;
        }
    }

    private JsonObject handleAdd(JsonObject request) {
        JsonObject response = new JsonObject();

        try {
            int carId = request.get("carId").getAsInt();
            String owner = request.get("owner").getAsString();
            String description = request.get("description").getAsString();
            String dateStr = request.get("date").getAsString();
            String typeStr = request.get("type").getAsString();

            // Parsear fecha
            Date date = dateFormat.parse(dateStr);

            // Validar tipo
            Maintenance.MaintenanceType type;
            try {
                type = Maintenance.MaintenanceType.valueOf(typeStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                response.addProperty("success", false);
                response.addProperty("error", "Tipo inválido. Use: RUTINA, MODIFICACION o REPARACION");
                return response;
            }

            boolean success = maintenanceService.addMaintenanceToCar(carId, owner, description, date, type);

            if (success) {
                response.addProperty("success", true);
                response.addProperty("message", "Mantenimiento agregado exitosamente");
            } else {
                response.addProperty("success", false);
                response.addProperty("error", "No se pudo agregar el mantenimiento. Verifique que el auto existe.");
            }
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("error", "Error agregando mantenimiento: " + e.getMessage());
            e.printStackTrace();
        }

        return response;
    }

    private JsonObject handleRemove(JsonObject request) {
        JsonObject response = new JsonObject();

        try {
            int carId = request.get("carId").getAsInt();
            int maintenanceId = request.get("maintenanceId").getAsInt();
            String owner = request.get("owner").getAsString();

            boolean success = maintenanceService.removeMaintenanceFromCar(carId, maintenanceId, owner);

            if (success) {
                response.addProperty("success", true);
                response.addProperty("message", "Mantenimiento eliminado exitosamente");
            } else {
                response.addProperty("success", false);
                response.addProperty("error", "No se pudo eliminar el mantenimiento");
            }
        } catch (Exception e) {
            response.addProperty("success", false);
            response.addProperty("error", "Error eliminando mantenimiento: " + e.getMessage());
            e.printStackTrace();
        }

        return response;
    }
}