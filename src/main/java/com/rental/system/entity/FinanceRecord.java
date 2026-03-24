package com.rental.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sys_finance_record")
public class FinanceRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String bizType;
    private Long bizId;
    private Long orderId;
    private Long vehicleId;
    private Long customerId;

    /**
     * 1 收入, 2 支出
     */
    private Integer direction;

    private String category;
    private BigDecimal amount;
    private LocalDateTime occurTime;
    private String operator;
    private String remark;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
