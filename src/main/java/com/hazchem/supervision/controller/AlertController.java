package com.hazchem.supervision.controller;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.common.Result;
import com.hazchem.supervision.dto.alert.AlertAssignDTO;
import com.hazchem.supervision.dto.alert.AlertHandleDTO;
import com.hazchem.supervision.dto.alert.AlertPageQueryDTO;
import com.hazchem.supervision.service.AlertService;
import com.hazchem.supervision.vo.alert.AlertHandleRecordVO;
import com.hazchem.supervision.vo.alert.AlertListVO;
import com.hazchem.supervision.vo.alert.AlertVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/alert")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    @GetMapping("/page")
    public Result<PageResult<AlertListVO>> page(AlertPageQueryDTO queryDTO) {
        return Result.success(alertService.pageList(queryDTO));
    }

    @GetMapping("/{id}")
    public Result<AlertVO> getById(@PathVariable Long id) {
        return Result.success(alertService.getById(id));
    }

    @PostMapping("/assign")
    public Result<Void> assignAlert(@Valid @RequestBody AlertAssignDTO assignDTO) {
        alertService.assignAlert(assignDTO);
        return Result.success();
    }

    @PostMapping("/accept/{alertId}")
    public Result<Void> acceptAlert(@PathVariable Long alertId) {
        alertService.acceptAlert(alertId);
        return Result.success();
    }

    @PostMapping("/arrive/{alertId}")
    public Result<Void> arriveScene(@PathVariable Long alertId) {
        alertService.arriveScene(alertId);
        return Result.success();
    }

    @PostMapping("/complete")
    public Result<Void> handleComplete(@Valid @RequestBody AlertHandleDTO handleDTO) {
        alertService.handleComplete(handleDTO);
        return Result.success();
    }

    @PostMapping("/close/{alertId}")
    public Result<Void> closeAlert(@PathVariable Long alertId) {
        alertService.closeAlert(alertId);
        return Result.success();
    }

    @PostMapping("/upgrade/{alertId}")
    public Result<Void> upgradeAlert(@PathVariable Long alertId) {
        alertService.upgradeAlert(alertId);
        return Result.success();
    }

    @GetMapping("/records/{alertId}")
    public Result<List<AlertHandleRecordVO>> getHandleRecords(@PathVariable Long alertId) {
        return Result.success(alertService.getHandleRecords(alertId));
    }
}
