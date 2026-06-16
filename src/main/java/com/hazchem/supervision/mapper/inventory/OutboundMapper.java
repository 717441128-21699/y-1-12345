package com.hazchem.supervision.mapper.inventory;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hazchem.supervision.entity.inventory.Outbound;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OutboundMapper extends BaseMapper<Outbound> {
}
