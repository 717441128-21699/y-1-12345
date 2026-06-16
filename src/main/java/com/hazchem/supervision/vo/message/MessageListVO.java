package com.hazchem.supervision.vo.message;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessageListVO {

    private Long id;

    private String title;

    private Integer msgType;

    private String msgTypeName;

    private Integer priority;

    private String priorityName;

    private Long businessId;

    private String businessType;

    private String senderName;

    private Long senderId;

    private Integer isRead;

    private LocalDateTime readTime;

    private LocalDateTime createTime;
}
