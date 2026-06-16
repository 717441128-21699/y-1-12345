package com.hazchem.supervision.controller;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.common.Result;
import com.hazchem.supervision.dto.inventory.UsageApplicationPageQueryDTO;
import com.hazchem.supervision.dto.inventory.UsageApplicationSubmitDTO;
import com.hazchem.supervision.dto.inventory.UsageApprovalDTO;
import com.hazchem.supervision.service.InventoryService;
import com.hazchem.supervision.vo.inventory.UsageApplicationVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/usage-application")
@RequiredArgsConstructor
public class UsageApplicationController {

    private final InventoryService inventoryService;

    @PostMapping("/submit")
    public Result<Long> submitApplication(@Valid @RequestBody UsageApplicationSubmitDTO submitDTO) {
        Long id = inventoryService.submitUsageApplication(submitDTO);
        return Result.success(id);
    }

    @GetMapping("/page")
    public Result<PageResult<UsageApplicationVO>> pageApplicationList(UsageApplicationPageQueryDTO queryDTO) {
        return Result.success(inventoryService.pageUsageApplicationList(queryDTO));
    }

    @GetMapping("/{id}")
    public Result<UsageApplicationVO> getApplicationById(@PathVariable Long id) {
        return Result.success(inventoryService.getUsageApplicationById(id));
    }

    @PostMapping("/approve")
    public Result<Void> approve(@Valid @RequestBody UsageApprovalDTO approvalDTO) {
        inventoryService.approveUsageApplication(approvalDTO);
        return Result.success();
    }

    @PostMapping("/reject")
    public Result<Void> reject(@Valid @RequestBody UsageApprovalDTO approvalDTO) {
        inventoryService.rejectUsageApplication(approvalDTO);
        return Result.success();
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        inventoryService.cancelUsageApplication(id);
        return Result.success();
    }

    @GetMapping("/historical-avg-usage")
    public Result<BigDecimal> getHistoricalAvgUsage(
            @RequestParam Long enterpriseId,
            @RequestParam Long chemicalId,
            @RequestParam(defaultValue = "6") int months) {
        return Result.success(inventoryService.getHistoricalAvgUsage(enterpriseId, chemicalId, months));
    }

    @GetMapping("/statistics")
    public Result<Map<String, BigDecimal>> getUsageStatistics(
            @RequestParam Long enterpriseId,
            @RequestParam(required = false) Long chemicalId,
            @RequestParam(defaultValue = "6") int months) {
        return Result.success(inventoryService.getUsageStatistics(enterpriseId, chemicalId, months));
    }
}
