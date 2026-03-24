package com.rental.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rental.system.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    @Select("SELECT * FROM sys_order WHERE vehicle_id = #{vehicleId} " +
            "AND status NOT IN ('CANCELLED', 'COMPLETED') " +
            "AND ((reserve_start_time <= #{endTime} AND reserve_end_time >= #{startTime}))")
    List<Order> findConflictingOrders(@Param("vehicleId") Long vehicleId,
                                       @Param("startTime") String startTime,
                                       @Param("endTime") String endTime);
}
