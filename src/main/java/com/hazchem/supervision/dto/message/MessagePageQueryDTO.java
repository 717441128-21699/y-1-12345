package com.hazchem.supervision.dto.message;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class MessagePageQueryDTO extends MessageQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
