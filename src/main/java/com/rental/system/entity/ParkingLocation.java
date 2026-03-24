package com.rental.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_parking_location")
public class ParkingLocation {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;
    private String code;
    private String address;
    private Integer capacity;
    private Integer currentVehicles;
    private String status;
    private String manager;
    private String phone;
    private String description;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
