package com.hazchem.supervision.vo.message;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class MessageVO extends MessageListVO {

    private String content;

    private LocalDateTime updateTime;
}
