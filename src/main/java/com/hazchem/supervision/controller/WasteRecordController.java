package com.hazchem.supervision.controller;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.common.Result;
import com.hazchem.supervision.dto.disposal.WasteRecordAddDTO;
import com.hazchem.supervision.dto.disposal.WasteRecordPageQueryDTO;
import com.hazchem.supervision.dto.disposal.WasteRecordUpdateDTO;
import com.hazchem.supervision.service.DisposalService;
import com.hazchem.supervision.vo.disposal.WasteRecordListVO;
import com.hazchem.supervision.vo.disposal.WasteRecordVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/waste-record")
@RequiredArgsConstructor
public class WasteRecordController {

    private final DisposalService disposalService;

    @GetMapping("/page")
    public Result<PageResult<WasteRecordListVO>> page(WasteRecordPageQueryDTO queryDTO) {
        return Result.success(disposalService.pageWasteRecords(queryDTO));
    }

    @GetMapping("/{id}")
    public Result<WasteRecordVO> getById(@PathVariable Long id) {
        return Result.success(disposalService.getWasteRecordById(id));
    }

    @PostMapping
    public Result<Void> add(@Valid @RequestBody WasteRecordAddDTO addDTO) {
        disposalService.addWasteRecord(addDTO);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody WasteRecordUpdateDTO updateDTO) {
        disposalService.updateWasteRecord(updateDTO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        disposalService.deleteWasteRecord(id);
        return Result.success();
    }
}
