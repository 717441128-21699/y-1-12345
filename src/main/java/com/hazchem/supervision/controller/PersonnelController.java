package com.hazchem.supervision.controller;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.common.Result;
import com.hazchem.supervision.dto.transport.PersonnelAddDTO;
import com.hazchem.supervision.dto.transport.PersonnelPageQueryDTO;
import com.hazchem.supervision.dto.transport.PersonnelUpdateDTO;
import com.hazchem.supervision.service.TransportService;
import com.hazchem.supervision.vo.transport.PersonnelVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/personnel")
@RequiredArgsConstructor
public class PersonnelController {

    private final TransportService transportService;

    @GetMapping("/page")
    public Result<PageResult<PersonnelVO>> page(PersonnelPageQueryDTO queryDTO) {
        return Result.success(transportService.pagePersonnel(queryDTO));
    }

    @GetMapping("/{id}")
    public Result<PersonnelVO> getById(@PathVariable Long id) {
        return Result.success(transportService.getPersonnelById(id));
    }

    @PostMapping
    public Result<Void> add(@Valid @RequestBody PersonnelAddDTO addDTO) {
        transportService.addPersonnel(addDTO);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody PersonnelUpdateDTO updateDTO) {
        transportService.updatePersonnel(updateDTO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        transportService.deletePersonnel(id);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<PersonnelVO>> list(@RequestParam(required = false) Long enterpriseId,
                                           @RequestParam(required = false) Integer type) {
        return Result.success(transportService.listPersonnel(enterpriseId, type));
    }
}
