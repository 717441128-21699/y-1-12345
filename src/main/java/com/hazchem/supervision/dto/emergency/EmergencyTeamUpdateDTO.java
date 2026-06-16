package com.hazchem.supervision.dto.emergency;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class EmergencyTeamUpdateDTO extends EmergencyTeamAddDTO {

    @NotNull(message = "ID不能为空")
    private Long id;
}
