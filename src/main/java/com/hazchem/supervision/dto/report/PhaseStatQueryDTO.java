package com.hazchem.supervision.dto.report;

import lombok.Data;

import java.time.LocalDate;

@Data
public class PhaseStatQueryDTO {

    private LocalDate statDate;

    private Integer phase;
}
