package com.hazchem.supervision.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.dto.permit.ApprovalDTO;
import com.hazchem.supervision.dto.permit.PermitApplicationPageQueryDTO;
import com.hazchem.supervision.dto.permit.PermitApplicationSubmitDTO;
import com.hazchem.supervision.dto.permit.PermitPageQueryDTO;
import com.hazchem.supervision.entity.enterprise.Enterprise;
import com.hazchem.supervision.entity.permit.ApprovalRecord;
import com.hazchem.supervision.entity.permit.Permit;
import com.hazchem.supervision.entity.permit.PermitApplication;
import com.hazchem.supervision.exception.BusinessException;
import com.hazchem.supervision.mapper.enterprise.EnterpriseMapper;
import com.hazchem.supervision.mapper.permit.ApprovalRecordMapper;
import com.hazchem.supervision.mapper.permit.PermitApplicationMapper;
import com.hazchem.supervision.mapper.permit.PermitMapper;
import com.hazchem.supervision.service.PermitService;
import com.hazchem.supervision.util.SecurityUtils;
import com.hazchem.supervision.vo.permit.ApprovalRecordVO;
import com.hazchem.supervision.vo.permit.PermitApplicationListVO;
import com.hazchem.supervision.vo.permit.PermitApplicationVO;
import com.hazchem.supervision.vo.permit.PermitVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PermitServiceImpl implements PermitService {

    private final PermitApplicationMapper permitApplicationMapper;
    private final ApprovalRecordMapper approvalRecordMapper;
    private final PermitMapper permitMapper;
    private final EnterpriseMapper enterpriseMapper;

    private static final int STATUS_DRAFT = 0;
    private static final int STATUS_PENDING = 1;
    private static final int STATUS_APPROVING = 2;
    private static final int STATUS_APPROVED = 3;
    private static final int STATUS_REJECTED = 4;
    private static final int STATUS_REVOKED = 5;

    private static final int DEPT_TYPE_SAFETY = 1;
    private static final int DEPT_TYPE_ENVIRONMENT = 2;
    private static final int DEPT_TYPE_FIRE = 3;

    private static final int APPROVE_PENDING = 0;
    private static final int APPROVE_PASS = 1;
    private static final int APPROVE_REJECT = 2;

    private static final int RISK_LEVEL_LOW = 1;
    private static final int RISK_LEVEL_MEDIUM = 2;
    private static final int RISK_LEVEL_HIGH = 3;
    private static final int RISK_LEVEL_VERY_HIGH = 4;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitApplication(PermitApplicationSubmitDTO submitDTO) {
        Enterprise enterprise = enterpriseMapper.selectById(submitDTO.getEnterpriseId());
        if (enterprise == null) {
            throw new BusinessException("企业不存在");
        }

        PermitApplication application = BeanUtil.copyProperties(submitDTO, PermitApplication.class);

        BigDecimal riskScore = calculateRiskScore(
                submitDTO.getProcessRiskScore(),
                submitDTO.getStorageRiskScore(),
                submitDTO.getSensitivePointRiskScore()
        );
        application.setRiskScore(riskScore);

        Integer riskLevel = calculateRiskLevel(riskScore);
        application.setRiskLevel(riskLevel);

        application.setRiskFactor(buildRiskFactor(
                submitDTO.getProcessRiskScore(),
                submitDTO.getStorageRiskScore(),
                submitDTO.getSensitivePointRiskScore()
        ));

        String applicationNo = generateApplicationNo(submitDTO.getPermitType());
        application.setApplicationNo(applicationNo);

        application.setStatus(STATUS_PENDING);
        application.setCurrentStep(0);
        application.setSubmitTime(LocalDateTime.now());

        permitApplicationMapper.insert(application);

        initApprovalRecords(application.getId());

        return application.getId();
    }

    @Override
    public PageResult<PermitApplicationListVO> pageApplicationList(PermitApplicationPageQueryDTO queryDTO) {
        Page<PermitApplication> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<PermitApplication> wrapper = buildApplicationQueryWrapper(queryDTO);
        wrapper.orderByDesc(PermitApplication::getCreateTime);
        permitApplicationMapper.selectPage(page, wrapper);

        List<PermitApplicationListVO> records = new ArrayList<>();
        for (PermitApplication application : page.getRecords()) {
            PermitApplicationListVO vo = BeanUtil.copyProperties(application, PermitApplicationListVO.class);
            vo.setPermitTypeName(getPermitTypeName(application.getPermitType()));
            vo.setStatusName(getStatusName(application.getStatus()));
            vo.setRiskLevelName(getRiskLevelName(application.getRiskLevel()));

            Enterprise enterprise = enterpriseMapper.selectById(application.getEnterpriseId());
            if (enterprise != null) {
                vo.setEnterpriseName(enterprise.getName());
            }

            records.add(vo);
        }

        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public PermitApplicationVO getApplicationById(Long id) {
        PermitApplication application = permitApplicationMapper.selectById(id);
        if (application == null) {
            throw new BusinessException("申请不存在");
        }

        PermitApplicationVO vo = BeanUtil.copyProperties(application, PermitApplicationVO.class);
        vo.setPermitTypeName(getPermitTypeName(application.getPermitType()));
        vo.setStatusName(getStatusName(application.getStatus()));
        vo.setRiskLevelName(getRiskLevelName(application.getRiskLevel()));

        Enterprise enterprise = enterpriseMapper.selectById(application.getEnterpriseId());
        if (enterprise != null) {
            vo.setEnterpriseName(enterprise.getName());
        }

        List<ApprovalRecordVO> approvalRecords = getApprovalRecords(id);
        vo.setApprovalRecords(approvalRecords);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(ApprovalDTO approvalDTO) {
        PermitApplication application = permitApplicationMapper.selectById(approvalDTO.getApplicationId());
        if (application == null) {
            throw new BusinessException("申请不存在");
        }

        if (application.getStatus() != STATUS_PENDING && application.getStatus() != STATUS_APPROVING) {
            throw new BusinessException("当前状态不允许审批");
        }

        LambdaQueryWrapper<ApprovalRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApprovalRecord::getApplicationId, approvalDTO.getApplicationId());
        wrapper.eq(ApprovalRecord::getDeptType, approvalDTO.getDeptType());
        wrapper.eq(ApprovalRecord::getStep, application.getCurrentStep());
        ApprovalRecord record = approvalRecordMapper.selectOne(wrapper);

        if (record == null) {
            throw new BusinessException("审批记录不存在");
        }

        if (record.getApproveResult() != null && record.getApproveResult() != APPROVE_PENDING) {
            throw new BusinessException("该部门已审批");
        }

        record.setApproveResult(APPROVE_PASS);
        record.setApproveOpinion(approvalDTO.getApproveOpinion());
        record.setApproverId(SecurityUtils.getCurrentUserId());
        record.setApproverName(SecurityUtils.getCurrentUsername());
        record.setApproveTime(LocalDateTime.now());
        approvalRecordMapper.updateById(record);

        checkAllApproved(application);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(ApprovalDTO approvalDTO) {
        PermitApplication application = permitApplicationMapper.selectById(approvalDTO.getApplicationId());
        if (application == null) {
            throw new BusinessException("申请不存在");
        }

        if (application.getStatus() != STATUS_PENDING && application.getStatus() != STATUS_APPROVING) {
            throw new BusinessException("当前状态不允许审批");
        }

        LambdaQueryWrapper<ApprovalRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApprovalRecord::getApplicationId, approvalDTO.getApplicationId());
        wrapper.eq(ApprovalRecord::getDeptType, approvalDTO.getDeptType());
        wrapper.eq(ApprovalRecord::getStep, application.getCurrentStep());
        ApprovalRecord record = approvalRecordMapper.selectOne(wrapper);

        if (record == null) {
            throw new BusinessException("审批记录不存在");
        }

        if (record.getApproveResult() != null && record.getApproveResult() != APPROVE_PENDING) {
            throw new BusinessException("该部门已审批");
        }

        record.setApproveResult(APPROVE_REJECT);
        record.setApproveOpinion(approvalDTO.getApproveOpinion());
        record.setApproverId(SecurityUtils.getCurrentUserId());
        record.setApproverName(SecurityUtils.getCurrentUsername());
        record.setApproveTime(LocalDateTime.now());
        approvalRecordMapper.updateById(record);

        application.setStatus(STATUS_REJECTED);
        application.setApproveTime(LocalDateTime.now());
        permitApplicationMapper.updateById(application);
    }

    @Override
    public List<ApprovalRecordVO> getApprovalRecords(Long applicationId) {
        LambdaQueryWrapper<ApprovalRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApprovalRecord::getApplicationId, applicationId);
        wrapper.orderByAsc(ApprovalRecord::getStep, ApprovalRecord::getDeptType);
        List<ApprovalRecord> records = approvalRecordMapper.selectList(wrapper);

        List<ApprovalRecordVO> result = new ArrayList<>();
        for (ApprovalRecord record : records) {
            ApprovalRecordVO vo = BeanUtil.copyProperties(record, ApprovalRecordVO.class);
            vo.setDeptTypeName(getDeptTypeName(record.getDeptType()));
            vo.setApproveResultName(getApproveResultName(record.getApproveResult()));
            result.add(vo);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long generatePermit(Long applicationId) {
        PermitApplication application = permitApplicationMapper.selectById(applicationId);
        if (application == null) {
            throw new BusinessException("申请不存在");
        }

        if (application.getStatus() != STATUS_APPROVED) {
            throw new BusinessException("申请未通过，无法生成许可证");
        }

        LambdaQueryWrapper<Permit> existingWrapper = new LambdaQueryWrapper<>();
        existingWrapper.eq(Permit::getApplicationId, applicationId);
        if (permitMapper.selectCount(existingWrapper) > 0) {
            throw new BusinessException("该申请已生成许可证");
        }

        Permit permit = new Permit();
        permit.setPermitNo(generatePermitNo(application.getPermitType()));
        permit.setApplicationId(applicationId);
        permit.setEnterpriseId(application.getEnterpriseId());
        permit.setPermitType(application.getPermitType());
        permit.setChemicalName(application.getChemicalName());
        permit.setProductionScale(application.getProductionScale());
        permit.setStorageCapacity(application.getStorageCapacity());
        permit.setIssueDate(LocalDate.now());
        permit.setValidFrom(application.getValidFrom());
        permit.setValidTo(application.getValidTo());
        permit.setIssueDept("应急管理局");
        permit.setConditions(application.getRecommendedConditions());
        permit.setStatus(1);
        permit.setQrCode("QR_" + permit.getPermitNo());

        permitMapper.insert(permit);

        return permit.getId();
    }

    @Override
    public PageResult<PermitVO> pagePermitList(PermitPageQueryDTO queryDTO) {
        Page<Permit> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<Permit> wrapper = buildPermitQueryWrapper(queryDTO);
        wrapper.orderByDesc(Permit::getCreateTime);
        permitMapper.selectPage(page, wrapper);

        List<PermitVO> records = new ArrayList<>();
        for (Permit permit : page.getRecords()) {
            PermitVO vo = BeanUtil.copyProperties(permit, PermitVO.class);
            vo.setPermitTypeName(getPermitTypeName(permit.getPermitType()));
            vo.setStatusName(getPermitStatusName(permit.getStatus()));

            Enterprise enterprise = enterpriseMapper.selectById(permit.getEnterpriseId());
            if (enterprise != null) {
                vo.setEnterpriseName(enterprise.getName());
            }

            records.add(vo);
        }

        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public PermitVO getPermitById(Long id) {
        Permit permit = permitMapper.selectById(id);
        if (permit == null) {
            throw new BusinessException("许可证不存在");
        }

        PermitVO vo = BeanUtil.copyProperties(permit, PermitVO.class);
        vo.setPermitTypeName(getPermitTypeName(permit.getPermitType()));
        vo.setStatusName(getPermitStatusName(permit.getStatus()));

        Enterprise enterprise = enterpriseMapper.selectById(permit.getEnterpriseId());
        if (enterprise != null) {
            vo.setEnterpriseName(enterprise.getName());
        }

        return vo;
    }

    private BigDecimal calculateRiskScore(Integer processScore, Integer storageScore, Integer sensitivePointScore) {
        int process = processScore != null ? Math.min(Math.max(processScore, 0), 40) : 0;
        int storage = storageScore != null ? Math.min(Math.max(storageScore, 0), 30) : 0;
        int sensitive = sensitivePointScore != null ? Math.min(Math.max(sensitivePointScore, 0), 30) : 0;
        return BigDecimal.valueOf(process + storage + sensitive);
    }

    private Integer calculateRiskLevel(BigDecimal riskScore) {
        int score = riskScore.intValue();
        if (score < 30) {
            return RISK_LEVEL_LOW;
        } else if (score < 50) {
            return RISK_LEVEL_MEDIUM;
        } else if (score < 75) {
            return RISK_LEVEL_HIGH;
        } else {
            return RISK_LEVEL_VERY_HIGH;
        }
    }

    private String buildRiskFactor(Integer processScore, Integer storageScore, Integer sensitivePointScore) {
        StringBuilder sb = new StringBuilder();
        sb.append("工艺危险性评分:").append(processScore != null ? processScore : 0).append("分;");
        sb.append("储存量评分:").append(storageScore != null ? storageScore : 0).append("分;");
        sb.append("周边敏感点评分:").append(sensitivePointScore != null ? sensitivePointScore : 0).append("分");
        return sb.toString();
    }

    private String generateApplicationNo(Integer permitType) {
        String prefix = switch (permitType) {
            case 1 -> "SC";
            case 2 -> "CC";
            case 3 -> "SY";
            default -> "XK";
        };
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(7);
        return prefix + dateStr + timestamp;
    }

    private String generatePermitNo(Integer permitType) {
        String prefix = switch (permitType) {
            case 1 -> "SCXK";
            case 2 -> "CCXK";
            case 3 -> "SYXK";
            default -> "XK";
        };
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(7);
        return prefix + dateStr + timestamp;
    }

    private void initApprovalRecords(Long applicationId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime deadline = now.plusHours(48);

        ApprovalRecord safetyRecord = new ApprovalRecord();
        safetyRecord.setApplicationId(applicationId);
        safetyRecord.setStep(1);
        safetyRecord.setDeptType(DEPT_TYPE_SAFETY);
        safetyRecord.setDeptName("安全生产监督管理科");
        safetyRecord.setApproveResult(APPROVE_PENDING);
        safetyRecord.setDeadlineTime(deadline);
        safetyRecord.setCreateTime(now);
        safetyRecord.setUpdateTime(now);
        approvalRecordMapper.insert(safetyRecord);

        ApprovalRecord envRecord = new ApprovalRecord();
        envRecord.setApplicationId(applicationId);
        envRecord.setStep(1);
        envRecord.setDeptType(DEPT_TYPE_ENVIRONMENT);
        envRecord.setDeptName("环境保护科");
        envRecord.setApproveResult(APPROVE_PENDING);
        envRecord.setDeadlineTime(deadline);
        envRecord.setCreateTime(now);
        envRecord.setUpdateTime(now);
        approvalRecordMapper.insert(envRecord);

        ApprovalRecord fireRecord = new ApprovalRecord();
        fireRecord.setApplicationId(applicationId);
        fireRecord.setStep(1);
        fireRecord.setDeptType(DEPT_TYPE_FIRE);
        fireRecord.setDeptName("消防救援支队");
        fireRecord.setApproveResult(APPROVE_PENDING);
        fireRecord.setDeadlineTime(deadline);
        fireRecord.setCreateTime(now);
        fireRecord.setUpdateTime(now);
        approvalRecordMapper.insert(fireRecord);
    }

    private void checkAllApproved(PermitApplication application) {
        LambdaQueryWrapper<ApprovalRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApprovalRecord::getApplicationId, application.getId());
        wrapper.eq(ApprovalRecord::getStep, application.getCurrentStep());
        List<ApprovalRecord> records = approvalRecordMapper.selectList(wrapper);

        boolean allApproved = records.stream()
                .allMatch(r -> r.getApproveResult() != null && r.getApproveResult() == APPROVE_PASS);

        if (allApproved) {
            application.setStatus(STATUS_APPROVED);
            application.setApproveTime(LocalDateTime.now());
            permitApplicationMapper.updateById(application);
        } else {
            application.setStatus(STATUS_APPROVING);
            permitApplicationMapper.updateById(application);
        }
    }

    private LambdaQueryWrapper<PermitApplication> buildApplicationQueryWrapper(PermitApplicationPageQueryDTO queryDTO) {
        LambdaQueryWrapper<PermitApplication> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(queryDTO.getApplicationNo())) {
            wrapper.like(PermitApplication::getApplicationNo, queryDTO.getApplicationNo());
        }
        if (queryDTO.getEnterpriseId() != null) {
            wrapper.eq(PermitApplication::getEnterpriseId, queryDTO.getEnterpriseId());
        }
        if (queryDTO.getPermitType() != null) {
            wrapper.eq(PermitApplication::getPermitType, queryDTO.getPermitType());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(PermitApplication::getStatus, queryDTO.getStatus());
        }
        if (queryDTO.getRiskLevel() != null) {
            wrapper.eq(PermitApplication::getRiskLevel, queryDTO.getRiskLevel());
        }
        return wrapper;
    }

    private LambdaQueryWrapper<Permit> buildPermitQueryWrapper(PermitPageQueryDTO queryDTO) {
        LambdaQueryWrapper<Permit> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(queryDTO.getPermitNo())) {
            wrapper.like(Permit::getPermitNo, queryDTO.getPermitNo());
        }
        if (queryDTO.getEnterpriseId() != null) {
            wrapper.eq(Permit::getEnterpriseId, queryDTO.getEnterpriseId());
        }
        if (queryDTO.getPermitType() != null) {
            wrapper.eq(Permit::getPermitType, queryDTO.getPermitType());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(Permit::getStatus, queryDTO.getStatus());
        }
        return wrapper;
    }

    private String getPermitTypeName(Integer permitType) {
        if (permitType == null) {
            return null;
        }
        return switch (permitType) {
            case 1 -> "生产许可";
            case 2 -> "储存许可";
            case 3 -> "使用许可";
            default -> "未知";
        };
    }

    private String getStatusName(Integer status) {
        if (status == null) {
            return null;
        }
        return switch (status) {
            case 0 -> "草稿";
            case 1 -> "待审批";
            case 2 -> "审批中";
            case 3 -> "已通过";
            case 4 -> "已驳回";
            case 5 -> "已撤销";
            default -> "未知";
        };
    }

    private String getRiskLevelName(Integer riskLevel) {
        if (riskLevel == null) {
            return null;
        }
        return switch (riskLevel) {
            case 1 -> "低";
            case 2 -> "中";
            case 3 -> "高";
            case 4 -> "极高";
            default -> "未知";
        };
    }

    private String getDeptTypeName(Integer deptType) {
        if (deptType == null) {
            return null;
        }
        return switch (deptType) {
            case 1 -> "安监";
            case 2 -> "环保";
            case 3 -> "消防";
            default -> "未知";
        };
    }

    private String getApproveResultName(Integer approveResult) {
        if (approveResult == null) {
            return null;
        }
        return switch (approveResult) {
            case 0 -> "待审批";
            case 1 -> "通过";
            case 2 -> "驳回";
            default -> "未知";
        };
    }

    private String getPermitStatusName(Integer status) {
        if (status == null) {
            return null;
        }
        return status == 1 ? "有效" : "无效";
    }
}
