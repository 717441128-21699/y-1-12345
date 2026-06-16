package com.hazchem.supervision.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.dto.transport.*;
import com.hazchem.supervision.entity.transport.TransportPlan;
import com.hazchem.supervision.entity.transport.Waybill;
import com.hazchem.supervision.entity.vehicle.Personnel;
import com.hazchem.supervision.entity.vehicle.Vehicle;
import com.hazchem.supervision.exception.BusinessException;
import com.hazchem.supervision.mapper.transport.TransportPlanMapper;
import com.hazchem.supervision.mapper.transport.WaybillMapper;
import com.hazchem.supervision.mapper.vehicle.PersonnelMapper;
import com.hazchem.supervision.mapper.vehicle.VehicleMapper;
import com.hazchem.supervision.service.TransportService;
import com.hazchem.supervision.util.DistanceUtils;
import com.hazchem.supervision.vo.transport.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TransportServiceImpl implements TransportService {

    private final TransportPlanMapper transportPlanMapper;
    private final WaybillMapper waybillMapper;
    private final VehicleMapper vehicleMapper;
    private final PersonnelMapper personnelMapper;

    private static final int PLAN_STATUS_DRAFT = 0;
    private static final int PLAN_STATUS_PENDING = 1;
    private static final int PLAN_STATUS_APPROVED = 2;
    private static final int PLAN_STATUS_TRANSPORTING = 3;
    private static final int PLAN_STATUS_COMPLETED = 4;
    private static final int PLAN_STATUS_CANCELLED = 5;

    private static final int WAYBILL_STATUS_PENDING = 1;
    private static final int WAYBILL_STATUS_TRANSPORTING = 2;
    private static final int WAYBILL_STATUS_ARRIVED = 3;
    private static final int WAYBILL_STATUS_ABNORMAL = 4;
    private static final int WAYBILL_STATUS_COMPLETED = 5;

    private static final int PERSONNEL_TYPE_DRIVER = 1;
    private static final int PERSONNEL_TYPE_ESCORTER = 2;

    private static final double AVERAGE_SPEED_KMH = 60.0;

    @Override
    public PageResult<TransportPlanListVO> pagePlan(TransportPlanPageQueryDTO queryDTO) {
        Page<TransportPlan> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<TransportPlan> wrapper = buildPlanQueryWrapper(queryDTO);
        wrapper.orderByDesc(TransportPlan::getCreateTime);
        transportPlanMapper.selectPage(page, wrapper);

        List<TransportPlanListVO> records = new ArrayList<>();
        for (TransportPlan plan : page.getRecords()) {
            TransportPlanListVO vo = BeanUtil.copyProperties(plan, TransportPlanListVO.class);
            vo.setStatusName(getPlanStatusName(plan.getStatus()));
            records.add(vo);
        }

        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public TransportPlanVO getPlanById(Long id) {
        TransportPlan plan = transportPlanMapper.selectById(id);
        if (plan == null) {
            throw new BusinessException("运输计划不存在");
        }
        TransportPlanVO vo = BeanUtil.copyProperties(plan, TransportPlanVO.class);
        vo.setStatusName(getPlanStatusName(plan.getStatus()));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitPlan(TransportPlanSubmitDTO submitDTO) {
        TransportPlan plan;
        if (submitDTO.getId() != null) {
            plan = transportPlanMapper.selectById(submitDTO.getId());
            if (plan == null) {
                throw new BusinessException("运输计划不存在");
            }
            if (plan.getStatus() != PLAN_STATUS_DRAFT && plan.getStatus() != PLAN_STATUS_PENDING) {
                throw new BusinessException("当前状态不允许修改");
            }
            BeanUtil.copyProperties(submitDTO, plan, "id", "planNo", "status", "createTime", "createBy");
        } else {
            plan = BeanUtil.copyProperties(submitDTO, TransportPlan.class);
            plan.setPlanNo(generatePlanNo());
            plan.setStatus(PLAN_STATUS_DRAFT);
        }

        Vehicle vehicle = vehicleMapper.selectById(submitDTO.getVehicleId());
        if (vehicle == null) {
            throw new BusinessException("车辆不存在");
        }
        plan.setPlateNo(vehicle.getPlateNo());

        Personnel driver = personnelMapper.selectById(submitDTO.getDriverId());
        if (driver == null || driver.getType() != PERSONNEL_TYPE_DRIVER) {
            throw new BusinessException("驾驶员信息无效");
        }
        plan.setDriverName(driver.getName());

        if (submitDTO.getEscorterId() != null) {
            Personnel escorter = personnelMapper.selectById(submitDTO.getEscorterId());
            if (escorter == null || escorter.getType() != PERSONNEL_TYPE_ESCORTER) {
                throw new BusinessException("押运员信息无效");
            }
            plan.setEscorterName(escorter.getName());
        }

        if (submitDTO.getOriginLongitude() != null && submitDTO.getOriginLatitude() != null
                && submitDTO.getDestLongitude() != null && submitDTO.getDestLatitude() != null
                && (plan.getRouteDistance() == null || plan.getRouteDuration() == null)) {
            Map<String, Object> routeInfo = calculateRoute(
                    submitDTO.getOriginLongitude().doubleValue(),
                    submitDTO.getOriginLatitude().doubleValue(),
                    submitDTO.getDestLongitude().doubleValue(),
                    submitDTO.getDestLatitude().doubleValue()
            );
            plan.setRouteDistance(BigDecimal.valueOf((Double) routeInfo.get("distance")));
            plan.setRouteDuration((Integer) routeInfo.get("duration"));
        }

        if (submitDTO.getId() != null) {
            transportPlanMapper.updateById(plan);
        } else {
            transportPlanMapper.insert(plan);
        }

        return plan.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditPlan(Long id, Integer status, String remark) {
        TransportPlan plan = transportPlanMapper.selectById(id);
        if (plan == null) {
            throw new BusinessException("运输计划不存在");
        }
        if (plan.getStatus() != PLAN_STATUS_PENDING) {
            throw new BusinessException("当前状态不允许审核");
        }

        if (PLAN_STATUS_APPROVED == status) {
            Personnel driver = personnelMapper.selectById(plan.getDriverId());
            if (driver != null && !checkPersonnelQualification(driver)) {
                throw new BusinessException("驾驶员资质已过期，审核不通过");
            }
            if (plan.getEscorterId() != null) {
                Personnel escorter = personnelMapper.selectById(plan.getEscorterId());
                if (escorter != null && !checkPersonnelQualification(escorter)) {
                    throw new BusinessException("押运员资质已过期，审核不通过");
                }
            }
            plan.setStatus(PLAN_STATUS_APPROVED);
        } else if (PLAN_STATUS_CANCELLED == status) {
            plan.setStatus(PLAN_STATUS_CANCELLED);
        } else {
            throw new BusinessException("无效的审核状态");
        }

        if (StrUtil.isNotBlank(remark)) {
            plan.setRemark(remark);
        }
        transportPlanMapper.updateById(plan);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelPlan(Long id) {
        TransportPlan plan = transportPlanMapper.selectById(id);
        if (plan == null) {
            throw new BusinessException("运输计划不存在");
        }
        if (plan.getStatus() == PLAN_STATUS_TRANSPORTING || plan.getStatus() == PLAN_STATUS_COMPLETED) {
            throw new BusinessException("当前状态不允许取消");
        }
        plan.setStatus(PLAN_STATUS_CANCELLED);
        transportPlanMapper.updateById(plan);
    }

    @Override
    public PageResult<WaybillListVO> pageWaybill(WaybillPageQueryDTO queryDTO) {
        Page<Waybill> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<Waybill> wrapper = buildWaybillQueryWrapper(queryDTO);
        wrapper.orderByDesc(Waybill::getCreateTime);
        waybillMapper.selectPage(page, wrapper);

        List<WaybillListVO> records = new ArrayList<>();
        for (Waybill waybill : page.getRecords()) {
            WaybillListVO vo = BeanUtil.copyProperties(waybill, WaybillListVO.class);
            vo.setStatusName(getWaybillStatusName(waybill.getStatus()));
            records.add(vo);
        }

        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public WaybillVO getWaybillById(Long id) {
        Waybill waybill = waybillMapper.selectById(id);
        if (waybill == null) {
            throw new BusinessException("运单不存在");
        }
        WaybillVO vo = BeanUtil.copyProperties(waybill, WaybillVO.class);
        vo.setStatusName(getWaybillStatusName(waybill.getStatus()));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long generateWaybill(WaybillGenerateDTO generateDTO) {
        TransportPlan plan = transportPlanMapper.selectById(generateDTO.getPlanId());
        if (plan == null) {
            throw new BusinessException("运输计划不存在");
        }
        if (plan.getStatus() != PLAN_STATUS_APPROVED) {
            throw new BusinessException("运输计划未审核通过，不能生成运单");
        }

        Personnel driver = personnelMapper.selectById(plan.getDriverId());
        if (driver == null) {
            throw new BusinessException("驾驶员不存在");
        }
        if (!checkPersonnelQualification(driver)) {
            throw new BusinessException("驾驶员资质已过期，无法生成运单。资质有效期至：" + driver.getQualificationExpireDate());
        }

        Personnel escorter = null;
        if (plan.getEscorterId() != null) {
            escorter = personnelMapper.selectById(plan.getEscorterId());
            if (escorter == null) {
                throw new BusinessException("押运员不存在");
            }
            if (!checkPersonnelQualification(escorter)) {
                throw new BusinessException("押运员资质已过期，无法生成运单。资质有效期至：" + escorter.getQualificationExpireDate());
            }
        }

        Vehicle vehicle = vehicleMapper.selectById(plan.getVehicleId());
        if (vehicle == null) {
            throw new BusinessException("车辆不存在");
        }
        if (vehicle.getStatus() != 1) {
            throw new BusinessException("车辆状态异常，无法生成运单");
        }

        Waybill waybill = new Waybill();
        waybill.setWaybillNo(generateWaybillNo());
        waybill.setPlanId(plan.getId());
        waybill.setEnterpriseId(plan.getEnterpriseId());
        waybill.setTransporterId(plan.getTransporterId());
        waybill.setChemicalId(plan.getChemicalId());
        waybill.setChemicalName(plan.getChemicalName());
        waybill.setChemicalQuantity(plan.getChemicalQuantity());
        waybill.setChemicalUnit(plan.getChemicalUnit());
        waybill.setOriginAddress(plan.getOriginAddress());
        waybill.setOriginLongitude(plan.getOriginLongitude());
        waybill.setOriginLatitude(plan.getOriginLatitude());
        waybill.setDestinationAddress(plan.getDestinationAddress());
        waybill.setDestLongitude(plan.getDestLongitude());
        waybill.setDestLatitude(plan.getDestLatitude());
        waybill.setDepartureTime(plan.getPlannedDepartureTime());
        waybill.setEstimatedArrivalTime(plan.getPlannedArrivalTime());
        waybill.setVehicleId(plan.getVehicleId());
        waybill.setPlateNo(plan.getPlateNo());
        waybill.setDriverId(plan.getDriverId());
        waybill.setDriverName(plan.getDriverName());
        waybill.setDriverQualificationNo(driver.getQualificationNo());
        if (escorter != null) {
            waybill.setEscorterId(escorter.getId());
            waybill.setEscorterName(escorter.getName());
            waybill.setEscorterQualificationNo(escorter.getQualificationNo());
        }
        waybill.setRoutePoints(plan.getRoutePoints());
        waybill.setStatus(WAYBILL_STATUS_PENDING);
        waybill.setAbnormalFlag(0);

        waybillMapper.insert(waybill);

        plan.setStatus(PLAN_STATUS_TRANSPORTING);
        transportPlanMapper.updateById(plan);

        return waybill.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateWaybillStatus(Long id, Integer status, String remark) {
        Waybill waybill = waybillMapper.selectById(id);
        if (waybill == null) {
            throw new BusinessException("运单不存在");
        }

        Integer currentStatus = waybill.getStatus();

        if (WAYBILL_STATUS_TRANSPORTING == status) {
            if (currentStatus != WAYBILL_STATUS_PENDING) {
                throw new BusinessException("当前状态不允许发车");
            }
            waybill.setDepartureTime(LocalDateTime.now());
        } else if (WAYBILL_STATUS_ARRIVED == status) {
            if (currentStatus != WAYBILL_STATUS_TRANSPORTING) {
                throw new BusinessException("当前状态不允许到达确认");
            }
            waybill.setActualArrivalTime(LocalDateTime.now());
        } else if (WAYBILL_STATUS_ABNORMAL == status) {
            waybill.setAbnormalFlag(1);
            if (StrUtil.isNotBlank(remark)) {
                waybill.setAbnormalReason(remark);
            }
        } else if (WAYBILL_STATUS_COMPLETED == status) {
            if (currentStatus != WAYBILL_STATUS_ARRIVED && currentStatus != WAYBILL_STATUS_ABNORMAL) {
                throw new BusinessException("当前状态不允许完成");
            }
            if (waybill.getPlanId() != null) {
                TransportPlan plan = transportPlanMapper.selectById(waybill.getPlanId());
                if (plan != null) {
                    plan.setStatus(PLAN_STATUS_COMPLETED);
                    transportPlanMapper.updateById(plan);
                }
            }
        } else {
            throw new BusinessException("无效的运单状态");
        }

        waybill.setStatus(status);
        waybillMapper.updateById(waybill);
    }

    @Override
    public PageResult<VehicleVO> pageVehicle(VehiclePageQueryDTO queryDTO) {
        Page<Vehicle> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<Vehicle> wrapper = buildVehicleQueryWrapper(queryDTO);
        wrapper.orderByDesc(Vehicle::getCreateTime);
        vehicleMapper.selectPage(page, wrapper);

        List<VehicleVO> records = new ArrayList<>();
        for (Vehicle vehicle : page.getRecords()) {
            VehicleVO vo = BeanUtil.copyProperties(vehicle, VehicleVO.class);
            vo.setStatusName(getVehicleStatusName(vehicle.getStatus()));
            records.add(vo);
        }

        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public VehicleVO getVehicleById(Long id) {
        Vehicle vehicle = vehicleMapper.selectById(id);
        if (vehicle == null) {
            throw new BusinessException("车辆不存在");
        }
        VehicleVO vo = BeanUtil.copyProperties(vehicle, VehicleVO.class);
        vo.setStatusName(getVehicleStatusName(vehicle.getStatus()));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addVehicle(VehicleAddDTO addDTO) {
        Vehicle vehicle = BeanUtil.copyProperties(addDTO, Vehicle.class);
        vehicleMapper.insert(vehicle);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateVehicle(VehicleUpdateDTO updateDTO) {
        Vehicle vehicle = vehicleMapper.selectById(updateDTO.getId());
        if (vehicle == null) {
            throw new BusinessException("车辆不存在");
        }
        Vehicle updateEntity = BeanUtil.copyProperties(updateDTO, Vehicle.class);
        vehicleMapper.updateById(updateEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteVehicle(Long id) {
        Vehicle vehicle = vehicleMapper.selectById(id);
        if (vehicle == null) {
            throw new BusinessException("车辆不存在");
        }
        vehicleMapper.deleteById(id);
    }

    @Override
    public List<VehicleVO> listVehicle(Long enterpriseId) {
        LambdaQueryWrapper<Vehicle> wrapper = new LambdaQueryWrapper<>();
        if (enterpriseId != null) {
            wrapper.eq(Vehicle::getEnterpriseId, enterpriseId);
        }
        wrapper.eq(Vehicle::getStatus, 1);
        wrapper.orderByDesc(Vehicle::getCreateTime);
        List<Vehicle> list = vehicleMapper.selectList(wrapper);

        List<VehicleVO> result = new ArrayList<>();
        for (Vehicle vehicle : list) {
            VehicleVO vo = BeanUtil.copyProperties(vehicle, VehicleVO.class);
            vo.setStatusName(getVehicleStatusName(vehicle.getStatus()));
            result.add(vo);
        }
        return result;
    }

    @Override
    public PageResult<PersonnelVO> pagePersonnel(PersonnelPageQueryDTO queryDTO) {
        Page<Personnel> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<Personnel> wrapper = buildPersonnelQueryWrapper(queryDTO);
        wrapper.orderByDesc(Personnel::getCreateTime);
        personnelMapper.selectPage(page, wrapper);

        List<PersonnelVO> records = new ArrayList<>();
        for (Personnel personnel : page.getRecords()) {
            PersonnelVO vo = BeanUtil.copyProperties(personnel, PersonnelVO.class);
            vo.setTypeName(getPersonnelTypeName(personnel.getType()));
            vo.setStatusName(getPersonnelStatusName(personnel.getStatus()));
            records.add(vo);
        }

        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public PersonnelVO getPersonnelById(Long id) {
        Personnel personnel = personnelMapper.selectById(id);
        if (personnel == null) {
            throw new BusinessException("人员不存在");
        }
        PersonnelVO vo = BeanUtil.copyProperties(personnel, PersonnelVO.class);
        vo.setTypeName(getPersonnelTypeName(personnel.getType()));
        vo.setStatusName(getPersonnelStatusName(personnel.getStatus()));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addPersonnel(PersonnelAddDTO addDTO) {
        Personnel personnel = BeanUtil.copyProperties(addDTO, Personnel.class);
        personnelMapper.insert(personnel);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePersonnel(PersonnelUpdateDTO updateDTO) {
        Personnel personnel = personnelMapper.selectById(updateDTO.getId());
        if (personnel == null) {
            throw new BusinessException("人员不存在");
        }
        Personnel updateEntity = BeanUtil.copyProperties(updateDTO, Personnel.class);
        personnelMapper.updateById(updateEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePersonnel(Long id) {
        Personnel personnel = personnelMapper.selectById(id);
        if (personnel == null) {
            throw new BusinessException("人员不存在");
        }
        personnelMapper.deleteById(id);
    }

    @Override
    public List<PersonnelVO> listPersonnel(Long enterpriseId, Integer type) {
        LambdaQueryWrapper<Personnel> wrapper = new LambdaQueryWrapper<>();
        if (enterpriseId != null) {
            wrapper.eq(Personnel::getEnterpriseId, enterpriseId);
        }
        if (type != null) {
            wrapper.eq(Personnel::getType, type);
        }
        wrapper.eq(Personnel::getStatus, 1);
        wrapper.orderByDesc(Personnel::getCreateTime);
        List<Personnel> list = personnelMapper.selectList(wrapper);

        List<PersonnelVO> result = new ArrayList<>();
        for (Personnel personnel : list) {
            PersonnelVO vo = BeanUtil.copyProperties(personnel, PersonnelVO.class);
            vo.setTypeName(getPersonnelTypeName(personnel.getType()));
            vo.setStatusName(getPersonnelStatusName(personnel.getStatus()));
            result.add(vo);
        }
        return result;
    }

    @Override
    public Map<String, Object> calculateRoute(Double originLon, Double originLat, Double destLon, Double destLat) {
        Map<String, Object> result = new HashMap<>();
        double distanceMeters = DistanceUtils.calculateDistance(originLon, originLat, destLon, destLat);
        double distanceKm = distanceMeters / 1000.0;
        double durationHours = distanceKm / AVERAGE_SPEED_KMH;
        int durationMinutes = (int) Math.round(durationHours * 60);

        result.put("distance", distanceKm);
        result.put("duration", durationMinutes);
        result.put("distanceStr", String.format("%.2f公里", distanceKm));
        result.put("durationStr", formatDuration(durationMinutes));

        return result;
    }

    @Override
    public boolean checkPersonnelQualification(Long personnelId) {
        Personnel personnel = personnelMapper.selectById(personnelId);
        if (personnel == null) {
            return false;
        }
        return checkPersonnelQualification(personnel);
    }

    private boolean checkPersonnelQualification(Personnel personnel) {
        if (personnel.getStatus() == null || personnel.getStatus() != 1) {
            return false;
        }
        if (personnel.getQualificationExpireDate() == null) {
            return true;
        }
        LocalDate today = LocalDate.now();
        return !personnel.getQualificationExpireDate().isBefore(today);
    }

    private LambdaQueryWrapper<TransportPlan> buildPlanQueryWrapper(TransportPlanQueryDTO queryDTO) {
        LambdaQueryWrapper<TransportPlan> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(queryDTO.getPlanNo())) {
            wrapper.like(TransportPlan::getPlanNo, queryDTO.getPlanNo());
        }
        if (queryDTO.getEnterpriseId() != null) {
            wrapper.eq(TransportPlan::getEnterpriseId, queryDTO.getEnterpriseId());
        }
        if (queryDTO.getTransporterId() != null) {
            wrapper.eq(TransportPlan::getTransporterId, queryDTO.getTransporterId());
        }
        if (StrUtil.isNotBlank(queryDTO.getChemicalName())) {
            wrapper.like(TransportPlan::getChemicalName, queryDTO.getChemicalName());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(TransportPlan::getStatus, queryDTO.getStatus());
        }
        if (StrUtil.isNotBlank(queryDTO.getPlateNo())) {
            wrapper.like(TransportPlan::getPlateNo, queryDTO.getPlateNo());
        }
        if (StrUtil.isNotBlank(queryDTO.getDriverName())) {
            wrapper.like(TransportPlan::getDriverName, queryDTO.getDriverName());
        }
        return wrapper;
    }

    private LambdaQueryWrapper<Waybill> buildWaybillQueryWrapper(WaybillQueryDTO queryDTO) {
        LambdaQueryWrapper<Waybill> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(queryDTO.getWaybillNo())) {
            wrapper.like(Waybill::getWaybillNo, queryDTO.getWaybillNo());
        }
        if (queryDTO.getEnterpriseId() != null) {
            wrapper.eq(Waybill::getEnterpriseId, queryDTO.getEnterpriseId());
        }
        if (queryDTO.getTransporterId() != null) {
            wrapper.eq(Waybill::getTransporterId, queryDTO.getTransporterId());
        }
        if (queryDTO.getPlanId() != null) {
            wrapper.eq(Waybill::getPlanId, queryDTO.getPlanId());
        }
        if (StrUtil.isNotBlank(queryDTO.getChemicalName())) {
            wrapper.like(Waybill::getChemicalName, queryDTO.getChemicalName());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(Waybill::getStatus, queryDTO.getStatus());
        }
        if (StrUtil.isNotBlank(queryDTO.getPlateNo())) {
            wrapper.like(Waybill::getPlateNo, queryDTO.getPlateNo());
        }
        if (StrUtil.isNotBlank(queryDTO.getDriverName())) {
            wrapper.like(Waybill::getDriverName, queryDTO.getDriverName());
        }
        if (queryDTO.getAbnormalFlag() != null) {
            wrapper.eq(Waybill::getAbnormalFlag, queryDTO.getAbnormalFlag());
        }
        return wrapper;
    }

    private LambdaQueryWrapper<Vehicle> buildVehicleQueryWrapper(VehicleQueryDTO queryDTO) {
        LambdaQueryWrapper<Vehicle> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(queryDTO.getPlateNo())) {
            wrapper.like(Vehicle::getPlateNo, queryDTO.getPlateNo());
        }
        if (queryDTO.getEnterpriseId() != null) {
            wrapper.eq(Vehicle::getEnterpriseId, queryDTO.getEnterpriseId());
        }
        if (StrUtil.isNotBlank(queryDTO.getVehicleType())) {
            wrapper.like(Vehicle::getVehicleType, queryDTO.getVehicleType());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(Vehicle::getStatus, queryDTO.getStatus());
        }
        if (StrUtil.isNotBlank(queryDTO.getDeviceNo())) {
            wrapper.like(Vehicle::getDeviceNo, queryDTO.getDeviceNo());
        }
        return wrapper;
    }

    private LambdaQueryWrapper<Personnel> buildPersonnelQueryWrapper(PersonnelQueryDTO queryDTO) {
        LambdaQueryWrapper<Personnel> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(queryDTO.getName())) {
            wrapper.like(Personnel::getName, queryDTO.getName());
        }
        if (StrUtil.isNotBlank(queryDTO.getIdCard())) {
            wrapper.like(Personnel::getIdCard, queryDTO.getIdCard());
        }
        if (StrUtil.isNotBlank(queryDTO.getPhone())) {
            wrapper.like(Personnel::getPhone, queryDTO.getPhone());
        }
        if (queryDTO.getType() != null) {
            wrapper.eq(Personnel::getType, queryDTO.getType());
        }
        if (queryDTO.getEnterpriseId() != null) {
            wrapper.eq(Personnel::getEnterpriseId, queryDTO.getEnterpriseId());
        }
        if (StrUtil.isNotBlank(queryDTO.getQualificationNo())) {
            wrapper.like(Personnel::getQualificationNo, queryDTO.getQualificationNo());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(Personnel::getStatus, queryDTO.getStatus());
        }
        return wrapper;
    }

    private String generatePlanNo() {
        return "TP" + LocalDate.now().toString().replace("-", "") + IdUtil.getSnowflakeNextIdStr().substring(0, 8);
    }

    private String generateWaybillNo() {
        return "WB" + LocalDate.now().toString().replace("-", "") + IdUtil.getSnowflakeNextIdStr().substring(0, 8);
    }

    private String getPlanStatusName(Integer status) {
        if (status == null) {
            return null;
        }
        return switch (status) {
            case 0 -> "草稿";
            case 1 -> "待审核";
            case 2 -> "已审核";
            case 3 -> "运输中";
            case 4 -> "已完成";
            case 5 -> "已取消";
            default -> "未知";
        };
    }

    private String getWaybillStatusName(Integer status) {
        if (status == null) {
            return null;
        }
        return switch (status) {
            case 1 -> "待发车";
            case 2 -> "运输中";
            case 3 -> "已到达";
            case 4 -> "异常";
            case 5 -> "已完成";
            default -> "未知";
        };
    }

    private String getVehicleStatusName(Integer status) {
        if (status == null) {
            return null;
        }
        return status == 1 ? "正常" : "停用";
    }

    private String getPersonnelTypeName(Integer type) {
        if (type == null) {
            return null;
        }
        return switch (type) {
            case 1 -> "驾驶员";
            case 2 -> "押运员";
            case 3 -> "安全员";
            default -> "未知";
        };
    }

    private String getPersonnelStatusName(Integer status) {
        if (status == null) {
            return null;
        }
        return status == 1 ? "在职" : "离职";
    }

    private String formatDuration(int minutes) {
        if (minutes < 60) {
            return minutes + "分钟";
        }
        int hours = minutes / 60;
        int mins = minutes % 60;
        if (mins == 0) {
            return hours + "小时";
        }
        return hours + "小时" + mins + "分钟";
    }
}
