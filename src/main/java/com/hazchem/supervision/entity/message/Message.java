package com.hazchem.supervision.entity.message;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hazchem.supervision.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("msg_message")
public class Message extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String title;

    private String content;

    private Integer msgType;

    private Integer priority;

    private Long businessId;

    private String businessType;

    private String senderName;

    private Long senderId;
}
