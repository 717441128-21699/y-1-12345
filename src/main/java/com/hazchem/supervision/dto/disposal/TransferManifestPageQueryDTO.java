package com.hazchem.supervision.dto.disposal;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class TransferManifestPageQueryDTO extends TransferManifestQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
