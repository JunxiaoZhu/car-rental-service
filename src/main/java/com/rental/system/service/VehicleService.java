package com.rental.system.service;

import com.rental.system.common.PageResult;
import com.rental.system.dto.VehicleDTO;
import com.rental.system.dto.VehicleQueryDTO;
import com.rental.system.dto.CompleteRepairDTO;
import com.rental.system.dto.CompleteRenewalDTO;
import com.rental.system.dto.CompleteMaintenanceDTO;
import com.rental.system.entity.Vehicle;

public interface VehicleService {

    PageResult<Vehicle> getVehicleList(VehicleQueryDTO query);

    Vehicle getVehicleById(Long id);

    Vehicle saveVehicle(VehicleDTO vehicleDTO);

    Vehicle updateVehicle(VehicleDTO vehicleDTO);

    boolean deleteVehicle(Long id);

    boolean checkPlateNumberExists(String plateNumber, Long excludeId);

    /**
     * 完成维修
     */
    void completeRepair(Long vehicleId, CompleteRepairDTO dto);

    /**
     * 完成续保
     */
    void completeRenewal(Long vehicleId, CompleteRenewalDTO dto);

    /**
     * 完成保养
     */
    void completeMaintenance(Long vehicleId, CompleteMaintenanceDTO dto);

    /**
     * 送修（将车辆状态置为 MAINTENANCE）
     */
    void sendToMaintenance(Long vehicleId);

    /**
     * 更新车辆状态（用于租赁流程流转）
     */
    void updateVehicleStatus(Long vehicleId, String status);
}
