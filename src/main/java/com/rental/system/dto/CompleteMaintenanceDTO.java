package com.rental.system.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CompleteMaintenanceDTO {

    private String managerName;

    private String managerPhone;

    private BigDecimal amount;

    private Integer nextServiceMileage;

    private String description;
}

