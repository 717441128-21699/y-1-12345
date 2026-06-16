package com.hazchem.supervision.mapper.base;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hazchem.supervision.entity.base.Chemical;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ChemicalMapper extends BaseMapper<Chemical> {
}
