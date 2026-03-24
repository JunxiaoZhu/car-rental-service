package com.rental.system.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class VehicleRepairRecordVO {
    private Long id;
    private Long vehicleId;
    private String plateNumber;
    private String brand;
    private String model;

    private String managerName;
    private String managerPhone;
    private BigDecimal amount;
    private String description;
    private LocalDateTime repairStartTime;
    private LocalDateTime repairEndTime;
}

