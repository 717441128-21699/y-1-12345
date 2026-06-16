package com.hazchem.supervision.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hazchem.supervision.common.Result;
import com.hazchem.supervision.entity.base.Chemical;
import com.hazchem.supervision.entity.base.SensitivePoint;
import com.hazchem.supervision.service.BaseDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/base")
@RequiredArgsConstructor
public class BaseDataController {

    private final BaseDataService baseDataService;

    @GetMapping("/chemical/page")
    public Result<Page<Chemical>> getChemicalPage(
            @RequestParam(defaultValue = "1") Long pageNum,
            @RequestParam(defaultValue = "10") Long pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String casNo) {
        return Result.success(baseDataService.getChemicalPage(pageNum, pageSize, name, casNo));
    }

    @GetMapping("/chemical/{id}")
    public Result<Chemical> getChemicalById(@PathVariable Long id) {
        return Result.success(baseDataService.getChemicalById(id));
    }

    @PostMapping("/chemical")
    public Result<Void> addChemical(@RequestBody Chemical chemical) {
        baseDataService.addChemical(chemical);
        return Result.success();
    }

    @PutMapping("/chemical")
    public Result<Void> updateChemical(@RequestBody Chemical chemical) {
        baseDataService.updateChemical(chemical);
        return Result.success();
    }

    @DeleteMapping("/chemical/{id}")
    public Result<Void> deleteChemical(@PathVariable Long id) {
        baseDataService.deleteChemical(id);
        return Result.success();
    }

    @GetMapping("/chemical/list")
    public Result<List<Chemical>> getAllChemicals() {
        return Result.success(baseDataService.getAllChemicals());
    }

    @GetMapping("/sensitive-point/page")
    public Result<Page<SensitivePoint>> getSensitivePointPage(
            @RequestParam(defaultValue = "1") Long pageNum,
            @RequestParam(defaultValue = "10") Long pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer type) {
        return Result.success(baseDataService.getSensitivePointPage(pageNum, pageSize, name, type));
    }

    @GetMapping("/sensitive-point/{id}")
    public Result<SensitivePoint> getSensitivePointById(@PathVariable Long id) {
        return Result.success(baseDataService.getSensitivePointById(id));
    }

    @PostMapping("/sensitive-point")
    public Result<Void> addSensitivePoint(@RequestBody SensitivePoint point) {
        baseDataService.addSensitivePoint(point);
        return Result.success();
    }

    @PutMapping("/sensitive-point")
    public Result<Void> updateSensitivePoint(@RequestBody SensitivePoint point) {
        baseDataService.updateSensitivePoint(point);
        return Result.success();
    }

    @DeleteMapping("/sensitive-point/{id}")
    public Result<Void> deleteSensitivePoint(@PathVariable Long id) {
        baseDataService.deleteSensitivePoint(id);
        return Result.success();
    }

    @GetMapping("/sensitive-point/nearby")
    public Result<List<SensitivePoint>> getNearbySensitivePoints(
            @RequestParam Double longitude,
            @RequestParam Double latitude,
            @RequestParam(defaultValue = "2000") Double radius) {
        return Result.success(baseDataService.getSensitivePointsByLocation(longitude, latitude, radius));
    }
}
