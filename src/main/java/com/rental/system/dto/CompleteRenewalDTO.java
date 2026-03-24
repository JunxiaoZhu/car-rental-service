package com.rental.system.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CompleteRenewalDTO {

    private String managerName;

    private String managerPhone;

    private BigDecimal amount;

    private String insuranceCompany;

    private String description;

    /**
     * 续保后保险到期日期（yyyy-MM-dd）
     */
    private String insuranceExpiry;
}

