package com.hazchem.supervision.controller;

import com.hazchem.supervision.common.Result;
import com.hazchem.supervision.dto.monitor.GpsDataUploadDTO;
import com.hazchem.supervision.dto.monitor.VehicleTrackQueryDTO;
import com.hazchem.supervision.service.MonitorService;
import com.hazchem.supervision.vo.monitor.GpsDataVO;
import com.hazchem.supervision.vo.monitor.VehicleTrackVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/monitor")
@RequiredArgsConstructor
public class MonitorController {

    private final MonitorService monitorService;

    @PostMapping("/gps/upload")
    public Result<Void> uploadGpsData(@Valid @RequestBody GpsDataUploadDTO uploadDTO) {
        monitorService.uploadGpsData(uploadDTO);
        return Result.success();
    }

    @GetMapping("/gps/latest/{vehicleId}")
    public Result<GpsDataVO> getLatestGpsData(@PathVariable Long vehicleId) {
        return Result.success(monitorService.getLatestGpsData(vehicleId));
    }

    @PostMapping("/gps/latest/batch")
    public Result<List<GpsDataVO>> getLatestGpsDataList(@RequestBody List<Long> vehicleIds) {
        return Result.success(monitorService.getLatestGpsDataList(vehicleIds));
    }

    @GetMapping("/track")
    public Result<VehicleTrackVO> getVehicleTrack(@Valid VehicleTrackQueryDTO queryDTO) {
        return Result.success(monitorService.getVehicleTrack(queryDTO));
    }
}
