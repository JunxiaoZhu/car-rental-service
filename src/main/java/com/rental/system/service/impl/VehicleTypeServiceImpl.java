package com.rental.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rental.system.entity.VehicleType;
import com.rental.system.mapper.VehicleTypeMapper;
import com.rental.system.service.VehicleTypeService;
import org.springframework.stereotype.Service;

@Service
public class VehicleTypeServiceImpl extends ServiceImpl<VehicleTypeMapper, VehicleType> implements VehicleTypeService {
}

