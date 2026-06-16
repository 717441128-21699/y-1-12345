package com.hazchem.supervision.mapper.inventory;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hazchem.supervision.entity.inventory.Inbound;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InboundMapper extends BaseMapper<Inbound> {
}
