package com.hazchem.supervision.dto.alert;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class AlertPageQueryDTO extends AlertQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
