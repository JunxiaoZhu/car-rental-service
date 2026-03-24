package com.rental.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sys_vehicle")
public class Vehicle {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String vehicleNo;

    private String plateNumber;

    private String vin;

    private String brand;

    private String model;

    private String type;

    private Boolean isNewEnergy;

    private String color;

    private BigDecimal dailyRate;

    private Integer mileage;

    private Integer nextServiceMileage;

    private String location;

    /**
     * 当前保险公司
     */
    private String insuranceCompany;

    /**
     * 保险到期日期（yyyy-MM-dd）
     */
    private String insuranceExpiry;

    /**
     * 上次保养日期（yyyy-MM-dd）
     */
    private String lastService;

    /**
     * 购置日期（yyyy-MM-dd）
     */
    private String purchaseDate;

    /**
     * 购置成本
     */
    private BigDecimal purchaseCost;

    /**
     * 预计使用年限（年）
     */
    private Integer expectedYears;

    /**
     * 电池容量(kWh)
     */
    private BigDecimal batteryCapacity;

    /**
     * 电池健康度(%)
     */
    private Integer batteryHealth;

    /**
     * 最大续航(km)
     */
    private Integer maxRange;

    private String status;

    /**
     * 车辆图片相对路径，逗号分隔
     */
    private String imagePaths;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
