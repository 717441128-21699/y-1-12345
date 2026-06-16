package com.hazchem.supervision.mapper.alert;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hazchem.supervision.entity.alert.Alert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AlertMapper extends BaseMapper<Alert> {
}
