package com.rental.system.dto;

import lombok.Data;

@Data
public class VehicleQueryDTO {
    private String keywords;
    private String brand;
    private String location;
    private String status;
    private String startDate;
    private String endDate;
    private Integer page = 1;
    private Integer size = 10;
}
