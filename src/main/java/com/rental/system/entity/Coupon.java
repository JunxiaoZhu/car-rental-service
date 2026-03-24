package com.rental.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("sys_coupon")
public class Coupon {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String code;

    private String name;

    /**
     * 类型: CASH/DISCOUNT
     */
    private String type;

    private BigDecimal value;

    private BigDecimal minAmount;

    // 与数据库 DATE 类型对应，前端传入格式为 'YYYY-MM-DD'
    private LocalDate validFrom;

    private LocalDate validTo;

    /**
     * 状态: ACTIVE/EXPIRED/DISABLED
     */
    private String status;

    private Integer totalCount;

    private Integer usedCount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

