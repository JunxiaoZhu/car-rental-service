package com.rental.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sys_vehicle_maintenance")
public class VehicleMaintenanceRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long vehicleId;

    private String managerName;

    private String managerPhone;

    private BigDecimal amount;

    private Integer nextServiceMileage;

    private String description;

    private LocalDateTime serviceDate;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

