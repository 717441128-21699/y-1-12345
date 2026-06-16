package com.hazchem.supervision.controller;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.common.Result;
import com.hazchem.supervision.dto.disposal.DisposalRecordAddDTO;
import com.hazchem.supervision.dto.disposal.DisposalRecordPageQueryDTO;
import com.hazchem.supervision.service.DisposalService;
import com.hazchem.supervision.vo.disposal.DisposalRecordVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/disposal-record")
@RequiredArgsConstructor
public class DisposalRecordController {

    private final DisposalService disposalService;

    @GetMapping("/page")
    public Result<PageResult<DisposalRecordVO>> page(DisposalRecordPageQueryDTO queryDTO) {
        return Result.success(disposalService.pageDisposalRecords(queryDTO));
    }

    @GetMapping("/{id}")
    public Result<DisposalRecordVO> getById(@PathVariable Long id) {
        return Result.success(disposalService.getDisposalRecordById(id));
    }

    @GetMapping("/manifest/{manifestId}")
    public Result<List<DisposalRecordVO>> listByManifestId(@PathVariable Long manifestId) {
        return Result.success(disposalService.listDisposalRecordsByManifestId(manifestId));
    }

    @PostMapping
    public Result<Void> add(@Valid @RequestBody DisposalRecordAddDTO addDTO) {
        disposalService.addDisposalRecord(addDTO);
        return Result.success();
    }

    @PutMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id, @RequestParam String disposalResult) {
        disposalService.completeDisposal(id, disposalResult);
        return Result.success();
    }
}
