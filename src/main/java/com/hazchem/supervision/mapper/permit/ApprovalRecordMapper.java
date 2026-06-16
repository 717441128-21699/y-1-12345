package com.hazchem.supervision.mapper.permit;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hazchem.supervision.entity.permit.ApprovalRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ApprovalRecordMapper extends BaseMapper<ApprovalRecord> {
}
