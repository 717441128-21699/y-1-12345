package com.hazchem.supervision.dto.monitor;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VehicleTrackQueryDTO {

    @NotNull(message = "车辆ID不能为空")
    private Long vehicleId;

    private LocalDateTime startTime;

    private LocalDateTime endTime;
}
