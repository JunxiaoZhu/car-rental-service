package com.rental.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sys_vehicle_repair")
public class VehicleRepair {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long vehicleId;

    private String managerName;

    private String managerPhone;

    private BigDecimal amount;

    private String description;

    private LocalDateTime repairStartTime;

    private LocalDateTime repairEndTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

