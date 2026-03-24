package com.rental.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.system.common.PageResult;
import com.rental.system.dto.VehicleDTO;
import com.rental.system.dto.VehicleQueryDTO;
import com.rental.system.dto.CompleteRepairDTO;
import com.rental.system.dto.CompleteRenewalDTO;
import com.rental.system.dto.CompleteMaintenanceDTO;
import com.rental.system.entity.Vehicle;
import com.rental.system.entity.VehicleRepair;
import com.rental.system.entity.VehicleInsuranceRenewal;
import com.rental.system.entity.VehicleMaintenanceRecord;
import com.rental.system.mapper.VehicleMapper;
import com.rental.system.mapper.VehicleRepairMapper;
import com.rental.system.mapper.VehicleInsuranceRenewalMapper;
import com.rental.system.mapper.VehicleMaintenanceRecordMapper;
import com.rental.system.service.FinanceRecordService;
import com.rental.system.service.VehicleService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class VehicleServiceImpl implements VehicleService {

    @Autowired
    private VehicleMapper vehicleMapper;

    @Autowired
    private VehicleRepairMapper vehicleRepairMapper;

    @Autowired
    private VehicleInsuranceRenewalMapper vehicleInsuranceRenewalMapper;

    @Autowired
    private VehicleMaintenanceRecordMapper vehicleMaintenanceRecordMapper;

    @Autowired
    private FinanceRecordService financeRecordService;

    @Override
    public PageResult<Vehicle> getVehicleList(VehicleQueryDTO query) {
        LambdaQueryWrapper<Vehicle> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(query.getKeywords())) {
            wrapper.and(w -> w.like(Vehicle::getPlateNumber, query.getKeywords())
                    .or().like(Vehicle::getBrand, query.getKeywords())
                    .or().like(Vehicle::getModel, query.getKeywords()));
        }
        if (StringUtils.hasText(query.getBrand())) {
            wrapper.eq(Vehicle::getBrand, query.getBrand());
        }
        if (StringUtils.hasText(query.getLocation())) {
            wrapper.eq(Vehicle::getLocation, query.getLocation());
        }
        if (StringUtils.hasText(query.getStatus())) {
            String status = query.getStatus();
            if ("AVAILABLE".equalsIgnoreCase(status)) {
                // 可租赁：排除明显不可租的状态（租赁中、已预订、维修中）
                wrapper.ne(Vehicle::getStatus, "RENTED")
                        .ne(Vehicle::getStatus, "RESERVED")
                        .ne(Vehicle::getStatus, "MAINTENANCE");
            } else {
                wrapper.eq(Vehicle::getStatus, status);
            }
        }

        wrapper.orderByDesc(Vehicle::getCreateTime);

        Page<Vehicle> page = new Page<>(query.getPage(), query.getSize());
        Page<Vehicle> result = vehicleMapper.selectPage(page, wrapper);

        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    @Override
    public Vehicle getVehicleById(Long id) {
        return vehicleMapper.selectById(id);
    }

    @Override
    public Vehicle saveVehicle(VehicleDTO vehicleDTO) {
        if (checkPlateNumberExists(vehicleDTO.getPlateNumber(), null)) {
            throw new RuntimeException("车牌号已存在");
        }

        Vehicle vehicle = new Vehicle();
        BeanUtils.copyProperties(vehicleDTO, vehicle);
        vehicle.setCreateTime(LocalDateTime.now());
        vehicle.setUpdateTime(LocalDateTime.now());

        vehicleMapper.insert(vehicle);
        return vehicle;
    }

    @Override
    public Vehicle updateVehicle(VehicleDTO vehicleDTO) {
        if (vehicleDTO.getId() == null) {
            throw new RuntimeException("车辆ID不能为空");
        }

        Vehicle existingVehicle = vehicleMapper.selectById(vehicleDTO.getId());
        if (existingVehicle == null) {
            throw new RuntimeException("车辆不存在");
        }

        if (checkPlateNumberExists(vehicleDTO.getPlateNumber(), vehicleDTO.getId())) {
            throw new RuntimeException("车牌号已存在");
        }

        Vehicle vehicle = new Vehicle();
        BeanUtils.copyProperties(vehicleDTO, vehicle);
        vehicle.setUpdateTime(LocalDateTime.now());

        vehicleMapper.updateById(vehicle);
        return vehicleMapper.selectById(vehicleDTO.getId());
    }

    @Override
    public boolean deleteVehicle(Long id) {
        return vehicleMapper.deleteById(id) > 0;
    }

    @Override
    public boolean checkPlateNumberExists(String plateNumber, Long excludeId) {
        LambdaQueryWrapper<Vehicle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Vehicle::getPlateNumber, plateNumber);
        if (excludeId != null) {
            wrapper.ne(Vehicle::getId, excludeId);
        }
        return vehicleMapper.selectCount(wrapper) > 0;
    }

    @Override
    public void completeRepair(Long vehicleId, CompleteRepairDTO dto) {
        Vehicle vehicle = vehicleMapper.selectById(vehicleId);
        if (vehicle == null) {
            throw new RuntimeException("车辆不存在");
        }
        VehicleRepair record = new VehicleRepair();
        record.setVehicleId(vehicleId);
        record.setManagerName(dto.getManagerName());
        record.setManagerPhone(dto.getManagerPhone());
        record.setAmount(dto.getAmount());
        record.setDescription(dto.getDescription());
        record.setRepairStartTime(vehicle.getUpdateTime());
        record.setRepairEndTime(LocalDateTime.now());
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        vehicleRepairMapper.insert(record);
        financeRecordService.recordExpense(
                "VEHICLE_REPAIR",
                record.getId(),
                null,
                vehicleId,
                null,
                "维修",
                dto.getAmount(),
                record.getRepairEndTime(),
                dto.getManagerName(),
                dto.getDescription()
        );

        vehicle.setStatus("AVAILABLE");
        vehicle.setUpdateTime(LocalDateTime.now());
        vehicleMapper.updateById(vehicle);
    }

    @Override
    public void completeRenewal(Long vehicleId, CompleteRenewalDTO dto) {
        Vehicle vehicle = vehicleMapper.selectById(vehicleId);
        if (vehicle == null) {
            throw new RuntimeException("车辆不存在");
        }
        VehicleInsuranceRenewal record = new VehicleInsuranceRenewal();
        record.setVehicleId(vehicleId);
        record.setManagerName(dto.getManagerName());
        record.setManagerPhone(dto.getManagerPhone());
        record.setAmount(dto.getAmount());
        record.setInsuranceCompany(dto.getInsuranceCompany());
        record.setDescription(dto.getDescription());
        record.setRenewalDate(LocalDateTime.now());
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        vehicleInsuranceRenewalMapper.insert(record);
        financeRecordService.recordExpense(
                "VEHICLE_RENEWAL",
                record.getId(),
                null,
                vehicleId,
                null,
                "续保",
                dto.getAmount(),
                record.getRenewalDate(),
                dto.getManagerName(),
                dto.getDescription()
        );

        // 同步更新车辆当前保险公司与保险到期日期
        if (StringUtils.hasText(dto.getInsuranceCompany())) {
            vehicle.setInsuranceCompany(dto.getInsuranceCompany());
        }
        if (StringUtils.hasText(dto.getInsuranceExpiry())) {
            vehicle.setInsuranceExpiry(dto.getInsuranceExpiry());
        }
        vehicle.setStatus("AVAILABLE");
        vehicle.setUpdateTime(LocalDateTime.now());
        vehicleMapper.updateById(vehicle);
    }

    @Override
    public void completeMaintenance(Long vehicleId, CompleteMaintenanceDTO dto) {
        Vehicle vehicle = vehicleMapper.selectById(vehicleId);
        if (vehicle == null) {
            throw new RuntimeException("车辆不存在");
        }
        VehicleMaintenanceRecord record = new VehicleMaintenanceRecord();
        record.setVehicleId(vehicleId);
        record.setManagerName(dto.getManagerName());
        record.setManagerPhone(dto.getManagerPhone());
        record.setAmount(dto.getAmount());
        record.setNextServiceMileage(dto.getNextServiceMileage());
        record.setDescription(dto.getDescription());
        record.setServiceDate(LocalDateTime.now());
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        vehicleMaintenanceRecordMapper.insert(record);
        financeRecordService.recordExpense(
                "VEHICLE_MAINTENANCE",
                record.getId(),
                null,
                vehicleId,
                null,
                "保养",
                dto.getAmount(),
                record.getServiceDate(),
                dto.getManagerName(),
                dto.getDescription()
        );

        vehicle.setNextServiceMileage(dto.getNextServiceMileage());
        vehicle.setStatus("AVAILABLE");
        vehicle.setUpdateTime(LocalDateTime.now());
        // 将 lastService 时间字段映射为 updateTime 或者扩展实体，这里简单用 updateTime 表示最近操作时间
        vehicleMapper.updateById(vehicle);
    }

    @Override
    public void sendToMaintenance(Long vehicleId) {
        Vehicle vehicle = vehicleMapper.selectById(vehicleId);
        if (vehicle == null) {
            throw new RuntimeException("车辆不存在");
        }
        // 维修中的车辆不能进行租赁；同时避免对正在租赁/已预订车辆送修
        String status = vehicle.getStatus();
        if ("RENTED".equalsIgnoreCase(status)) {
            throw new RuntimeException("车辆租赁中，无法送修");
        }
        if ("RESERVED".equalsIgnoreCase(status)) {
            throw new RuntimeException("车辆已预订，无法送修");
        }
        if ("MAINTENANCE".equalsIgnoreCase(status)) {
            return;
        }

        vehicle.setStatus("MAINTENANCE");
        vehicle.setUpdateTime(LocalDateTime.now());
        vehicleMapper.updateById(vehicle);
    }

    @Override
    public void updateVehicleStatus(Long vehicleId, String status) {
        Vehicle vehicle = vehicleMapper.selectById(vehicleId);
        if (vehicle == null) {
            throw new RuntimeException("车辆不存在");
        }
        if (!StringUtils.hasText(status)) {
            throw new RuntimeException("车辆状态不能为空");
        }

        String current = String.valueOf(vehicle.getStatus()).toUpperCase();
        String target = status.toUpperCase();

        // 基础保护：维修中不允许直接被置为 RENTED/RESERVED（需先完成维修）
        if ("MAINTENANCE".equals(current) && ("RENTED".equals(target) || "RESERVED".equals(target))) {
            throw new RuntimeException("车辆维修中，无法变更为租赁/预订状态");
        }
        // 租赁中不允许被置为 MAINTENANCE（避免与“送修”规则冲突）
        if ("RENTED".equals(current) && "MAINTENANCE".equals(target)) {
            throw new RuntimeException("车辆租赁中，无法送修");
        }

        vehicle.setStatus(target);
        vehicle.setUpdateTime(LocalDateTime.now());
        vehicleMapper.updateById(vehicle);
    }
}
