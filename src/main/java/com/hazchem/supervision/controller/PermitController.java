package com.hazchem.supervision.controller;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.common.Result;
import com.hazchem.supervision.dto.permit.ApprovalDTO;
import com.hazchem.supervision.dto.permit.PermitApplicationPageQueryDTO;
import com.hazchem.supervision.dto.permit.PermitApplicationSubmitDTO;
import com.hazchem.supervision.dto.permit.PermitPageQueryDTO;
import com.hazchem.supervision.service.PermitService;
import com.hazchem.supervision.vo.permit.ApprovalRecordVO;
import com.hazchem.supervision.vo.permit.PermitApplicationListVO;
import com.hazchem.supervision.vo.permit.PermitApplicationVO;
import com.hazchem.supervision.vo.permit.PermitVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/permit")
@RequiredArgsConstructor
public class PermitController {

    private final PermitService permitService;

    @PostMapping("/application/submit")
    public Result<Long> submitApplication(@Valid @RequestBody PermitApplicationSubmitDTO submitDTO) {
        Long id = permitService.submitApplication(submitDTO);
        return Result.success(id);
    }

    @GetMapping("/application/page")
    public Result<PageResult<PermitApplicationListVO>> pageApplicationList(PermitApplicationPageQueryDTO queryDTO) {
        return Result.success(permitService.pageApplicationList(queryDTO));
    }

    @GetMapping("/application/{id}")
    public Result<PermitApplicationVO> getApplicationById(@PathVariable Long id) {
        return Result.success(permitService.getApplicationById(id));
    }

    @PostMapping("/application/approve")
    public Result<Void> approve(@Valid @RequestBody ApprovalDTO approvalDTO) {
        permitService.approve(approvalDTO);
        return Result.success();
    }

    @PostMapping("/application/reject")
    public Result<Void> reject(@Valid @RequestBody ApprovalDTO approvalDTO) {
        permitService.reject(approvalDTO);
        return Result.success();
    }

    @GetMapping("/application/{id}/records")
    public Result<List<ApprovalRecordVO>> getApprovalRecords(@PathVariable Long id) {
        return Result.success(permitService.getApprovalRecords(id));
    }

    @PostMapping("/application/{id}/generate-permit")
    public Result<Long> generatePermit(@PathVariable Long id) {
        Long permitId = permitService.generatePermit(id);
        return Result.success(permitId);
    }

    @GetMapping("/list")
    public Result<PageResult<PermitVO>> pagePermitList(PermitPageQueryDTO queryDTO) {
        return Result.success(permitService.pagePermitList(queryDTO));
    }

    @GetMapping("/{id}")
    public Result<PermitVO> getPermitById(@PathVariable Long id) {
        return Result.success(permitService.getPermitById(id));
    }
}
