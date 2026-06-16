package com.hazchem.supervision.mapper.message;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hazchem.supervision.entity.message.MessageReceiver;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MessageReceiverMapper extends BaseMapper<MessageReceiver> {
}
