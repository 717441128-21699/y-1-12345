package com.hazchem.supervision.dto.report;

import lombok.Data;

import java.time.LocalDate;

@Data
public class RegionStatQueryDTO {

    private LocalDate statDate;

    private String regionCode;

    private String regionName;
}
