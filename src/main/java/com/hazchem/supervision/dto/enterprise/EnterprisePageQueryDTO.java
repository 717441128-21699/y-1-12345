package com.hazchem.supervision.dto.enterprise;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class EnterprisePageQueryDTO extends EnterpriseQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
