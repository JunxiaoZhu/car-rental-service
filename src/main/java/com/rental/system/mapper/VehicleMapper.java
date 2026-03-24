package com.rental.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rental.system.entity.Vehicle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface VehicleMapper extends BaseMapper<Vehicle> {

    @Select("<script>" +
            "SELECT * FROM sys_vehicle WHERE 1=1 " +
            "<if test='keywords != null and keywords != \"\"'>" +
            " AND (plate_number LIKE CONCAT('%', #{keywords}, '%') OR brand LIKE CONCAT('%', #{keywords}, '%') OR model LIKE CONCAT('%', #{keywords}, '%'))" +
            "</if>" +
            "<if test='brand != null and brand != \"\"'>" +
            " AND brand = #{brand}" +
            "</if>" +
            "<if test='location != null and location != \"\"'>" +
            " AND location = #{location}" +
            "</if>" +
            "<if test='status != null and status != \"\"'>" +
            " AND status = #{status}" +
            "</if>" +
            " ORDER BY create_time DESC" +
            "</script>")
    List<Vehicle> searchVehicles(@Param("keywords") String keywords,
                                  @Param("brand") String brand,
                                  @Param("location") String location,
                                  @Param("status") String status);
}
