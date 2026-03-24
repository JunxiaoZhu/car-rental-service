package com.rental.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sys_vehicle_insurance_renewal")
public class VehicleInsuranceRenewal {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long vehicleId;

    private String managerName;

    private String managerPhone;

    private BigDecimal amount;

    private String insuranceCompany;

    private String description;

    private LocalDateTime renewalDate;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

