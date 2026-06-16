package com.hazchem.supervision.dto.permit;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PermitApplicationPageQueryDTO extends PermitApplicationQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
