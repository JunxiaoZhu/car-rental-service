package com.rental.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_customer_credit_log")
public class CustomerCreditLog {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long customerId;

    private Integer previousScore;

    private Integer newScore;

    private Integer baseScore;

    private Integer spendingScore;

    private Integer memberBonus;

    private Boolean blacklisted;

    private String reason;

    private LocalDateTime createTime;
}
