package com.hazchem.supervision.controller;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.common.Result;
import com.hazchem.supervision.dto.transport.VehicleAddDTO;
import com.hazchem.supervision.dto.transport.VehiclePageQueryDTO;
import com.hazchem.supervision.dto.transport.VehicleUpdateDTO;
import com.hazchem.supervision.service.TransportService;
import com.hazchem.supervision.vo.transport.VehicleVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vehicle")
@RequiredArgsConstructor
public class VehicleController {

    private final TransportService transportService;

    @GetMapping("/page")
    public Result<PageResult<VehicleVO>> page(VehiclePageQueryDTO queryDTO) {
        return Result.success(transportService.pageVehicle(queryDTO));
    }

    @GetMapping("/{id}")
    public Result<VehicleVO> getById(@PathVariable Long id) {
        return Result.success(transportService.getVehicleById(id));
    }

    @PostMapping
    public Result<Void> add(@Valid @RequestBody VehicleAddDTO addDTO) {
        transportService.addVehicle(addDTO);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody VehicleUpdateDTO updateDTO) {
        transportService.updateVehicle(updateDTO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        transportService.deleteVehicle(id);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<VehicleVO>> list(@RequestParam(required = false) Long enterpriseId) {
        return Result.success(transportService.listVehicle(enterpriseId));
    }
}
