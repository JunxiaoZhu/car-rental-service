package com.rental.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rental.system.entity.VehicleBrand;
import com.rental.system.mapper.VehicleBrandMapper;
import com.rental.system.service.VehicleBrandService;
import org.springframework.stereotype.Service;

@Service
public class VehicleBrandServiceImpl extends ServiceImpl<VehicleBrandMapper, VehicleBrand> implements VehicleBrandService {
}

