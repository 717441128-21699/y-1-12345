package com.hazchem.supervision.controller;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.common.Result;
import com.hazchem.supervision.dto.transport.*;
import com.hazchem.supervision.service.TransportService;
import com.hazchem.supervision.vo.transport.TransportPlanVO;
import com.hazchem.supervision.vo.transport.TransportPlanListVO;
import com.hazchem.supervision.vo.transport.WaybillVO;
import com.hazchem.supervision.vo.transport.WaybillListVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/transport")
@RequiredArgsConstructor
public class TransportController {

    private final TransportService transportService;

    @GetMapping("/plan/page")
    public Result<PageResult<TransportPlanListVO>> pagePlan(TransportPlanPageQueryDTO queryDTO) {
        return Result.success(transportService.pagePlan(queryDTO));
    }

    @GetMapping("/plan/{id}")
    public Result<TransportPlanVO> getPlanById(@PathVariable Long id) {
        return Result.success(transportService.getPlanById(id));
    }

    @PostMapping("/plan")
    public Result<Long> submitPlan(@Valid @RequestBody TransportPlanSubmitDTO submitDTO) {
        return Result.success(transportService.submitPlan(submitDTO));
    }

    @PutMapping("/plan")
    public Result<Long> updatePlan(@Valid @RequestBody TransportPlanSubmitDTO submitDTO) {
        return Result.success(transportService.submitPlan(submitDTO));
    }

    @PostMapping("/plan/audit/{id}")
    public Result<Void> auditPlan(@PathVariable Long id,
                                   @RequestParam Integer status,
                                   @RequestParam(required = false) String remark) {
        transportService.auditPlan(id, status, remark);
        return Result.success();
    }

    @PostMapping("/plan/cancel/{id}")
    public Result<Void> cancelPlan(@PathVariable Long id) {
        transportService.cancelPlan(id);
        return Result.success();
    }

    @GetMapping("/waybill/page")
    public Result<PageResult<WaybillListVO>> pageWaybill(WaybillPageQueryDTO queryDTO) {
        return Result.success(transportService.pageWaybill(queryDTO));
    }

    @GetMapping("/waybill/{id}")
    public Result<WaybillVO> getWaybillById(@PathVariable Long id) {
        return Result.success(transportService.getWaybillById(id));
    }

    @PostMapping("/waybill/generate")
    public Result<Long> generateWaybill(@Valid @RequestBody WaybillGenerateDTO generateDTO) {
        return Result.success(transportService.generateWaybill(generateDTO));
    }

    @PutMapping("/waybill/status/{id}")
    public Result<Void> updateWaybillStatus(@PathVariable Long id,
                                            @RequestParam Integer status,
                                            @RequestParam(required = false) String remark) {
        transportService.updateWaybillStatus(id, status, remark);
        return Result.success();
    }

    @GetMapping("/route/calculate")
    public Result<Map<String, Object>> calculateRoute(@RequestParam Double originLon,
                                                       @RequestParam Double originLat,
                                                       @RequestParam Double destLon,
                                                       @RequestParam Double destLat) {
        return Result.success(transportService.calculateRoute(originLon, originLat, destLon, destLat));
    }

    @GetMapping("/personnel/qualification/{id}")
    public Result<Boolean> checkPersonnelQualification(@PathVariable Long id) {
        return Result.success(transportService.checkPersonnelQualification(id));
    }
}
