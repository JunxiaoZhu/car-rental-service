package com.rental.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rental.system.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
