package com.hazchem.supervision.service;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.dto.permit.ApprovalDTO;
import com.hazchem.supervision.dto.permit.PermitApplicationPageQueryDTO;
import com.hazchem.supervision.dto.permit.PermitApplicationSubmitDTO;
import com.hazchem.supervision.dto.permit.PermitPageQueryDTO;
import com.hazchem.supervision.vo.permit.ApprovalRecordVO;
import com.hazchem.supervision.vo.permit.PermitApplicationListVO;
import com.hazchem.supervision.vo.permit.PermitApplicationVO;
import com.hazchem.supervision.vo.permit.PermitVO;

import java.util.List;

public interface PermitService {

    Long submitApplication(PermitApplicationSubmitDTO submitDTO);

    PageResult<PermitApplicationListVO> pageApplicationList(PermitApplicationPageQueryDTO queryDTO);

    PermitApplicationVO getApplicationById(Long id);

    void approve(ApprovalDTO approvalDTO);

    void reject(ApprovalDTO approvalDTO);

    List<ApprovalRecordVO> getApprovalRecords(Long applicationId);

    Long generatePermit(Long applicationId);

    PageResult<PermitVO> pagePermitList(PermitPageQueryDTO queryDTO);

    PermitVO getPermitById(Long id);
}
