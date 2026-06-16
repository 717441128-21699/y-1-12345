package com.hazchem.supervision.controller;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.common.Result;
import com.hazchem.supervision.dto.enterprise.EnterpriseAddDTO;
import com.hazchem.supervision.dto.enterprise.EnterprisePageQueryDTO;
import com.hazchem.supervision.dto.enterprise.EnterpriseUpdateDTO;
import com.hazchem.supervision.service.EnterpriseService;
import com.hazchem.supervision.vo.enterprise.EnterpriseListVO;
import com.hazchem.supervision.vo.enterprise.EnterpriseVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/enterprise")
@RequiredArgsConstructor
public class EnterpriseController {

    private final EnterpriseService enterpriseService;

    @GetMapping("/page")
    public Result<PageResult<EnterpriseListVO>> page(EnterprisePageQueryDTO queryDTO) {
        return Result.success(enterpriseService.pageList(queryDTO));
    }

    @GetMapping("/{id}")
    public Result<EnterpriseVO> getById(@PathVariable Long id) {
        return Result.success(enterpriseService.getById(id));
    }

    @PostMapping
    public Result<Void> add(@Valid @RequestBody EnterpriseAddDTO addDTO) {
        enterpriseService.add(addDTO);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody EnterpriseUpdateDTO updateDTO) {
        enterpriseService.update(updateDTO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        enterpriseService.delete(id);
        return Result.success();
    }

    @GetMapping("/list/type/{type}")
    public Result<List<EnterpriseListVO>> listByType(@PathVariable Integer type) {
        return Result.success(enterpriseService.listByType(type));
    }

    @GetMapping("/count/region")
    public Result<List<Map<String, Object>>> countByRegion(@RequestParam(required = false) String regionCode) {
        return Result.success(enterpriseService.countByRegion(regionCode));
    }
}
