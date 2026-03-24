package com.rental.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sys_order")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;

    private Long customerId;

    private Long vehicleId;

    private LocalDateTime reserveStartTime;

    private LocalDateTime reserveEndTime;

    private LocalDateTime actualPickupTime;

    private LocalDateTime actualReturnTime;

    private String pickupLocation;

    private String returnLocation;

    private Integer rentalDays;

    private BigDecimal dailyRate;

    private BigDecimal baseRent;

    private BigDecimal serviceFee;

    private BigDecimal insuranceFee;

    private BigDecimal couponDiscount;

    private BigDecimal totalAmount;

    private BigDecimal depositAmount;

    private String status;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
