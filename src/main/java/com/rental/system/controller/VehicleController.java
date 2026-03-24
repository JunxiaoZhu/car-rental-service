package com.rental.system.controller;

import com.rental.system.common.PageResult;
import com.rental.system.common.Result;
import com.rental.system.dto.CompleteRepairDTO;
import com.rental.system.dto.CompleteRenewalDTO;
import com.rental.system.dto.CompleteMaintenanceDTO;
import com.rental.system.dto.VehicleDTO;
import com.rental.system.dto.VehicleQueryDTO;
import com.rental.system.entity.Vehicle;
import com.rental.system.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/vehicles")
@CrossOrigin(origins = "*")
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;

    @GetMapping
    public Result<PageResult<Vehicle>> getVehicleList(VehicleQueryDTO query) {
        PageResult<Vehicle> result = vehicleService.getVehicleList(query);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Vehicle> getVehicleById(@PathVariable Long id) {
        Vehicle vehicle = vehicleService.getVehicleById(id);
        if (vehicle == null) {
            return Result.error("车辆不存在");
        }
        return Result.success(vehicle);
    }

    @PostMapping
    public Result<Vehicle> saveVehicle(@RequestBody VehicleDTO vehicleDTO) {
        try {
            Vehicle vehicle = vehicleService.saveVehicle(vehicleDTO);
            return Result.success("车辆保存成功", vehicle);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping
    public Result<Vehicle> updateVehicle(@RequestBody VehicleDTO vehicleDTO) {
        try {
            Vehicle vehicle = vehicleService.updateVehicle(vehicleDTO);
            return Result.success("车辆更新成功", vehicle);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteVehicle(@PathVariable Long id) {
        boolean success = vehicleService.deleteVehicle(id);
        if (success) {
            return Result.success("车辆删除成功", true);
        }
        return Result.error("车辆删除失败");
    }

    /**
     * 完成维修
     */
    @PostMapping("/{id}/complete-repair")
    public Result<Boolean> completeRepair(@PathVariable Long id, @RequestBody CompleteRepairDTO dto) {
        vehicleService.completeRepair(id, dto);
        return Result.success("维修已完成", true);
    }

    /**
     * 完成续保
     */
    @PostMapping("/{id}/complete-renewal")
    public Result<Boolean> completeRenewal(@PathVariable Long id, @RequestBody CompleteRenewalDTO dto) {
        vehicleService.completeRenewal(id, dto);
        return Result.success("续保已完成", true);
    }

    /**
     * 完成保养
     */
    @PostMapping("/{id}/complete-maintenance")
    public Result<Boolean> completeMaintenance(@PathVariable Long id, @RequestBody CompleteMaintenanceDTO dto) {
        vehicleService.completeMaintenance(id, dto);
        return Result.success("保养已完成", true);
    }

    /**
     * 送修（将车辆状态置为维修中）
     */
    @PostMapping("/{id}/send-to-maintenance")
    public Result<Boolean> sendToMaintenance(@PathVariable Long id) {
        vehicleService.sendToMaintenance(id);
        return Result.success("已送修", true);
    }

    /**
     * 更新车辆状态（用于租赁流程）
     */
    @PutMapping("/{id}/status")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String status = body == null ? null : body.get("status");
        vehicleService.updateVehicleStatus(id, status);
        return Result.success("状态更新成功", true);
    }
}
