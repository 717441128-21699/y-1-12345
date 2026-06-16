package com.hazchem.supervision.dto.transport;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PersonnelPageQueryDTO extends PersonnelQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
