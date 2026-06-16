package com.hazchem.supervision.mapper.monitor;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hazchem.supervision.entity.monitor.GpsData;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GpsDataMapper extends BaseMapper<GpsData> {
}
