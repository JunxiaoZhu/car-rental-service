package com.rental.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sys_customer")
public class Customer {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 客户类型: PERSONAL(个人) / COMPANY(单位)
     */
    private String customerType;

    /**
     * 单位负责人姓名（仅单位客户使用）
     */
    private String managerName;

    private String name;

    private String phone;

    private String idCard;

    private String email;

    private String gender;

    private String licenseNo;

    private LocalDateTime licenseExpiry;

    private String memberLevel;

    /**
     * 信用分（300-950）
     */
    private Integer creditScore;

    private Integer points;

    private BigDecimal totalSpent;

    private Integer totalRentals;

    private BigDecimal balance;

    private String status;

    private LocalDateTime registerTime;

    private LocalDateTime lastRentalTime;

    private Boolean blacklisted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
