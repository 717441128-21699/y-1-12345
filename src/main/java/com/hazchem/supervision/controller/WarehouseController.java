package com.hazchem.supervision.controller;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.common.Result;
import com.hazchem.supervision.dto.inventory.WarehouseAddDTO;
import com.hazchem.supervision.dto.inventory.WarehousePageQueryDTO;
import com.hazchem.supervision.dto.inventory.WarehouseQueryDTO;
import com.hazchem.supervision.dto.inventory.WarehouseUpdateDTO;
import com.hazchem.supervision.service.InventoryService;
import com.hazchem.supervision.vo.inventory.WarehouseVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/warehouse")
@RequiredArgsConstructor
public class WarehouseController {

    private final InventoryService inventoryService;

    @PostMapping("/add")
    public Result<Long> addWarehouse(@Valid @RequestBody WarehouseAddDTO addDTO) {
        Long id = inventoryService.addWarehouse(addDTO);
        return Result.success(id);
    }

    @PutMapping("/update")
    public Result<Void> updateWarehouse(@Valid @RequestBody WarehouseUpdateDTO updateDTO) {
        inventoryService.updateWarehouse(updateDTO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteWarehouse(@PathVariable Long id) {
        inventoryService.deleteWarehouse(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<WarehouseVO> getWarehouseById(@PathVariable Long id) {
        return Result.success(inventoryService.getWarehouseById(id));
    }

    @GetMapping("/page")
    public Result<PageResult<WarehouseVO>> pageWarehouseList(WarehousePageQueryDTO queryDTO) {
        return Result.success(inventoryService.pageWarehouseList(queryDTO));
    }

    @GetMapping("/list")
    public Result<List<WarehouseVO>> listWarehouse(WarehouseQueryDTO queryDTO) {
        return Result.success(inventoryService.listWarehouse(queryDTO));
    }
}
