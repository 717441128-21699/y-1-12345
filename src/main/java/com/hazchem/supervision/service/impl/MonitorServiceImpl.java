package com.hazchem.supervision.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hazchem.supervision.dto.monitor.GpsDataUploadDTO;
import com.hazchem.supervision.dto.monitor.VehicleTrackQueryDTO;
import com.hazchem.supervision.entity.alert.Alert;
import com.hazchem.supervision.entity.emergency.EmergencyTeam;
import com.hazchem.supervision.entity.monitor.GpsData;
import com.hazchem.supervision.mapper.alert.AlertMapper;
import com.hazchem.supervision.mapper.monitor.GpsDataMapper;
import com.hazchem.supervision.service.EmergencyTeamService;
import com.hazchem.supervision.service.MonitorService;
import com.hazchem.supervision.util.DistanceUtils;
import com.hazchem.supervision.vo.emergency.EmergencyTeamVO;
import com.hazchem.supervision.vo.monitor.GpsDataVO;
import com.hazchem.supervision.vo.monitor.VehicleTrackVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MonitorServiceImpl implements MonitorService {

    private final GpsDataMapper gpsDataMapper;
    private final AlertMapper alertMapper;
    private final EmergencyTeamService emergencyTeamService;

    @Value("${app.alert.upgrade-minutes:30}")
    private int upgradeMinutes;

    private static final double SPEED_LIMIT = 80.0;
    private static final double ROUTE_DEVIATION_THRESHOLD = 500.0;
    private static final double TEMPERATURE_MIN = -10.0;
    private static final double TEMPERATURE_MAX = 40.0;
    private static final double PRESSURE_MIN = 0.1;
    private static final double PRESSURE_MAX = 10.0;
    private static final double LIQUID_LEVEL_MIN = 10.0;
    private static final double LIQUID_LEVEL_MAX = 95.0;

    private static final int ALERT_TYPE_ROUTE_DEVIATION = 1;
    private static final int ALERT_TYPE_OVER_SPEED = 2;
    private static final int ALERT_TYPE_TEMPERATURE = 3;
    private static final int ALERT_TYPE_PRESSURE = 4;
    private static final int ALERT_TYPE_LIQUID_LEVEL = 5;

    private static final int ALERT_LEVEL_NORMAL = 1;
    private static final int ALERT_LEVEL_SERIOUS = 3;

    private static final int SOURCE_TYPE_GPS = 1;

    private static final int STATUS_PENDING = 0;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void uploadGpsData(GpsDataUploadDTO uploadDTO) {
        GpsData gpsData = BeanUtil.copyProperties(uploadDTO, GpsData.class);
        gpsData.setId(IdUtil.getSnowflakeNextId());
        gpsData.setCreateTime(LocalDateTime.now());
        gpsDataMapper.insert(gpsData);

        checkAndGenerateAlerts(gpsData);
    }

    @Override
    public GpsDataVO getLatestGpsData(Long vehicleId) {
        LambdaQueryWrapper<GpsData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GpsData::getVehicleId, vehicleId);
        wrapper.orderByDesc(GpsData::getCollectTime);
        wrapper.last("LIMIT 1");
        GpsData gpsData = gpsDataMapper.selectOne(wrapper);
        if (gpsData == null) {
            return null;
        }
        return BeanUtil.copyProperties(gpsData, GpsDataVO.class);
    }

    @Override
    public List<GpsDataVO> getLatestGpsDataList(List<Long> vehicleIds) {
        List<GpsDataVO> result = new ArrayList<>();
        if (vehicleIds == null || vehicleIds.isEmpty()) {
            return result;
        }
        for (Long vehicleId : vehicleIds) {
            GpsDataVO vo = getLatestGpsData(vehicleId);
            if (vo != null) {
                result.add(vo);
            }
        }
        return result;
    }

    @Override
    public VehicleTrackVO getVehicleTrack(VehicleTrackQueryDTO queryDTO) {
        LambdaQueryWrapper<GpsData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GpsData::getVehicleId, queryDTO.getVehicleId());

        if (queryDTO.getStartTime() != null) {
            wrapper.ge(GpsData::getCollectTime, queryDTO.getStartTime());
        }
        if (queryDTO.getEndTime() != null) {
            wrapper.le(GpsData::getCollectTime, queryDTO.getEndTime());
        }

        wrapper.orderByAsc(GpsData::getCollectTime);
        List<GpsData> gpsDataList = gpsDataMapper.selectList(wrapper);

        VehicleTrackVO trackVO = new VehicleTrackVO();
        trackVO.setVehicleId(queryDTO.getVehicleId());

        if (!gpsDataList.isEmpty()) {
            GpsData first = gpsDataList.get(0);
            GpsData last = gpsDataList.get(gpsDataList.size() - 1);

            trackVO.setPlateNo(first.getPlateNo());
            trackVO.setWaybillId(first.getWaybillId());
            trackVO.setStartTime(first.getCollectTime());
            trackVO.setEndTime(last.getCollectTime());

            List<VehicleTrackVO.TrackPoint> trackPoints = new ArrayList<>();
            BigDecimal totalDistance = BigDecimal.ZERO;
            BigDecimal totalSpeed = BigDecimal.ZERO;
            BigDecimal maxSpeed = BigDecimal.ZERO;

            GpsData prev = null;
            for (GpsData gps : gpsDataList) {
                VehicleTrackVO.TrackPoint point = new VehicleTrackVO.TrackPoint();
                point.setLongitude(gps.getLongitude());
                point.setLatitude(gps.getLatitude());
                point.setSpeed(gps.getSpeed());
                point.setDirection(gps.getDirection());
                point.setTemperature(gps.getTemperature());
                point.setPressure(gps.getPressure());
                point.setCollectTime(gps.getCollectTime());
                trackPoints.add(point);

                if (gps.getSpeed() != null) {
                    totalSpeed = totalSpeed.add(gps.getSpeed());
                    if (gps.getSpeed().compareTo(maxSpeed) > 0) {
                        maxSpeed = gps.getSpeed();
                    }
                }

                if (prev != null && gps.getLongitude() != null && gps.getLatitude() != null
                        && prev.getLongitude() != null && prev.getLatitude() != null) {
                    double distance = DistanceUtils.calculateDistance(
                            prev.getLongitude().doubleValue(), prev.getLatitude().doubleValue(),
                            gps.getLongitude().doubleValue(), gps.getLatitude().doubleValue()
                    );
                    totalDistance = totalDistance.add(BigDecimal.valueOf(distance));
                }
                prev = gps;
            }

            trackVO.setTrackPoints(trackPoints);
            trackVO.setTotalDistance(totalDistance);
            trackVO.setMaxSpeed(maxSpeed);

            if (!gpsDataList.isEmpty()) {
                trackVO.setAvgSpeed(totalSpeed.divide(BigDecimal.valueOf(gpsDataList.size()), 2, BigDecimal.ROUND_HALF_UP));
            }
        }

        return trackVO;
    }

    private void checkAndGenerateAlerts(GpsData gpsData) {
        checkOverSpeed(gpsData);
        checkTemperature(gpsData);
        checkPressure(gpsData);
        checkLiquidLevel(gpsData);
    }

    private void checkOverSpeed(GpsData gpsData) {
        if (gpsData.getSpeed() != null && gpsData.getSpeed().doubleValue() > SPEED_LIMIT) {
            String title = "车辆超速告警";
            String content = String.format("车辆[%s]当前速度%.2fkm/h，超过限速%.0fkm/h",
                    gpsData.getPlateNo(), gpsData.getSpeed().doubleValue(), SPEED_LIMIT);
            generateAlert(gpsData, ALERT_TYPE_OVER_SPEED, ALERT_LEVEL_NORMAL, title, content);
        }
    }

    private void checkTemperature(GpsData gpsData) {
        if (gpsData.getTemperature() != null) {
            double temp = gpsData.getTemperature().doubleValue();
            boolean isAbnormal = temp < TEMPERATURE_MIN || temp > TEMPERATURE_MAX;
            if (isAbnormal) {
                int level = temp > TEMPERATURE_MAX + 10 || temp < TEMPERATURE_MIN - 10
                        ? ALERT_LEVEL_SERIOUS : ALERT_LEVEL_NORMAL;
                String title = "温度异常告警";
                String content = String.format("车辆[%s]罐内温度%.2f℃，超出正常范围(%.0f℃~%.0f℃)",
                        gpsData.getPlateNo(), temp, TEMPERATURE_MIN, TEMPERATURE_MAX);
                generateAlert(gpsData, ALERT_TYPE_TEMPERATURE, level, title, content);
            }
        }
    }

    private void checkPressure(GpsData gpsData) {
        if (gpsData.getPressure() != null) {
            double pressure = gpsData.getPressure().doubleValue();
            boolean isAbnormal = pressure < PRESSURE_MIN || pressure > PRESSURE_MAX;
            if (isAbnormal) {
                int level = pressure > PRESSURE_MAX * 1.5 || pressure < PRESSURE_MIN * 0.5
                        ? ALERT_LEVEL_SERIOUS : ALERT_LEVEL_NORMAL;
                String title = "压力异常告警";
                String content = String.format("车辆[%s]罐内压力%.2fMPa，超出正常范围(%.1fMPa~%.1fMPa)",
                        gpsData.getPlateNo(), pressure, PRESSURE_MIN, PRESSURE_MAX);
                generateAlert(gpsData, ALERT_TYPE_PRESSURE, level, title, content);
            }
        }
    }

    private void checkLiquidLevel(GpsData gpsData) {
        if (gpsData.getLiquidLevel() != null) {
            double level = gpsData.getLiquidLevel().doubleValue();
            boolean isAbnormal = level < LIQUID_LEVEL_MIN || level > LIQUID_LEVEL_MAX;
            if (isAbnormal) {
                String title = "液位异常告警";
                String content = String.format("车辆[%s]液位%.1f%%，超出正常范围(%.0f%%~%.0f%%)",
                        gpsData.getPlateNo(), level, LIQUID_LEVEL_MIN, LIQUID_LEVEL_MAX);
                generateAlert(gpsData, ALERT_TYPE_LIQUID_LEVEL, ALERT_LEVEL_NORMAL, title, content);
            }
        }
    }

    private void generateAlert(GpsData gpsData, int alertType, int alertLevel, String title, String content) {
        if (hasRecentAlert(gpsData.getVehicleId(), alertType)) {
            return;
        }

        Alert alert = new Alert();
        alert.setAlertNo(generateAlertNo());
        alert.setAlertType(alertType);
        alert.setAlertLevel(alertLevel);
        alert.setSourceType(SOURCE_TYPE_GPS);
        alert.setSourceId(gpsData.getId());
        alert.setTitle(title);
        alert.setContent(content);
        alert.setVehicleId(gpsData.getVehicleId());
        alert.setPlateNo(gpsData.getPlateNo());
        alert.setWaybillId(gpsData.getWaybillId());
        alert.setLongitude(gpsData.getLongitude());
        alert.setLatitude(gpsData.getLatitude());
        alert.setHappenedTime(gpsData.getCollectTime());
        alert.setStatus(STATUS_PENDING);
        alert.setUpgradeCount(0);
        alert.setDeadlineTime(LocalDateTime.now().plusMinutes(upgradeMinutes));
        alertMapper.insert(alert);

        autoAssignAlert(alert);
    }

    private boolean hasRecentAlert(Long vehicleId, int alertType) {
        LambdaQueryWrapper<Alert> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Alert::getVehicleId, vehicleId);
        wrapper.eq(Alert::getAlertType, alertType);
        wrapper.in(Alert::getStatus, STATUS_PENDING, 1);
        wrapper.ge(Alert::getHappenedTime, LocalDateTime.now().minusMinutes(5));
        Long count = alertMapper.selectCount(wrapper);
        return count != null && count > 0;
    }

    private void autoAssignAlert(Alert alert) {
        if (alert.getLongitude() == null || alert.getLatitude() == null) {
            return;
        }

        int teamType = getTeamTypeByAlertType(alert.getAlertType());
        EmergencyTeamVO nearestTeam = emergencyTeamService.findNearestTeam(
                alert.getLongitude(), alert.getLatitude(), teamType);

        if (nearestTeam != null) {
            alert.setAssignedTeamId(nearestTeam.getId());
            alert.setAssignedTeamName(nearestTeam.getName());
            alert.setAssignedTime(LocalDateTime.now());
            alert.setStatus(1);
            alertMapper.updateById(alert);
        }
    }

    private int getTeamTypeByAlertType(int alertType) {
        return switch (alertType) {
            case ALERT_TYPE_ROUTE_DEVIATION, ALERT_TYPE_OVER_SPEED -> 2;
            case ALERT_TYPE_TEMPERATURE, ALERT_TYPE_PRESSURE, ALERT_TYPE_LIQUID_LEVEL -> 1;
            default -> 5;
        };
    }

    private String generateAlertNo() {
        return "ALT" + System.currentTimeMillis() + String.format("%04d", (int) (Math.random() * 10000));
    }
}
