package com.hazchem.supervision.dto.message;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessageQueryDTO {

    private Integer msgType;

    private Integer priority;

    private Integer isRead;

    private String title;

    private LocalDateTime startTime;

    private LocalDateTime endTime;
}
