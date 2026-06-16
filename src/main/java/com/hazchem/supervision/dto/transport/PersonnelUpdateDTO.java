package com.hazchem.supervision.dto.transport;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PersonnelUpdateDTO extends PersonnelAddDTO {

    @NotNull(message = "ID不能为空")
    private Long id;
}
