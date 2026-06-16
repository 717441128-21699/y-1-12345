package com.hazchem.supervision.service;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.dto.transport.*;
import com.hazchem.supervision.vo.transport.*;

import java.util.List;
import java.util.Map;

public interface TransportService {

    PageResult<TransportPlanListVO> pagePlan(TransportPlanPageQueryDTO queryDTO);

    TransportPlanVO getPlanById(Long id);

    Long submitPlan(TransportPlanSubmitDTO submitDTO);

    void auditPlan(Long id, Integer status, String remark);

    void cancelPlan(Long id);

    PageResult<WaybillListVO> pageWaybill(WaybillPageQueryDTO queryDTO);

    WaybillVO getWaybillById(Long id);

    Long generateWaybill(WaybillGenerateDTO generateDTO);

    void updateWaybillStatus(Long id, Integer status, String remark);

    PageResult<VehicleVO> pageVehicle(VehiclePageQueryDTO queryDTO);

    VehicleVO getVehicleById(Long id);

    void addVehicle(VehicleAddDTO addDTO);

    void updateVehicle(VehicleUpdateDTO updateDTO);

    void deleteVehicle(Long id);

    List<VehicleVO> listVehicle(Long enterpriseId);

    PageResult<PersonnelVO> pagePersonnel(PersonnelPageQueryDTO queryDTO);

    PersonnelVO getPersonnelById(Long id);

    void addPersonnel(PersonnelAddDTO addDTO);

    void updatePersonnel(PersonnelUpdateDTO updateDTO);

    void deletePersonnel(Long id);

    List<PersonnelVO> listPersonnel(Long enterpriseId, Integer type);

    Map<String, Object> calculateRoute(Double originLon, Double originLat, Double destLon, Double destLat);

    boolean checkPersonnelQualification(Long personnelId);
}
