package com.hazchem.supervision.entity.message;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("msg_receiver")
public class MessageReceiver extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long messageId;

    private Long receiverId;

    private String receiverName;

    private Integer isRead;

    private LocalDateTime readTime;
}
