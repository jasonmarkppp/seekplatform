package com.employment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.employment.entity.UnemployedPerson;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UnemployedPersonMapper extends BaseMapper<UnemployedPerson> {
}
