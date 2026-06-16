package com.hazchem.supervision.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.dto.alert.AlertAssignDTO;
import com.hazchem.supervision.dto.alert.AlertHandleDTO;
import com.hazchem.supervision.dto.alert.AlertPageQueryDTO;
import com.hazchem.supervision.dto.alert.AlertQueryDTO;
import com.hazchem.supervision.entity.alert.Alert;
import com.hazchem.supervision.entity.alert.AlertHandleRecord;
import com.hazchem.supervision.entity.emergency.EmergencyTeam;
import com.hazchem.supervision.exception.BusinessException;
import com.hazchem.supervision.mapper.alert.AlertHandleRecordMapper;
import com.hazchem.supervision.mapper.alert.AlertMapper;
import com.hazchem.supervision.mapper.emergency.EmergencyTeamMapper;
import com.hazchem.supervision.service.AlertService;
import com.hazchem.supervision.util.SecurityUtils;
import com.hazchem.supervision.vo.alert.AlertHandleRecordVO;
import com.hazchem.supervision.vo.alert.AlertListVO;
import com.hazchem.supervision.vo.alert.AlertVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AlertServiceImpl implements AlertService {

    private final AlertMapper alertMapper;
    private final AlertHandleRecordMapper alertHandleRecordMapper;
    private final EmergencyTeamMapper emergencyTeamMapper;

    @Value("${app.alert.upgrade-minutes:30}")
    private int upgradeMinutes;

    private static final int STATUS_PENDING = 0;
    private static final int STATUS_PROCESSING = 1;
    private static final int STATUS_HANDLED = 2;
    private static final int STATUS_UPGRADED = 3;
    private static final int STATUS_CLOSED = 4;

    private static final int ACTION_ASSIGN = 1;
    private static final int ACTION_ACCEPT = 2;
    private static final int ACTION_ARRIVE = 3;
    private static final int ACTION_PROCESSING = 4;
    private static final int ACTION_COMPLETE = 5;
    private static final int ACTION_UPGRADE = 6;
    private static final int ACTION_CLOSE = 7;

    @Override
    public PageResult<AlertListVO> pageList(AlertPageQueryDTO queryDTO) {
        Page<Alert> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<Alert> wrapper = buildQueryWrapper(queryDTO);
        wrapper.orderByDesc(Alert::getCreateTime);
        alertMapper.selectPage(page, wrapper);

        List<AlertListVO> records = new ArrayList<>();
        for (Alert alert : page.getRecords()) {
            records.add(convertToListVO(alert));
        }

        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public AlertVO getById(Long id) {
        Alert alert = alertMapper.selectById(id);
        if (alert == null) {
            throw new BusinessException("告警不存在");
        }

        AlertVO vo = convertToVO(alert);
        vo.setHandleRecords(getHandleRecords(id));

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignAlert(AlertAssignDTO assignDTO) {
        Alert alert = alertMapper.selectById(assignDTO.getAlertId());
        if (alert == null) {
            throw new BusinessException("告警不存在");
        }

        if (alert.getStatus() != STATUS_PENDING && alert.getStatus() != STATUS_UPGRADED) {
            throw new BusinessException("当前告警状态不允许分派");
        }

        EmergencyTeam team = emergencyTeamMapper.selectById(assignDTO.getTeamId());
        if (team == null) {
            throw new BusinessException("应急队伍不存在");
        }

        alert.setStatus(STATUS_PROCESSING);
        alert.setAssignedTeamId(team.getId());
        alert.setAssignedTeamName(team.getName());
        alert.setAssignedTime(LocalDateTime.now());
        alert.setDeadlineTime(LocalDateTime.now().plusMinutes(upgradeMinutes));
        alertMapper.updateById(alert);

        addHandleRecord(alert.getId(), ACTION_ASSIGN, assignDTO.getDescription() != null ?
                assignDTO.getDescription() : "分派给应急队伍：" + team.getName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void acceptAlert(Long alertId) {
        Alert alert = alertMapper.selectById(alertId);
        if (alert == null) {
            throw new BusinessException("告警不存在");
        }

        if (alert.getStatus() != STATUS_PROCESSING) {
            throw new BusinessException("当前告警状态不允许接单");
        }

        alert.setHandlerId(SecurityUtils.getCurrentUserId());
        alert.setHandlerName(SecurityUtils.getCurrentUsername());
        alert.setHandleTime(LocalDateTime.now());
        alertMapper.updateById(alert);

        addHandleRecord(alertId, ACTION_ACCEPT, "已接单");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void arriveScene(Long alertId) {
        Alert alert = alertMapper.selectById(alertId);
        if (alert == null) {
            throw new BusinessException("告警不存在");
        }

        if (alert.getStatus() != STATUS_PROCESSING) {
            throw new BusinessException("当前告警状态不允许到场操作");
        }

        addHandleRecord(alertId, ACTION_ARRIVE, "已到达现场");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleComplete(AlertHandleDTO handleDTO) {
        Alert alert = alertMapper.selectById(handleDTO.getAlertId());
        if (alert == null) {
            throw new BusinessException("告警不存在");
        }

        if (alert.getStatus() != STATUS_PROCESSING) {
            throw new BusinessException("当前告警状态不允许完成操作");
        }

        alert.setStatus(STATUS_HANDLED);
        alert.setHandleResult(handleDTO.getHandleResult());
        alert.setHandleTime(LocalDateTime.now());

        if (alert.getHappenedTime() != null) {
            long duration = ChronoUnit.MINUTES.between(alert.getHappenedTime(), LocalDateTime.now());
            alert.setHandleDuration((int) duration);
        }

        alertMapper.updateById(alert);

        addHandleRecord(handleDTO.getAlertId(), ACTION_COMPLETE,
                handleDTO.getDescription() != null ? handleDTO.getDescription() : "处置完成");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeAlert(Long alertId) {
        Alert alert = alertMapper.selectById(alertId);
        if (alert == null) {
            throw new BusinessException("告警不存在");
        }

        if (alert.getStatus() != STATUS_HANDLED && alert.getStatus() != STATUS_UPGRADED) {
            throw new BusinessException("当前告警状态不允许关闭");
        }

        alert.setStatus(STATUS_CLOSED);
        alertMapper.updateById(alert);

        addHandleRecord(alertId, ACTION_CLOSE, "已关闭");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void upgradeAlert(Long alertId) {
        Alert alert = alertMapper.selectById(alertId);
        if (alert == null) {
            throw new BusinessException("告警不存在");
        }

        if (alert.getStatus() != STATUS_PROCESSING && alert.getStatus() != STATUS_PENDING) {
            throw new BusinessException("当前告警状态不允许升级");
        }

        int currentLevel = alert.getAlertLevel() != null ? alert.getAlertLevel() : 1;
        if (currentLevel < 4) {
            alert.setAlertLevel(currentLevel + 1);
        }
        alert.setStatus(STATUS_UPGRADED);
        alert.setUpgradeCount((alert.getUpgradeCount() != null ? alert.getUpgradeCount() : 0) + 1);
        alert.setDeadlineTime(LocalDateTime.now().plusMinutes(upgradeMinutes));
        alertMapper.updateById(alert);

        addHandleRecord(alertId, ACTION_UPGRADE, "告警已升级");
    }

    @Override
    public List<AlertHandleRecordVO> getHandleRecords(Long alertId) {
        LambdaQueryWrapper<AlertHandleRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AlertHandleRecord::getAlertId, alertId);
        wrapper.orderByAsc(AlertHandleRecord::getCreateTime);
        List<AlertHandleRecord> records = alertHandleRecordMapper.selectList(wrapper);

        List<AlertHandleRecordVO> result = new ArrayList<>();
        for (AlertHandleRecord record : records) {
            AlertHandleRecordVO vo = BeanUtil.copyProperties(record, AlertHandleRecordVO.class);
            vo.setActionName(getActionName(record.getAction()));
            result.add(vo);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoUpgradeAlerts() {
        LambdaQueryWrapper<Alert> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Alert::getStatus, STATUS_PENDING, STATUS_PROCESSING);
        wrapper.isNotNull(Alert::getDeadlineTime);
        wrapper.lt(Alert::getDeadlineTime, LocalDateTime.now());
        List<Alert> alerts = alertMapper.selectList(wrapper);

        for (Alert alert : alerts) {
            upgradeAlert(alert.getId());
        }
    }

    private void addHandleRecord(Long alertId, Integer action, String description) {
        AlertHandleRecord record = new AlertHandleRecord();
        record.setAlertId(alertId);
        record.setAction(action);
        record.setDescription(description);
        record.setHandlerId(SecurityUtils.getCurrentUserId());
        record.setHandlerName(SecurityUtils.getCurrentUsername());
        record.setCreateTime(LocalDateTime.now());
        alertHandleRecordMapper.insert(record);
    }

    private LambdaQueryWrapper<Alert> buildQueryWrapper(AlertQueryDTO queryDTO) {
        LambdaQueryWrapper<Alert> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(queryDTO.getAlertNo())) {
            wrapper.like(Alert::getAlertNo, queryDTO.getAlertNo());
        }
        if (queryDTO.getAlertType() != null) {
            wrapper.eq(Alert::getAlertType, queryDTO.getAlertType());
        }
        if (queryDTO.getAlertLevel() != null) {
            wrapper.eq(Alert::getAlertLevel, queryDTO.getAlertLevel());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(Alert::getStatus, queryDTO.getStatus());
        }
        if (queryDTO.getVehicleId() != null) {
            wrapper.eq(Alert::getVehicleId, queryDTO.getVehicleId());
        }
        if (StrUtil.isNotBlank(queryDTO.getPlateNo())) {
            wrapper.like(Alert::getPlateNo, queryDTO.getPlateNo());
        }
        if (queryDTO.getWaybillId() != null) {
            wrapper.eq(Alert::getWaybillId, queryDTO.getWaybillId());
        }
        if (queryDTO.getEnterpriseId() != null) {
            wrapper.eq(Alert::getEnterpriseId, queryDTO.getEnterpriseId());
        }
        if (queryDTO.getStartTime() != null) {
            wrapper.ge(Alert::getHappenedTime, queryDTO.getStartTime());
        }
        if (queryDTO.getEndTime() != null) {
            wrapper.le(Alert::getHappenedTime, queryDTO.getEndTime());
        }
        return wrapper;
    }

    private AlertListVO convertToListVO(Alert alert) {
        AlertListVO vo = BeanUtil.copyProperties(alert, AlertListVO.class);
        vo.setAlertTypeName(getAlertTypeName(alert.getAlertType()));
        vo.setAlertLevelName(getAlertLevelName(alert.getAlertLevel()));
        vo.setStatusName(getStatusName(alert.getStatus()));
        return vo;
    }

    private AlertVO convertToVO(Alert alert) {
        AlertVO vo = BeanUtil.copyProperties(alert, AlertVO.class);
        vo.setAlertTypeName(getAlertTypeName(alert.getAlertType()));
        vo.setAlertLevelName(getAlertLevelName(alert.getAlertLevel()));
        vo.setStatusName(getStatusName(alert.getStatus()));
        return vo;
    }

    private String getAlertTypeName(Integer type) {
        if (type == null) {
            return null;
        }
        return switch (type) {
            case 1 -> "路线偏离";
            case 2 -> "超速";
            case 3 -> "温度异常";
            case 4 -> "压力异常";
            case 5 -> "液位异常";
            case 6 -> "车辆故障";
            case 7 -> "其他";
            default -> "未知";
        };
    }

    private String getAlertLevelName(Integer level) {
        if (level == null) {
            return null;
        }
        return switch (level) {
            case 1 -> "一般";
            case 2 -> "较重";
            case 3 -> "严重";
            case 4 -> "特别严重";
            default -> "未知";
        };
    }

    private String getStatusName(Integer status) {
        if (status == null) {
            return null;
        }
        return switch (status) {
            case 0 -> "待分派";
            case 1 -> "处理中";
            case 2 -> "已处理";
            case 3 -> "已升级";
            case 4 -> "已关闭";
            default -> "未知";
        };
    }

    private String getActionName(Integer action) {
        if (action == null) {
            return null;
        }
        return switch (action) {
            case 1 -> "分派";
            case 2 -> "接单";
            case 3 -> "到场";
            case 4 -> "处置中";
            case 5 -> "处理完成";
            case 6 -> "升级";
            case 7 -> "关闭";
            default -> "未知";
        };
    }
}
