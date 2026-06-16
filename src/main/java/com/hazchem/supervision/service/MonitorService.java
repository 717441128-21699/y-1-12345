package com.hazchem.supervision.service;

import com.hazchem.supervision.dto.monitor.GpsDataUploadDTO;
import com.hazchem.supervision.dto.monitor.VehicleTrackQueryDTO;
import com.hazchem.supervision.vo.monitor.GpsDataVO;
import com.hazchem.supervision.vo.monitor.VehicleTrackVO;

import java.util.List;

public interface MonitorService {

    void uploadGpsData(GpsDataUploadDTO uploadDTO);

    GpsDataVO getLatestGpsData(Long vehicleId);

    List<GpsDataVO> getLatestGpsDataList(List<Long> vehicleIds);

    VehicleTrackVO getVehicleTrack(VehicleTrackQueryDTO queryDTO);
}
