package com.hazchem.supervision.controller;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.common.Result;
import com.hazchem.supervision.dto.inventory.InboundAddDTO;
import com.hazchem.supervision.dto.inventory.InboundPageQueryDTO;
import com.hazchem.supervision.dto.inventory.InventoryPageQueryDTO;
import com.hazchem.supervision.dto.inventory.InventoryQueryDTO;
import com.hazchem.supervision.dto.inventory.OutboundAddDTO;
import com.hazchem.supervision.dto.inventory.OutboundPageQueryDTO;
import com.hazchem.supervision.service.InventoryService;
import com.hazchem.supervision.vo.inventory.InboundVO;
import com.hazchem.supervision.vo.inventory.InventoryVO;
import com.hazchem.supervision.vo.inventory.OutboundVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/page")
    public Result<PageResult<InventoryVO>> pageInventoryList(InventoryPageQueryDTO queryDTO) {
        return Result.success(inventoryService.pageInventoryList(queryDTO));
    }

    @GetMapping("/list")
    public Result<List<InventoryVO>> listInventory(InventoryQueryDTO queryDTO) {
        return Result.success(inventoryService.listInventory(queryDTO));
    }

    @GetMapping("/{id}")
    public Result<InventoryVO> getInventoryById(@PathVariable Long id) {
        return Result.success(inventoryService.getInventoryById(id));
    }

    @GetMapping("/quantity")
    public Result<BigDecimal> getInventoryQuantity(@RequestParam Long warehouseId, @RequestParam Long chemicalId) {
        return Result.success(inventoryService.getInventoryQuantity(warehouseId, chemicalId));
    }

    @PostMapping("/inbound")
    public Result<Long> inbound(@Valid @RequestBody InboundAddDTO addDTO) {
        Long id = inventoryService.inbound(addDTO);
        return Result.success(id);
    }

    @GetMapping("/inbound/page")
    public Result<PageResult<InboundVO>> pageInboundList(InboundPageQueryDTO queryDTO) {
        return Result.success(inventoryService.pageInboundList(queryDTO));
    }

    @GetMapping("/inbound/{id}")
    public Result<InboundVO> getInboundById(@PathVariable Long id) {
        return Result.success(inventoryService.getInboundById(id));
    }

    @PostMapping("/outbound")
    public Result<Long> outbound(@Valid @RequestBody OutboundAddDTO addDTO) {
        Long id = inventoryService.outbound(addDTO);
        return Result.success(id);
    }

    @GetMapping("/outbound/page")
    public Result<PageResult<OutboundVO>> pageOutboundList(OutboundPageQueryDTO queryDTO) {
        return Result.success(inventoryService.pageOutboundList(queryDTO));
    }

    @GetMapping("/outbound/{id}")
    public Result<OutboundVO> getOutboundById(@PathVariable Long id) {
        return Result.success(inventoryService.getOutboundById(id));
    }

    @PostMapping("/stock-check")
    public Result<Void> stockCheck(
            @RequestParam Long warehouseId,
            @RequestParam Long chemicalId,
            @RequestParam(required = false) String batchNo,
            @RequestParam BigDecimal actualQuantity,
            @RequestParam(required = false) String remark) {
        inventoryService.stockCheck(warehouseId, chemicalId, batchNo, actualQuantity, remark);
        return Result.success();
    }
}
