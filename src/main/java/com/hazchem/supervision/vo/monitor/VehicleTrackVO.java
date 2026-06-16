package com.hazchem.supervision.vo.monitor;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class VehicleTrackVO {

    private Long vehicleId;

    private String plateNo;

    private Long waybillId;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private List<TrackPoint> trackPoints;

    private BigDecimal totalDistance;

    private BigDecimal avgSpeed;

    private BigDecimal maxSpeed;

    @Data
    public static class TrackPoint {
        private BigDecimal longitude;
        private BigDecimal latitude;
        private BigDecimal speed;
        private Integer direction;
        private BigDecimal temperature;
        private BigDecimal pressure;
        private LocalDateTime collectTime;
    }
}
