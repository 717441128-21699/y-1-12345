package com.hazchem.supervision.dto.message;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class MessageSendDTO {

    @NotBlank(message = "消息标题不能为空")
    private String title;

    @NotBlank(message = "消息内容不能为空")
    private String content;

    @NotNull(message = "消息类型不能为空")
    private Integer msgType;

    private Integer priority;

    private Long businessId;

    private String businessType;

    @NotEmpty(message = "接收人不能为空")
    private List<Long> receiverIds;
}
