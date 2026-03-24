package com.rental.system.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CompleteRepairDTO {

    private String managerName;

    private String managerPhone;

    private BigDecimal amount;

    private String description;
}

