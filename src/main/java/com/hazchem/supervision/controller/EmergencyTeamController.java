package com.hazchem.supervision.controller;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.common.Result;
import com.hazchem.supervision.dto.emergency.EmergencyTeamAddDTO;
import com.hazchem.supervision.dto.emergency.EmergencyTeamPageQueryDTO;
import com.hazchem.supervision.dto.emergency.EmergencyTeamUpdateDTO;
import com.hazchem.supervision.service.EmergencyTeamService;
import com.hazchem.supervision.vo.emergency.EmergencyTeamVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/emergency-team")
@RequiredArgsConstructor
public class EmergencyTeamController {

    private final EmergencyTeamService emergencyTeamService;

    @GetMapping("/page")
    public Result<PageResult<EmergencyTeamVO>> page(EmergencyTeamPageQueryDTO queryDTO) {
        return Result.success(emergencyTeamService.pageList(queryDTO));
    }

    @GetMapping("/{id}")
    public Result<EmergencyTeamVO> getById(@PathVariable Long id) {
        return Result.success(emergencyTeamService.getById(id));
    }

    @PostMapping
    public Result<Void> add(@Valid @RequestBody EmergencyTeamAddDTO addDTO) {
        emergencyTeamService.add(addDTO);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody EmergencyTeamUpdateDTO updateDTO) {
        emergencyTeamService.update(updateDTO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        emergencyTeamService.delete(id);
        return Result.success();
    }

    @GetMapping("/list/type/{type}")
    public Result<List<EmergencyTeamVO>> listByType(@PathVariable Integer type) {
        return Result.success(emergencyTeamService.listByType(type));
    }

    @GetMapping("/nearest")
    public Result<List<EmergencyTeamVO>> findNearestTeams(
            @RequestParam BigDecimal longitude,
            @RequestParam BigDecimal latitude,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false, defaultValue = "5") Integer limit) {
        return Result.success(emergencyTeamService.findNearestTeams(longitude, latitude, type, limit));
    }
}
