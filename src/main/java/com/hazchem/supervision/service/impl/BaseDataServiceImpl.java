package com.hazchem.supervision.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hazchem.supervision.entity.base.Chemical;
import com.hazchem.supervision.entity.base.SensitivePoint;
import com.hazchem.supervision.mapper.base.ChemicalMapper;
import com.hazchem.supervision.mapper.base.SensitivePointMapper;
import com.hazchem.supervision.service.BaseDataService;
import com.hazchem.supervision.util.DistanceUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BaseDataServiceImpl implements BaseDataService {

    private final ChemicalMapper chemicalMapper;
    private final SensitivePointMapper sensitivePointMapper;

    @Override
    public Page<Chemical> getChemicalPage(Long pageNum, Long pageSize, String name, String casNo) {
        Page<Chemical> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Chemical> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(name)) {
            wrapper.like(Chemical::getName, name);
        }
        if (StrUtil.isNotBlank(casNo)) {
            wrapper.like(Chemical::getCasNo, casNo);
        }
        wrapper.eq(Chemical::getStatus, 1);
        wrapper.orderByAsc(Chemical::getName);
        return chemicalMapper.selectPage(page, wrapper);
    }

    @Override
    public Chemical getChemicalById(Long id) {
        return chemicalMapper.selectById(id);
    }

    @Override
    public void addChemical(Chemical chemical) {
        if (chemical.getStatus() == null) {
            chemical.setStatus(1);
        }
        chemicalMapper.insert(chemical);
    }

    @Override
    public void updateChemical(Chemical chemical) {
        chemicalMapper.updateById(chemical);
    }

    @Override
    public void deleteChemical(Long id) {
        chemicalMapper.deleteById(id);
    }

    @Override
    public List<Chemical> getAllChemicals() {
        LambdaQueryWrapper<Chemical> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Chemical::getStatus, 1);
        wrapper.orderByAsc(Chemical::getName);
        return chemicalMapper.selectList(wrapper);
    }

    @Override
    public Page<SensitivePoint> getSensitivePointPage(Long pageNum, Long pageSize, String name, Integer type) {
        Page<SensitivePoint> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SensitivePoint> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(name)) {
            wrapper.like(SensitivePoint::getName, name);
        }
        if (type != null) {
            wrapper.eq(SensitivePoint::getType, type);
        }
        wrapper.eq(SensitivePoint::getStatus, 1);
        wrapper.orderByAsc(SensitivePoint::getName);
        return sensitivePointMapper.selectPage(page, wrapper);
    }

    @Override
    public SensitivePoint getSensitivePointById(Long id) {
        return sensitivePointMapper.selectById(id);
    }

    @Override
    public void addSensitivePoint(SensitivePoint point) {
        if (point.getStatus() == null) {
            point.setStatus(1);
        }
        if (point.getRadius() == null) {
            point.setRadius(500);
        }
        sensitivePointMapper.insert(point);
    }

    @Override
    public void updateSensitivePoint(SensitivePoint point) {
        sensitivePointMapper.updateById(point);
    }

    @Override
    public void deleteSensitivePoint(Long id) {
        sensitivePointMapper.deleteById(id);
    }

    @Override
    public List<SensitivePoint> getSensitivePointsByLocation(double longitude, double latitude, double radius) {
        List<SensitivePoint> allPoints = sensitivePointMapper.selectList(
                new LambdaQueryWrapper<SensitivePoint>().eq(SensitivePoint::getStatus, 1));

        List<SensitivePoint> result = new ArrayList<>();
        for (SensitivePoint point : allPoints) {
            double distance = DistanceUtils.calculateDistance(
                    longitude, latitude,
                    point.getLongitude().doubleValue(), point.getLatitude().doubleValue());
            if (distance <= radius + point.getRadius()) {
                result.add(point);
            }
        }
        return result;
    }
}
