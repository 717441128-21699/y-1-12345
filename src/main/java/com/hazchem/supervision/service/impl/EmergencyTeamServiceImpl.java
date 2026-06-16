package com.hazchem.supervision.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.dto.emergency.EmergencyTeamAddDTO;
import com.hazchem.supervision.dto.emergency.EmergencyTeamPageQueryDTO;
import com.hazchem.supervision.dto.emergency.EmergencyTeamQueryDTO;
import com.hazchem.supervision.dto.emergency.EmergencyTeamUpdateDTO;
import com.hazchem.supervision.entity.emergency.EmergencyTeam;
import com.hazchem.supervision.exception.BusinessException;
import com.hazchem.supervision.mapper.emergency.EmergencyTeamMapper;
import com.hazchem.supervision.service.EmergencyTeamService;
import com.hazchem.supervision.util.DistanceUtils;
import com.hazchem.supervision.vo.emergency.EmergencyTeamVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmergencyTeamServiceImpl implements EmergencyTeamService {

    private final EmergencyTeamMapper emergencyTeamMapper;

    @Override
    public PageResult<EmergencyTeamVO> pageList(EmergencyTeamPageQueryDTO queryDTO) {
        Page<EmergencyTeam> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<EmergencyTeam> wrapper = buildQueryWrapper(queryDTO);
        wrapper.orderByDesc(EmergencyTeam::getCreateTime);
        emergencyTeamMapper.selectPage(page, wrapper);

        List<EmergencyTeamVO> records = new ArrayList<>();
        for (EmergencyTeam team : page.getRecords()) {
            EmergencyTeamVO vo = convertToVO(team);
            records.add(vo);
        }

        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public EmergencyTeamVO getById(Long id) {
        EmergencyTeam team = emergencyTeamMapper.selectById(id);
        if (team == null) {
            throw new BusinessException("应急队伍不存在");
        }
        return convertToVO(team);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(EmergencyTeamAddDTO addDTO) {
        EmergencyTeam team = BeanUtil.copyProperties(addDTO, EmergencyTeam.class);
        emergencyTeamMapper.insert(team);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(EmergencyTeamUpdateDTO updateDTO) {
        EmergencyTeam team = emergencyTeamMapper.selectById(updateDTO.getId());
        if (team == null) {
            throw new BusinessException("应急队伍不存在");
        }
        EmergencyTeam updateEntity = BeanUtil.copyProperties(updateDTO, EmergencyTeam.class);
        emergencyTeamMapper.updateById(updateEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        EmergencyTeam team = emergencyTeamMapper.selectById(id);
        if (team == null) {
            throw new BusinessException("应急队伍不存在");
        }
        emergencyTeamMapper.deleteById(id);
    }

    @Override
    public List<EmergencyTeamVO> listByType(Integer type) {
        LambdaQueryWrapper<EmergencyTeam> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(EmergencyTeam::getType, type);
        }
        wrapper.eq(EmergencyTeam::getStatus, 1);
        wrapper.orderByDesc(EmergencyTeam::getCreateTime);
        List<EmergencyTeam> list = emergencyTeamMapper.selectList(wrapper);

        List<EmergencyTeamVO> result = new ArrayList<>();
        for (EmergencyTeam team : list) {
            result.add(convertToVO(team));
        }
        return result;
    }

    @Override
    public List<EmergencyTeamVO> findNearestTeams(BigDecimal longitude, BigDecimal latitude, Integer type, Integer limit) {
        LambdaQueryWrapper<EmergencyTeam> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(EmergencyTeam::getType, type);
        }
        wrapper.eq(EmergencyTeam::getStatus, 1);
        wrapper.isNotNull(EmergencyTeam::getLongitude);
        wrapper.isNotNull(EmergencyTeam::getLatitude);
        List<EmergencyTeam> teams = emergencyTeamMapper.selectList(wrapper);

        List<EmergencyTeamVO> result = new ArrayList<>();
        for (EmergencyTeam team : teams) {
            EmergencyTeamVO vo = convertToVO(team);
            double distance = DistanceUtils.calculateDistance(
                    longitude.doubleValue(), latitude.doubleValue(),
                    team.getLongitude().doubleValue(), team.getLatitude().doubleValue()
            );
            vo.setDistance(BigDecimal.valueOf(distance));
            result.add(vo);
        }

        result.sort(Comparator.comparing(EmergencyTeamVO::getDistance));

        if (limit != null && limit > 0 && result.size() > limit) {
            return result.subList(0, limit);
        }

        return result;
    }

    @Override
    public EmergencyTeamVO findNearestTeam(BigDecimal longitude, BigDecimal latitude, Integer type) {
        List<EmergencyTeamVO> teams = findNearestTeams(longitude, latitude, type, 1);
        if (teams.isEmpty()) {
            return null;
        }
        return teams.get(0);
    }

    private LambdaQueryWrapper<EmergencyTeam> buildQueryWrapper(EmergencyTeamQueryDTO queryDTO) {
        LambdaQueryWrapper<EmergencyTeam> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(queryDTO.getName())) {
            wrapper.like(EmergencyTeam::getName, queryDTO.getName());
        }
        if (queryDTO.getType() != null) {
            wrapper.eq(EmergencyTeam::getType, queryDTO.getType());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(EmergencyTeam::getStatus, queryDTO.getStatus());
        }
        return wrapper;
    }

    private EmergencyTeamVO convertToVO(EmergencyTeam team) {
        EmergencyTeamVO vo = BeanUtil.copyProperties(team, EmergencyTeamVO.class);
        vo.setTypeName(getTypeName(team.getType()));
        vo.setStatusName(getStatusName(team.getStatus()));
        return vo;
    }

    private String getTypeName(Integer type) {
        if (type == null) {
            return null;
        }
        return switch (type) {
            case 1 -> "消防";
            case 2 -> "交警";
            case 3 -> "医疗";
            case 4 -> "环保";
            case 5 -> "综合应急";
            default -> "未知";
        };
    }

    private String getStatusName(Integer status) {
        if (status == null) {
            return null;
        }
        return status == 1 ? "正常" : "禁用";
    }
}
