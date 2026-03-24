package com.rental.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rental.system.entity.ParkingLocation;
import com.rental.system.mapper.ParkingLocationMapper;
import com.rental.system.service.ParkingLocationService;
import org.springframework.stereotype.Service;

@Service
public class ParkingLocationServiceImpl extends ServiceImpl<ParkingLocationMapper, ParkingLocation> implements ParkingLocationService {
}
